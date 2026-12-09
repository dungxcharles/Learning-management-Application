# STAB-04 — Hồ sơ hoàn tất

STAB-04 Đạt **4/4 GATE**; AC-STAB-03, AC-STAB-04 và AC-STAB-12 Đạt. Nhãn Create Class, Upload/Edit Document và ngày/giờ Deadline đã sửa; chỉ thay giao diện và chuỗi tiếng Anh, giữ service/backend/validation/quyền/file/giờ. STAB-03 và STAB-04 còn local chưa commit/push; STAB-02 đã push tại1f1c4a9.

| Bước/lượt | Kết quả | Word đã kiểm bằng nền | Báo cáo và log |
|---|---|---|---|
|04.01/run-01|Đạt — nhãn/nút Create Class, keyboard, tạo đúng một lớp và F5;8/8đối chiếu,FE64/64,build.|[3trang](STAB-04.01/run-01/report.docx), [kiểm trang/hash](STAB-04.01/run-01/document-validation.json)|[report.md](STAB-04.01/run-01/report.md)|
|04.02/run-01|Đạt — Upload/Edit đủ nhãn, upload thật và sửa metadata giữ1428byte;17/17đối chiếu,Documents4/4,build.|[4trang](STAB-04.02/run-01/report.docx), [kiểm trang/hash](STAB-04.02/run-01/document-validation.json)|[report.md](STAB-04.02/run-01/report.md)|
|04.03/run-01|Chưa đạt, giữ lịch sử — ô có giá trị nhưng New lưuNULL; chưa chạy Edit. Dừng trước04.04.|[3trang](STAB-04.03/run-01/report.docx), [kiểm tài liệu, không đổi gate](STAB-04.03/run-01/document-validation.json)|[report.md](STAB-04.03/run-01/report.md)|
|04.03/run-02|Đạt — chứng minh fill-only của công cụ không cập nhật Reactstate; phím thật và FormData đúng. Gỡ log tạm, nghiệm thu lại New/Edit/Tab/F5/giờ chính xác;19/19đối chiếu và build.|[3trang](STAB-04.03/run-02/report.docx), [kiểm trang/hash](STAB-04.03/run-02/document-validation.json)|[report.md](STAB-04.03/run-02/report.md)|
|04.04/run-01|Đạt — browser15/15,API/dữ liệu27/27,frontend64/64(gồm4Documents),build; đủ validation/quyền/bytes/empty/Deadline.|[4trang](STAB-04.04/run-01/report.docx), [kiểm trang/hash](STAB-04.04/run-01/document-validation.json)|[report.md](STAB-04.04/run-01/report.md)|

Năm Word gồm một lượt dừng được giữ nguyên, **17/17 trang đã xem**, không mở Word hoặc điều khiển desktop. Render đúng DOCX bằng container LibreOffice headless không mạng; giữ ảnh/log gốc. Không sửa backend hoặc chạy lại full backend suite. Không cộng Documents4 vào frontend64 vì là tập con.

Runtime [22:30 ngày08/12](STAB-04.04/run-01/runtime-final.json): frontend15174 trả200, backend18080/proxy401 đúng khi unauthenticated, Docker5433 healthy, DBUTF8 learnclass_stab02_20261207 có5User/5Class/11Assignment/5Submission/0Attempt. QA localhost đã logout, đóng tab và reset viewport; dịch vụ cùng phiên127.0.0.1/dữ liệu người dùng được giữ.

Fixture có nhận diện: lớp4/documents4–6/assignments7–11; lớp5 trống và Student4 tham gia lớp4 để kiểm quyền. Hai draft8/9 NULL là lịch sử chẩn đoán cách nhập; không rollback hoặc sửa dữ liệu người dùng. [Kiểm cuối](STAB-04.04/run-01/api-final-regression.json), [hồ sơ bàn giao](task-handoff-validation.json). Tiếp theo STAB-05.01, chưa bắt đầu.
