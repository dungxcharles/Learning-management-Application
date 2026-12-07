# Đọc báo cáo lỗi và đề xuất sửa dần

## 2026-12-06 21:13 (UTC+07:00)

- **Nhánh / phiên:** `SE-ver2`, HEAD `4d26bdc`, một worker Codex. Phạm vi: đọc và phân tích báo cáo, đối chiếu source/Spec/test, đề xuất thứ tự và estimate. Không sửa code, API, schema, quyền hoặc yêu cầu sản phẩm; không commit/push/restart server.
- **Nguồn:** `E:\Downloads\LearnClass_Bao_cao_loi_theo_man_hinh.docx` (2.079.576 bytes). File đang mở nên đọc bằng FileShare.ReadWrite, sao chép phục vụ đọc vào `logs/bug-report-review-20261206/report.docx`. Đọc toàn bộ văn bản/bảng bằng OOXML, đối chiếu quan hệ ảnh/caption; xem trực tiếp ảnh 57 (B13), 20 (B05), 08 (G04). Không chỉnh bản Word nguồn, không render/tạo lại Word và không suy ra số trang mới từ XML.
- **Lưu ý phiên bản:** báo cáo tự ghi kiểm commit `4d26bdc (SE-ver2)`, trùng HEAD hiện tại. Vì vậy không coi các lỗi là đã hết sau lần kéo nhánh. B là lỗi được tái hiện theo báo cáo; phân tích phiên này là đối chiếu tĩnh, chưa tái hiện độc lập bằng browser.
- **Case/step:** phân tích ngoài sprint. Liên quan AU-01/02/03/04, CL-01, DOC-01..05, AS-06..09, QZ-10, LP-01..04, UI-01 và QA-01. Việc tiếp theo trong roadmap là LP-02.01, không tự triển khai trong phiên này.

### Kết quả đối chiếu 13 mã B

| Mã | Nhận định từ source hiện tại | Hướng sửa đề xuất / điều kiện kiểm lại |
|---|---|---|
| B01 | `frontend/src/api/axios.js:24` redirect mọi 401, bao gồm POST login. LoginPage có catch hiển thị lỗi nhưng điều hướng làm mất state. | Tách AUTH_INVALID của login khỏi hết hạn phiên bảo vệ; giữ username, báo lỗi tiếng Anh chung. Kiểm sai mật khẩu, username không có, login đúng và token hết hạn khi đang ở trang riêng. |
| B02 | Register chuyển thẳng fieldErrors/message backend vào UI; backend có thông báo tiếng Việt. | Ánh xạ mã lỗi/trường tại frontend sang strings; giữ nguyên mã HTTP/API và validation, có fallback. |
| B03 | ClassListPage dùng classes.nameLabel/descLabel, common.create; các khóa này thiếu. | Chuẩn hóa khóa đúng và liên kết label/input. Kiểm modal nhìn thấy chữ và có accessible name. |
| B04 | DocumentsTab dùng documents.uploadModalTitle/titleLabel/descLabel; các khóa thiếu. | Chuẩn hóa heading/label; kiểm cả Upload và Edit, không ảnh hưởng file lưu. |
| B05 | DocumentRowMenu nằm absolute trong table-card overflow hidden. Đã có flip-up nhưng chỉ lật khi phía trên đủ chỗ; bảng một dòng có thể không đủ cả trên và dưới. | Popover thoát khung cắt (có thể React portal, không dependency mới); giữ bám nút khi cuộn, đóng/Escape/focus. Kiểm Teacher 0/1/2/nhiều tài liệu và mép viewport. |
| B06 | Tên dùng list-row-title nowrap trong bố cục flex. | Giới hạn co giãn đúng phần chứa tên, wrap hoặc ellipsis; không che Enter/mã lớp. Kiểm tên hợp lệ 150 ký tự và chuỗi dài không có khoảng trắng tại 768/desktop. |
| B07 | overviewService.getAllDocuments/getUserClasses đọc mockDb. | Nối danh sách lớp/tài liệu API thật, adapter chung, bộ lọc thật; phân biệt rỗng và tải lỗi. |
| B08 | overviewService.getAllQuizzes đọc mockDb. | Nối API theo lớp, dùng đúng studentStatus/score/serverTime; Student không thấy Draft/đáp án kín hay lớp ngoài quyền. |
| B09 | overviewService.getHome đọc mockDb và xây activity/deadline từ dữ liệu giả. | Dùng cùng nguồn thật với trang lớp và Stream; cập nhật sau upload/publish, không báo chưa có lớp khi chỉ lỗi tải. |
| B10 | overviewService.getResults đọc mockDb. | Ưu tiên Student lấy điểm Quiz và ownSubmission từ API; không nhầm 0 với chưa chấm. Teacher summary dùng nguồn LP, tránh tính lại công thức khác với LP-02..04. |
| B11 | streamService.getClassStream/buildClassEvents đọc mockDb. | Feed suy ra từ Documents và Quiz/Assignment Published có quyền truy cập; chưa bao gồm note/@tag. Không giả thời điểm Publish bằng Deadline. |
| B12 | AssignmentsTab input date/time không id/aria-label riêng. | Label/fieldset đúng cho hai ô, mô tả GMT+7; không đổi parse/precision Deadline đã sửa. |
| B13 | AssignmentSubmissionsView file button chứa nguyên filename, kế thừa .btn nowrap; bảng fixed và cột file 200px. Ảnh cho thấy tràn qua ô điểm. | Giới hạn button/text theo cột, tên đầy đủ vẫn truy cập được, tiêu đề Actions và thông báo khóa/lỗi dễ đọc. Kiểm chuột thật không bị input che, bàn phím, tên dài, 768/1105/1920; giữ nguyên ràng buộc tải phiên bản file hiện hành và khóa chấm. |

**Kiểm tĩnh thực tế:** import STRINGS bằng Node và đọc 6 khóa ở B03/B04, cả 6 là `MISSING`; exit 0. Không gọi đây là test nghiệm thu. `git diff --check` PASS; không có file source ứng dụng bị sửa trong phiên phân tích.

### 13 nhóm G: tách phần nhỏ khỏi thay đổi nghiệp vụ

| Mã | Phần có thể làm / phần cần chốt | Estimate sơ bộ cho phần tương ứng |
|---|---|---|
| G01 | Click logo cuộn lên đầu, tôn trọng reduced motion; hành vi same-route cần tái hiện trước. | 0,5–1 giờ, nằm trong gói polish. |
| G02 | 390px ngoài Spec §3.3; mở rộng responsive toàn trang cần thêm ma trận kiểm. Footer chưa có bằng chứng mất/đè chữ. | 8–16 giờ cho mức mobile cơ bản. |
| G03 | Get started tới Register là lựa chọn UX; cần chọn CTA và luồng mong muốn. | 0,5–1 giờ khi đã chốt. |
| G04 | Layout Login/Register là thay đổi thiết kế; riêng chữ Việt trong artwork Login trái Spec §9.6 UI tiếng Anh, có thể sửa độc lập. | 3–5 giờ cho đồng bộ cơ bản, kể cả asset/cách hiển thị chữ. |
| G05 | Show/Hide Register, có nhãn và bàn phím. | 1–2 giờ. |
| G06 | Account panel tái sử dụng Profile/Password; Change account tối thiểu logout rồi login khác, không mặc định lưu nhiều phiên/tài khoản. | G06+G07 khoảng 16–28 giờ, sau khi chốt điều hướng và trạng thái. |
| G07 | Trang Assignment/Notification và các nhóm Upcoming/Ready to grade/Past due/Returned là phạm vi mới. Dữ liệu dùng nguồn chung; không đưa email/push/realtime vào mặc định. | Nằm trong gói G06+G07; notification đọc/chưa đọc cần chốt lưu ở đâu, có thể tăng. |
| G08 | Bố cục/resize là polish. Hide cá nhân khác Archive cả lớp; nếu đồng bộ nhiều máy cần trạng thái lưu server. | 8–16 giờ cho bố cục và hide cá nhân có lưu bền; archive nghiệp vụ phải tính lại. |
| G09 | Bảng tin note/@tag/đính kèm ngoài Spec §3.3; cần Post/author/attachment, quyền xem-sửa-xóa, người nhận notification và trạng thái đọc. | 24–40 giờ cho in-app cơ bản sau khi nguồn lớp/file dùng lại được; không gồm realtime/email/push. |
| G10 | Student upload tài liệu và xem roster trái ma trận quyền hiện tại §4.2/U-14. Phải chốt ai sửa/xóa file Student và trường roster được lộ; sửa cả API, file access và test 403. | 12–20 giờ sau quyết định nghiệp vụ. |
| G11 | Autofill chỉ đổi theo file nếu Title chưa được người dùng sửa là sửa nhỏ (1–2 giờ). Preview hiện trả Sample Content; nên bỏ nội dung giả hoặc ghi rõ chỉ thông tin file. Preview TXT/PDF thật khác DOCX. Chọn nhiều Documents có thể batch route hiện có, không đồng nhất với nhiều file một Submission. | 8–16 giờ cho gói nhỏ + TXT/PDF/batch đơn giản; DOCX chuyển đổi ổn định cộng 16–32 giờ tùy giải pháp. |
| G12 | Publish từ Draft và một file đang đúng mô hình. Save & Publish có thể tái dùng API nhưng cần xử lý save thành công/publish thất bại không tạo bản trùng. Native date phụ thuộc locale; đổi hẳn date picker phát sinh UI. Nhiều file Assignment thay đổi schema, storage, version tải/chấm, thay file/rollback. | 24–40 giờ nếu gồm luồng tạo/giao và nhiều file Assignment cơ bản; nếu chỉ nút Publish và định dạng ngày thì nhỏ hơn nhiều. |
| G13 | Preset vẫn cho nhập 1–180, thêm GMT+7 rõ ràng trên card. Không sửa thời điểm lưu khi báo cáo đã đối chiếu DB đúng. | 1–3 giờ, nằm trong gói polish. |

G01/G03/G04/G05/G13 và phần autofill G11 có thể gom gói polish **8–14 giờ** do dùng lại component. Các con số G là khoảng cho phân tích, chưa phải cam kết/phạm vi được duyệt; không cộng máy móc vì có công việc dùng chung. Không bật quyền mới hay thêm dependency khi chưa chốt Spec/giới hạn repo.

### Lộ trình và cách tính thời gian

Giả định 1 người triển khai full-stack có AI hỗ trợ, 6 giờ làm việc tập trung/ngày; người phụ trách có thể review trong ngày, dữ liệu thử/DB tách biệt sẵn có sau bước nền. Đây là công sức bao gồm sửa, test phù hợp và ghi bằng chứng, không phải thời gian mô hình sinh code. Không gồm thời gian chờ người dùng/quyết định nghiệp vụ.

| Đợt | Nội dung / đầu ra kiểm được | Công sức |
|---|---|---|
| 0 | Chạy đúng build SE-ver2; server hiện tại có thể còn binary main. Tái hiện, liên kết 13 B với TC và dữ liệu riêng; đóng lại những gì không còn tái hiện được. | 2–4 giờ |
| 1 | B01/B13 trước, rồi B02/B03/B04/B05/B06/B12. Lỗi đăng nhập đọc được, thao tác chấm/tải không bị che, nhãn/menu đọc và bấm được. | 8–12 giờ |
| 2 | Một nguồn API dùng chung cho B07..B11; đầu tiên Documents/Quizzes/filter lớp, sau đó Home/Stream và Results Student. Xử lý stale response/cache khi đổi lớp/account, partial error, score 0/— và quyền. | 14–22 giờ |
| 3 | Hồi quy Teacher/Student, tên dài, bàn phím, các viewport trong baseline, refresh, lỗi mạng và API permission; cập nhật evidence theo từng bug. | 6–10 giờ |

Tổng cơ sở **30–48 giờ**; dự phòng 25% → **38–60 giờ**, khoảng **7–10 ngày làm việc**. Đợt 3 là hồi quy của gói bug, không thay toàn bộ QA-01/QA-02 hay đóng MVP.

- **Lộ trình demo gấp:** chỉ B01, B13, B03/B04/B12 và hồi quy liên quan, khoảng **10–16 giờ (2–3 ngày)**. B02/B05/B06 và các màn tổng hợp chưa được tính là đã sửa; không gọi là hoàn tất 13 bug.
- **Lộ trình khuyến nghị:** đóng 13 B theo 4 đợt, 38–60 giờ. Chưa có dấu hiệu nhóm B cần thay schema lớn; endpoint từng lớp hiện có có thể dùng lại. API tổng hợp, phân trang và ngày Publish thật là rủi ro phải đánh giá trước khi chốt đợt 2.
- **Lộ trình mở rộng đầy đủ:** sau gói B, lần lượt polish, điều hướng/account, rồi quyết định mới về posts/tag/quyền/nhiều file/preview/mobile. Nếu lấy gần hết các G, lịch sơ bộ **6–10 tuần cho một người**; biến động lớn, cần chốt yêu cầu trước. Không coi các G là 13 lỗi bắt buộc sửa theo Spec cũ.
- **Phần roadmap chưa làm:** LP-02..04 vẫn phải có gate riêng, không tính trong 38–60 giờ. Nếu thêm vào cùng đợt, sơ bộ cộng **12–20 giờ** (cần rà chi tiết trước triển khai). Teacher Results nên nối sau khi nguồn này hoàn tất để tránh tính lại khác quy tắc. QA-02 tải 50 người và REL-01 cũng chưa nằm trong gói bug.

### Phát sinh cần dự trù

1. **API và hiệu năng:** hiện route chủ yếu theo lớp, chưa có API overview. Ghép phía frontend phù hợp để sửa bước đầu nhưng số request tăng theo số lớp; có thể cần endpoint tổng hợp/phân trang và kiểm hiệu năng sau đó. Results/notification phải dùng dữ liệu được lọc quyền từ server, không tải dữ liệu rộng rồi lọc ở client.
2. **Thời điểm sự kiện:** DTO Quiz/Assignment có createdAt nhưng không có publishedAt; Stream mock còn fallback publishedAt → deadline. Không dùng Deadline làm giờ đăng bài. Nếu cần lịch sử đăng/sửa/xóa đầy đủ thì thêm timestamp/event/migration/backfill; là phạm vi thêm, không thể suy ngược lịch sử chính xác từ trạng thái hiện tại.
3. **Dữ liệu và hồi quy:** đổi session/cache có thể lộ dữ liệu account trước nếu không xóa đúng; đổi layout phải giữ gate tải file hiện hành trước chấm. Kiểm điểm 0/8, người vào sau hạn và sửa Deadline theo nguồn server. Thêm TC browser cho lỗi chữ/menu/accessibility; các test hiện có có thể vẫn xanh vì không đo phần này.
4. **Chi phí ngoài công:** gói B không dự kiến cần dịch vụ trả phí mới. Preview DOCX có thể cần thư viện/chuyển đổi, trái ràng buộc dependency nếu chưa được duyệt; nhiều file tăng lưu trữ/quota và công dọn rollback. Không mặc định cần WebSocket, cloud, email hay AI dịch vụ.

### Nghiệm thu đề xuất khi triển khai

- Auth: TC-FE-AUTH-01-01/03, AU-02/03/04; thêm tái hiện B01 để phân biệt sai mật khẩu với token hết hạn. Giữ thông báo sai thông tin chung, không tiết lộ tài khoản có tồn tại hay không.
- Classes/Documents: TC-FE-CLS-01-01, TC-FE-DOC-01-01..04, TC-FE-VIS-02-02/03; bổ sung missing strings/accessibility, một dòng và tên dài. Không viết test chỉ để phản chiếu khóa strings; kiểm hành vi người dùng cần.
- Assignment: TC-FE-AS-02-01..03, TC-FE-VIS-03-01/03; bổ sung filename 111 ký tự ở 768/1105/1920, chuột/bàn phím, lỗi validation và tải lại sau file thay.
- Aggregate: thêm TC chuyên biệt cho B07..B11 dùng một Teacher và hai Student khác quyền; tạo/publish trong lớp phải thấy đúng ở toàn cục, điểm 0/8 và refresh, sai quyền không lọt, lỗi tải không giả thành Empty State. Tái dùng nguồn trạng thái/điểm LP, không tính lại theo đồng hồ client.
- Sau từng bug ghi Đạt/Không đạt/Chưa chạy theo phép kiểm thực tế; formal QA-01/QA-02 vẫn theo dependency trong plan.

**Bàn giao:** chỉ hoàn tất phân tích và đề xuất, không chốt AC nghiệp vụ mới hoặc đánh dấu case PASS. Next action: nếu giao sửa, bắt đầu xác minh baseline SE-ver2 trên môi trường thử rồi B01/B13; các G cần lựa chọn phạm vi trước khi triển khai. Giữ nguyên toàn bộ thay đổi local và dữ liệu ứng dụng trước phiên.

## 2026-12-07 10:10 (UTC+07:00) — Lập file Word kế hoạch ổn định

- **Nhánh/phạm vi:** `SE-ver2`/`4d26bdc`, Codex, một worker. Người dùng chọn hướng ổn định bản hiện tại và yêu cầu file Word đánh số rõ lỗi/cách sửa; các phần để sau gom cuối. Phiên này là tài liệu, chưa được giao thực hiện sửa bug.
- **Đầu ra:** [Kế hoạch ổn định bản hiện tại](../plans/LearnClass_Ke_hoach_on_dinh_ban_hien_tai.docx), 6 trang. Bước 1 xác nhận bản chạy; bước 2–8 xử lý đủ 13 mã B; bước 9 hồi quy/bàn giao; mục 10 tổng hợp đủ G01–G13 và phần roadmap để sau. Mỗi bước có lỗi cần xử lý, cách sửa, điều kiện hoàn tất, thứ tự/phụ thuộc và giờ dự kiến. Tổng 30–48 giờ cơ sở, 38–60 giờ sau dự phòng 25%, giữ phạm vi Results Student/B10 và tách LP-02..04.
- **Nguồn đối chiếu:** báo cáo Word gốc, evidence phân tích ngày 06/12, Spec §3.3/§4.2/§9/NFR-08/09, TC-FE-AUTH-01, TC-FE-CLS-01, TC-FE-DOC-01, TC-FE-AS-02, TC-FE-VIS-02/03 và kế hoạch LP-02. Không đổi API/schema/Spec hay file code ứng dụng; giữ thay đổi local cũ.
- **Phép kiểm tài liệu:** script python-docx dùng runtime bundled kiểm tiêu đề bước 1–10, đủ B01..B13/G01..G13, tổng giờ min/max = 30/48 và 3 hyperlink nguồn → PASS. Liên kết nguồn trỏ tới file đã xác minh tồn tại. Nội dung không ghi nhận các bug đã được sửa.
- **Kiểm hiển thị:** máy không có LibreOffice; dùng Word cài sẵn chạy ẩn, mở read-only chính DOCX đầu ra và xuất PDF nội bộ. Render PDF bằng pypdfium2 runtime bundled, xác nhận 6 trang và xem toàn bộ trang 1–6 → PASS: tiếng Việt đọc được, không cắt/đè chữ, bảng gọn trong lề, không tràn trang hoặc trang trắng; số trang đúng. Không sửa bản Word báo cáo nguồn hay phiên Word đang có của người dùng.
- **Bằng chứng nội bộ:** `logs/build_stabilization_plan.py`, `logs/stabilization-plan-20261207/content-checks.json`, `render-checks.json`, `plan-preview.pdf`, `page-1.png`..`page-6.png` (gitignore). Chỉ DOCX được bàn giao làm đầu ra.
- **Chưa chạy:** test ứng dụng/backend/frontend và tái hiện browser vì chỉ soạn kế hoạch; không đánh dấu case phần mềm PASS, không build/restart server, không commit/push. `git diff --check` PASS cho thay đổi văn bản trước bàn giao.
- **Next action:** người dùng đọc kế hoạch. Khi được giao triển khai, bắt đầu bước 1 trên nhánh sửa từ SE-ver2, xác minh runtime và DB thử rồi xử lý tuần tự; chưa tự mở các mục để sau.
