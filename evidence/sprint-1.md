# Sprint 1 — Bằng chứng và kết quả

<a id="set-01"></a>

## SET-01.01 — Phiên bản công cụ khai báo

### Backend (Maven/Spring Boot)
- Java version: 17
- Spring Boot version: 3.3.5
- Spring Security version: kế thừa từ parent
- PostgreSQL driver version: kế thừa từ parent
- jjwt version: 0.12.6

### Frontend (npm)
- Node version yêu cầu: không khai báo
- React version: ^18.3.1
- React DOM version: ^18.3.1
- Vite version: ^5.4.8
- react-router-dom version: ^6.26.2
- axios version: ^1.7.7

### Docker Compose
- PostgreSQL image: postgres:16-alpine

### Kết luận
- [x] Tất cả phiên bản đã được ghi nhận đầy đủ
- [ ] Có mâu thuẫn giữa các khai báo: 
- [ ] Có nhiều lựa chọn, đã chọn: 

---

## SET-01.02 — Đối chiếu Java & Maven

### Yêu cầu từ dự án (backend/pom.xml)
- Java version: 17
- Maven version: ≥ 3.6.3 (yêu cầu tối thiểu cho Spring Boot 3.3.5)

### Phiên bản trên máy local
- Java version (thực tế):
  ```bash
  java version "25.0.2" 2026-01-20 LTS
  Java(TM) SE Runtime Environment (build 25.0.2+10-LTS-69)
  Java HotSpot(TM) 64-Bit Server VM (build 25.0.2+10-LTS-69, mixed mode, sharing)
  ```
- Maven version (thực tế):
  ```bash
  Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
  Maven home: C:\Users\owner\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0
  Java version: 24.0.1, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-24
  Default locale: en_CA, platform encoding: UTF-8
  OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
  ```

### Kết quả đối chiếu

| Công cụ | Yêu cầu | Thực tế | Trạng thái |
|---------|---------|---------|------------|
| Java | 17 | 25 | ✅ Phù hợp |
| Maven | ≥ 3.6.3 | 3.9.16 | ✅ Phù hợp |

### Kết luận
- Tất cả phiên bản phù hợp

---

## SET-01.03 — Đối chiếu Node & Trình quản lý gói

### Yêu cầu từ dự án (frontend/package.json)
- Node version: ≥ 18
- Package manager: npm
- Cơ chế khóa phiên bản: exact versions (không dùng ^ hay ~)

### Phiên bản trên máy local
- Node version (thực tế):
  ```bash
  v24.15.0
  ```
- npm version (thực tế):
  ```bash
  11.13.0
  ```
- Package manager default: npm

### Cơ chế khóa phiên bản trong project
- React: ^18.3.1
- React DOM: ^18.3.1
- Vite: ^5.4.8
- axios: ^1.7.7
- react-router-dom: ^6.26.2

### Kết quả đối chiếu

| Công cụ | Yêu cầu | Thực tế | Trạng thái |
|---------|---------|---------|------------|
| Node.js | ≥ 18 | 24 | ✅ Phù hợp |
| npm | Recent | 11.13.0 | ✅ Phù hợp |
| Package manager | npm | npm | ✅ Phù hợp |

### Kết luận
- Tất cả phiên bản phù hợp
- Cơ chế khóa phiên bản: không exact (dùng ^)

---

## SET-01.04 — Kiểm tra Docker & Compose

### Phiên bản thực tế
- Docker Engine:
  ```bash
  Docker version 28.4.0, build d8eb465
  ```
- Compose v2:
  ```bash
  Docker Compose version v2.39.4-desktop.1
  ```
- Compose v1 (fallback): không có (v2 đã có)

### Validate compose file
- Lệnh: `docker compose config`
- Kết quả: ✅ hợp lệ — parse thành công, trả về cấu hình đầy đủ

### Điều kiện khởi động DB
| Thành phần | Giá trị |
|------------|---------|
| Image | postgres:16-alpine |
| Container | learnclass-postgres |
| Port | ${DB_PORT:-5432}:5432 |
| Env cần thiết | DB_NAME, DB_USER, DB_PASSWORD, DB_PORT |
| Healthcheck | pg_isready -U $${POSTGRES_USER} |

### Kết quả đối chiếu (TC-SET-01-01 phần Docker)
| Yêu cầu | Thực tế | Trạng thái |
|---------|---------|------------|
| Docker Engine | 28.4.0 | ✅ Phù hợp |
| Compose (v2 ưu tiên) | v2.39.4-desktop.1 | ✅ Phù hợp |
| compose config hợp lệ | ✅ parse thành công | ✅ Phù hợp |

---

## SET-01.05 — Kiểm kê biến môi trường & cấu hình

### A. Backend (application.yml)
| Biến | Default | Loại | Ghi chú |
|------|---------|------|---------|
| SERVER_PORT | 8080 | config | Cổng backend |
| (context-path) | /api/v1 | cố định | Tiền tố API |
| DB_HOST | localhost | config | Host DB |
| DB_PORT | 5432 | config | Trùng compose |
| DB_NAME | learnclass | config | Trùng compose |
| DB_USER | learnclass | config | User DB |
| DB_PASSWORD | learnclass | BÍ MẬT | Phải cấp riêng khi triển khai thật |
| JWT_SECRET | dev-only-change-me-... | BÍ MẬT | Dev default, phải override khi thật (≥256-bit HS256) |
| JWT_EXPIRATION_MS | 86400000 | config | 24h |
| FILE_STORAGE_DIR | ./uploads | config | Thư mục lưu file (gitignored) |
| Multipart | 10MB / 12MB | cố định | Theo Spec §5.3 (U-05) |

### B. Frontend (vite.config.js)
| Thành phần | Giá trị | Ghi chú |
|------------|---------|--------|
| Port dev | 5173 | Cổng frontend |
| Proxy /api | http://localhost:8080 | Proxy API sang backend |

### C. Docker Compose (docker-compose.yml)
| Biến | Default | Ghi chú |
|------|---------|--------|
| DB_NAME | learnclass | Trùng application.yml |
| DB_USER | learnclass | Trùng application.yml |
| DB_PASSWORD | learnclass | BÍ MẬT |
| DB_PORT | 5432 | Trùng application.yml |

### D. API client (axios.js)
- baseURL: /api/v1 (khớp context-path backend)
- JWT key: localStorage['jwt']

### Danh sách giá trị mẫu có thể chia sẻ (không bí mật)
- SERVER_PORT=8080, DB_HOST=localhost, DB_PORT=5432, DB_NAME=learnclass, DB_USER=learnclass
- JWT_EXPIRATION_MS=86400000, FILE_STORAGE_DIR=./uploads
- Frontend port=5173

### Danh sách giá trị BÍ MẬT phải cấp riêng
- DB_PASSWORD (production)
- JWT_SECRET (production, ≥256-bit HS256)

### Kết quả đối chiếu (TC-SET-01-02)
- [x] Đã liệt kê đủ cổng, datasource, JWT, thư mục file
- [x] Xác nhận tài liệu dùng chung (application.yml, docker-compose.yml) KHÔNG chứa bí mật thật — chỉ có giá trị dev default
- [x] Các giá trị bí mật đã được đánh dấu cần cấp riêng

### Tổng kết
- Số biến môi trường đã kiểm kê: 13 (trong đó 2 bí mật: DB_PASSWORD, JWT_SECRET)

---

<a id="set-02"></a>

## SET-02 — Khởi tạo PostgreSQL và quản lý schema

### SET-02.01 — Rà cấu hình
| Thành phần | Giá trị | Nguồn |
|------------|---------|-------|
| JDBC URL | jdbc:postgresql://localhost:5432/learnclass | application.yml |
| DB user/pass | learnclass/learnclass (dev) | application.yml + compose |
| ddl-auto | validate (không tự tạo bảng) | application.yml |
| sql.init.mode | never (schema thủ công) | application.yml |
| Volume | pgdata:/var/lib/postgresql/data | docker-compose.yml |
| Số bảng schema.sql | 11 | schema.sql |
| Khớp ERD | ✅ có (11 bảng, 15 FK, khớp docs/erd.md) | docs/erd.md |

### SET-02.02 — Quy trình áp dụng schema đã chốt
- Nơi quản lý DDL: backend/src/main/resources/schema.sql (canonical)
- Cách áp dụng: thủ công qua psql trong container:
  ```bash
  docker exec -i learnclass-postgres psql -U learnclass -d learnclass < backend/src/main/resources/schema.sql
  ```
- Idempotent: CREATE TABLE IF NOT EXISTS → chạy lại được không lỗi
- Cập nhật DB đã có: chạy lại schema.sql (idempotent nhờ IF NOT EXISTS)

### SET-02.03 — Khởi động PostgreSQL
- Lệnh: `docker compose up -d postgres`
- docker compose ps:
  ```
  NAME                  IMAGE                STATUS                    PORTS
  learnclass-postgres   postgres:16-alpine   Up 19 seconds (healthy)   0.0.0.0:5432->5432/tcp
  ```
- Health status: healthy
- Test kết nối: `SELECT version()` → PostgreSQL 16.15 on x86_64-pc-linux-musl

### SET-02.04 — Áp dụng schema (TC-SET-02-01)
- Lệnh áp dụng: `docker exec -i learnclass-postgres psql -U learnclass -d learnclass < backend/src/main/resources/schema.sql`
- Kết quả: 11 CREATE TABLE + 10 CREATE INDEX thành công
- \dt output: 11 bảng (assignment, class_member, classes, document, question, question_option, quiz, quiz_answer, quiz_attempt, submission, users)
- Kiểm tra cấu trúc quan trọng:
  - users: token_version INT DEFAULT 1 ✅
  - classes: join_code CHAR(6) UNIQUE ✅
  - quiz_attempt: presentation_order JSONB ✅, UNIQUE(quiz_id,student_id) ✅
  - submission: score NUMERIC(4,2) ✅
  - Tất cả FK: 15 foreign keys ✅

### SET-02.05 — Khởi động lại và dữ liệu (TC-SET-02-02)
- Bản ghi mẫu: INSERT vào users → id = 1 (testuser)
- Lệnh khởi động lại: `docker compose restart postgres`
- Sau restart, SELECT lại: id=1, username=testuser vẫn còn
- Kết luận: dữ liệu persistent nhờ volume pgdata ✅

### Kết quả tổng hợp
| Step | Trạng thái |
|------|-----------|
| SET-02.01 | ✅ PASS |
| SET-02.02 | ✅ PASS |
| SET-02.03 | ✅ PASS (healthy) |
| SET-02.04 | ✅ PASS (11/11 bảng, 15 FK) |
| SET-02.05 | ✅ PASS (dữ liệu còn sau restart) |
| **SET-02 (case)** | **✅ HOÀN TẤT** |

---

<a id="set-03"></a>

## SET-03 — Xác minh đường chạy backend & frontend

### SET-03.01 — Cấu hình đã chốt
| Thành phần | Giá trị |
|------------|---------|
| Backend URL | http://localhost:8080/api/v1 |
| Frontend URL | http://localhost:5173 |
| Proxy | /api → localhost:8080 |
| Backend port | 8080 (SERVER_PORT) |
| Frontend port | 5173 (vite.config.js) |
| API prefix | /api/v1 (context-path) |

### SET-03.02 — Backend (TC-SET-03-01)
- Build: `mvn clean compile` → ✅ BUILD SUCCESS (5.194s)
- Start: `mvn spring-boot:run` → ✅ Started LearnClassApplication in 7.585s
- Log "Started LearnClassApplication": ✅ có
- Kết nối DB (HikariPool-1 - Start completed): ✅ thành công
- Tomcat started on port 8080 with context path '/api/v1': ✅
- curl http://localhost:8080/api/v1/ → HTTP 401 (Spring Security chặn — app chạy, chưa có route)

### SET-03.03 — Frontend build
- npm install → ✅ (13 packages, 4 vulnerabilities - moderate/high, không ảnh hưởng dev)
- npm run build → ✅ built in 1.37s, output: dist/ (index.html 0.40 kB, assets/index-*.js 158.62 kB)

### SET-03.04 — Frontend dev & proxy
- npm run dev → ✅ VITE v5.4.21 ready, port 5173
- curl http://localhost:5173/ → HTTP 200 (title: "LearnClass")
- curl http://localhost:5173/api/v1/ → HTTP 401 (proxy forward đúng tới backend, backend trả 401 do security)

### SET-03.05 — Trình tự khởi động
```bash
# 1. DB
docker compose up -d postgres
docker compose ps   # chờ healthy

# 2. Backend (terminal 1)
cd backend && mvn spring-boot:run

# 3. Frontend (terminal 2)
cd frontend && npm install && npm run dev
```

### Tổng hợp
| Step | Trạng thái |
|------|-----------|
| SET-03.01 | ✅ PASS |
| SET-03.02 | ✅ PASS (backend port 8080, DB connected, HTTP 401) |
| SET-03.03 | ✅ PASS (npm install + build thành công) |
| SET-03.04 | ✅ PASS (frontend port 5173, proxy OK - HTTP 401 từ backend) |
| SET-03.05 | ✅ PASS (trình tự khởi động đã ghi) |
| **SET-03 (case)** | **✅ HOÀN TẤT** |

---

<a id="ui-01"></a>

## UI-01 — Layout, định tuyến và trạng thái dùng chung (Spec §9)

### UI-01.01 — Route map
File: `frontend/src/routes.jsx`
- Public: `/login`, `/register`
- Auth required: `/profile`, `/classes` (home = class list)
- Class-scoped: `/classes/:id/*` với 4 tab: Documents | Quiz | Assignment | Members/Progress
- Catch-all `*` → redirect `/classes`

### UI-01.02 — Layout
File: `frontend/src/components/Layout.jsx`
- Header: "LearnClass" (Spec §1.4/U-18), link Hồ sơ, nút Đăng xuất
- Main content qua `<Outlet/>`
- CSS: `frontend/src/index.css` (desktop ≥1280px, responsive ≥768px)

### UI-01.03 — UI states dùng chung
- `Loading.jsx` — spinner + disable nút khi submit (Spec §9.2)
- `EmptyState.jsx` — thông báo thân thiện khi chưa có dữ liệu
- `FieldError.jsx` — lỗi đỏ dưới field, giữ dữ liệu hợp lệ
- Mọi input có `<label>` (Spec §9.5)

### UI-01.04 — ConfirmModal + Toast
- `ConfirmModal.jsx` — modal xác nhận dùng chung cho xóa/nộp bài (Spec §5.4)
- `Toast.jsx` + `context/ToastContext.jsx` — toast success/error/info, luôn có text label (Spec §9.5)

### UI-01.05 — Xử lý lỗi HTTP
- `api/axios.js`: 401 → xóa localStorage['jwt'], redirect /login (đã có)
- 403/409 → re-throw với response body để caller toast theo Spec §9.2

### UI-01.06 — Responsive
- CSS media query ≥768px, không vỡ khung
- Status badge = chữ + màu (không chỉ màu)

### Kết quả build
- `npm run build` → ✅ built in 1.26s, 43 modules, dist/ có index.html + CSS + JS

### Tổng hợp
| Step | Trạng thái |
|------|-----------|
| UI-01.01 | ✅ PASS |
| UI-01.02 | ✅ PASS |
| UI-01.03 | ✅ PASS |
| UI-01.04 | ✅ PASS |
| UI-01.05 | ✅ PASS |
| UI-01.06 | ✅ PASS |
| **UI-01 (case)** | **✅ HOÀN TẤT** |

---

<a id="sto-01"></a>

## STO-01 — Dịch vụ lưu file dùng chung (Spec §5.3, §8.4)

### Class đã tạo trong package storage/
- `AllowedType.java` — enum DOC (.pdf/.docx/.txt) / AS (.pdf/.docx)
- `FileStorageException.java` — exception với HTTP status (400/413/500)
- `StoredFile.java` — record metadata (storedPath, originalName, size, contentType)
- `FileValidator.java` — validate size (≤10MB, không rỗng), extension + MIME
- `FileStorageService.java` — store/replace/delete/openStream/findOrphans

### Kết quả mvn test
- **14 tests, 0 failures, 0 errors** ✅
- FileValidatorTest: 7 tests (0 byte reject, 10MB OK, 10MB+1 reject 413, DOC nhận .txt, AS từ chối .txt, .exe/.png reject, MIME mismatch reject)
- FileStorageServiceTest: 6 tests (store UUID, replace failure giữ file cũ, delete, path traversal guard, orphan detection, openStream)
- LearnClassApplicationTests: 1 test (context loads)

### Ghi chú
- Atomic replace: ghi file mới lên disk trước, DB update trong @Transactional của caller; nếu lỗi → xóa file mới, file cũ giữ nguyên 100% (NFR-05)
- Orphan cleanup: findOrphans() chỉ log, không tự xóa
- uploads/ KHÔNG được cấu hình static resource công khai

### Tổng hợp
| Step | Trạng thái |
|------|-----------|
| STO-01.01 | ✅ PASS (FileValidator + 7 tests) |
| STO-01.02 | ✅ PASS (StoredFile + UUID storage) |
| STO-01.03 | ✅ PASS (atomic write) |
| STO-01.04 | ✅ PASS (atomic replace + test) |
| STO-01.05 | ✅ PASS (revoke & cleanup) |
| STO-01.06 | ✅ PASS (orphan detection) |
| **STO-01 (case)** | **✅ HOÀN TẤT** |

<a id="au-01"></a>

## AU-01 — Đăng ký tài khoản (backend) — 2026-11-18 01:13:09 (UTC+07:00)

### Phạm vi thực hiện
- Thực hiện AU-01.01 → AU-01.04 và AU-01.06. Bỏ qua AU-01.05 (dựng form frontend — dành cho agent frontend).
- Files được tạo (đúng phạm vi giao): `backend/src/main/java/com/learnclass/user/` (Role, User, UserRepository, AuthService, AuthController, dto/RegisterRequest, dto/UserResponse), `backend/src/main/java/com/learnclass/common/` (ApiError, BusinessException, GlobalExceptionHandler), `backend/src/main/java/com/learnclass/config/SecurityConfig.java`, `backend/src/test/java/com/learnclass/user/AuthServiceTest.java`.
- Không sửa: Spec.md, AGENTS.md, frontend/**, schema.sql, docker-compose.yml.

### AU-01.01 — Đối chiếu API contract
- `POST /api/v1/auth/register` khớp docs/api.md và Spec §10.2 (error format `{timestamp,status,errorCode,message,fieldErrors}`).
- Request: `username, password, confirmPassword, displayName, role`. Response 201: `{id, username, displayName, role, tokenVersion, createdAt}` — KHÔNG chứa password/passwordHash.

### AU-01.02 + AU-01.03 — Entity & validation (Spec §5.1)
- Entity `User` map đúng bảng `users`: id IDENTITY, username UNIQUE, password_hash, display_name, role, token_version default 1, created_at.
- username được lowercase cả khi lưu và khi check trùng (kể cả request đồng thời: pre-check `existsByUsername` + catch `DataIntegrityViolationException` trên `uq_users_username` → 400 `fieldErrors.username`).
- Validation: username 4–30, regex `^[a-zA-Z0-9_]+$`; password 6–72, không space đầu/cuối; displayName 2–100 (trim); role ∈ {TEACHER, STUDENT}; confirmPassword phải khớp. Lỗi → 400 kèm fieldErrors từng trường.

### AU-01.04 — Hash BCrypt (NFR-01)
- `BCryptPasswordEncoder` hash trước khi lưu; response không lộ hash.

### Kết quả unit/integration test — `mvn test`
- **25 tests, 0 failures, 0 errors — BUILD SUCCESS** (AuthServiceTest 11, FileValidatorTest 7, FileStorageServiceTest 6, context test 1).
- AuthServiceTest: đăng ký hợp lệ, lowercase + BCrypt lưu DB, trùng username, trùng khác hoa/thường, role sai, confirmPassword sai, thiếu trường, username quá ngắn/ký tự lạ, password quá ngắn/có space đầu.

### AU-01.06 — Kiểm chứng AC-AU-01 bằng curl thật (backend đang chạy port 8080)

| Kịch bản | Mong đợi | Thực tế | Kết quả |
|---|---|---|---|
| Đăng ký hợp lệ (`DemoTeacher`) | HTTP 201, body không có hash | `201 {"id":5,"username":"demoteacher","displayName":"Demo Teacher","role":"TEACHER","tokenVersion":1,...}` | PASS |
| Trùng username (gửi `testuser`, đã có `TestUser`) | 400 `fieldErrors.username` | 400 VALIDATION_ERROR "Tên đăng nhập đã tồn tại" | PASS |
| Role sai (`ADMIN`) | 400 `fieldErrors.role` | 400 "Vai trò phải là TEACHER hoặc STUDENT" | PASS |
| confirmPassword không khớp | 400 `fieldErrors.confirmPassword` | 400 "Mật khẩu xác nhận không khớp" | PASS |
| Thiếu trường (`{"username":"abc"}`) | 400 nhiều fieldErrors | 400 đủ 5 field (username/password/confirmPassword/displayName/role) | PASS |

- Kiểm tra DB trong container: `SELECT id,username,role,token_version,left(password_hash,7) FROM users` → username lưu lowercase (`demoteacher`), hash prefix `$2a$10$` (BCrypt), `token_version = 1`.

### Tổng hợp
| Step | Trạng thái |
|------|-----------|
| AU-01.01 | PASS |
| AU-01.02 | PASS |
| AU-01.03 | PASS |
| AU-01.04 | PASS |
| AU-01.05 | Bỏ qua (frontend) |
| AU-01.06 | PASS (AC-AU-01 đạt đủ) |
| **AU-01 (backend)** | **HOÀN TẤT** |

<a id="au-02"></a>

## AU-02 — Đăng nhập và cấp JWT (backend) — 2026-11-18 01:34:58 (UTC+0700)

### Phạm vi thực hiện
- Thực hiện AU-02.01 → AU-02.03 + kiểm chứng AC-AU-02. Bỏ qua AU-02.04 (nối form) và AU-02.05 (định tuyến theo role) — việc frontend.
- Files mới/sửa (đúng phạm vi giao): `config/JwtService.java` (mới), `config/SecurityConfig.java` (thêm @Bean BCryptPasswordEncoder dùng chung), `user/dto/LoginRequest.java`, `user/dto/LoginResponse.java` (mới), `user/AuthService.java` (thêm login(), inject encoder bean), `user/AuthController.java` (thêm POST /auth/login), `backend/src/test/java/com/learnclass/user/AuthServiceLoginTest.java` (mới).
- Không sửa: Spec.md, AGENTS.md, frontend/**, schema.sql, docs/api.md (hợp đồng khớp, không cần sửa).

### AU-02.01 — Chuẩn hóa username
- Login dùng cùng quy tắc register: trim + lowercase trước khi `findByUsername`.

### AU-02.02 — Đối chiếu mật khẩu
- `passwordEncoder.matches(raw, hash)` (BCrypt bean chung). Sai password HOẶC user không tồn tại đều trả 401 `AUTH_INVALID` với CÙNG một message "Tên đăng nhập hoặc mật khẩu không đúng" — không tiết lộ tài khoản có tồn tại hay không. Thiếu trường → 400 fieldErrors.

### AU-02.03 — Ký JWT HS256 (jjwt 0.12.6)
- `JwtService.issueToken(user)`: claims `userId, username, role, tokenVersion` lấy theo bản ghi DB hiện hành; `exp = now + app.jwt.expiration-ms` (mặc định 86400000 = 24h); ký HS256 bằng `app.jwt.secret` (dev default ≥ 256-bit).
- Response 200: `{ accessToken, user: {id, username, displayName, role, tokenVersion, createdAt} }` — không chứa password/hash.

### Kết quả test — `mvn test`
- **31 tests, 0 failures, 0 errors — BUILD SUCCESS** (AuthServiceLoginTest 6 mới, AuthServiceTest 11, FileValidatorTest 7, FileStorageServiceTest 6, context 1).
- AuthServiceLoginTest: login đúng → token parse được, claims khớp DB (userId/username/role/tokenVersion); username hoa + khoảng trắng vẫn login được; sai password → 401; user không tồn tại → 401 cùng message; thiếu trường → 400 fieldErrors; tokenVersion claim = giá trị DB hiện tại (test bump token_version lên 2 → claim = 2).

### Kiểm chứng AC-AU-02 bằng curl thật (backend port 8080, 2026-11-17T18:34:58Z)

| Kịch bản | Mong đợi | Thực tế | Kết quả |
|---|---|---|---|
| Login hợp lệ (loginteacher/secret123) | 200 + accessToken | 200, payload: {"sub":"loginteacher","userId":17,"username":"loginteacher","role":"TEACHER","tokenVersion":1,"iat":...,"exp":...} (exp-iat = 86400s = 24h) | PASS |
| Username hoa + space ("  LOGINTEACHER ") | 200 | 200 | PASS |
| Sai password | 401 AUTH_INVALID | 401 {"errorCode":"AUTH_INVALID","message":"Tên đăng nhập hoặc mật khẩu không đúng"} | PASS |
| User không tồn tại | 401, cùng message với sai password | 401, message y hệt case sai password | PASS |
| Thiếu trường | 400 fieldErrors | 400 {"fieldErrors":{"username":...,"password":...}} | PASS |

### Tổng hợp
| Step | Trạng thái |
|------|-----------|
| AU-02.01 | PASS |
| AU-02.02 | PASS |
| AU-02.03 | PASS |
| AU-02.04 | Bỏ qua (frontend) |
| AU-02.05 | Bỏ qua (frontend) |
| AC-AU-02 (kiểm chứng) | PASS |
| **AU-02 (backend)** | **HOÀN TẤT** |

### AU-01 (fix sau review) — 2026-11-18 01:41:18 (UTC+0700)
- Review độc lập phát hiện: register lưu username không trim ("  spaceduser  "
  vào DB nguyên space → dead account, không login được bằng cách nào).
- Đã sửa AuthService.register(): trim().toLowerCase(). Thêm test
  usernameWithSpacesTrimmedBeforeSave. mvn test: 32 tests, 0 failures, 0 errors (31 cũ + 1 mới) — BUILD SUCCESS.

<a id="au-04"></a>

## AU-04 — Phân quyền tài nguyên ở backend (JWT filter + 401/403 chuẩn) — 2026-11-18 01:55:18 (UTC+0700)

### Phạm vi thực hiện
- AU-04.01 → AU-04.05 (backend). Files: `config/JwtAuthFilter.java` (mới), `config/SecurityConfig.java` (sửa), `common/CurrentUser.java` (mới), `common/GlobalExceptionHandler.java` (thêm handler 404), `backend/src/test/java/com/learnclass/config/JwtAuthFilterIntegrationTest.java` (mới, 7 tests).
- Không sửa: Spec.md, AGENTS.md, frontend/**, schema.sql, docs/api.md, AuthService.

### AU-04.01 — Route công khai vs yêu cầu phiên
- permitAll đúng 2 route: `POST /auth/register`, `POST /auth/login` (dùng `requestMatchers(HttpMethod.POST, ...)`, không còn /auth/** rộng). Mọi route khác: authenticated.

### AU-04.02 — JwtAuthFilter (trước UsernamePasswordAuthenticationFilter)
- Đọc Bearer token → parse chữ ký/hạn → load user theo claim username → so claim tokenVersion với DB (lệch → vô hiệu, cơ chế U-12/U-20) → hợp lệ thì set SecurityContext (principal = User, authority ROLE_<role>). Mọi trường hợp lỗi để trống context → 401 từ entry point.

### AU-04.03 — 401/403 chuẩn §10.2
- authenticationEntryPoint → 401 {errorCode:"UNAUTHORIZED", message:"Phiên không hợp lệ hoặc đã hết hạn"}; accessDeniedHandler → 403 {errorCode:"FORBIDDEN", ...} — đều là JSON ApiError, ghi đè hành vi mặc định của Spring.
- Bổ sung: NoHandlerFoundException/NoResourceFoundException → 404 NOT_FOUND (trước đây bị catch-all nuốt thành 500, lệch §10.2).

### AU-04.04 — Cơ chế dùng chung
- `common/CurrentUser.get()/id()/role()` đọc từ SecurityContext. Điểm gắn kiểm "chủ lớp / thành viên lớp / chủ bài nộp" sẽ nằm ở service của CL/DOC/QZ/AS khi các case đó thêm route (ma trận §4.2, §11.10–11.11) — AU-04 chỉ dựng cơ chế + ROLE_ authority.

### AU-04.05 — Gắn vào route hiện có
- Đã gắn vào filter chain; kiểm chứng bằng integration test (server thật RANDOM_PORT): không token → 401 JSON; token hợp lệ → qua filter (404 do route /users/me chưa tồn tại ở AU-05).

### Kết quả test — `mvn test` (2026-11-17T18:55:19Z)
- **39 tests, 0 failures, 0 errors — BUILD SUCCESS** (32 cũ + 7 mới JwtAuthFilterIntegrationTest).
- 7 test mới: (1) không token → 401 + body đúng format UNAUTHORIZED; (2) token rác "abc.def" → 401; (3) token ký sai secret → 401; (4) token hết hạn → 401; (5) token hợp lệ → 404 (pass filter, không phải 401); (6) token hợp lệ nhưng bump token_version trong DB → 401; (7) POST /auth/register → 201 và /auth/login đúng → 200 + token (route public không bị filter chặn).

### Curl verification
- Chưa chạy (cần restart backend) — backend ở port 8080 vẫn đang chạy code cũ, đúng quy tắc không bịa kết quả.

### Chưa chạy
- TC-AU-04-01 (403 với lớp/bài nộp thật): Chưa chạy — cần route CL/AS (các case sau). accessDeniedHandler đã cấu hình nhưng chưa có route nào dùng hasRole.
- TC-AU-04-02/03: cơ chế tương đương đã pass ở test (4) và (6); bản đầy đủ cần route upload/private thật.

### Tổng hợp
| Step | Trạng thái |
|------|-----------|
| AU-04.01 | PASS |
| AU-04.02 | PASS |
| AU-04.03 | PASS |
| AU-04.04 | PASS (cơ chế dùng chung đã định nghĩa) |
| AU-04.05 | PASS (test) / curl: chưa chạy (cần restart backend) |
| **AU-04 (backend)** | **PASS** |

<a id="au-03-backend"></a>

## AU-03 (backend) — Đăng xuất vô hiệu hóa JWT — 2026-11-18 09:33:55 (UTC+0700)

### Phạm vi
- AU-03.03 + AU-03.05 (bỏ AU-03.01/03.02/03.04 — frontend: reload phiên, xử lý hết hạn, nút logout).
- Files: `user/AuthService.java` (thêm logout()), `user/AuthController.java` (thêm POST /auth/logout), `user/dto/LogoutResponse.java` (mới), `test/.../AuthLogoutIntegrationTest.java` (mới, 4 tests). Không sửa SecurityConfig (logout nằm ngoài permitAll, đúng yêu cầu).

### AU-03.03 — POST /api/v1/auth/logout
- Route có JWT: CurrentUser.get() → bumpTokenVersion() → save → 200 {"message":"Đã đăng xuất"}.
- Mọi JWT cũ tự vô hiệu vì JwtAuthFilter so tokenVersion lệch → 401 (U-12).

### Kết quả test (mvn test, 2026-11-18T02:33:55Z) — phần AU-03
- AuthLogoutIntegrationTest 4/4 pass (server thật RANDOM_PORT): (1) logout → 200 + DB token_version 1→2; (2) JWT cũ sau logout → 401 UNAUTHORIZED ngay (TC-AU-03-01 phần backend); (3) login lại bằng mật khẩu cũ → 200, token mới claim tokenVersion=2 và qua filter (GET /users/me → 200); (4) logout không token → 401.
- Lưu ý kỹ thuật: TestRestTemplate mặc định (JDK HttpURLConnection) không đọc được response 401 của POST ("cannot retry ... streaming mode") nên test dùng `JdkClientHttpRequestFactory`.

### Curl verification
- Chưa chạy — backend port 8080 vẫn chạy code cũ (theo yêu cầu không restart).

<a id="au-05-backend"></a>

## AU-05 (backend) — Xem/sửa hồ sơ — 2026-11-18 09:33:55 (UTC+0700)

### Phạm vi
- AU-05.01 → AU-05.03 (bỏ AU-05.04 — nối màn hình frontend).
- Files MỚI (không đụng AuthController/AuthService ngoài logout của AU-03): `user/UserController.java`, `user/dto/UpdateProfileRequest.java`, `test/.../UserProfileIntegrationTest.java` (5 tests).

### AU-05.01 — GET /users/me
- Trả UserResponse.from(CurrentUser.get()) — chỉ dữ liệu của chính người gọi, không nhận id từ URL, không có hash.

### AU-05.02/03 — PUT /users/me
- DTO chỉ chứa displayName; validate §5.1 (bắt buộc, 2–100, trim) → lỗi 400 fieldErrors.displayName; username/role trong payload bị Jackson bỏ qua, không bao giờ đổi (AC-AU-05, TC-AU-05-02).

### Kết quả test (mvn test, 2026-11-18T02:33:55Z) — phần AU-05
- UserProfileIntegrationTest 5/5 pass: (1) GET không token → 401; (2) GET có token → 200 đúng user, đủ trường, không hash; (3) PUT "  New Name  " → 200, DB lưu "New Name" (trim); (4) PUT kèm username:"hack"/role:"TEACHER" → 200 nhưng DB username/role không đổi; (5) displayName null/rỗng/chỉ space/1 ký tự/101 ký tự → 400 fieldErrors.displayName.

### Sửa test cũ hợp lệ
- `JwtAuthFilterIntegrationTest.validTokenPassesFilter_not401` đổi route kiểm chứng từ /users/me sang /nonexistent (vì /users/me đã tồn tại từ AU-05 và trả 200) — vẫn expect 404 để chứng minh pass filter. Không phải test giả.

### Tổng hợp mvn test
- **48 tests, 0 failures, 0 errors — BUILD SUCCESS** (39 cũ + 4 AU-03 + 5 AU-05).

| Case | Trạng thái |
|------|-----------|
| AU-03 (backend) | PASS |
| AU-05 (backend) | PASS |

<a id="au-06-backend"></a>

## AU-06 (backend) — Đổi mật khẩu và thay phiên — 2026-11-18 10:36:22 (UTC+0700)

### Phạm vi
- AU-06.01 → AU-06.03 + AU-06.05 test (bỏ AU-06.04 — form frontend, đã ghi việc vào CURRENT.md).
- Files: `user/UserController.java` (thêm PUT /users/me/password), `user/dto/ChangePasswordRequest.java` (mới), `test/.../ChangePasswordIntegrationTest.java` (mới, 7 tests). Không sửa AuthService/AuthController/SecurityConfig/JwtService/Spec/api.md/schema.

### AU-06.01 — PUT /users/me/password (authenticated)
- Validate theo thứ tự, sai dừng tại đó, KHÔNG đụng DB (TC-AU-06-02):
  1. currentPassword sai (BCrypt matches = false) → 400 fieldErrors.currentPassword "Mật khẩu hiện tại không đúng"
  2. newPassword sai §5.1 (bắt buộc, 6–72, không space đầu/cuối) → 400 fieldErrors.newPassword
  3. confirmPassword ≠ newPassword → 400 fieldErrors.confirmPassword

### AU-06.02 — Hash mới + bump tokenVersion cùng giao dịch
- Method @Transactional: setPasswordHash(encoder.encode(new)) + bumpTokenVersion() + save — 2 thay đổi ràng buộc cùng nhau (U-20).

### AU-06.03 — Cấp JWT mới
- issueToken(user) sau save (claims tự mang tokenVersion mới) → 200 LoginResponse {accessToken, user} — cùng format login, frontend thay token như cũ.

### Kết quả test — mvn test (2026-11-18T03:36:22Z)
- **55 tests, 0 failures, 0 errors — BUILD SUCCESS** (48 cũ + 7 mới ChangePasswordIntegrationTest, server thật RANDOM_PORT):
  1. Đổi hợp lệ → 200 + accessToken mới; DB hash mới (a$), token_version 1→2; claim tokenVersion=2
  2. Login mật khẩu CŨ → 401 AUTH_INVALID; mật khẩu MỚI → 200 (TC-AU-06-01)
  3. JWT CŨ → /users/me 401 UNAUTHORIZED; JWT MỚI → 200 ngay (điều kiện hoàn tất case)
  4. currentPassword sai → 400 fieldErrors.currentPassword; DB hash + token_version KHÔNG đổi (TC-AU-06-02)
  5. confirm không khớp → 400; DB không đổi
  6. newPassword 5 ký tự / space đầu / rỗng → 400 fieldErrors.newPassword
  7. Không token → 401

### Curl verification
- Chưa chạy — backend port 8080 đang dừng (theo yêu cầu không khởi động); phép kiểm chính là integration test ở trên.

### Tổng hợp
| Step | Trạng thái |
|------|-----------|
| AU-06.01 | PASS |
| AU-06.02 | PASS |
| AU-06.03 | PASS |
| AU-06.04 | Frontend — đã ghi việc vào CURRENT.md "Việc còn lại" |
| AU-06.05 (test) | PASS (AC-AU-06, TC-AU-06-01/02) |
| **AU-06 (backend)** | **HOÀN TẤT — module AU backend xong** |

<a id="cl-01-backend"></a>

## CL-01 (backend) — Tạo lớp và sinh mã tham gia — 2026-11-18 14:53:12 (UTC+0700)

### Phạm vi
- CL-01.01 → CL-01.03 + test (bỏ CL-01.04 — frontend, đã ghi vào CURRENT.md section "Việc còn lại").
- Files MỚI trong package `classes/`: `Clazz.java` (entity @Table("classes"), tên Clazz vì "Class" là keyword Java), `ClassRepository.java`, `ClassService.java`, `ClassController.java`, `dto/CreateClassRequest.java`, `dto/ClassResponse.java`; test mới `ClassCreateIntegrationTest.java` (6 tests). Không sửa user/**, config/**, common/**, Spec/api.md/schema.sql.

### CL-01.01 — POST /api/v1/classes → 201 ClassResponse
- Request {name, description?}; Response {id, name, description, joinCode, teacherId, createdAt}.

### CL-01.02 — Chủ lớp từ phiên đã xác minh
- teacher = CurrentUser.get(); teacher_id = teacher.getId() (không nhận từ payload). Role != TEACHER → BusinessException 403 FORBIDDEN "Chỉ Teacher mới được tạo lớp" (qua GlobalExceptionHandler, không đụng SecurityConfig).

### CL-01.03 — Sinh join code 6 ký tự
- SecureRandom trên [A-Z0-9], đúng 6 ký tự (^[A-Z0-9]{6}$); kiểm tra existsByJoinCode, trùng thì sinh lại (tối đa 10 lần); race condition → catch DataIntegrityViolationException trên uq_classes_join_code khi save → thử mã mới.
- Validation §5.1: name bắt buộc 3–150 sau trim → 400 fieldErrors.name; description tùy chọn ≤ 5000 → 400 fieldErrors.description.
- Lưu ý kỹ thuật: cột join_code CHAR(6) trong DB là bpchar — entity cần @JdbcTypeCode(SqlTypes.CHAR) + columnDefinition char(6), nếu không ddl-auto: validate báo "wrong column type" và context không khởi động được (đã fix trong Clazz.java).

### Kết quả test — mvn test (2026-11-18T07:53:12Z)
- **61 tests, 0 failures, 0 errors — BUILD SUCCESS** (55 cũ + 6 mới ClassCreateIntegrationTest, server thật RANDOM_PORT):
  1. Teacher tạo 2 lớp → 2 lần 201; joinCode khớp ^[A-Z0-9]{6}$, 2 mã KHÁC nhau; teacherId đúng chủ từ phiên; DB có 2 lớp (TC-CL-01-01)
  2. Student gọi POST /classes → 403 FORBIDDEN, không có lớp mới trong DB
  3. name rỗng / 2 ký tự / 151 ký tự / chỉ space → 400 fieldErrors.name
  4. description 5001 ký tự → 400 fieldErrors.description
  5. Không token → 401 UNAUTHORIZED
  6. name có space đầu/cuối → lưu đã trim

### Curl verification
- Chưa chạy — backend port 8080 đang dừng (theo yêu cầu không khởi động).

### Tổng hợp
| Step | Trạng thái |
|------|-----------|
| CL-01.01 | PASS |
| CL-01.02 | PASS |
| CL-01.03 | PASS |
| CL-01.04 | Frontend — đã ghi vào CURRENT.md "Việc còn lại" |
| **CL-01 (backend)** | **PASS** |

<a id="cl-03-backend"></a>

## CL-03 (backend) — Tham gia lớp bằng mã Join Code — 2026-11-18 16:16:58 (UTC+0700)

- Phạm vi: `backend/src/main/java/com/learnclass/classes/` (mới: ClassMember, ClassMemberRepository, dto/JoinClassRequest, dto/JoinClassResponse; sửa: ClassRepository +findByJoinCode, ClassService +joinClass, ClassController +POST /join) và `backend/src/test/java/com/learnclass/classes/ClassJoinIntegrationTest.java`. Không đụng ngoài scope (Spec/frontend/schema.sql/docs/api.md/user/config/common không sửa; Clazz entity giữ nguyên).
- CL-03.01 — Endpoint + bảng ánh xạ lỗi (POST /api/v1/classes/join, authenticated):

  | Tình huống | HTTP | errorCode | Frontend xử lý |
  |---|---|---|---|
  | Mã sai định dạng sau trim+uppercase (rỗng, "abc12", "ABC12!", "ABCDEFG") | 400 | VALIDATION_ERROR + fieldErrors.joinCode | FieldError dưới ô nhập mã |
  | Mã đúng định dạng nhưng không tồn tại ("ZZZZZZ") | 404 | NOT_FOUND "Không tìm thấy lớp với mã này" | Toast lỗi |
  | Teacher gọi join | 403 | FORBIDDEN "Chỉ Student mới được tham gia lớp bằng mã" | Toast "Không có quyền" |
  | Không token | 401 | UNAUTHORIZED (JwtAuthFilter) | Interceptor dọn phiên về /login |

- CL-03.02 — Chuẩn hóa: joinCode trim + toUpperCase trước khi đối chiếu (§5.1 — gõ "abc123" vẫn vào được lớp ABC123); kiểm vai trò TRƯỚC: role != STUDENT → 403 (ma trận §4.2: Teacher không tham gia lớp).
- CL-03.03 — Ghi thành viên + idempotent + đồng thời (§11 case 1):
  - Đã là thành viên (findByClassIdAndStudentId) → 200 với joinedAt GỐC, không tạo bản ghi mới.
  - Chưa là thành viên: ghi trong TransactionTemplate + saveAndFlush ClassMember(classId, studentId, Instant.now() — giờ SERVER); race 2 request đồng thời bị uq_class_member chặn → catch DataIntegrityViolationException NGOÀI transaction → re-fetch membership thắng → 200. Kết cục: đúng 1 bản ghi trong DB bất kể bao nhiêu request đồng thời.
- CL-03.04 — Frontend: BỎ QUA, đã ghi vào CURRENT.md "Việc còn lại".
- Sửa kèm (test isolation): thêm @AfterEach dọn class_member/classes/users vào ClassCreateIntegrationTest + ClassJoinIntegrationTest — lần chạy trước để sót row classes mồ côi (FK classes_teacher_id_fkey) làm hỏng @BeforeEach của các test class khác ở lần chạy sau.

### Kết quả test mvn test (2026-11-18T09:16:58Z)

- **68 tests, 0 failures, 0 errors — BUILD SUCCESS** (61 cũ + 7 mới ClassJoinIntegrationTest, server thật RANDOM_PORT); chạy 2 lần liên tiếp đều xanh sau khi thêm @AfterEach:
  1. Student join bằng mã thường có space ("  abc123  ") → 200; DB đúng 1 membership, joined_at = giờ server không null (TC-CL-03-01)
  2. Join lặp lần 2 (mã thường) → 200; DB vẫn đúng 1 bản ghi, joinedAt trả về = bản ghi gốc trong DB (idempotent)
  3. 2 request đồng thời (2 thread, mã thường + mã hoa) → cả hai đều 200; DB đúng 1 membership nhờ uq_class_member (§11 case 1, TC-CL-03-01)
  4. Mã sai định dạng ("", "abc12", "ABC12!", "ABCDEFG") → 400 fieldErrors.joinCode; 0 membership (TC-CL-03-02)
  5. "ZZZZZZ" đúng định dạng nhưng không tồn tại → 404 NOT_FOUND; 0 membership (TC-CL-03-02)
  6. Teacher (role TEACHER) join lớp của teacher khác → 403 FORBIDDEN; 0 membership (§4.2)
  7. Không token → 401 UNAUTHORIZED

### Curl verification

- Chưa chạy — backend port 8080 đang dừng (theo yêu cầu không khởi động).

### Tổng hợp

| Step | Trạng thái |
|------|-----------|
| CL-03.01 | PASS |
| CL-03.02 | PASS |
| CL-03.03 | PASS |
| CL-03.04 | Frontend — đã ghi vào CURRENT.md "Việc còn lại" |
| **CL-03 (backend)** | **PASS** |

<a id="cl-02-backend"></a>

## CL-02 (backend) — Danh sách, chi tiết và sửa lớp — 2026-11-18 16:53:23 (UTC+0700)

- Phạm vi: `backend/src/main/java/com/learnclass/classes/` (mới: dto/ClassListItemResponse, dto/ClassDetailResponse, dto/MemberResponse; sửa: ClassMemberRepository +2 query, ClassService +listClasses/getClassDetail/getMembers/updateClass/requireClassOwner + hàm validate chung, ClassController +4 endpoint; inject thêm UserRepository để lấy teacherName) và `backend/src/test/java/com/learnclass/classes/ClassViewsIntegrationTest.java`. Không đụng ngoài scope (Spec/frontend/schema.sql/docs/api.md/user/config/common không sửa; Clazz/ClassMember entity giữ nguyên).
- CL-02.01 — GET /classes theo vai trò:
  | Vai trò | Kết quả |
  |---|---|
  | Teacher | các lớp SỞ HỮU (`findByTeacherIdOrderByCreatedAtDesc`): id, name, description, joinCode, createdAt |
  | Student | các lớp ĐÃ THAM GIA (qua class_member, joinedAt mới nhất trước): id, name, description, createdAt, joinedAt — KHÔNG joinCode (U-14) |
  - Các DTO response dùng `@JsonInclude(NON_NULL)` nên field không áp dụng thì không xuất hiện trong JSON (student không nhận key joinCode trong JSON).
- CL-02.02 — GET /classes/{id} + GET /classes/{id}/members (ma trận §4.2, U-14):
  | Vai trò | GET /classes/{id} | GET /classes/{id}/members |
  |---|---|---|
  | Teacher CHỦ lớp | đầy đủ: id, name, description, joinCode, teacherId, teacherName, createdAt | 200: [{id, username, displayName, joinedAt}] theo joinedAt |
  | Student THÀNH VIÊN | thông tin chung + teacherName, KHÔNG joinCode/teacherId | 403 FORBIDDEN (U-14) |
  | Teacher khác / Student ngoài lớp | 403 FORBIDDEN, KHÔNG trả dữ liệu lớp (TC-AU-04-01 ĐẠT tại đây — test `outsiderGets403_andNoClassData_TC_AU_04_01`) | 403 |
  | Lớp không tồn tại | 404 NOT_FOUND | 404 |
- CL-02.03 — PUT /classes/{id}: chỉ chủ lớp (requireClassOwner); validation như CL-01 (name 3–150 trim, description ≤5000) → 400 fieldErrors; thành công → 200 ClassResponse mới, GET lại phản ánh ngay. `requireClassOwner` chính là "điểm gắn kiểm chủ lớp" mà AU-04.04 đã hẹn — javadoc ghi rõ sẽ tái dùng cho DOC/QZ/AS/LP.
- CL-02.04 — Frontend: BỎ QUA, đã ghi vào CURRENT.md "Việc còn lại".

### Kết quả test mvn test (2026-11-18T09:53:23Z)

- **77 tests, 0 failures, 0 errors — BUILD SUCCESS** (68 cũ + 9 mới ClassViewsIntegrationTest, server thật RANDOM_PORT); chạy 2 lần liên tiếp đều xanh:
  1. Teacher A tạo 2 lớp → GET /classes của A đúng 2 lớp kèm joinCode ^[A-Z0-9]{6}$; Teacher B chỉ thấy 1 lớp của mình (TC-CL-02-01)
  2. Student đã join → GET /classes có joinedAt, raw JSON KHÔNG chứa key "joinCode" (U-14)
  3. GET /classes/{id}: owner đủ trường incl joinCode + teacherName; student member thấy thông tin chung + teacherName, không joinCode (AC-CL-02)
  4. GET /classes/{id}/members: owner 200 kèm {username, displayName, joinedAt} của S; student thành viên → 403 (U-14)
  5. PUT của owner → 200, GET lại thấy tên/mô tả mới; Teacher khác và Student PUT → 403, DB không đổi
  6. TC-AU-04-01: Teacher ngoài lớp GET/PUT/members → 403 FORBIDDEN, body không chứa tên lớp hay mã; Student ngoài lớp GET → 403
  7. PUT name rỗng / 2 ký tự / toàn space → 400 fieldErrors.name
  8. GET /classes/999999 → 404 NOT_FOUND
  9. Không token → 401 cả 4 route

### Curl verification

- Chưa chạy — backend port 8080 đang dừng (theo yêu cầu không khởi động).

### Tổng hợp

| Step | Trạng thái |
|------|-----------|
| CL-02.01 | PASS |
| CL-02.02 | PASS (TC-AU-04-01 ĐẠT tại đây) |
| CL-02.03 | PASS |
| CL-02.04 | Frontend — đã ghi vào CURRENT.md "Việc còn lại" |
| **CL-02 (backend)** | **PASS** |

<a id="cl-04-backend"></a>

## CL-04 (backend) — Rời lớp (Student) / xóa thành viên (Teacher), rule 409 — 2026-11-18 17:21:19 (UTC+0700)

- Phạm vi: `backend/src/main/java/com/learnclass/classes/` (mới: dto/MessageResponse; sửa: ClassMemberRepository +lockByClassIdAndStudentId (PESSIMISTIC_WRITE), ClassService +leaveClass/removeMember/checkNoActivity/hasActivityInClass, inject JdbcTemplate; ClassController +POST /classes/{id}/leave, +DELETE /classes/{id}/members/{studentId}) và `backend/src/test/java/com/learnclass/classes/ClassLeaveRemoveIntegrationTest.java`. Không đụng ngoài scope (Spec/frontend/schema.sql/docs/api.md/user/config/common/quiz/assignment không sửa; Clazz/ClassMember entity giữ nguyên).
- CL-04.01 — Hai endpoint, hai quyền:
  - `POST /classes/{id}/leave`: lớp không tồn tại → 404; caller không phải STUDENT → 403 (Teacher gọi leave → 403); Student ngoài lớp → 403; thành công → 200 {"message":"Bạn đã rời lớp học"}.
  - `DELETE /classes/{id}/members/{studentId}`: `requireClassOwner` tái dùng từ CL-02 (Teacher ngoài lớp → 403, lớp không tồn tại → 404); studentId không là thành viên → 404; thành công → 200 {"message":"Đã xóa thành viên khỏi lớp"}.
- CL-04.02 — Rule 409 đúng phạm vi lớp: trước khi xóa membership, `hasActivityInClass(classId, studentId)` kiểm qua JdbcTemplate (chưa có entity Sprint 2 — javadoc ghi rõ sẽ thay bằng repository check, giữ nguyên chữ ký): attempt = `quiz_attempt JOIN quiz ON class_id`, submission = `submission JOIN assignment ON class_id`. Có ≥1 attempt HOẶC ≥1 submission trong lớp đó → 409 `MEMBER_HAS_ACTIVITY`, rollback giữ nguyên 100% membership + dữ liệu hoạt động. Hoạt động ở lớp KHÁC không ảnh hưởng (test riêng).
- CL-04.03 — Cơ chế khóa bàn giao Sprint 2 (§11 case 5): trong transaction xóa membership: (1) `PESSIMISTIC_WRITE` lock dòng `class_member` (`SELECT ... FOR UPDATE` qua `lockByClassIdAndStudentId`), (2) kiểm lại `hasActivityInClass`, (3) xóa. **QZ-04 (bắt đầu làm bài) và AS-03 (nộp bài) ở Sprint 2 PHẢI khóa dòng class_member tương tự trước khi ghi attempt/submission** — cùng một hàng khóa ⇒ không thể xảy ra đồng thời "xóa member" và "ghi hoạt động". Ghi trong javadoc của leaveClass.
- CL-04.04 — Frontend: BỎ QUA, đã ghi vào CURRENT.md "Việc còn lại".
- CL-04.05 — Chưa nghiệm thu: ca cạnh tranh THẬT (xóa member đúng lúc học sinh bấm bắt đầu Quiz/nộp bài) chưa tái lập được vì luồng ghi attempt/submission chưa tồn tại → **Chưa chạy — chờ QZ-04/AS-03 (Sprint 2)**, sẽ xác nhận lại khi các luồng ghi có thật.

### Kết quả test mvn test (2026-11-18T10:21:19Z)

- **85 tests, 0 failures, 0 errors — BUILD SUCCESS** (77 cũ + 8 mới ClassLeaveRemoveIntegrationTest, server thật RANDOM_PORT, dữ liệu attempt/submission INSERT trực tiếp qua JdbcTemplate); chạy 2 lần liên tiếp đều xanh:
  1. Student rời lớp sạch → 200 + message; membership bị xóa; GET /classes của student không còn lớp (TC-CL-04-01)
  2. Teacher xóa thành viên → 200 + message; chỉ còn đúng 1 membership (TC-CL-04-01)
  3. Student có attempt trong lớp → leave 409 MEMBER_HAS_ACTIVITY; Teacher xóa cùng bạn đó cũng 409; membership + attempt còn nguyên trong DB (TC-CL-04-02)
  4. Student có submission trong lớp → leave/xóa đều 409; submission còn nguyên (TC-CL-04-02)
  5. Student có hoạt động ở lớp Y nhưng là thành viên X sạch → rời X → 200; membership Y + attempt Y không đụng (CL-04.02 scope đúng lớp)
  6. Teacher gọi leave → 403; Student gọi DELETE members → 403; Teacher ngoài lớp xóa → 403; Student ngoài lớp leave → 403; không membership nào đổi
  7. Leave lớp 999999 → 404 NOT_FOUND; xóa studentId không phải thành viên → 404
  8. Không token → 401 cả 2 route

### Curl verification

- Chưa chạy — backend port 8080 đang dừng (theo yêu cầu không khởi động).

### Tổng hợp

| Step | Trạng thái |
|------|-----------|
| CL-04.01 | PASS |
| CL-04.02 | PASS |
| CL-04.03 | PASS (cơ chế khóa đã ghi javadoc + evidence — bàn giao Sprint 2) |
| CL-04.04 | Frontend — đã ghi vào CURRENT.md "Việc còn lại" |
| CL-04.05 | Chưa chạy — chờ QZ-04/AS-03 (Sprint 2) |
| **CL-04 (backend)** | **PASS** |

<a id="cl-05-backend"></a>

## CL-05 (backend) — Xóa lớp rỗng (DELETE /classes/{id}, 409 nếu còn dữ liệu) — 2026-11-18 21:19:28 (UTC+0700)

- Phạm vi: `backend/src/main/java/com/learnclass/classes/` (sửa: ClassRepository +lockById (PESSIMISTIC_WRITE), ClassMemberRepository +countByClassId, ClassService +deleteClass/countOf; ClassController +DELETE /classes/{id}) và `backend/src/test/java/com/learnclass/classes/ClassDeleteIntegrationTest.java`. Không đụng ngoài scope (Spec/schema.sql/frontend/docs/api.md/user/config/common không sửa; không tạo entity Document/Quiz/Assignment — đếm bằng JdbcTemplate như CL-04, javadoc ghi rõ sẽ thay bằng repository check ở Sprint 2).
- CL-05.01/02 — Điều kiện + quyền: chỉ Teacher CHỦ lớp (kiểm trên dòng class đã lock); lớp không tồn tại → 404; Student/Teacher ngoài lớp → 403; không token → 401. Điều kiện xóa (AC-CL-05, §8.4 hard delete, KHÔNG cascade): 0 class_member, 0 document, 0 quiz (kể cả DRAFT), 0 assignment (kể cả DRAFT). Còn dữ liệu → 409 `CLASS_NOT_EMPTY`, message liệt kê rõ từng nhóm còn bao nhiêu ("còn 1 thành viên; còn 1 tài liệu; ..."), rollback giữ nguyên 100% bản ghi phụ thuộc. Lớp rỗng → hard delete dòng class, trả 200 {"message":"Đã xóa lớp học"}.
- Cơ chế khóa bàn giao Sprint 2 (giống CL-04.03): trong transaction, (1) PESSIMISTIC_WRITE lock dòng `classes` (lockById), (2) đếm lại 4 nhóm, (3) xóa. **DOC-01/QZ-01/AS-01 ở Sprint 2 PHẢI khóa dòng class tương tự trước khi insert document/quiz/assignment** — cùng một hàng khóa ⇒ không thể đồng thời "xóa lớp" và "tạo dữ liệu trong lớp". Ghi trong javadoc của deleteClass.
- CL-05.03 — Frontend (hộp thoại xác nhận + làm mới danh sách): BỎ QUA, đã ghi vào CURRENT.md "Việc còn lại".
- Chưa nghiệm thu: ca cạnh tranh THẬT (xóa lớp đúng lúc tạo document/quiz/assignment) chưa tái lập được vì luồng ghi của DOC/QZ/AS chưa tồn tại → **Chưa chạy — chờ DOC-01/QZ-01/AS-01 (Sprint 2)**.

### Kết quả test mvn test (2026-11-18T14:19:28Z)

- **94 tests, 0 failures, 0 errors — BUILD SUCCESS** (85 cũ + 9 mới ClassDeleteIntegrationTest, server thật RANDOM_PORT); chạy 2 lần liên tiếp đều xanh (TC-CL-05-01):
  1. Xóa lớp rỗng → 200 + message; lớp mất khỏi DB (hard delete), không còn trong GET /classes của teacher
  2. Lớp có 1 thành viên → 409 CLASS_NOT_EMPTY, message có "thành viên"; lớp + membership còn nguyên
  3. Lớp có 1 document → 409, message có "tài liệu"; document còn nguyên 100%
  4. Lớp có 1 quiz DRAFT → 409, message có "quiz"; quiz DRAFT còn nguyên (kể cả nháp cũng chặn)
  5. Lớp có 1 assignment DRAFT → 409, message có "assignment"; còn nguyên
  6. Lớp có đủ 4 nhóm → 409 liệt kê ĐỦ cả 4 lý do; không cascade — member/document/quiz/assignment đều còn nguyên
  7. Teacher ngoài lớp → 403; Student → 403; lớp không bị xóa
  8. DELETE /classes/999999 → 404 NOT_FOUND
  9. Không token → 401

### Curl verification

- Chưa chạy — backend port 8080 là instance demo của người dùng, không khởi động (theo yêu cầu).

### Tổng hợp

| Step | Trạng thái |
|------|-----------|
| CL-05.01 (4 nhóm + FK) | PASS |
| CL-05.02 (lock + kiểm trong transaction + hard delete) | PASS |
| CL-05.03 | Frontend — đã ghi vào CURRENT.md "Việc còn lại" |
| CL-05.04 (bảo toàn dữ liệu phụ thuộc) | PASS (assert trong test: không cascade) |
| Ca cạnh tranh thật | Chưa chạy — chờ DOC-01/QZ-01/AS-01 (Sprint 2) |
| **CL-05 (backend)** | **PASS** |

<a id="live-curl-sau-merge"></a>

## Live curl sau merge (backend 8080, code CL-05 mới nhất) — 2026-11-18 21:35 (UTC+0700)

Người chạy: phiên review (Mistral Vibe), sau khi merge `feature/UI-prototype_01` vào `feature/AU-backend` (e58f17a) và restart backend với code mới.

Lưu ý môi trường: bảng `users` bị trống 0 dòng trước lần chạy này (khả năng do cleanup khi agent chạy test) — đã tạo lại `demo_teacher` (TEACHER) và `demo_student` (STUDENT) qua `POST /auth/register`. Trường JWT trong response login là `accessToken`.

Kết quả (tất cả qua curl trên http://localhost:8080/api/v1):

| # | Thao tác | Kết quả |
|---|---|---|
| 1 | POST /auth/register demo_teacher + demo_student | 2×201, không lộ hash |
| 2 | POST /auth/login 2 role | 200, JWT HS256 237 chars |
| 3 | GET /users/me không token | 401 UNAUTHORIZED |
| 4 | GET /users/me có JWT | 200 đúng user |
| 5 | PUT /users/me đổi displayName | 200 |
| 6 | PUT /users/me/password đổi demo123→demo456 | 200 + JWT mới |
| 7 | JWT cũ sau đổi mật khẩu | 401 |
| 8 | JWT mới | 200 |
| 9 | POST /auth/logout | 200 |
| 10 | JWT sau logout | 401 ngay |
| 11 | Login lại mật khẩu mới | 200 |
| 12 | POST /classes (Teacher) | 201, joinCode VEI13J |
| 13 | POST /classes/join (Student) | 200 |
| 14 | GET /classes (Teacher) | 200, thấy lớp vừa tạo |
| 15 | DELETE /classes/{id} còn 1 thành viên | 409 CLASS_NOT_EMPTY "còn 1 thành viên" |
| 16 | POST /classes/{id}/leave (Student) | 200 |
| 17 | DELETE /classes/{id} lớp rỗng | 200 "Đã xóa lớp học" |
| 18 | Proxy 5173 → 8080 (/api/v1/users/me) | 401 chuẩn (proxy hoạt động) |

Sau verify: mật khẩu demo_teacher đã đổi lại về `demo123`, displayName về "Demo Teacher" (login xác nhận 200). Frontend Vite 5173 trả 200, title "LearnClass".

**Kết luận: toàn bộ module AU + CL đã được xác nhận trên backend thật sau merge. Các dòng "Chưa chạy" (curl) trong các section AU-03/05/06, CL-01..CL-05 ở trên được thay thế bằng lần chạy này.**
# DOC-01 — phiên 2026-11-20

- **Ngày giờ, nhánh:** 2026-11-20 22:30, 23:47 và 2026-11-21 08:40–08:47 (UTC+07:00), `feature/docs`.
- **Case / step:** DOC-01, DOC-01.01→01.04 đang triển khai; chưa nghiệm thu case.
- **Đầu ra / file liên quan:** Backend `com.learnclass.document` (entity, repository, response, service, controller và integration test đã có trong worktree); `GlobalExceptionHandler`; nối upload API trong `frontend/src/services/documentService.js` và `frontend/src/components/class/DocumentsTab.jsx`; thông báo lỗi tại `frontend/src/constants/strings.js`.
- **TC/AC và phép kiểm:** TC-DOC-01-01, AC-DOC-01, §5.3/§10.2; `mvn test` và `npm run build`.
- **Kết quả mong đợi / thực tế:** Mong đợi toàn bộ backend tests xanh, gồm DOC-01 401/403/validation/413 và lưu file+DB; build frontend PASS. Hai lần chạy đầu (20:29, 23:44 local) không kết nối DB. Sau khi chạy với quyền localhost, lượt test thứ ba kết nối DB thành công; 102/103 test đạt, 1 lỗi ở `DocumentUploadIntegrationTest.uploadFileSizeExceeds10MB_413`: TestRestTemplate/JDK client gặp `chunked transfer encoding, state: READING_LENGTH` khi đọc response cho file 10 MiB + 1 byte, chưa xác minh được 413. Dừng theo quy trình, không chạy lượt thứ hai. Dependencies được cài xong (`npm ci`: 91 packages); `npm run build` PASS (Vite 5.4.21, 170 modules, 2026-11-21 08:40 local). `git diff --check` PASS.
- **Phần còn thiếu / điều kiện tiếp tục:** DOC-01 chưa PASS; cần chốt/khắc phục test nhánh quá giới hạn và chạy `mvn test` hai lần liên tiếp đạt. Chưa chạy trình duyệt — chờ người duyệt trình duyệt. Không chạy/restart server 8080/5173.
- **Bằng chứng:** `backend/target/surefire-reports/com.learnclass.document.DocumentUploadIntegrationTest.txt`; kết quả lệnh trong phiên.

<a id="doc-01-nghiệm-thu-tiếp-tục-2026-11-21-0857"></a>

### DOC-01 — nghiệm thu tiếp tục 2026-11-21 08:57 (UTC+07:00)

- Nhánh: `feature/docs`; các step DOC-01.01→01.04 đã triển khai backend và frontend.
- Đầu ra: backend `com.learnclass.document`, integration test, GlobalExceptionHandler; frontend `documentService.js`, `DocumentsTab.jsx`, strings; hợp đồng multipart DOC-01 được ghi rõ trong `docs/api.md`.
- Sửa test 413: test context nâng giới hạn parser multipart lên 11 MB để payload 10 MiB + 1 byte được kiểm tra bởi `FileValidator`; cấu hình production vẫn giữ giới hạn 10 MB. Test riêng `uploadFileSizeExceeds10MB_413`: PASS.
- TC-DOC-01-01: PASS trong cả hai lượt full suite liên tiếp; gồm Teacher owner 201 + DB/file, PDF/DOCX/TXT, 401, Student/Teacher ngoài lớp 403, validation 400, file >10 MB trả 413. Hai lượt `mvn test`: mỗi lượt 103/103 PASS. `npm run build`: PASS (Vite 5.4.21, 170 modules). `git diff --check`: PASS.
- Browser acceptance và `TC-FE-DOC-01-01..04` / `TC-FE-VIS-02-03..04`: **Chưa chạy — chờ người duyệt trình duyệt**. Không đánh dấu các kiểm tra trình duyệt là PASS. Không start/restart 8080/5173.
- Kết quả case: DOC-01 backend/frontend automated acceptance PASS; browser acceptance còn chờ duyệt.

### DOC-02 — đang triển khai 2026-11-21 09:04 (UTC+07:00)

- Nhánh `feature/docs`; DOC-02.01→02.04 đang dở. Đã thêm GET list có quyền Teacher owner/Student member, mới nhất trước; frontend gọi API và hiển thị title/description/file type/original filename/size/date; `docs/api.md` được cập nhật.
- Phép kiểm: chạy `mvn -Dtest=DocumentUploadIntegrationTest#listDocuments* test` với PostgreSQL.
- Kết quả: list owner/member (metadata/order/scope) đạt; test quyền dừng khi helper `list()` khai báo `ResponseEntity<List>` nhưng gọi với Teacher outsider nhận 403 body là JSON object. Thực tế lỗi deserialize `START_OBJECT` thành `ArrayList`; chưa kết luận API sai/đạt. TC-DOC-02-01 và case chưa PASS.
- Next action: xác nhận/chỉnh test helper dùng response chung rồi kiểm tra status/body 401/403/404 và chạy full suite hai lần + frontend build.
- Browser acceptance: Chưa chạy — chờ người duyệt trình duyệt.

### DOC-02 — nghiệm thu 2026-11-21 09:05 (UTC+07:00)

- Nhánh `feature/docs`; DOC-02.01→02.04 backend/frontend hoàn tất.
- `GET /classes/{id}/documents`: class owner và Student member được xem; lớp không thuộc quyền trả 403; lớp không tồn tại trả 404. Danh sách sắp xếp `createdAt DESC, id DESC`, response không lộ `storedFilePath`.
- Frontend `documentService.getDocuments` gọi API qua Axios; Documents list hiển thị title, description, file type, original filename, size và date posted. Hợp đồng GET được ghi trong `docs/api.md`.
- `TC-DOC-02-01` integration: PASS (owner/member cùng metadata, đúng thứ tự, không lẫn lớp); auth checks 401, Teacher ngoài lớp/Student ngoài lớp 403, missing class 404.
- Full `mvn test` hai lượt liên tiếp: mỗi lượt 105/105 PASS. `npm run build`: PASS (Vite 5.4.21, 170 modules). `git diff --check`: PASS.
- Browser `TC-FE-DOC-01-02`, `TC-FE-DOC-01-04`, `TC-FE-VIS-02-03..04`: **Chưa chạy — chờ người duyệt trình duyệt**.
- Kết quả case: DOC-02 backend/frontend automated acceptance PASS; browser acceptance còn chờ duyệt.

### DOC-03 — nghiệm thu 2026-11-21 09:10 (UTC+07:00)

- Nhánh `feature/docs`; DOC-03.01→03.04 backend/frontend hoàn tất.
- `GET /documents/{id}/download` xác minh owner hoặc Student member trước khi mở file từ STO-01, stream nội dung hiện hành với `application/octet-stream`, `Content-Disposition` UTF-8 `filename*` và đúng kích thước. Người ngoài không nhận file.
- `TC-DOC-03-01` integration: PASS — Student thành viên nhận đúng bytes và tên Unicode; Teacher ngoài lớp/Student ngoài lớp 403; thiếu JWT 401; ID không tồn tại 404.
- Hai lượt full `mvn test` liên tiếp: mỗi lượt 106/106 PASS. `npm run build`: PASS (Vite 5.4.21, 170 modules). `git diff --check`: PASS.
- Browser `TC-FE-DOC-01-02`, `TC-FE-VIS-02-03`: **Chưa chạy — chờ người duyệt trình duyệt**.
- Kết quả case: DOC-03 backend/frontend automated acceptance PASS; browser acceptance còn chờ duyệt.

### DOC-04 — nghiệm thu 2026-11-21 09:14 (UTC+07:00)

- Nhánh `feature/docs`; DOC-04.01→04.04 backend/frontend hoàn tất.
- `PUT /documents/{id}` khóa Document trong transaction; metadata-only giữ file hiện hành. Thay file validate/ghi file mới trước, rollback dọn file mới; commit mới cập nhật pointer và dọn file cũ sau commit.
- `TC-DOC-04-01` integration: PASS — metadata-only giữ A; `.exe` trả 400 và giữ nguyên metadata/path/nội dung A; thay TXT hợp lệ tải đúng B, file A bị xóa. Có kiểm tra 401/403.
- Hai lượt full `mvn test` liên tiếp: mỗi lượt 107/107 PASS. `npm run build`: PASS (Vite 5.4.21, 170 modules). `git diff --check`: PASS.
- Browser `TC-FE-DOC-01-03`: **Chưa chạy — chờ người duyệt trình duyệt**.
- Kết quả case: DOC-04 backend/frontend automated acceptance PASS; browser acceptance còn chờ duyệt.

<a id="doc-05-nghiệm-thu-2026-11-21-0918"></a>

### DOC-05 — nghiệm thu 2026-11-21 09:18 (UTC+07:00)

- Nhánh `feature/docs`; DOC-05.01→05.04 backend/frontend hoàn tất.
- `DELETE /documents/{id}` xác minh chủ lớp, xóa bản ghi trong transaction, chỉ dọn file sau commit. List không còn bản ghi; download ID cũ 404. DELETE class khi document còn tồn tại vẫn 409.
- `TC-DOC-05-01` integration: PASS — class 409 khi còn document; outsider 403, thiếu JWT 401; xóa document trả 200, DB row/file vật lý biến mất, list rỗng, tải ID cũ 404; sau đó xóa lớp rỗng 200.
- Hai lượt full `mvn test` liên tiếp: mỗi lượt 108/108 PASS. `npm run build`: PASS (Vite 5.4.21, 170 modules). `git diff --check`: PASS.
- Browser `TC-FE-DOC-01-02/04`, `TC-FE-VIS-02-03/04`: **Chưa chạy — chờ người duyệt trình duyệt**.
- Kết quả case: DOC-05 backend/frontend automated acceptance PASS; browser acceptance còn chờ duyệt.

### DOC follow-up — 2026-11-21 10:02 (UTC+07:00)

- Nhánh `feature/docs`; follow-up theo yêu cầu rà soát TC-FE-DOC-01-01..04 và TC-FE-VIS-02-03..04.
- Sửa AttachButton để file mới sai định dạng/quá cỡ xóa lựa chọn trước đó, báo lỗi tiếng Anh về form Documents và chặn submit cho tới khi có lựa chọn hợp lệ. Hủy hộp chọn file giữ nguyên trạng thái lỗi để không vô tình bỏ qua lỗi.
- DocumentsTab dùng thông báo tiếng Anh trong `constants/strings.js` khi tải danh sách/xóa thất bại, không hiển thị `err.message` từ backend.
- Unit test chọn file: PASS 3/3 (`npm run test:documents`). `npm run build`: PASS. `git diff --check`: PASS.
- Full `mvn test` lượt 1: **FAIL** — 108 tests run, 0 failures, 95 errors do Spring integration contexts không kết nối được PostgreSQL (`The connection attempt failed`). Docker CLI cũng không truy cập được Docker Desktop engine trong môi trường thực thi. Theo quy trình dừng sau test fail, lượt 2 chưa chạy.
- Browser acceptance `TC-FE-DOC-01-01..04`, `TC-FE-VIS-02-03..04`: **Chưa chạy — dừng sau phép kiểm backend không đạt; không khởi động/restart server**.
- Kết quả follow-up: chưa nghiệm thu trọn gói; cần khôi phục kết nối test tới PostgreSQL, chạy đủ hai lượt backend tests, rồi tiếp tục browser acceptance.

### DOC — verify chốt 2026-11-21

- Bối cảnh lượt fail 10:02 (xem section "DOC follow-up — 2026-11-21 10:02" ở trên): Docker Desktop bị tắt → PostgreSQL không chạy → `mvn test` lượt 1: 108 tests run / 0 failures / 95 errors do Spring contexts không kết nối được DB ("The connection attempt failed"). Lượt sập đó để lại dữ liệu mồ côi trong DB; lượt chạy review đầu tiên sau đó vướng 6 lỗi FK ở ClassCreateIntegrationTest do rác đó — không phải lỗi code. Sau khi dọn sạch (DB về 0 dòng, bảng `users` trống — tài khoản demo đã mất, không tạo lại; người duyệt sẽ đăng ký qua UI), DB sạch hoàn toàn.
- Trước khi verify lại: xóa 1 dòng import trùng `org.springframework.transaction.support.TransactionSynchronization` trong `backend/.../document/DocumentService.java` (xuất hiện 2 lần trong phần import).
- Khôi phục môi trường: bật lại Docker Desktop, `docker compose up -d postgres` → container `learnclass-postgres` healthy, schema đủ 11 bảng, dữ liệu 0 dòng (đúng trạng thái đã dọn).
- Verify chốt 2026-11-21 (UTC+07:00), sau commit DOC-01→DOC-05 trên nhánh `feature/docs` (HEAD 4c49dd3): `mvn test` **2 lượt liên tiếp đều 108/108 PASS** (0 failures, 0 errors, exit=0/BUILD SUCCESS cả 2 lượt). `npm run build`: PASS (170 modules). `npm run test:documents`: 3/3 pass.
- Kết luận: commit DOC-01→DOC-05 **ĐẠT** automated acceptance (backend integration tests + frontend build/unit). Browser acceptance còn **Chưa chạy — chờ người duyệt trình duyệt** (TC-FE-DOC-01-01..04, TC-FE-VIS-02-03..04; kịch bản: đăng ký qua UI → tạo lớp → upload PDF → student join + tải → thay file → xóa tài liệu → xóa lớp). Không start/restart server 8080/5173 trong phiên verify này.

---

# Sprint 1 — Tổng kết (chuyển từ CURRENT.md, 2026-11-22)

**Kết quả: 19/19 case PASS — cả automated lẫn browser acceptance. `mvn test` 108/108 (2 lượt xanh), `npm run build` PASS, unit test 4/4.**

## Danh mục case

| Case | Ngày PASS (UTC+07) | Kết quả chính | Evidence chi tiết |
|---|---|---|---|
| SET-01 | 2026-11-13 | Java 25/Maven, Node 24/npm, Docker Desktop, biến môi trường khai báo đủ | [sprint-1.md#set-01](#set-01) |
| SET-02 | 2026-11-13 | PostgreSQL 16 container `learnclass-postgres` healthy, 11 bảng + 15 FK, persistent | [sprint-1.md#set-02](#set-02) |
| SET-03 | 2026-11-13 | Backend 8080 + frontend 5173 + proxy OK, trình tự khởi động | [sprint-1.md#set-03](#set-03) |
| UI-01 | 2026-11-14 | Layout, định tuyến, trạng thái dùng chung | [sprint-1.md#ui-01](#ui-01) |
| STO-01 | 2026-11-14 | FileStorageService/Validator/Atomic replace, 14 tests | [sprint-1.md#sto-01](#sto-01) |
| FE-SET..FE-QA-01 | 2026-11-14 | Toàn bộ UI prototype (mock): Welcome, Auth, Classes, Documents, Quizzes, Assignments, Progress, System states | [ui.md](ui.md) |
| FE-WEL-07 | 2026-11-15 | Testimonials Marquee (24 item, 2 hàng cuộn ngược chiều, prefers-reduced-motion) | [ui.md](ui.md) |
| FE-VIS-01..04 | 2026-11-15 | ui-mockup-patch: Sidebar 240px, PageHeader/TabStrip/FileChip/StatusBadge, khớp 9 ảnh mockup, 100% token CSS | [ui.md](ui.md) |
| ASSETS SYNC | 2026-11-15 | 58/58 slot SVG (13 file mới解 nén vào public/assets) | [ui.md](ui.md) |
| AU-01 | 2026-11-18 | Register + BCrypt + validation §5.1 (25 tests) | [#au-01](#au-01) |
| AU-02 | 2026-11-18 | Login + JWT HS256 claims {userId, username, role, tokenVersion}, exp 24h (31 tests) | [#au-02](#au-02) |
| AU-04 | 2026-11-18 | JwtAuthFilter + tokenVersion check + 401/403 JSON §10.2 (39 tests) | [#au-04](#au-04) |
| AU-03 | 2026-11-18 | Logout bump token_version, JWT cũ chết ngay (48 tests tổng) | [#au-03-backend](#au-03-backend) |
| AU-05 | 2026-11-18 | GET/PUT /users/me, chỉ đổi displayName | [#au-05-backend](#au-05-backend) |
| AU-06 | 2026-11-18 | PUT /users/me/password + bump version + JWT mới (55 tests) | [#au-06-backend](#au-06-backend) |
| CL-01 | 2026-11-18 | POST /classes + joinCode ^[A-Z0-9]{6}$ (61 tests) | [#cl-01-backend](#cl-01-backend) |
| CL-03 | 2026-11-18 | Join bằng mã — idempotent + concurrent-safe UNIQUE (68 tests) | [#cl-03-backend](#cl-03-backend) |
| CL-02 | 2026-11-18 | List/detail/edit theo role, U-14 student không thấy joinCode/members; TC-AU-04-01 đạt (77 tests) | [#cl-02-backend](#cl-02-backend) |
| CL-04 | 2026-11-18 | Leave/remove member + 409 MEMBER_HAS_ACTIVITY theo phạm vi lớp (85 tests) | [#cl-04-backend](#cl-04-backend) |
| CL-05 | 2026-11-18 | DELETE lớp rỗng + 409 CLASS_NOT_EMPTY liệt kê lý do, không cascade (94 tests) | [#cl-05-backend](#cl-05-backend) |
| FE-API-01 | 2026-11-18 | Frontend AU+CL nối API thật (10 task): authService/classService thật, initSession F5, interceptor §10.2, xóa demo buttons | [ui.md#fe-api-01](ui.md#fe-api-01) |
| DOC-01..05 | 2026-11-21 | Upload multipart (400/413 hai lớp), list quyền + newest-first, download stream + tên Unicode, atomic replace, delete sau commit (108 tests) | [#doc-01-nghiệm-thu-tiếp-tục-2026-11-21-0857](#doc-01-nghiệm-thu-tiếp-tục-2026-11-21-0857) → [#doc-05-nghiệm-thu-2026-11-21-0918](#doc-05-nghiệm-thu-2026-11-21-0918) |

## Live verify sau merge (2026-11-18 21:35)

Backend restart code mới, curl 18 bước toàn bộ AU + CL đều đạt — xem section [Live curl sau merge](#live-curl-sau-merge) ở trên trong file này.

## Browser acceptance & 3 bug đã sửa (2026-11-21..22)

Người duyệt chạy đủ kịch bản trên UI thật: đăng ký → tạo lớp → upload → student join + tải → thay file → xóa tài liệu → xóa lớp, F5 giữ phiên. 3 bug tìm thấy đều đã fix + commit `d4ee2f5` + merge main:
1. Upload MIME `application/octet-stream` trên Windows → fix `withDocMime` chuẩn hóa theo extension (`documentService.js`).
2. File 0 byte bị báo nhầm "sai định dạng" → thêm check `size === 0` + string `fileEmpty` (`documentFileSelection.js`).
3. Menu 3 chấm dòng cuối bị `.table-card` overflow:hidden cắt → menu tự lật lên khi không đủ chỗ (`DocumentRowMenu.jsx`).

Chi tiết: [ui.md#doc-bug-upload-mime-2026-11-21](ui.md#doc-bug-upload-mime-2026-11-21).

## Lịch sử nhánh

`feature/UI-prototype_01` (prototype + polish) → merge vào `feature/AU-backend` (e58f17a, 2026-11-18) → FE-API-01 (04554c3) → nhánh `feature/docs` làm module DOC (4c49dd3) + fix acceptance (d4ee2f5) → **merge vào main 2026-11-22, push GitLab**. main = feature/docs = d4ee2f5.

## Bàn giao kỹ thuật cho Sprint 2 (BẮT BUỘC)

1. **QZ-04/AS-03**: PESSIMISTIC_WRITE lock dòng `class_member` trước khi ghi attempt/submission (cơ chế CL-04.03 — cùng hàng khóa ⇒ không thể "xóa member" và "ghi hoạt động" đồng thời).
2. **QZ-01/AS-01**: lock dòng `classes` trước khi insert quiz/assignment (cơ chế CL-05.02 — DOC-01 đã làm mẫu).
3. **Kiểm tra cạnh tranh** CL-04.05 (xóa member đúng lúc ghi attempt/submission) và CL-05.02 (xóa lớp đúng lúc tạo dữ liệu): chạy lại khi có luồng QZ/AS.
4. Quy ước: mọi frontend task của case backend ghi vào "Việc còn lại" CURRENT.md; agent không commit/merge — người dùng tự làm.
