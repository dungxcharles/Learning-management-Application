# STAB-02.01 — Login và xử lý AUTH_INVALID


Codex, 07/12/2026 22:11 UTC+07:00; feat/stabilization-navigation/fbd3135 + diff chưa commit.


[Bản Word](report.docx). STAB-02.01 / GATE-STAB-02-01 **Đạt** sau khi hoàn tất kiểm từng trang Word ngày 07/12/2026. Task STAB-02 hiện **1/4 GATE**; chưa nghiệm thu toàn task hoặc chuyển sang STAB-02.02. [Kết quả kiểm Word](document-validation.json); [chặn của lượt trước](document-validation-initial.json) được giữ nguyên để truy vết.


## 1. Mục tiêu và phạm vi

STAB-02.01 xử lý B01 theo AC-STAB-01 và GATE-STAB-02-01. Kiểm ba biến thể AUTH-01..03: sai mật khẩu, username không tồn tại và sửa thông tin để đăng nhập lại.

Nhánh feat/stabilization-navigation, nền fbd3135; bản sửa chưa commit. DB riêng learnclass_stab02_20261207 UTF-8, backend18080, frontend15174, PostgreSQL Docker qua localhost5433. Tài khoản thử: STAB02 Teacher A.

## 2. Hiện trạng trước sửa

Đăng nhập sai làm giao diện tải lại, username và thông báo lỗi bị mất. Ảnh gốc before-bug.jpg được lấy trên ứng dụng thật trước sửa. Biến thể username không tồn tại có cùng hiện tượng theo quan sát browser.

Nguồn: docs/stabilization/spec.md mục1; plan và testcase STAB-02 trong plans/stabilization và docs/tests/stabilization. Chưa thực hiện các step02.02..04.

## 3. Các bước xử lý

Đã build lại backend (package, skipTests), tạo DB thử và schema riêng. Docker/khởi chạy server từ chat gặp giới hạn quyền/kết nối; người dùng hỗ trợ bật container và chạy script host. Backend40512, frontend21344; DB dữ liệu người dùng được giữ.

authService đánh dấu riêng request Login; interceptor chuyển AUTH_INVALID của request đó về form, giữ xử lý401 API riêng tư. LoginPage dùng thông báo chung tiếng Anh có sẵn, giữ username và kết thúc loading.

Bổ sung test hành vi với Axios thật và adapter kiểm thử, không thêm dependency. Lượt đầu5/6 do harness trả object thay vì Promise; đã sửa harness, giữ expected và log, lượt cuối6/6. Build frontend thành công. Lượt rà tiến độ 22:22 chạy lại toàn bộ frontend đạt [61/61 test](../../../../test-logs/project-status-20261207-2222/frontend-tests.txt), không fail/skipped.

Lượt hoàn tất báo cáo theo yêu cầu tiếp theo chỉ chỉnh tài liệu: đánh số thao tác đã làm, bổ sung bảng mong đợi/thực tế, ghi mốc ảnh/fixture/viewport và phân biệt runtime lịch sử. Mở đúng file Word trong repo bằng Computer Use, xuất PDF nội bộ từ Word rồi dùng rasterizer đóng gói và Poppler để xem đủ 4/4 trang. Không dùng LibreOffice cài ngoài hoặc COM; không chạy lại ứng dụng/API/build/test trong lượt hoàn tất tài liệu này.

## 4. Kết quả sau và đối chiếu

![Trước sửa](before-bug.jpg)

![Sau sửa](after-wrong-visible.jpg)

AUTH-02: [ảnh](after-unknown-visible.jpg); AUTH-03: [ảnh](after-retry-visible.jpg). Ảnh trắng ban đầu không được dùng nghiệm thu.

## 5. Bảng test

| Mã | Mong đợi | Thực tế / bằng chứng | Kết quả |
|---|---|---|---|
| AUTH-01 | Lỗi chung tiếng Anh, giữ form/username, hết loading. | Sai mật khẩu: lỗi còn hiển thị, giữ username, nút thử lại hoạt động. | Đạt |
| AUTH-02 | Username không có nhận cùng lỗi, không mất form. | Cùng lỗi chung tiếng Anh và giữ form. | Đạt |
| AUTH-03 | Sửa thông tin hợp lệ vào Classes, hết lỗi cũ. | Tới /classes và hiển thị My Classes. | Đạt |
| API thật | Hai lỗi 401 AUTH_INVALID, lần hợp lệ 200. | 3/3 đúng expected; nhận token/user đúng, token không lưu vào log. | Đạt |
| Frontend | Test auth không lỗi, build thành công. | 6/6 auth, Vite build đạt; giữ log harness lỗi đầu. Lượt rà 22:22: 61/61 frontend đạt. | Đạt |
| Backend | Package để phục vụ bản chạy; không yêu cầu sửa BE. | Package skipTests thành công; full backend suite chưa chạy trong step này. | Đạt build |

[API](api-auth.json), [test ban đầu](auth-test-initial.txt), [test cuối](auth-test-final.txt), [build](frontend-build.txt), [package BE](backend-package.txt), [browser](step01-browser.json).

## 6. Kết luận và tiếp tục

GATE-STAB-02-01 **Đạt**, đã kiểm bản Word **4/4 trang**: không cắt nội dung, chồng lấn, mất ảnh hoặc lỗi hiển thị chữ tiếng Việt; ảnh nhúng đúng nguồn, bảng expected/actual và kết luận khớp log. Hash bản DOCX/PDF, cấu trúc và kết quả từng trang lưu tại [document-validation.json](document-validation.json). Bản kiểm trang/PDF và bản Word ban đầu giữ nội bộ tại `C:/LMS-SE/.tools/stab02-word-review/`; chặn cũ giữ trong document-validation-initial.json.

Task STAB-02 hiện **1/4 GATE**; STAB-02.02..04 và AC-STAB-01/02 chưa nghiệm thu. CURRENT/results/nhật ký evidence được đồng bộ, bàn giao Word và ảnh chính trong chat. Lượt hoàn tất tài liệu không đổi source ứng dụng, không khởi động/dừng server hoặc tác động DB/fixture, không commit/push. Runtime giữ theo bàn giao trước, cần xác minh trước khi dùng lại. Việc tiếp theo theo kế hoạch: STAB-02.02 (401 phiên/403) khi được giao.
