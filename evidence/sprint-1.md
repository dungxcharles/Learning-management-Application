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
