# STAB-04.03 — Deadline: đang chặn kiểm nghiệm thu

Codex, 08/12/2026 21:44 UTC+07:00. STAB-04.03, run-01. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-04-03, TC-STAB-UI-03, AC-STAB-12. Phạm vi sửa: markup nhóm/label/id/aria-describedby trong AssignmentsTab và ba chuỗi tiếng Anh. Không đổi hàm chuyển đổi, lưu, service, backend hoặc lock. TeacherA/id1, lớp4, localhost15174, backend18080, Docker5433, DBUTF8 learnclass_stab02_20261207.

## 2. Hiện trạng trước xử lý

Trước sửa, New/Edit có hai ô date/time chưa có id/nhãn riêng; form chưa ghi GMT+7. Ảnh gốc1265×712 với viewportCSS1280×720 do vùng cuộn browser. Fixture7 được chuẩn bị Published với Deadline2026-12-11T10:11:27.123456Z, có snapshot API/DB; chưa sửa bài này.

## 3. Các bước thực hiện

1. Đọc source/test, tạo/publish Assignment7 trong lớp fixture4, chụp New và Edit trước sửa. Capture Edit khi còn tải được giữ riêng; ảnh dùng đối chiếu là khi form đã tải xong.

2. Bổ sung Deadline date/time, liên kết htmlFor/id và helper GMT+7 cho nhóm và hai ô. Giữ logic nghiệp vụ, chuyển đổi múi giờ và lưu hiện hành; build exit0.

3. Nạp lại New, kiểm tên truy cập, helper và Tab từ Instructions qua các phần của date tới time. Điền date2026-12-12 và time18:25 bằng browser, cùng title/instructions; Save Draft tạo bài8 nhưng danh sách hiệnNo deadline.

4. Dừng kiểm nghiệm thu. Chẩn đoán chỉ đọc xác nhận API và DB của bài8 đềuNULL; bài7 giữ Deadline gốc. Chưa có payload request browser, chưa kết luận nguyên nhân do công cụ nhập hay ứng dụng. Lưu báo cáo chặn và Word bằng render nền; chờ quyết định trước khi sửa thêm/chạy tiếp.

## 4. Đối chiếu trước và sau

B12 / UI-03 — Trước New,21:38, TeacherA/lớp4, CSS1280×720. Hai ô chưa có nhãn riêng và form chưa ghi GMT+7.

![B12 / UI-03 — Trước New,21:38, TeacherA/lớp4, CSS1280×720. Hai ô chưa có nhãn riêng và form chưa ghi GMT+7.](before-new.jpg)

B12 / UI-03 — Sau New,21:40, cùng form trống/vai trò/viewport. Deadline date/time và helper GMT+7 hiện rõ.

![B12 / UI-03 — Sau New,21:40, cùng form trống/vai trò/viewport. Deadline date/time và helper GMT+7 hiện rõ.](after-new.jpg)

UI-03 — Edit trước sửa,21:39, bài7. Chưa có ảnh Edit sau vì đã dừng ở kết quả Save Draft ngoài dự kiến.

![UI-03 — Edit trước sửa,21:39, bài7. Chưa có ảnh Edit sau vì đã dừng ở kết quả Save Draft ngoài dự kiến.](before-edit.jpg)

Kết quả cần xác minh — Bài8 sau Save Draft hiệnNo deadline. Đây là ảnh lỗi quan sát, không phải chứng nhận sửa thành công.

![Kết quả cần xác minh — Bài8 sau Save Draft hiệnNo deadline. Đây là ảnh lỗi quan sát, không phải chứng nhận sửa thành công.](new-saved.jpg)

Cặp New trước–sau cùng TeacherA/lớp4, form trống, CSS1280×720 và JPEG1265×712; chỉ crop hiển thị trong Word. JPEG gốc giữ nguyên. [Edit trước đã tải xong](before-edit-ready.dom.txt); Edit sau/round-trip chưa chạy. [Ảnh kết quả Save Draft](new-saved.jpg) và [AX đầy đủ](new-save-observed.ax.txt). Capture before-edit-loading.jpg giữ riêng, không dùng chứng nhận Edit.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| New / nhãn | Ngày/giờ riêng và GMT+7 | Deadline date/time, id/label và mô tả rõ, DOM/AX đúng. | Đạt |
| New / Tab | Đi tới date rồi time | Tab qua từng phần native date, tới time; phân biệt tên được. | Đạt |
| New / lưu | 12/12/2026 18:25 GMT+7 được lưu | Bài8 tạo thành công nhưng DeadlineNULL trên API/DB. Chưa rõ nguyên nhân; request payload chưa thu. | Không đạt |
| Edit / round-trip | Lưu trường khác, Deadline giữ nguyên | Chưa chạy hậu sửa; bài7 mới được chuẩn bị, không gọi trạng thái chưa sửa là round-trip PASS. | Chưa chạy |
| Build | Biên dịch thành công | Vite build exit0, bundleindex-B3HjvgUR.js. | Đạt |

[Chẩn đoán Deadline chỉ đọc](deadline-diagnostic.json), [Fixture7 trước sửa](fixture-before.json), [DOM New sau sửa](after-new.dom.txt), [Keyboard và hiện trạng browser](browser-results.json), [AX kết quả lưu](new-save-observed.ax.txt), [Build](frontend-build.txt), [Diff nhãn và chuỗi](source.diff)

GATE-STAB-04-03 chưa đủ điều kiện Đạt, AC-STAB-12 chưa nghiệm thu. Không tiếp tục Edit/04.04, không sửa thêm luồng lưu/backend/service. DOM có giá trị và DBNULL chưa đủ kết luận lỗi sản phẩm; cần phân biệt thao tác nhập của công cụ với payload và lưu thực. Dịch vụ, lớp4, document4/5, Assignment7/8 và dữ liệu người dùng giữ nguyên; viewport tạm đã reset.

## 6. Kết luận và tiếp tục

STAB-04 giữ2/4GATE, các bước01/02 vẫn Đạt; bước03 đang chặn, bước04 Chưa chạy. Đề xuất cho phép xác minh luồng nhập/lưu Deadline ngay trong04.03: thu payload từ thao tác thực, phân biệt lỗi công cụ, chỉ sửa phần nguyên nhân đã xác định rồi kiểm lại New/Edit/API/DB và toàn bộ hồi quy liên quan. Chờ người dùng chốt theo execution-rules §2–3 trước khi làm tiếp. Báo cáo Word xử lý nền; kiểm tài liệu không làm gate sản phẩm thành Đạt. Không tự commit/push.
