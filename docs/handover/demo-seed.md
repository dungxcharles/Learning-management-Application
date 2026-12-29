# LearnClass — Hướng dẫn chuẩn bị dữ liệu mẫu & Chạy Demo nghiệm thu (§12.7)

[Báo cáo tổng kết](final-report.md) · [Kịch bản Demo 8 bước](../tests/e2e-demo.md) · [Hướng dẫn cài đặt](../../README.md)

Tài liệu này là điểm vào tập trung để người nhận bàn giao / giảng viên khởi tạo nhanh bộ dữ liệu mẫu sạch trên PostgreSQL 15 bảng và chạy trọn **Demo nghiệm thu toàn luồng 8 bước (`Spec.md §12.7`)** mà không phụ thuộc mock data.

---

## 1. Chuẩn bị Database sạch (15 bảng + kích hoạt Notifications 1 lần)

Khởi động PostgreSQL bằng `docker compose up -d postgres` (hoặc PostgreSQL cục bộ ≥ 16, UTF-8 `LOCALE 'C'`), sau đó áp dụng schema và bật mốc `activated_at` đúng 1 lần:

```bash
# 1. Áp dụng schema 15 bảng
docker exec -i learnclass-postgres psql -U learnclass -d learnclass < backend/src/main/resources/schema.sql

# 2. Kiểm tra đủ 15 bảng (kết quả mong đợi: 15)
docker exec -i learnclass-postgres psql -U learnclass -d learnclass -A -t \
  -c "SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE';"

# 3. Kích hoạt Notifications 1 lần (write-once cutoff)
docker exec -i learnclass-postgres psql -U learnclass -d learnclass \
  -c "UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL;"
```

Khởi động Backend (`cd backend && mvn spring-boot:run`) và Frontend (`cd frontend && npm install && npm run dev`), mở `http://localhost:5173/`.

---

## 2. Bộ tệp mẫu cần chuẩn bị cho Demo 8 bước

Chuẩn bị 5 tệp cục bộ hợp lệ trên máy demo:

| Tệp mẫu | Định dạng & Dung lượng | Dùng ở bước Demo |
|---|---|---|
| `lecture_notes.pdf` | `.pdf` (`<= 10 MB`, ví dụ ~100 KB) | Bước 3: Teacher đăng tài liệu, Student A tải về |
| `assignment_prompt.docx` | `.docx` (`<= 10 MB`) | Bước 5: Teacher đính kèm đề Assignment, Student A tải đề |
| `submission_a.pdf` | `.pdf` (`<= 10 MB`, nội dung A) | Bước 5: Student A nộp bài lần 1 |
| `submission_b.pdf` | `.pdf` (`<= 10 MB`, nội dung khác A) | Bước 5 & 6: Student A thay file trước hạn; Teacher tải đúng bản B & chấm điểm |
| `oversize_11mb.pdf` | `.pdf` (`> 10 MB`, ví dụ `10.5 MB`) | Bước 8: Kiểm tra từ chối vượt giới hạn 10 MB (`§10.2`) |

---

## 3. Tài khoản & Trình tự tạo dữ liệu mẫu trực tiếp (8 bước §12.7)

| Bước | Thao tác đề xuất | Dữ liệu mẫu gợi ý | Kết quả xác minh |
|---:|---|---|---|
| 1 | Đăng ký 3 tài khoản qua `/register` | `demo_teacher` (`Teacher`), `demo_student_a` (`Student`), `demo_student_b` (`Student`) — mật khẩu tùy chọn (6–72 ký tự và tối đa 72 byte UTF-8 theo Spec.md §5.1 / SUP-21) | Mỗi tài khoản đăng nhập đúng vai trò; DB lưu BCrypt `$2a$` |
| 2 | Teacher tạo lớp & 2 Student tham gia | Tên lớp: `SE Demo Class`, mô tả tùy chọn; Student A nhập `Join Code` chữ thường, Student B nhập chữ hoa | Cả 2 Student thuộc lớp trước hạn Quiz & Assignment; Teacher nhận 2 thông báo `CLASS_MEMBER_JOINED` |
| 3 | Teacher đăng tài liệu & Student A tải | Upload `lecture_notes.pdf` tại tab **Documents** | Student A tải đúng file gốc; có thể xem trước `.pdf` trực tiếp qua JWT |
| 4 | Quiz trộn đề + Autosave + `F5` + Nộp thủ công | Tạo Quiz `Demo Shuffled Quiz` (≥ 2 câu, 4 đáp án, bật **Shuffle questions** & **Shuffle options**, hạn tương lai) → Publish | Student A chọn đáp án, đợi *"All changes saved"*, bấm `F5` (thứ tự đề & đáp án giữ nguyên), đổi đáp án trên màn hình và nộp → điểm tính theo đáp án mới; chi tiết khóa trước `Deadline + 5s` (`QZ-10`) |
| 5 | Assignment có DOCX + Nộp PDF A rồi thay PDF B | Tạo & **Save & Publish** `Demo Lab Assignment` đính kèm `assignment_prompt.docx` | Student A tải DOCX, nộp `submission_a.pdf`, thay bằng `submission_b.pdf` → hiện cảnh báo thay thế, `Submitted At` cập nhật, file vật lý A bị xóa trên ổ đĩa (`U-17`) |
| 6 | Qua hạn → Chấm bài | Chờ qua hạn thực tế (hoặc rút `deadline` về quá khứ trên DB demo) | Student B hiện `Missing` (`—`); Teacher tải đúng `submission_b.pdf`, chấm `8.5` + nhận xét → Student A chuyển `Graded` |
| 7 | Xem tiến độ, kết quả & thông báo | Teacher mở tab **Progress** & `/results`; Student A mở `/results`, `/notifications` và kết quả Quiz sau `Deadline + 5s` | Thống kê `Completed`, `Average`, `Highest`, `Lowest` khớp 1-1; chi tiết từng câu Quiz đã mở khóa (`QZ-10`); Student A thấy thông báo `Graded` |
| 8 | 4 kiểm tra phòng vệ bắt buộc | Student A bấm **Leave Class**; Teacher bấm **Delete Class**; thử upload `oversize_11mb.pdf`; Student B gọi trực tiếp `GET /api/v1/submissions/{id}/download` | Rời lớp & xóa lớp trả `409` kèm toast tiếng Anh; file `> 10 MB` bị từ chối (`413`/client validation); tải bài trái quyền trả `403` và `0` byte PDF |

---

## 4. Các bộ script dữ liệu mẫu tự động khác có sẵn trong repo

- **Tải 50 người dùng đồng thời & file 10 MB (`QA-02` / `NFR-10`):**
  ```bash
  python3 evidence/test-logs/sprint-3-qa-02/load_test_qa02.py \
    --base-url http://127.0.0.1:8080 \
    --output-dir /tmp/qa02-rerun \
    --storage-dir ./uploads
  ```
  Tự động đăng ký 2 Teacher + 48 Student (2 lớp × 24 học sinh), tạo tài liệu `10,400,000` bytes, Quiz, Assignment và đo đầy đủ Pha 1 & Pha 2.
- **Harness kiểm migration `V002` (14 → 15 bảng):** xem [docs/tests/part-b/harness/v002/README.md](../tests/part-b/harness/v002/README.md).
- **Kịch bản học sinh vào muộn độc lập (`CL-06`):** xem [docs/tests/sprint-2/cl-06.md](../tests/sprint-2/cl-06.md).
