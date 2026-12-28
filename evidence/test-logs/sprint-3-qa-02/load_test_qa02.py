#!/usr/bin/env python3
"""
LearnClass QA-02 Performance Load Generator (Spec.md §10.1 NFR-10, TC-QA-02-01).
Zero external dependencies — Python 3 stdlib only (concurrent.futures + http.client).

Usage:
  python3 evidence/test-logs/sprint-3-qa-02/load_test_qa02.py \
      --base-url http://127.0.0.1:18131 \
      --output-dir evidence/test-logs/sprint-3-qa-02 \
      --storage-dir /tmp/learnclass_qa02_storage
"""

import argparse
import concurrent.futures
import hashlib
import http.client
import json
import math
import pathlib
import statistics
import threading
import time
import urllib.parse
from collections import defaultdict


FILE_10MB_BYTES = 10_400_000
PASSWORD_SEED = "Qa02PerfPass!2026"
DEADLINE_ISO = "2026-12-30T12:00:00Z"


def make_valid_pdf(label: str, target_bytes: int | None = None) -> bytes:
    content = f"BT /F1 14 Tf 50 750 Td ({label}) Tj ET".encode("ascii")
    objs = [
        b"1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n",
        b"2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n",
        b"3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n",
        f"4 0 obj << /Length {len(content)} >> stream\n".encode("ascii") + content + b"\nendstream endobj\n",
        b"5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n",
    ]
    out = bytearray(b"%PDF-1.4\n")
    offsets = [0]
    for obj in objs:
        offsets.append(len(out))
        out.extend(obj)
    xref_pos = len(out)
    out.extend(f"xref\n0 {len(objs)+1}\n0000000000 65535 f \n".encode("ascii"))
    for off in offsets[1:]:
        out.extend(f"{off:010d} 00000 n \n".encode("ascii"))
    out.extend(f"trailer << /Size {len(objs)+1} /Root 1 0 R >>\nstartxref\n{xref_pos}\n%%EOF\n".encode("ascii"))

    if target_bytes is not None:
        if len(out) > target_bytes:
            raise ValueError(f"Base PDF ({len(out)}) exceeds target_bytes ({target_bytes})")
        pad_needed = target_bytes - len(out)
        if pad_needed >= 2:
            out.extend(b"%" + (b"P" * (pad_needed - 2)) + b"\n")
        else:
            out.extend(b"\n" * pad_needed)
    assert target_bytes is None or len(out) == target_bytes
    return bytes(out)


def encode_multipart(fields: dict[str, str], files: list[tuple[str, str, str, bytes]]) -> tuple[bytes, str]:
    boundary = "----LearnClassQA02MultipartBoundary98765"
    parts: list[bytes] = []
    for k, v in fields.items():
        parts.append(
            f"--{boundary}\r\n"
            f'Content-Disposition: form-data; name="{k}"\r\n\r\n'
            f"{v}\r\n".encode("utf-8")
        )
    for field_name, filename, content_type, data in files:
        parts.append(
            f"--{boundary}\r\n"
            f'Content-Disposition: form-data; name="{field_name}"; filename="{filename}"\r\n'
            f"Content-Type: {content_type}\r\n\r\n".encode("utf-8")
        )
        parts.append(data)
        parts.append(b"\r\n")
    parts.append(f"--{boundary}--\r\n".encode("utf-8"))
    return b"".join(parts), f"multipart/form-data; boundary={boundary}"


def http_request(
    host: str,
    port: int,
    method: str,
    path: str,
    body: bytes | None = None,
    headers: dict[str, str] | None = None,
    timeout: float = 60.0,
) -> tuple[int, bytes, float, str | None]:
    t0 = time.perf_counter()
    conn = http.client.HTTPConnection(host, port, timeout=timeout)
    try:
        conn.request(method, path, body=body, headers=headers or {})
        resp = conn.getresponse()
        data = resp.read()
        elapsed_ms = (time.perf_counter() - t0) * 1000.0
        return resp.status, data, elapsed_ms, None
    except Exception as exc:
        elapsed_ms = (time.perf_counter() - t0) * 1000.0
        return 0, b"", elapsed_ms, f"{type(exc).__name__}: {exc}"
    finally:
        try:
            conn.close()
        except Exception:
            pass


def json_call(host: str, port: int, method: str, path: str, payload=None, token: str | None = None):
    headers = {"Accept": "application/json"}
    body = None
    if payload is not None:
        headers["Content-Type"] = "application/json"
        body = json.dumps(payload).encode("utf-8")
    if token:
        headers["Authorization"] = f"Bearer {token}"
    status, data, elapsed_ms, err = http_request(host, port, method, path, body=body, headers=headers)
    parsed = None
    if data:
        try:
            parsed = json.loads(data.decode("utf-8"))
        except Exception:
            parsed = None
    return status, parsed, elapsed_ms, err


def percentile(values: list[float], pct: float) -> float | None:
    if not values:
        return None
    s = sorted(values)
    k = max(1, math.ceil((pct / 100.0) * len(s)))
    return round(s[min(k - 1, len(s) - 1)], 2)


def summarize(records: list[dict], wall_seconds: float | None = None) -> dict:
    latencies = [r["durationMs"] for r in records]
    status_counts = defaultdict(int)
    err_4xx = 0
    err_5xx = 0
    err_conn = 0
    for r in records:
        st = r["status"]
        status_counts[str(st)] += 1
        if st == 0 or r.get("error"):
            err_conn += 1
        elif 500 <= st < 600:
            err_5xx += 1
        elif 400 <= st < 500:
            err_4xx += 1
    total_errors = err_4xx + err_5xx + err_conn
    res = {
        "count": len(records),
        "successCount": len(records) - total_errors,
        "errors": {
            "total": total_errors,
            "http4xxUnexpected": err_4xx,
            "http5xx": err_5xx,
            "connectionOrTimeout": err_conn,
        },
        "statusCounts": dict(sorted(status_counts.items())),
        "minMs": round(min(latencies), 2) if latencies else None,
        "meanMs": round(statistics.fmean(latencies), 2) if latencies else None,
        "p50Ms": percentile(latencies, 50),
        "p95Ms": percentile(latencies, 95),
        "p99Ms": percentile(latencies, 99),
        "maxMs": round(max(latencies), 2) if latencies else None,
    }
    if wall_seconds is not None and wall_seconds > 0:
        res["wallSeconds"] = round(wall_seconds, 3)
        res["rps"] = round(len(records) / wall_seconds, 2)
    return res


def setup_fixtures(host: str, port: int, pdf_10mb_a: bytes, pdf_10mb_b: bytes) -> dict:
    t0 = time.perf_counter()
    users_spec = [
        ("perf_t1", "TEACHER", "Perf Teacher 1"),
        ("perf_t2", "TEACHER", "Perf Teacher 2"),
    ] + [
        (f"perf_s{i:02d}", "STUDENT", f"Perf Student {i:02d}")
        for i in range(1, 49)
    ]

    def register_and_login(item):
        uname, role, dname = item
        st_r, body_r, _, err_r = json_call(
            host, port, "POST", "/api/v1/auth/register",
            {"username": uname, "password": PASSWORD_SEED, "confirmPassword": PASSWORD_SEED, "role": role, "displayName": dname},
        )
        assert err_r is None and st_r in (200, 201), f"Register failed for {uname}: {st_r} {body_r} {err_r}"
        st_l, body_l, _, err_l = json_call(
            host, port, "POST", "/api/v1/auth/login",
            {"username": uname, "password": PASSWORD_SEED},
        )
        assert err_l is None and st_l == 200 and body_l and "accessToken" in body_l, f"Login failed for {uname}: {st_l} {body_l}"
        return uname, {"username": uname, "role": role, "id": body_l["user"]["id"], "token": body_l["accessToken"]}

    accounts = {}
    with concurrent.futures.ThreadPoolExecutor(max_workers=10) as ex:
        for uname, info in ex.map(register_and_login, users_spec):
            accounts[uname] = info

    classes_meta = {}
    for cls_key, teacher_uname, cls_name, pdf_10mb in [
        ("A", "perf_t1", "QA02 Perf Class A", pdf_10mb_a),
        ("B", "perf_t2", "QA02 Perf Class B", pdf_10mb_b),
    ]:
        t_tok = accounts[teacher_uname]["token"]
        st, cls, _, err = json_call(
            host, port, "POST", "/api/v1/classes",
            {"name": cls_name, "description": f"Performance load test class {cls_key} (24 students)"},
            token=t_tok,
        )
        assert err is None and st == 201, f"Create class {cls_key} failed: {st} {cls}"
        cid = cls["id"]
        join_code = cls["joinCode"]

        # Upload 1 small PDF and 1 10,400,000-byte PDF
        small_pdf = make_valid_pdf(f"QA02 Small Lecture Notes Class {cls_key}")
        mp_body, mp_ct = encode_multipart(
            {"title": f"Class {cls_key} Syllabus", "description": "Standard PDF syllabus"},
            [("file", f"qa02_syllabus_{cls_key.lower()}.pdf", "application/pdf", small_pdf)],
        )
        st, doc_small, _, err = http_request(
            host, port, "POST", f"/api/v1/classes/{cid}/documents",
            body=mp_body, headers={"Authorization": f"Bearer {t_tok}", "Content-Type": mp_ct},
        )
        assert err is None and st == 201, f"Small doc upload failed: {st} {doc_small}"
        doc_small_id = json.loads(doc_small.decode())["id"]

        mp_body_10, mp_ct_10 = encode_multipart(
            {"title": f"Class {cls_key} 10MB Textbook", "description": "10,400,000-byte PDF benchmark document"},
            [("file", f"qa02_10mb_{cls_key.lower()}.pdf", "application/pdf", pdf_10mb)],
        )
        st, doc_10, _, err = http_request(
            host, port, "POST", f"/api/v1/classes/{cid}/documents",
            body=mp_body_10, headers={"Authorization": f"Bearer {t_tok}", "Content-Type": mp_ct_10},
        )
        assert err is None and st == 201, f"10MB doc upload failed: {st} {doc_10[:200]}"
        doc_10_json = json.loads(doc_10.decode())
        doc_10_id = doc_10_json["id"]

        # Create & publish Quiz (3 questions)
        st, quiz, _, err = json_call(
            host, port, "POST", f"/api/v1/classes/{cid}/quizzes",
            {
                "title": f"Class {cls_key} Perf Quiz",
                "description": "Concurrent start & autosave benchmark",
                "timeLimit": 60,
                "deadline": DEADLINE_ISO,
                "shuffleQuestions": True,
                "shuffleOptions": True,
            },
            token=t_tok,
        )
        assert err is None and st == 201, f"Create quiz failed: {st} {quiz}"
        qid = quiz["id"]
        st, _, _, err = json_call(
            host, port, "PUT", f"/api/v1/quizzes/{qid}/questions",
            {
                "questions": [
                    {
                        "content": f"Class {cls_key} Q{n}: Choose the correct option.",
                        "options": [
                            {"content": f"Correct {n}", "isCorrect": True},
                            {"content": f"Distractor {n}A", "isCorrect": False},
                            {"content": f"Distractor {n}B", "isCorrect": False},
                            {"content": f"Distractor {n}C", "isCorrect": False},
                        ],
                    }
                    for n in (1, 2, 3)
                ]
            },
            token=t_tok,
        )
        assert err is None and st == 200, f"Save questions failed: {st}"
        st, _, _, err = json_call(host, port, "POST", f"/api/v1/quizzes/{qid}/publish", {}, token=t_tok)
        assert err is None and st == 200, f"Publish quiz failed: {st}"

        # Create & publish Assignment
        mp_asg, mp_asg_ct = encode_multipart(
            {
                "title": f"Class {cls_key} Perf Assignment",
                "instructions": "Submit your 10 MB PDF report before the deadline.",
                "deadline": DEADLINE_ISO,
            },
            [],
        )
        st, asg_raw, _, err = http_request(
            host, port, "POST", f"/api/v1/classes/{cid}/assignments",
            body=mp_asg, headers={"Authorization": f"Bearer {t_tok}", "Content-Type": mp_asg_ct},
        )
        assert err is None and st == 201, f"Create assignment failed: {st} {asg_raw[:200]}"
        aid = json.loads(asg_raw.decode())["id"]
        st, _, _, err = json_call(host, port, "POST", f"/api/v1/assignments/{aid}/publish", {}, token=t_tok)
        assert err is None and st == 200, f"Publish assignment failed: {st}"

        classes_meta[cls_key] = {
            "classId": cid,
            "joinCode": join_code,
            "teacher": teacher_uname,
            "docSmallId": doc_small_id,
            "doc10mbId": doc_10_id,
            "doc10mbBytes": len(pdf_10mb),
            "doc10mbSha256": hashlib.sha256(pdf_10mb).hexdigest(),
            "quizId": qid,
            "assignmentId": aid,
        }

    # Join 24 students to Class A (perf_s01..24) and 24 students to Class B (perf_s25..48)
    def join_student(idx: int):
        uname = f"perf_s{idx:02d}"
        cls_key = "A" if idx <= 24 else "B"
        st, body, _, err = json_call(
            host, port, "POST", "/api/v1/classes/join",
            {"joinCode": classes_meta[cls_key]["joinCode"]},
            token=accounts[uname]["token"],
        )
        assert err is None and st == 200, f"Join failed for {uname}: {st} {body}"
        accounts[uname]["classKey"] = cls_key

    with concurrent.futures.ThreadPoolExecutor(max_workers=10) as ex:
        list(ex.map(join_student, range(1, 49)))

    accounts["perf_t1"]["classKey"] = "A"
    accounts["perf_t2"]["classKey"] = "B"

    return {
        "setupSeconds": round(time.perf_counter() - t0, 2),
        "accounts": accounts,
        "classes": classes_meta,
    }


def run_warmup(host: str, port: int, fixtures: dict):
    t_tok = fixtures["accounts"]["perf_t1"]["token"]
    s_tok = fixtures["accounts"]["perf_s01"]["token"]
    cls_a = fixtures["classes"]["A"]
    for path, tok in [
        ("/api/v1/users/me", s_tok),
        ("/api/v1/classes", s_tok),
        (f"/api/v1/classes/{cls_a['classId']}/documents", s_tok),
        (f"/api/v1/classes/{cls_a['classId']}/quizzes", s_tok),
        (f"/api/v1/classes/{cls_a['classId']}/assignments", s_tok),
        ("/api/v1/notifications?limit=20", s_tok),
        (f"/api/v1/classes/{cls_a['classId']}/members", t_tok),
        (f"/api/v1/classes/{cls_a['classId']}/progress?type=quiz&id={cls_a['quizId']}", t_tok),
        (f"/api/v1/classes/{cls_a['classId']}/progress?type=assignment&id={cls_a['assignmentId']}", t_tok),
    ]:
        st, _, _, err = json_call(host, port, "GET", path, token=tok)
        assert err is None and st == 200, f"Warmup failed on {path}: {st} {err}"


def run_phase1(host: str, port: int, fixtures: dict) -> dict:
    accounts = fixtures["accounts"]
    classes = fixtures["classes"]
    barrier = threading.Barrier(50)
    results_lock = threading.Lock()
    all_records: list[dict] = []

    def record(group: str, role: str, status: int, ms: float, err: str | None):
        with results_lock:
            all_records.append({
                "group": group,
                "role": role,
                "status": status,
                "durationMs": round(ms, 2),
                "error": err,
            })

    def student_worker(uname: str):
        acc = accounts[uname]
        tok = acc["token"]
        cls = classes[acc["classKey"]]
        cid = cls["classId"]
        qid = cls["quizId"]
        barrier.wait()

        # 1. GET /users/me
        st, _, ms, err = json_call(host, port, "GET", "/api/v1/users/me", token=tok)
        record("GET /users/me", "STUDENT", st, ms, err)

        # 2. GET /classes
        st, _, ms, err = json_call(host, port, "GET", "/api/v1/classes", token=tok)
        record("GET /classes", "STUDENT", st, ms, err)

        # 3. GET /classes/{id}/documents
        st, _, ms, err = json_call(host, port, "GET", f"/api/v1/classes/{cid}/documents", token=tok)
        record("GET /classes/{id}/documents", "STUDENT", st, ms, err)

        # 4. GET /classes/{id}/quizzes
        st, _, ms, err = json_call(host, port, "GET", f"/api/v1/classes/{cid}/quizzes", token=tok)
        record("GET /classes/{id}/quizzes", "STUDENT", st, ms, err)

        # 5. POST /quizzes/{id}/attempts (start/resume quiz)
        st, attempt, ms, err = json_call(host, port, "POST", f"/api/v1/quizzes/{qid}/attempts", {}, token=tok)
        record("POST /quizzes/{id}/attempts", "STUDENT", st, ms, err)

        # 6-7. PUT /attempts/{id}/answers/{qId} (2 autosaves)
        if st == 200 and attempt and attempt.get("questions"):
            aid = attempt["id"]
            for q in attempt["questions"][:2]:
                opt_id = q["options"][0]["id"]
                st_a, _, ms_a, err_a = json_call(
                    host, port, "PUT", f"/api/v1/attempts/{aid}/answers/{q['id']}",
                    {"optionId": opt_id}, token=tok,
                )
                record("PUT /attempts/{id}/answers/{qId}", "STUDENT", st_a, ms_a, err_a)
        else:
            record("PUT /attempts/{id}/answers/{qId}", "STUDENT", 0, 0.0, "Skipped due to failed start")

        # 8. GET /classes/{id}/assignments
        st, _, ms, err = json_call(host, port, "GET", f"/api/v1/classes/{cid}/assignments", token=tok)
        record("GET /classes/{id}/assignments", "STUDENT", st, ms, err)

        # 9. GET /notifications?limit=20
        st, _, ms, err = json_call(host, port, "GET", "/api/v1/notifications?limit=20", token=tok)
        record("GET /notifications?limit=20", "STUDENT", st, ms, err)

        # 10-12. Second browse cycle (realistic active session -> 576 student + 50 teacher = 626 total)
        st, _, ms, err = json_call(host, port, "GET", f"/api/v1/classes/{cid}/documents", token=tok)
        record("GET /classes/{id}/documents", "STUDENT", st, ms, err)

        st, _, ms, err = json_call(host, port, "GET", f"/api/v1/classes/{cid}/quizzes", token=tok)
        record("GET /classes/{id}/quizzes", "STUDENT", st, ms, err)

        st, _, ms, err = json_call(host, port, "GET", "/api/v1/notifications?limit=20", token=tok)
        record("GET /notifications?limit=20", "STUDENT", st, ms, err)

    def teacher_worker(uname: str):
        acc = accounts[uname]
        tok = acc["token"]
        cls = classes[acc["classKey"]]
        cid = cls["classId"]
        qid = cls["quizId"]
        aid = cls["assignmentId"]
        barrier.wait()

        # 5 rounds x 5 teacher endpoints = 25 requests per teacher (50 total teacher requests)
        for _ in range(5):
            st, _, ms, err = json_call(host, port, "GET", "/api/v1/classes", token=tok)
            record("GET /classes", "TEACHER", st, ms, err)

            st, _, ms, err = json_call(host, port, "GET", f"/api/v1/classes/{cid}/members", token=tok)
            record("GET /classes/{id}/members", "TEACHER", st, ms, err)

            st, _, ms, err = json_call(host, port, "GET", f"/api/v1/classes/{cid}/progress?type=quiz&id={qid}", token=tok)
            record("GET /classes/{id}/progress (quiz)", "TEACHER", st, ms, err)

            st, _, ms, err = json_call(host, port, "GET", f"/api/v1/classes/{cid}/progress?type=assignment&id={aid}", token=tok)
            record("GET /classes/{id}/progress (assignment)", "TEACHER", st, ms, err)

            st, _, ms, err = json_call(host, port, "GET", "/api/v1/notifications?limit=20", token=tok)
            record("GET /notifications?limit=20", "TEACHER", st, ms, err)

    t0 = time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor(max_workers=50) as ex:
        futs = [ex.submit(teacher_worker, u) for u in ("perf_t1", "perf_t2")]
        futs += [ex.submit(student_worker, f"perf_s{i:02d}") for i in range(1, 49)]
        for f in concurrent.futures.as_completed(futs):
            f.result()
    wall = time.perf_counter() - t0

    by_group = defaultdict(list)
    for r in all_records:
        by_group[r["group"]].append(r)

    overall = summarize(all_records, wall_seconds=wall)
    endpoint_summaries = {g: summarize(recs) for g, recs in sorted(by_group.items())}
    passed = (
        overall["count"] >= 500
        and overall["errors"]["total"] == 0
        and overall["p95Ms"] is not None
        and overall["p95Ms"] < 1500.0
    )

    return {
        "phase": "Phase 1 — 50 Concurrent Users Mixed Standard API Workload",
        "concurrentUsers": 50,
        "roles": {"teachers": 2, "students": 48},
        "thresholdP95Ms": 1500,
        "overall": overall,
        "byEndpoint": endpoint_summaries,
        "nfr10Pass": passed,
    }


def run_phase2(host: str, port: int, fixtures: dict, pdf_sub_10mb: bytes, storage_dir: pathlib.Path | None) -> dict:
    accounts = fixtures["accounts"]
    classes = fixtures["classes"]
    sub_sha = hashlib.sha256(pdf_sub_10mb).hexdigest()

    def do_download(uname: str) -> dict:
        acc = accounts[uname]
        cls = classes[acc["classKey"]]
        st, data, ms, err = http_request(
            host, port, "GET", f"/api/v1/documents/{cls['doc10mbId']}/download",
            headers={"Authorization": f"Bearer {acc['token']}"},
            timeout=60.0,
        )
        size_ok = len(data) == FILE_10MB_BYTES
        sha_ok = hashlib.sha256(data).hexdigest() == cls["doc10mbSha256"] if size_ok else False
        if not err and (st != 200 or not size_ok or not sha_ok):
            err = f"Mismatch: status={st} bytes={len(data)} shaOk={sha_ok}"
        return {
            "user": uname,
            "classKey": acc["classKey"],
            "status": st,
            "bytes": len(data),
            "sha256Match": sha_ok,
            "durationMs": round(ms, 2),
            "error": err,
        }

    def do_upload(uname: str) -> dict:
        acc = accounts[uname]
        cls = classes[acc["classKey"]]
        mp_body, mp_ct = encode_multipart(
            {},
            [("file", f"{uname}_report_10mb.pdf", "application/pdf", pdf_sub_10mb)],
        )
        st, data, ms, err = http_request(
            host, port, "POST", f"/api/v1/assignments/{cls['assignmentId']}/submission",
            body=mp_body,
            headers={"Authorization": f"Bearer {acc['token']}", "Content-Type": mp_ct},
            timeout=60.0,
        )
        parsed = None
        if data:
            try:
                parsed = json.loads(data.decode("utf-8"))
            except Exception:
                parsed = None
        sub_id = parsed.get("id") if isinstance(parsed, dict) else None
        orig_name = parsed.get("originalFileName") if isinstance(parsed, dict) else None
        expected_name = f"{uname}_report_10mb.pdf"
        if not err and (st not in (200, 201) or sub_id is None or orig_name != expected_name):
            err = f"Unexpected upload response: status={st} id={sub_id} originalFileName={orig_name}"
        return {
            "user": uname,
            "classKey": acc["classKey"],
            "status": st,
            "submissionId": sub_id,
            "originalFileName": orig_name,
            "uploadedBytes": FILE_10MB_BYTES,
            "durationMs": round(ms, 2),
            "error": err,
        }

    # 1. Download single baseline (3 sequential)
    dl_single = [do_download("perf_s01") for _ in range(3)]

    # 2. Download concurrent (10 simultaneous students: 5 Class A + 5 Class B)
    dl_users = [f"perf_s{i:02d}" for i in range(1, 6)] + [f"perf_s{i:02d}" for i in range(25, 30)]
    dl_barrier = threading.Barrier(len(dl_users))

    def dl_worker(u: str):
        dl_barrier.wait()
        return do_download(u)

    t0_dl = time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor(max_workers=10) as ex:
        dl_concurrent = list(ex.map(dl_worker, dl_users))
    dl_wall = time.perf_counter() - t0_dl

    # 3. Upload single baseline (3 sequential students)
    ul_single = [do_upload(u) for u in ("perf_s11", "perf_s12", "perf_s13")]

    # 4. Upload concurrent (10 simultaneous students: 5 Class A + 5 Class B)
    ul_users = [f"perf_s{i:02d}" for i in range(14, 19)] + [f"perf_s{i:02d}" for i in range(30, 35)]
    ul_barrier = threading.Barrier(len(ul_users))

    def ul_worker(u: str):
        ul_barrier.wait()
        return do_upload(u)

    t0_ul = time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor(max_workers=10) as ex:
        ul_concurrent = list(ex.map(ul_worker, ul_users))
    ul_wall = time.perf_counter() - t0_ul

    # Verify physical files on disk if storage_dir given
    disk_check = None
    if storage_dir and storage_dir.exists():
        sizes = [p.stat().st_size for p in storage_dir.rglob("*") if p.is_file()]
        exact_10mb_count = sum(1 for sz in sizes if sz == FILE_10MB_BYTES)
        # Expect 2 class 10MB documents + 13 10MB student submissions = 15 files of exact 10,400,000 bytes
        disk_check = {
            "storageDir": str(storage_dir),
            "totalFilesOnDisk": len(sizes),
            "exact10MbFilesOnDisk": exact_10mb_count,
            "expected10MbFilesOnDisk": 15,
            "diskVerificationPass": exact_10mb_count == 15,
        }

    dl_single_sum = summarize(dl_single)
    dl_conc_sum = summarize(dl_concurrent, wall_seconds=dl_wall)
    dl_all_sum = summarize(dl_single + dl_concurrent)

    ul_single_sum = summarize(ul_single)
    ul_conc_sum = summarize(ul_concurrent, wall_seconds=ul_wall)
    ul_all_sum = summarize(ul_single + ul_concurrent)

    dl_pass = dl_all_sum["errors"]["total"] == 0 and dl_conc_sum["p95Ms"] < 5000.0 and dl_single_sum["p95Ms"] < 5000.0
    ul_pass = ul_all_sum["errors"]["total"] == 0 and ul_conc_sum["p95Ms"] < 5000.0 and ul_single_sum["p95Ms"] < 5000.0

    return {
        "phase": "Phase 2 — 10 MB File Transfer (Download & Upload)",
        "fileSizeBytes": FILE_10MB_BYTES,
        "uploadFixtureSha256": sub_sha,
        "thresholdP95Ms": 5000,
        "download": {
            "singleBaseline3": dl_single_sum,
            "concurrent10": dl_conc_sum,
            "combined13": dl_all_sum,
            "allSha256Matched": all(r["sha256Match"] for r in dl_single + dl_concurrent),
            "nfr10Pass": dl_pass,
        },
        "upload": {
            "singleBaseline3": ul_single_sum,
            "concurrent10": ul_conc_sum,
            "combined13": ul_all_sum,
            "allResponsesVerified": all(r["submissionId"] is not None and r["error"] is None for r in ul_single + ul_concurrent),
            "nfr10Pass": ul_pass,
        },
        "diskVerification": disk_check,
        "nfr10Pass": bool(dl_pass and ul_pass and (disk_check is None or disk_check["diskVerificationPass"])),
    }


def main():
    parser = argparse.ArgumentParser(description="LearnClass QA-02 Performance Load Test (NFR-10)")
    parser.add_argument("--base-url", default="http://127.0.0.1:18131")
    parser.add_argument("--output-dir", default="evidence/test-logs/sprint-3-qa-02")
    parser.add_argument("--storage-dir", default="/tmp/learnclass_qa02_storage")
    args = parser.parse_args()

    parsed = urllib.parse.urlparse(args.base_url)
    host = parsed.hostname or "127.0.0.1"
    port = parsed.port or 80
    out_dir = pathlib.Path(args.output_dir)
    out_dir.mkdir(parents=True, exist_ok=True)
    storage_dir = pathlib.Path(args.storage_dir) if args.storage_dir else None

    print("[QA-02] Generating 10,400,000-byte valid PDF fixtures...")
    pdf_10mb_a = make_valid_pdf("QA02 Class A 10MB Benchmark Document", FILE_10MB_BYTES)
    pdf_10mb_b = make_valid_pdf("QA02 Class B 10MB Benchmark Document", FILE_10MB_BYTES)
    pdf_sub_10mb = make_valid_pdf("QA02 Student 10MB Assignment Submission", FILE_10MB_BYTES)

    print("[QA-02] Setting up 50 real accounts (2 Teachers + 48 Students) & 2 classes...")
    fixtures = setup_fixtures(host, port, pdf_10mb_a, pdf_10mb_b)
    print(f"[QA-02] Fixtures ready in {fixtures['setupSeconds']}s.")

    print("[QA-02] Running warm-up...")
    run_warmup(host, port, fixtures)

    print("[QA-02] Running Phase 1 (50 concurrent users, >= 500 API requests)...")
    phase1 = run_phase1(host, port, fixtures)
    phase1["fixtureSetupSeconds"] = fixtures["setupSeconds"]
    (out_dir / "phase1-50users-api.json").write_text(json.dumps(phase1, indent=2), encoding="utf-8")

    print("[QA-02] Running Phase 2 (10,400,000-byte Download & Upload single + 10 concurrent)...")
    phase2 = run_phase2(host, port, fixtures, pdf_sub_10mb, storage_dir)
    (out_dir / "phase2-10mb-transfer.json").write_text(json.dumps(phase2, indent=2), encoding="utf-8")

    summary = {
        "phase1Overall": phase1["overall"],
        "phase1Pass": phase1["nfr10Pass"],
        "phase2DownloadSingleP95Ms": phase2["download"]["singleBaseline3"]["p95Ms"],
        "phase2DownloadConcurrent10P95Ms": phase2["download"]["concurrent10"]["p95Ms"],
        "phase2UploadSingleP95Ms": phase2["upload"]["singleBaseline3"]["p95Ms"],
        "phase2UploadConcurrent10P95Ms": phase2["upload"]["concurrent10"]["p95Ms"],
        "phase2DiskCheck": phase2["diskVerification"],
        "phase2Pass": phase2["nfr10Pass"],
        "classes": fixtures["classes"],
    }
    print("=== QA02_LOAD_SUMMARY ===")
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
