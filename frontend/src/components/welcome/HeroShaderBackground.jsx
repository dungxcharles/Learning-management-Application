import { useEffect, useRef, useState } from 'react'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * Parses CSS color string (hex #RRGGBB or rgb(r, g, b)) to normalized [r, g, b] float array (0.0 - 1.0).
 * Returns null if parsing fails.
 */
function parseCssColor(colorStr) {
  if (!colorStr) return null
  const str = colorStr.trim()

  // Hex format #RRGGBB
  if (str.startsWith('#') && (str.length === 7 || str.length === 9)) {
    const r = parseInt(str.slice(1, 3), 16) / 255
    const g = parseInt(str.slice(3, 5), 16) / 255
    const b = parseInt(str.slice(5, 7), 16) / 255
    if (Number.isNaN(r) || Number.isNaN(g) || Number.isNaN(b)) return null
    return [r, g, b]
  }

  // RGB format rgb(r, g, b)
  const rgbMatch = str.match(/^rgba?\((\d+),\s*(\d+),\s*(\d+)/i)
  if (rgbMatch) {
    const r = parseInt(rgbMatch[1], 10) / 255
    const g = parseInt(rgbMatch[2], 10) / 255
    const b = parseInt(rgbMatch[3], 10) / 255
    if (Number.isNaN(r) || Number.isNaN(g) || Number.isNaN(b)) return null
    return [r, g, b]
  }

  return null
}

const VERTEX_SHADER_SOURCE = `
attribute vec2 a_pos;
varying vec2 v_uv;
void main() {
  v_uv = a_pos * 0.5 + 0.5;
  gl_Position = vec4(a_pos, 0.0, 1.0);
}
`

const FRAGMENT_SHADER_SOURCE = `
precision mediump float;
varying vec2 v_uv;
uniform vec2 u_res;
uniform float u_time;
uniform vec2 u_mouse;
uniform float u_mouse_active;
uniform vec3 u_color_bg;
uniform vec3 u_color_faint;
uniform vec3 u_color_tint;
uniform vec3 u_color_accent;
uniform float u_intensity;

vec2 hash2(vec2 p) {
  p = vec2(dot(p, vec2(127.1, 311.7)), dot(p, vec2(269.5, 183.3)));
  return -1.0 + 2.0 * fract(sin(p) * 43758.5453123);
}

float noise(vec2 p) {
  const float K1 = 0.366025404;
  const float K2 = 0.211324865;
  vec2 i = floor(p + (p.x + p.y) * K1);
  vec2 a = p - i + (i.x + i.y) * K2;
  float m = step(a.y, a.x);
  vec2 o = vec2(m, 1.0 - m);
  vec2 b = a - o + K2;
  vec2 c = a - 1.0 + 2.0 * K2;
  vec3 h = max(0.5 - vec3(dot(a, a), dot(b, b), dot(c, c)), 0.0);
  vec3 n = h * h * h * h * vec3(dot(a, hash2(i)), dot(b, hash2(i + o)), dot(c, hash2(i + 1.0)));
  return dot(n, vec3(70.0));
}

float fbm(vec2 p) {
  float v = 0.0;
  float a = 0.5;
  vec2 shift = vec2(100.0);
  mat2 rot = mat2(cos(0.5), sin(0.5), -sin(0.5), cos(0.5));
  for (int i = 0; i < 4; ++i) {
    v += a * noise(p);
    p = rot * p * 2.0 + shift;
    a *= 0.5;
  }
  return v;
}

void main() {
  vec2 st = gl_FragCoord.xy / u_res.xy;
  float aspect = u_res.x / u_res.y;
  vec2 p = vec2(st.x * aspect, st.y);

  // Smooth pointer interaction
  vec2 m = vec2(u_mouse.x * aspect, u_mouse.y);
  float dist = length(p - m);
  float mouseRadius = 0.28 * aspect;
  float mouseInfluence = smoothstep(mouseRadius, 0.0, dist) * u_mouse_active;
  vec2 mousePush = normalize(p - m + 0.0001) * mouseInfluence * 0.14;

  // Slow drift domain-warped FBM
  float t = u_time * 0.035;
  vec2 q = vec2(fbm(p * 1.5 + vec2(t * 0.7, t * 0.4)), fbm(p * 1.5 + vec2(t * 0.5, -t * 0.6)));
  vec2 r = vec2(fbm(p * 1.5 + 2.0 * q + vec2(1.7, 9.2) - mousePush), fbm(p * 1.5 + 2.0 * q + vec2(8.3, 2.8) - mousePush));
  float f = fbm(p * 1.2 + r * 1.4);
  f = clamp(f * 0.5 + 0.5, 0.0, 1.0);

  // Richer orange bands outside scrim (FE-MO-02 §4.1, §4.3) — B in [150, 205] at peak orange
  vec3 smoke = mix(u_color_faint, u_color_tint, smoothstep(0.3, 0.85, f));
  float accentWeight = smoothstep(0.48, 0.92, f) * 0.35 + mouseInfluence * 0.08;
  accentWeight = clamp(accentWeight, 0.0, 0.40);
  smoke = mix(smoke, u_color_accent, accentWeight);

  float density = smoothstep(0.12, 0.75, f) * 0.78 + mouseInfluence * 0.10;
  density = clamp(density, 0.0, 0.85) * clamp(u_intensity, 0.0, 1.0);
  vec3 col = mix(u_color_bg, smoke, density);

  // Anti-banding dither (amplitude +-0.5/255)
  float dither = (fract(sin(dot(gl_FragCoord.xy, vec2(12.9898, 78.233))) * 43758.5453) - 0.5) * (1.0 / 255.0);
  col += dither;

  gl_FragColor = vec4(col, 1.0);
}
`

/**
 * HeroShaderBackground — ui-spec §6.1, FE-MO-02, FE-VIS-05 (FE-D-33)
 * WebGL-based ambient background with smooth mouse reaction, intensity control,
 * adaptive quality, and automatic pause during hidden tab / View Transitions / quiz take.
 */
export default function HeroShaderBackground({ intensity = 1, paused = false }) {
  const canvasRef = useRef(null)
  const [fallback, setFallback] = useState(false)
  const [isReady, setIsReady] = useState(false)
  const prefersReduced = usePrefersReducedMotion()
  const intensityRef = useRef(intensity)
  intensityRef.current = intensity
  const pausedRef = useRef(paused)
  pausedRef.current = paused

  useEffect(() => {
    if (fallback || paused) return
    const canvas = canvasRef.current
    if (!canvas) return

    // 1. Read tokens from computed style once on mount
    const rootStyle = getComputedStyle(document.documentElement)
    const colorBg = parseCssColor(rootStyle.getPropertyValue('--color-bg'))
    const colorFaint = parseCssColor(rootStyle.getPropertyValue('--color-accent-faint'))
    const colorTint = parseCssColor(rootStyle.getPropertyValue('--color-accent-tint'))
    const colorAccent = parseCssColor(rootStyle.getPropertyValue('--color-accent'))

    if (!colorBg || !colorFaint || !colorTint || !colorAccent) {
      setFallback(true)
      return
    }

    // 2. Initialize WebGL Context
    let gl = null
    try {
      gl = canvas.getContext('webgl', {
        alpha: false,
        antialias: false,
        depth: false,
        stencil: false,
        powerPreference: 'low-power',
      })
    } catch {
      setFallback(true)
      return
    }

    if (!gl) {
      setFallback(true)
      return
    }

    const handleContextLost = (e) => {
      e.preventDefault()
      setFallback(true)
    }
    canvas.addEventListener('webglcontextlost', handleContextLost)

    // 3. Compile Shaders & Program
    function createShader(glCtx, type, source) {
      const shader = glCtx.createShader(type)
      glCtx.shaderSource(shader, source)
      glCtx.compileShader(shader)
      if (!glCtx.getShaderParameter(shader, glCtx.COMPILE_STATUS)) {
        glCtx.deleteShader(shader)
        return null
      }
      return shader
    }

    const vertShader = createShader(gl, gl.VERTEX_SHADER, VERTEX_SHADER_SOURCE)
    const fragShader = createShader(gl, gl.FRAGMENT_SHADER, FRAGMENT_SHADER_SOURCE)
    if (!vertShader || !fragShader) {
      setFallback(true)
      return
    }

    const program = gl.createProgram()
    gl.attachShader(program, vertShader)
    gl.attachShader(program, fragShader)
    gl.linkProgram(program)
    if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
      setFallback(true)
      return
    }

    gl.useProgram(program)

    // Fullscreen single triangle buffer
    const positionBuffer = gl.createBuffer()
    gl.bindBuffer(gl.ARRAY_BUFFER, positionBuffer)
    gl.bufferData(
      gl.ARRAY_BUFFER,
      new Float32Array([-1.0, -1.0, 3.0, -1.0, -1.0, 3.0]),
      gl.STATIC_DRAW
    )

    const aPosLoc = gl.getAttribLocation(program, 'a_pos')
    gl.enableVertexAttribArray(aPosLoc)
    gl.vertexAttribPointer(aPosLoc, 2, gl.FLOAT, false, 0, 0)

    // Uniform locations
    const uResLoc = gl.getUniformLocation(program, 'u_res')
    const uTimeLoc = gl.getUniformLocation(program, 'u_time')
    const uMouseLoc = gl.getUniformLocation(program, 'u_mouse')
    const uMouseActiveLoc = gl.getUniformLocation(program, 'u_mouse_active')
    const uColorBgLoc = gl.getUniformLocation(program, 'u_color_bg')
    const uColorFaintLoc = gl.getUniformLocation(program, 'u_color_faint')
    const uColorTintLoc = gl.getUniformLocation(program, 'u_color_tint')
    const uColorAccentLoc = gl.getUniformLocation(program, 'u_color_accent')
    const uIntensityLoc = gl.getUniformLocation(program, 'u_intensity')

    // Set constant color uniforms
    gl.uniform3fv(uColorBgLoc, colorBg)
    gl.uniform3fv(uColorFaintLoc, colorFaint)
    gl.uniform3fv(uColorTintLoc, colorTint)
    gl.uniform3fv(uColorAccentLoc, colorAccent)
    gl.uniform1f(uIntensityLoc, intensityRef.current)

    // 4. Sizing & Quality Scale Factor (FE-WEL-08 §2.2)
    const SCALE_LEVELS = [0.5, 0.35, 0.25]
    let scaleIndex = typeof window !== 'undefined' && window.innerWidth < 768 ? 1 : 0

    let cssWidth = canvas.clientWidth || window.innerWidth || 1000
    let cssHeight = canvas.clientHeight || window.innerHeight || 500

    function updateSize() {
      if (!canvas || !gl) return
      cssWidth = canvas.clientWidth || window.innerWidth || 1000
      cssHeight = canvas.clientHeight || window.innerHeight || 500
      const scale = SCALE_LEVELS[scaleIndex] || 0.35
      const drawWidth = Math.max(1, Math.floor(cssWidth * scale))
      const drawHeight = Math.max(1, Math.floor(cssHeight * scale))

      if (canvas.width !== drawWidth || canvas.height !== drawHeight) {
        canvas.width = drawWidth
        canvas.height = drawHeight
      }
      gl.viewport(0, 0, drawWidth, drawHeight)
      gl.uniform2f(uResLoc, drawWidth, drawHeight)
    }

    updateSize()

    let resizeRafId = null
    const resizeObserver = new ResizeObserver(() => {
      if (resizeRafId !== null) return
      resizeRafId = requestAnimationFrame(() => {
        resizeRafId = null
        updateSize()
        if (prefersReduced) {
          renderFrame(2.0)
        }
      })
    })
    resizeObserver.observe(canvas)

    // 5. Mouse Interaction — viewport based (FE-WEL-08 §2.2)
    let targetMouseX = 0.5
    let targetMouseY = 0.5
    let currentMouseX = 0.5
    let currentMouseY = 0.5
    let mouseActive = 0.0

    const handlePointerMove = (e) => {
      if (prefersReduced) return
      const w = window.innerWidth || 1
      const h = window.innerHeight || 1
      targetMouseX = Math.max(0, Math.min(1, e.clientX / w))
      targetMouseY = Math.max(0, Math.min(1, 1.0 - e.clientY / h))
      mouseActive = 1.0
    }

    const handlePointerLeave = () => {
      mouseActive = 0.0
    }

    window.addEventListener('pointermove', handlePointerMove, { passive: true })
    document.addEventListener('mouseleave', handlePointerLeave)

    // 6. Draw Frame Function
    function renderFrame(timeSec) {
      if (!gl) return
      gl.uniform1f(uTimeLoc, timeSec)
      gl.uniform2f(uMouseLoc, currentMouseX, currentMouseY)
      gl.uniform1f(uMouseActiveLoc, mouseActive)
      gl.uniform1f(uIntensityLoc, intensityRef.current)
      gl.drawArrays(gl.TRIANGLES, 0, 3)
    }

    // First frame render
    renderFrame(0.0)
    setIsReady(true)

    // If reduced motion, stop here (static frame only)
    if (prefersReduced) {
      renderFrame(2.0)
      return () => {
        resizeObserver.disconnect()
        window.removeEventListener('pointermove', handlePointerMove)
        document.removeEventListener('mouseleave', handlePointerLeave)
        canvas.removeEventListener('webglcontextlost', handleContextLost)
        if (gl) {
          gl.deleteBuffer(positionBuffer)
          gl.deleteProgram(program)
          gl.deleteShader(vertShader)
          gl.deleteShader(fragShader)
        }
      }
    }

    // 7. Animation Loop with Adaptive Downscaling & Pause (FE-WEL-08 §2.2)
    let animId = null
    let totalTime = 0.0
    let lastTimestamp = performance.now()
    let consecutiveFrameTimes = []

    const handleVisibilityChange = () => {
      if (document.hidden) {
        if (animId !== null) {
          cancelAnimationFrame(animId)
          animId = null
        }
      } else if (animId === null && !fallback) {
        lastTimestamp = performance.now()
        consecutiveFrameTimes = []
        animId = requestAnimationFrame(loop)
      }
    }
    document.addEventListener('visibilitychange', handleVisibilityChange)

    function loop(now) {
      const dtMs = now - lastTimestamp
      lastTimestamp = now

      // Cap delta time for background tabs / sleep
      const clampedDtMs = Math.min(dtMs, 100)
      totalTime += clampedDtMs * 0.001

      // Smooth mouse lerp (~180ms response)
      currentMouseX += (targetMouseX - currentMouseX) * 0.08
      currentMouseY += (targetMouseY - currentMouseY) * 0.08

      // Decay mouse active if pointer sits still
      if (mouseActive > 0.0) {
        mouseActive = Math.max(0.0, mouseActive - 0.003)
      }

      // Performance measurement & auto-downscaling
      if (dtMs <= 100) {
        consecutiveFrameTimes.push(dtMs)
        if (consecutiveFrameTimes.length >= 45) {
          const avgDt =
            consecutiveFrameTimes.reduce((acc, v) => acc + v, 0) / consecutiveFrameTimes.length
          consecutiveFrameTimes = []

          // If average dt > 26ms (< 38 fps), downgrade quality
          if (avgDt > 26) {
            if (scaleIndex < SCALE_LEVELS.length - 1) {
              scaleIndex += 1
              updateSize()
            } else {
              // Lowest scale reached and still lagging -> fallback to CSS gradient
              setFallback(true)
              return
            }
          }
        }
      }

      // Skip drawing during View Transitions (FE-VIS-05 §1)
      const isTransitioning = document.documentElement.hasAttribute('data-vt')
      if (!isTransitioning && !pausedRef.current) {
        renderFrame(totalTime)
      }

      if (!document.hidden && !fallback && !pausedRef.current) {
        animId = requestAnimationFrame(loop)
      } else {
        animId = null
      }
    }

    animId = requestAnimationFrame(loop)

    // Cleanup on unmount
    return () => {
      if (animId !== null) cancelAnimationFrame(animId)
      if (resizeRafId !== null) cancelAnimationFrame(resizeRafId)
      resizeObserver.disconnect()
      document.removeEventListener('visibilitychange', handleVisibilityChange)
      window.removeEventListener('pointermove', handlePointerMove)
      document.removeEventListener('mouseleave', handlePointerLeave)
      canvas.removeEventListener('webglcontextlost', handleContextLost)

      if (gl) {
        gl.deleteBuffer(positionBuffer)
        gl.deleteProgram(program)
        gl.deleteShader(vertShader)
        gl.deleteShader(fragShader)
      }
    }
  }, [fallback, prefersReduced, paused])

  if (fallback || paused) {
    return null
  }

  return (
    <canvas
      ref={canvasRef}
      className={isReady ? 'is-ready' : ''}
      aria-hidden="true"
    />
  )
}
