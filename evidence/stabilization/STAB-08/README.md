# STAB-08 — Quizzes và Assignments toàn cục

Nhánh `codex/stab08-global`, HEAD kiểm `348f35d` và diff CSS một dòng được duyệt. Lượt03/run-02 và04 dùng DB mới riêng `learnclass_stab08_recheck_20261210`, frontend15192/backend18092/DB15436. Môi trường15191/18091 và15190/18090 ở các hồ sơ cũ là lịch sử, không suy đang chạy từ PID cũ.

| Bước | Trạng thái | Kết quả / hồ sơ |
|---|---|---|
| 08.01 | Đạt | 18/18 browser, 17/17 API, 4/4 unit mới, build. [Word 10 trang](STAB-08.01/run-01/report.docx), [báo cáo](STAB-08.01/run-01/report.md), [kiểm trang](STAB-08.01/run-01/document-validation.json). |
| 08.02 | Đạt | 26/26 browser cuối,16/16 API điểm0 +16/16 điểm8,Processing thật,5/5 unit/build. [Word12trang](STAB-08.02/run-01/report.docx), [báo cáo](STAB-08.02/run-01/report.md), [kiểm trang](STAB-08.02/run-01/document-validation.json). |
| 08.03 | Đạt | 37/37 browser,20/20 phép đo request,7/7 overview +9/9 Auth/build;403 thật và race hai trang. [Word14trang](STAB-08.03/run-01/report.docx), [báo cáo](STAB-08.03/run-01/report.md), [kiểm trang](STAB-08.03/run-01/document-validation.json). |
| 08.04 | Đạt | 301/301 browser,61/61 API và29/29 đối chiếu cuối,76/76 frontend/build;12layout/F5 và12error/Retry sau sửa CSS một dòng. [Word35trang](STAB-08.04/run-01/report.docx), [báo cáo](STAB-08.04/run-01/report.md), [kiểm35/35trang](STAB-08.04/run-01/document-validation.json), [chốt kiểm](STAB-08.04/run-01/handoff-validation.json). |

Giữ [log setup lỗi](STAB-08.01/run-01/api-setup-failed.txt) và [quyết định cho sửa harness](STAB-08.01/run-01/approval.json). Không xóa lịch sử hoặc dùng quan sát Loading/AX diff sớm để nhận nghiệm thu.

**Hiện hành: STAB-08 hoàn tất4/4 GATE**, AC-STAB-08 và AC-AS-GLOBAL-01 Đạt; toàn đợt37/59 GATE,12/20 AC. 04 đã gửi Word và ảnh chính sau kiểm từng trang. Lỗi tên lớp dài trước sửa được giữ trong lịch sử, đã kiểm lại Đạt sau khi user duyệt. Chưa bắt đầu STAB-09 hoặc commit/push. NAV-01 toàn luồng và Notifications chưa chốt.

Kiểm lại08.03 theo yêu cầu mới: [run-02](STAB-08.03/run-02/report.md), [Word16trang](STAB-08.03/run-02/report.docx),41/41 UI và22/22 request,16 unit/build Đạt; source không đổi. Người dùng đã giao08.04 sau bàn giao Word03; các dòng yêu cầu dừng trước đó là lịch sử.

Môi trường thử cuối: [runtime04](STAB-08.04/run-01/runtime-final.json), localhost15192 đi thẳng backend18092; proxy thử lỗi đã dừng, DB/file QA giữ nguyên. Tài khoản thử ở `C:/LMS-SE/.tools/stab08-recheck-20261210/manual-test-accounts.txt` ngoài repo. Word04 mục6 có cách thử nhanh và lưu ý Deadline thực.
