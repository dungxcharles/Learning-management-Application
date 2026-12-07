# STAB-01.03 — Kiểm đường chạy và đăng nhập bản build đã xác minh / run-02

- Người thực hiện: Codex. Hoàn tất: 2026-12-07 20:55 (UTC+07:00); thời điểm truy vấn trước/sau trong JSON tương ứng (UTC; cộng7h để đối chiếu UI).
- Nhánh/HEAD: `feat/stabilization-navigation` / `e556efb26bc053382edc2e1c10de9619c04d2c7c`. Source/backend/frontend/schema trước–sau không đổi; JAR hash7354B86B142881238B869C724D418B1141460B43A7CC914FBF25C76866DCAC44.
- Môi trường: app127.0.0.1:15174 → backend18080 → Docker5434/learnclass_stab_20261207. Công cụ chẩn đoán chỉ đọc15176 phục vụ kết quả query trực tiếp; không phải tính năng LearnClass, không phải ảnh UI sản phẩm. Không đọc secret lên trang.
- Quyết định: người dùng giao hoàn tất phần còn lại bước1 bằng run-02 sau khi duyệt quy trình tự chuẩn bị môi trường/browser trong chat. Run-01 giữ nguyên lịch sử thiếu ảnh setup, không chốt hồi tố.
- Phạm vi: evidence/CURRENT/results/nhật ký và công cụ kiểm local ignored; giữ các sửa quy chuẩn local sẵn có. Không commit/push hoặc sửa bug.

## 1. Mục tiêu, yêu cầu và phạm vi

GATE-STAB-01-03, đối chứng TC-STAB-BASE-01; [test task](../../../../../docs/tests/stabilization/01-chuan-bi/stab-01-moi-truong.md), [spec §7.1–7.2](../../../../../docs/stabilization/spec.md). Expected: Build FE/packageBE thành công đúng source, server/proxy dùng đúng DB/cổng riêng, login account thử vào vùng riêng, giữ server người dùng.

## 2. Hiện trạng trước kiểm lại

Ứng dụng/DBtest đã chuẩn bị ở run-01, đang hoạt động; lượt này là kiểm lại, không cố dựng lại trạng thái chưa setup. Trước khi kiểm phần này, browser gọi endpoint chẩn đoán và nhận kết quả lệnh/query thật. [JSON trước](before-live-query.json), [ảnh trước](before-live-query.jpg). Không thay cấu hình hoặc DB, nên không có ảnh tuyên bố trước một thay đổi setup mới.

## 3. Thực hiện trong lượt này

Chụp /runtime trước/sau; đối chiếu bằng chứng build và hash; thực hiện login TA/S1 qua browser và trở lại TA. Không build lại hoặc restart không cần thiết khi cùng source/build đang chạy.

[Bằng chứng dùng lại build](build-reuse-proof.json), [packageBE gốc](../run-01/backend-package.txt), [buildFE gốc](../run-01/frontend-build.txt), [Teacher login](teacher-login.jpg), [Student login](student-login.jpg). API kiểm fixture ở step02 đọc đúng dữ liệu DBtest. Source hashes và metadata đều không chứa secret.

## 4. Kết quả sau và đối chiếu

Frontend200; backend và proxy401 lúc chưa login đúng expected. Browser đăng nhập Teacher và Student thật, vào Classes và đọc dữ liệu đúng vai trò. Tái sử dụng build/package thành công run-01 theo cùng HEAD, app source không đổi và JAR hash trùng; không chạy suite BE (package gốc skipTests).

[JSON sau](after-live-query.json), [ảnh sau](after-live-query.jpg). Hai ảnh cùng endpoint/công cụ và viewport; timestamp/phase khác vì hai lần đọc thật. JSON gốc giữ đủ nội dung nếu viewport ảnh không chứa hết dòng dài. Đây là bằng chứng trước/sau kiểm lại hiện trạng, không phải ảnh quá khứ trước bootstrap hoặc ảnh fix thành công. Công cụ chẩn đoán gọi lệnh/query khi request tới, không dựng màn hình từ kết quả giả hoặc ảnh log cũ.

## 5. Bảng test

| Mã | Expected | Actual | Kết quả / bằng chứng |
|---|---|---|---|
| GATE-STAB-01-03 | Build FE/packageBE thành công đúng source, server/proxy dùng đúng DB/cổng riêng, login account thử vào vùng riêng, giữ server người dùng. | Frontend200; backend và proxy401 lúc chưa login đúng expected. Browser đăng nhập Teacher và Student thật, vào Classes và đọc dữ liệu đúng vai trò. Tái sử dụng build/package thành công run-01 theo cùng HEAD, app source không đổi và JAR hash trùng; không chạy suite BE (package gốc skipTests). | Đạt; JSON/ảnh trước–sau và tài liệu liên kết tại mục2–4. |
| TC-STAB-BASE-01 (phần step) | Đúng bản/fixture/đường chạy/baseline theo phạm vi step | Đã kiểm như trên; chưa suy thành TC tính năng Đạt | Đạt phần step; toàn case chỉ chốt sau đủ4 GATE. |

Log kiểm: [test-results.txt](test-results.txt). Kết quả package/build cũ chỉ dùng lại khi chứng minh cùng source; không dùng PASS lịch sử để chứng nhận lỗi sản phẩm đã sửa.

## 6. Kết luận và tiếp tục

Step đủ kiểm và bằng chứng cho **lượt kiểm lại run-02**, GATE-STAB-01-03 Đạt. Tiến độ task sau mốc này: 3/4 GATE đã chốt. Báo cáo, evidence/results và CURRENT cập nhật cùng mốc; run-01 không bị ghi đè. Không có thay đổi app/schema hoặc phần PhầnB.

Giữ server app/DBtest và fixture để người dùng test tay. Công cụ chẩn đoán15176/PID4888 chỉ phục vụ lượt này, đã đối chiếu commandline rồi dừng cuối lượt; cổng15176 đã đóng. [Kiểm runtime/dọn cuối](../../run-02-final-runtime.json). Điều kiện dọn DB/file/PID được giữ như step02/run-01; không dọn tài nguyên người dùng. Next action: kiểm STAB-01.04 theo phạm vi bước1 đã giao.
