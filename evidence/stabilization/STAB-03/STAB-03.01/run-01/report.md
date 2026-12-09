# STAB-03.01 — Tên file và nút tải

Codex, 08/12/2026 17:24 UTC+07:00. STAB-03.01, run-01; feat/stabilization-navigation, HEAD 1f1c4a9 và diff local. STAB-02 đã push, phần STAB-03 chưa push.

[Word](report.docx), **3/3 trang đã kiểm bằng render nền**. **GATE-STAB-03-01 Đạt; taskSTAB-03 1/4GATE.** [Kiểm trang/hash](document-validation.json), [log headless](headless-conversion.txt). Không mở Word/desktop.

## 1. Mục tiêu và phạm vi

GATE-STAB-03-01 / TC-STAB-UI-07 / B13 / AC-STAB-13, theo Spec STAB §2. Kiểm filename ≥111 ký tự, layout768/1105/1920, chuột/Enter và bytes/version file. Chỉ sửa phần trình bày nút tải trong AssignmentSubmissionsView; không đổi service, backend, quyền, Deadline, file hoặc gate chấm.

## 2. Hiện trạng trước xử lý

Sau khi push STAB-02 tại1f1c4a9 và xác minh GitLab, tái sử dụng app15174/18080, Docker5433, DB UTF8 learnclass_stab02_20261207. Tạo lớp2/bài1/bài nộp1 qua API bằng TeacherA và Student fixture id4; User vẫn4, lớp1→2, Assignment0→1, Submission0→1. FilePDF thật1428byte, tên140ký tự. Trước sửa nút rộng1038px trong cột khoảng200px, đè Submitted at/Score/Feedback/Save ở cả ba viewport.

## 3. Các bước thực hiện

1. Đọc plan/Spec/test, xác minh runtime và source, tạo fixture API riêng; lấy ảnh/AX/geometry trước sửa ở768/1105/1920.

2. Giới hạn nút tải theo chiều rộng cột, cho phép tên xuống dòng, giữ AssetImage không co và cho span tên ngắt chuỗi dài. Giữ nguyên onClick, aria-label đầy đủ và download service.

3. Kiểm lại ba viewport: nút nằm trong cột, tên đầy đủ còn đọc được; tải bằng chuột/Enter ở mỗi kích thước, so sáu file tải thực với PDF gốc và đối chiếu API fileVersion.

4. Chạy test Progress/build; tạo Word với ảnh gốc, crop vùng hiển thị bằng cấu trúc Word, render headless và xem từng trang. Không mở Word/desktop.

## 4. Đối chiếu trước–sau

Trước sửa, TeacherA, bài1/Submissions,1920×1000,08/12/2026 khoảng17:16 UTC+07:00.

![Trước sửa, TeacherA, bài1/Submissions,1920×1000,08/12/2026 khoảng17:16 UTC+07:00.](before-1920.jpg)

Word hiển thị vùng File→Save của ảnh gốc: nút tên file tràn khỏi cột, đè dữ liệu chấm. JPEG gốc đủ viewport được giữ cùng thư mục, không sửa nội dung ảnh.

Sau sửa, cùng role/fixture/browser/viewport, khoảng17:17 UTC+07:00.

![Sau sửa, cùng role/fixture/browser/viewport, khoảng17:17 UTC+07:00.](after-1920.jpg)

Tên đầy đủ xuống dòng trong cột File; Submitted at, Score, Feedback và Save đọc được. Đây là crop hiển thị trong Word, ảnh nhúng vẫn khớp hash JPEG gốc.

Cặp gốc [768 trước](before-768.jpg)/[sau](after-768.jpg), [1105 trước](before-1105.jpg)/[sau](after-1105.jpg), [1920 trước](before-1920.jpg)/[sau](after-1920.jpg), cùng chiều cao1000 và cùng fixture. Geometry/AX cùng tên mỗi ảnh. Trước buttonOverflowsCell=true ở3/3, sau=false ở3/3. Cỡ nhỏ giữ bảng cuộn ngang hiện hành; sửa tên file không đổi shell/navigation. Full filename vẫn ở text và aria-label, không ellipsis.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Layout3cỡ | Không đè cột khác. | 768/1105/1920: nút nằm trong cột File; tên đầy đủ xuống dòng, không che cột chấm. | 3/3 |
| Chuột/Enter | Tải đúng file, đúng focus. | Hai cách ở mỗi kích thước đều tải1428byte, cùng SHA256 với fixture; Enter vẫn focus nút tải. | 6/6 |
| API/version | Đúng bài nộp hiện hành. | Download200, fileVersion64hex; bytes/hash khớp sáu file browser; row/meta không đổi, score vẫnnull. | Đạt |
| Progress | Không lỗi hồi quy. | 6/6,0fail/skipped. | 6/6 |
| Build | Build thành công. | Vite build Đạt, bundle index-BLhDGlCD.js; advisory chunk lớn đã lưu. | Đạt |
| Phạm vi | Không đổi quy tắc chấm. | Chỉ presentation của nút tải; service/backend giữ nguyên, trước hạn vẫn khóa chấm. | Đạt |

[Fixture/API setup](fixture-prepare.json), [browser downloads](browser-downloads.json), [APIfile/version](api-file-check.json), [focus Enter](keyboard-focus.json), [Progress6/6](progress-tests.txt), [build](frontend-build.txt), [source/build/ảnh](source-manifest.json), [diff](source.diff). Sáu PDFdownload-* là file thực nhận từ browser, SHA2566fbf546d511e6645f008c3c17ba8562d4e49f267fb57a01d6d76f76e82067a14. API fileVersion225ec145306df35dfc595813c6c9766c46589507ef72adc21a32d41267032687; metadata/submission không thay giữa các lượt tải.

Không chạy full backend suite vì không sửa backend/service; điểm/quyền/pending/stale và hồi quy đầy đủ còn kiểm ởSTAB-03.02..04. Không thêm test chỉ so inline CSS; dùng geometry thật, browser/bytes và test hiện có. Không nhận kết quả STAB-02 thành test mới cho bước này.

## 6. Kết luận và tiếp tục

GATE-STAB-03-01 Đạt sau kiểm từng trang Word và bàn giao đầy đủ; taskSTAB-03 hiện1/4GATE, AC-STAB-13 chưa chốt. Giữ app/DB/fixture,viewport đã reset; không commit/push phần STAB-03. Tiếp theo STAB-03.02: kiểm khóa trước hạn, tải file hiện hành, chấm0→8, đọc Student/Progress và validation/quyền.

Đã kiểm từng trang Word bằng container LibreOffice headless đã pin, không mạng, mount report/font chỉ đọc; rasterize bằng renderer26.1205.12249 và Poppler đóng gói. DOCX giữ nguyên sau render, ảnh nhúng khớp JPEG gốc; source/build/ảnh khớp manifest. CURRENT/results/evidence/UI index đồng bộ; bàn giao Word/report.md và ảnh chính trong chat.
