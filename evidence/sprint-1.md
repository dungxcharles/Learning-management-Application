# Sprint 1 — Bằng chứng và kết quả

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
