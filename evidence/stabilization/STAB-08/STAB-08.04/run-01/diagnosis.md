# STAB-08.04 — Tên lớp dài tràn thông báo lỗi

GATE-STAB-08-04 / GLOBAL-05 / NFR-STAB-03. Teacher A, viewport768×840, Quizzes toàn cục; một GET lớp B bị gây503 có chủ đích. Tên B hợp lệ150 ký tự không có khoảng trắng.

Expected: tên lớp lỗi phải đọc được trong khung thông báo. Actual: li có clientWidth613px nhưng scrollWidth1376px; chữ vượt khỏi khung và bị cắt. Root vẫn753px, vì vậy đây là lỗi nội dung thông báo, không phải tràn ngang toàn trang. DOM vẫn giữ đủ150 ký tự; dữ liệu backend không mất.

Nguyên nhân: `.global-message li` chưa có quy tắc ngắt chuỗi dài. Bản vá đề xuất thêm đúng một dòng `overflow-wrap: anywhere` cho selector này, không đổi service/API/role/Deadline/điểm.

Bản vá chưa áp dụng. Browser đã lưu ảnh/AX, đặt fault control về normal và reset viewport. Tab QA giữ để tiếp tục sau quyết định. Không chạy thêm acceptance tests sau lỗi.

Trước lỗi:170/171 mục browser Đạt,1 mục Không đạt;61/61 API,76/76 frontend vàbuild Đạt. Còn kiểm thông báo tên dài/Retry trên hai trang, đối chiếu API/dữ liệu cuối và bàn giao Word04 trước09. Các kết quả trước lỗi giữ nguyên nguồn/ảnh/log.

Quy tắc dừng: AGENTS.md:30 yêu cầu dừng khi test không đạt và chờ quyết định trước tiếp tục step bị chặn.
