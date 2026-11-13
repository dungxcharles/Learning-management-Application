# Demo nghiệm thu toàn luồng

[Nguồn Spec §12.7](../../Spec.md) · [Danh mục kiểm thử](README.md)

Dùng DB kiểm thử với Teacher và Student A/B có username mới, một lớp mới, PDF tài liệu, DOCX đề bài và hai PDF bài nộp có nội dung khác nhau. Cả A và B vào lớp **trước** hạn Quiz và Assignment trong demo. Kiểm học sinh vào muộn bằng bộ dữ liệu độc lập tại [CL-06](sprint-2/cl-06.md).

| Bước | Thao tác | Kết quả mong đợi |
|---|---|---|
| 1 | Đăng ký Teacher và Student A/B | Mỗi tài khoản có đúng vai trò và đăng nhập được. |
| 2 | Teacher tạo lớp, A/B dùng Join Code | Lớp đúng chủ, cả hai Student có tư cách thành viên. |
| 3 | Teacher đăng PDF, A tải xuống | A nhận đúng file hiện hành và tên gốc. |
| 4 | Giao Quiz có trộn, A chọn và đợi autosave rồi F5. A chọn đáp án mới và nộp | Thứ tự và đáp án đã lưu phục hồi khi tải lại. Nộp thủ công chấm theo đáp án hiện trên màn hình. Chi tiết chỉ mở theo QZ-10. |
| 5 | Teacher giao Assignment có DOCX. A tải đề, nộp PDF A rồi thay PDF B đúng hạn | B là file hiện hành và có Submitted At mới theo lúc server nhận đủ. |
| 6 | Sau hạn và khi không còn lượt đúng hạn đang xử lý, Teacher tải bài A và chấm | Teacher tải đúng file B. A chuyển Graded, B là Missing và chưa có điểm. |
| 7 | Teacher xem tiến độ, A mở kết quả cá nhân | Thống kê, điểm và nhận xét khớp. Quiz có chi tiết khi hết cửa sổ nộp theo QZ-10. |
| 8 | A thử rời lớp, Teacher thử xóa lớp, thử upload quá 10 MB và gọi URL file của người khác bằng Student thiếu quyền | Rời lớp và xóa lớp trả 409. Upload quá giới hạn bị từ chối theo §10.2. Tải trái quyền trả 403 và không trả file. |
