# Quy tắc thực hiện Đợt Phần B & Tiền quyết (`PART-B v1.0`)

[Mục lục plan](README.md) · [Spec Phần B](../../docs/part-b/spec.md) · [Bộ test & GATE](../../docs/tests/part-b/README.md) · [Kiến trúc Code Test](../../docs/tests/part-b/test-architecture.md) · [AGENTS](../../AGENTS.md)

## 1. Thực hiện đúng Spec và đúng phạm vi đã chốt

- [Spec Phần B](../../docs/part-b/spec.md) Phần I là nguồn hành vi cho đợt này; phần nền không bị thay thế tiếp tục áp dụng theo [Spec gốc](../../Spec.md), [Spec STAB v1.1 Phần A](../../docs/stabilization/spec.md) và CR `1c5194f`.
- **Cấm tuyệt đối** đưa các mục ở Phần II (`G10`, `G09`, `G12` nhiều file, Archive toàn lớp, DOCX converter, Realtime/Email/Push Notifications) vào code.
- Mở [CURRENT.md](../../CURRENT.md), kiểm `git status --short --branch` và `git diff` trước khi làm; giữ nguyên dữ liệu/server của người dùng và chạy trên DB UTF-8 thử riêng.
- Không sửa Spec/AC để hợp thức hóa code đang lỗi; nếu Spec, API/ERD, test cũ và thực tế mâu thuẫn → dừng hỏi Supervisor.

## 2. Trình tự thực thi và điều kiện qua Step / Case / Wave

- Trình tự bắt buộc:
  1. **Wave 1 (Tiền quyết):** `LP-02` → `LP-03` → `LP-04`
  2. **Wave 2 (Toàn cục & Polish):** `PB-01` → `PB-02`
  3. **Wave 3 (`V002` & Mở rộng trung bình):** `PB-03` → `PB-04` → `PB-05` → `PB-06`
  4. **Nghiệm thu cuối:** `QA-01` → `QA-02` → `REL-01`
- Mỗi step gắn với một hoặc nhiều mã `GATE-*` bắt buộc trong file test của task. Chỉ được chuyển sang step kế tiếp khi **100% GATE của step hiện tại Đạt** (gồm đủ code test tự động theo [kiến trúc Code Test](../../docs/tests/part-b/test-architecture.md) + kiểm trình duyệt thật khi có UI).
- Không dùng `N/A`, không giảm expected, không xóa test cũ để vượt gate. Khi một quyết định đã chốt (như `PB-D-02` hoặc `PB-D-04`) làm thay đổi kỳ vọng của test cũ, chỉ được cập nhật đúng các assertion được liệt kê trong **Ma trận Test Cũ Bị Ảnh Hưởng** tại [docs/tests/part-b/README.md](../../docs/tests/part-b/README.md); nghiêm cấm làm yếu các assertion bảo mật/phân quyền (`401`/`403`/isolation).

## 3. Dừng, hỏi và chờ quyết định

Dừng ngay tại step khi gặp một trong các tình huống:
- Test bắt buộc (unit, integration, SQL harness hoặc browser) **Không đạt** hoặc **Chưa chạy** do thiếu điều kiện môi trường.
- Spec, `docs/api.md`, `docs/erd.md` và mã nguồn hiện có mâu thuẫn ảnh hưởng nghiệm thu.
- Cần đổi hợp đồng API/ERD dùng chung, thêm dependency vào `pom.xml`/`package.json`, hoặc động vào DB/dịch vụ của người dùng.

Ghi kết quả thực tế (`Không đạt` hoặc `Chưa chạy`) vào `CURRENT.md` và `evidence/part-b.md` (hoặc `evidence/sprint-3.md` với Wave 1), rồi báo Supervisor theo mẫu:

```text
Đang dừng tại: [task/step].
GATE / TC / AC liên quan: [...].
Mong đợi: [...].
Thực tế hoặc điều kiện thiếu: [...], bằng chứng: [...].
Ảnh hưởng nếu tiếp tục: [...].
Phương án đề xuất và lựa chọn khác: [...].
Cần Supervisor quyết định: [...].
```

## 4. Quy chuẩn Code Test, Môi trường và Bằng chứng

- **Backend:** chạy trên DB UTF-8 riêng (`template0`, `UTF8`, `LOCALE 'C'`); không chạy hai suite ghi cùng 1 DB; luôn chạy targeted test của step rồi `mvn clean verify` (hoặc `mvn -B -o clean verify`) khi chốt case; kiểm `ddl-auto=validate` và 0 lỗi log Hibernate.
- **Frontend:** mọi logic nghiệp vụ/transform/filter/race/date phải tách thành hàm thuần và có file test `node --test` trong `frontend/test/`, đăng ký script trong `frontend/package.json` và chạy toàn bộ bộ test frontend + `npm run build`.
- **Trình duyệt thật:** tự khởi động DB thử + Backend + Frontend production preview, kiểm đủ vai trò Teacher/Student, chuột/bàn phím, `F5`/đổi tài khoản, viewport bắt buộc (`768`/`1105`/`1920`, bổ sung `390×844` ở `PB-06`), `0` console error / `0` pageerror, chụp ảnh đối chiếu trước–sau cho thay đổi UI/layout.
- **Dọn dẹp & Bàn giao:** dọn sạch fixture/DB thử/container thử/tiến trình thử do phiên tạo ra, giữ nguyên 100% tài nguyên người dùng (`learnclass-postgres`, `backend/target` dev, dữ liệu người dùng). Không ghi mật khẩu/JWT vào log hay evidence. Cập nhật `docs/ui-index.md`, `evidence/ui.md`, `evidence/part-b.md` (hoặc `evidence/sprint-3.md`), [results.md](../../docs/tests/part-b/results.md) và `CURRENT.md`. **Không tự commit/push/merge.**
