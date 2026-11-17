# FE-VIS-04 — Quiz làm bài, kết quả, danh sách Quiz và Progress (mockup 05, 07, 08)

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.7; `05-quiz-take-student.png`, `07-results-student.png`, `08-progress-teacher.png`; [Spec](../../Spec.md) QZ-01..11, LP-01..04, §9.3.
- **Cần trước:** [FE-VIS-02](fe-vis-02-classes-documents.md)
- **Đầu ra:** Quiz làm bài (một câu mỗi màn hình), kết quả, Progress đúng bố cục mockup; danh sách Quiz và soạn Quiz dùng thành phần chung.

**Quy tắc chung của nhóm VIS:** thay đổi giao diện thuần túy. **Không** đổi `src/services`, route, quy tắc nghiệp vụ, chuỗi chữ (trừ chỗ ghi rõ); **không** sửa giá trị màu trong `tokens.css`, không dùng màu tím của ảnh; không icon (dùng ô ảnh), không thêm dependency.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-VIS-04.01` | `QuizzesTab` (Teacher và Student): hàng-thẻ + `StatusBadge`; màn soạn Quiz của Teacher dùng form nhãn ngang và thẻ câu hỏi bo góc (không có mockup) | Hành vi QZ-01..03, QZ-11 giữ nguyên. |
| `FE-VIS-04.02` | `QuizTakeView` theo ảnh 05: `PageHeader` `Quiz: <title>` kèm **pill đồng hồ** góc phải (slot `ui-clock` + mm:ss, nền `--color-danger-bg`, viền `--color-danger-border`); thẻ một câu `Question X / N` với 4 lựa chọn dạng hàng radio; chân thẻ **Previous** (mờ ở câu 1) và **Next**; câu cuối thay Next bằng **Submit quiz** | Autosave, cảnh báo câu trống, tự thu bài khi hết giờ giữ nguyên. |
| `FE-VIS-04.03` | `QuizResultView` theo ảnh 07: thẻ nền `--color-success-bg` có slot `ui-check-circle` và dòng `You have completed the quiz!`, điểm lớn `8.00 / 10` màu `--color-success`, cột **Time taken** (phút giây từ lúc bắt đầu đến lúc nộp; bổ sung trường thời gian vào seed nếu thiếu), nút viền **Review answers**; trước `Deadline + 5 giây` nút bị `disabled` kèm ghi chú | Teacher vẫn xem được từng Attempt như cũ. |
| `FE-VIS-04.04` | `ProgressTab` theo ảnh 08: `PageHeader` `Progress: <tên lớp>`, `TabStrip` kiểu `Quizzes` / `Assignments`, bộ chọn bài, 6 thẻ thống kê, bảng học sinh dùng `StatusBadge`. **Không thêm** cột điểm trung bình hay thanh hoàn thành từng học sinh | Số liệu theo LP-01..04, không đổi. |

## Điều kiện hoàn tất

Ảnh 05, 07, 08 đạt về bố cục, chỉ có thay đổi hành vi đã ghi ở ui-spec §6.7, bảng màu không đổi, build đạt. Chạy các TC ở [docs/tests/ui/fe-vis-04.md](../../docs/tests/ui/fe-vis-04.md), kiểm ở 1280px và 768px, cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md) (kèm ảnh chụp màn hình để đối chiếu mockup nếu có thể).
