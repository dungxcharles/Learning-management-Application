# FE-QZ-02 — Quiz (Student): danh sách và làm bài

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-04..08, CL-06, §5.2, §9.3, mockup `05-quiz-take-student.png`; [ui-spec](../../docs/ui-spec.md) §6.4.
- **Cần trước:** [FE-QZ-01](fe-qz-01-quiz-teacher.md)
- **Đầu ra:** Student xem danh sách, bắt đầu/tiếp tục, làm bài có đồng hồ, autosave, nộp, tự thu.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-QZ-02.01` | Danh sách Quiz đã giao với trạng thái cá nhân (`Not Started`, `In Progress`, `Submitted`, `Expired`); Quiz bị ẩn theo CL-06 thì không hiện | Chữ + màu. |
| `FE-QZ-02.02` | Màn làm bài: đồng hồ đếm ngược đến Effective End Time (slot `ui-clock`), câu hỏi 4 lựa chọn, thứ tự trộn cố định trong Attempt | Tải lại trang giữ nguyên thứ tự và đáp án. |
| `FE-QZ-02.03` | Chỉ báo autosave: `Saving...` rồi `All changes saved` sau khi mock xác nhận; bản tạm trong `localStorage` chỉ dùng cho bản nháp đáp án | Chỉ báo đúng thứ tự. |
| `FE-QZ-02.04` | Nộp bài: nếu còn câu trống mở `ConfirmModal` với câu cảnh báo §6.4; xác nhận thì gửi toàn bộ đáp án đang hiện | Câu trống tính 0 điểm. |
| `FE-QZ-02.05` | Về `00:00`: khóa chọn đáp án và nộp, hiện `Time's up. Your quiz is being collected...`, mock tự chốt bằng đáp án đã lưu rồi chuyển sang kết quả | Seed Quick Check (1 phút) thử được. |

## Điều kiện hoàn tất

QZ-04..08 đạt ở mức giao diện, build đạt. Chạy các TC ở [docs/tests/ui/fe-qz-02.md](../../docs/tests/ui/fe-qz-02.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
