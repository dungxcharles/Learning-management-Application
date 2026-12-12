// Acceptance-only local fault/latency proxy. Business responses always come from the real backend.
import http from 'node:http'
import fs from 'node:fs'
import path from 'node:path'

const work = path.resolve("C:/LMS-SE/.tools/stab08-recheck-20261210")
const runtime = JSON.parse(fs.readFileSync(path.join(work, 'runtime.json'), 'utf8').replace(/^\uFEFF/, ''))
if (runtime.DbName !== 'learnclass_stab08_recheck_20261210' || runtime.BackendPort !== 18092) throw new Error('Unexpected acceptance runtime')
const controlPath = path.join(work, 'proxy-control.json')
const logPath = path.join(work, 'proxy.jsonl')
let sequence = 0
const consumed = new Map()
const control = () => { try { return JSON.parse(fs.readFileSync(controlPath, 'utf8')) } catch { return { tag: 'unconfigured', rules: [] } } }
const log = (entry) => fs.appendFileSync(logPath, JSON.stringify({ at: new Date().toISOString(), ...entry }) + '\n')
const allowedFault = /^\/api\/v1\/classes(?:\/\d+\/(?:quizzes|assignments))?$/
const server = http.createServer((req, res) => {
  const start = Date.now(), id = ++sequence, configuration = control(), tag = configuration.tag
  const info = { requestId: id, tag, method: req.method, path: req.url }
  log({ ...info, event: 'received' })
  res.on('close', () => { if (!res.writableEnded) log({ ...info, event: 'client-abort', durationMs: Date.now() - start }) })
  const rule = req.method === 'GET' && allowedFault.test(req.url) ? configuration.rules?.find((r) => r.path === req.url && (consumed.get(r.id) || 0) < r.count) : null
  if (rule) consumed.set(rule.id, (consumed.get(rule.id) || 0) + 1)
  function waitRelease(action, stage) {
    log({ ...info, event: stage, ruleId: rule.id })
    const timer = setInterval(() => {
      const next = control()
      if (next.releaseAll || next.release?.includes(id) || Date.now() - start > 120000) {
        clearInterval(timer)
        log({ ...info, event: 'released', stage, clientClosed: res.destroyed, durationMs: Date.now() - start })
        action()
      }
    }, 100)
  }
  function send(status, headers, body) {
    if (res.destroyed) { log({ ...info, event: 'discarded', status, durationMs: Date.now() - start }); return }
    res.writeHead(status, headers); res.end(body)
    log({ ...info, event: 'completed', status, bytes: body.length, durationMs: Date.now() - start })
  }
  function forward() {
    const upstream = http.request({ hostname: '127.0.0.1', port: 18092, method: req.method, path: req.url, headers: { ...req.headers, host: '127.0.0.1:18092' } }, (reply) => {
      const chunks = []
      reply.on('data', (chunk) => chunks.push(chunk))
      reply.on('end', () => {
        const body = Buffer.concat(chunks)
        log({ ...info, event: 'backend-response', status: reply.statusCode, bytes: body.length, durationMs: Date.now() - start })
        const deliver = () => send(reply.statusCode, reply.headers, body)
        if (rule?.mode === 'hold-response') waitRelease(deliver, 'response-held')
        else deliver()
      })
    })
    upstream.on('error', (error) => {
      log({ ...info, event: 'upstream-error', code: error.code })
      send(503, { 'Content-Type': 'application/json' }, Buffer.from(JSON.stringify({ status: 503, errorCode: 'NETWORK_UNAVAILABLE', message: 'Connection unavailable' })))
    })
    if (req.method === 'GET' || req.method === 'HEAD') upstream.end()
    else req.pipe(upstream)
  }
  if (rule?.mode === 'fail') {
    log({ ...info, event: 'controlled-network-failure', status: 503 })
    send(503, { 'Content-Type': 'application/json' }, Buffer.from(JSON.stringify({ status: 503, errorCode: 'CONTROLLED_NETWORK_FAILURE', message: 'Controlled connection failure for local acceptance' })))
  } else if (rule?.mode === 'hold-request') waitRelease(forward, 'request-held')
  else forward()
})
server.listen(19092, '127.0.0.1', () => { log({ event: 'proxy-ready', port: 19092, backendPort: 18092 }); console.log('STAB08 fault proxy listening on 127.0.0.1:19092; upstream 18092') })
