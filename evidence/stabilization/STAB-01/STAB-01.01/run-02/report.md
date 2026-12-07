# STAB-01.01 — Đối chiếu nguồn và tài nguyên đang chạy / run-02

- Người thực hiện: Codex. Hoàn tất: 2026-12-07 20:51 (UTC+07:00); thời điểm truy vấn trước/sau trong JSON tương ứng (UTC; cộng7h để đối chiếu UI).
- Nhánh/HEAD: `feat/stabilization-navigation` / `e556efb26bc053382edc2e1c10de9619c04d2c7c`. Source/backend/frontend/schema trước–sau không đổi; JAR hash7354B86B142881238B869C724D418B1141460B43A7CC914FBF25C76866DCAC44.
- Môi trường: app127.0.0.1:15174 → backend18080 → Docker5434/learnclass_stab_20261207. Công cụ chẩn đoán chỉ đọc15176 phục vụ kết quả query trực tiếp; không phải tính năng LearnClass, không phải ảnh UI sản phẩm. Không đọc secret lên trang.
- Quyết định: người dùng giao hoàn tất phần còn lại bước1 bằng run-02 sau khi duyệt quy trình tự chuẩn bị môi trường/browser trong chat. Run-01 giữ nguyên lịch sử thiếu ảnh setup, không chốt hồi tố.
- Phạm vi: evidence/CURRENT/results/nhật ký và công cụ kiểm local ignored; giữ các sửa quy chuẩn local sẵn có. Không commit/push hoặc sửa bug.

## 1. Mục tiêu, yêu cầu và phạm vi

GATE-STAB-01-01, đối chứng TC-STAB-BASE-01; [test task](../../../../../docs/tests/stabilization/01-chuan-bi/stab-01-moi-truong.md), [spec §7.1–7.2](../../../../../docs/stabilization/spec.md). Expected: Đúng branch/HEAD/binary/PID/cổng/DB; không thay nhánh/source, giữ tài nguyên người dùng.

## 2. Hiện trạng trước kiểm lại

Ứng dụng/DBtest đã chuẩn bị ở run-01, đang hoạt động; lượt này là kiểm lại, không cố dựng lại trạng thái chưa setup. Trước khi kiểm phần này, browser gọi endpoint chẩn đoán và nhận kết quả lệnh/query thật. [JSON trước](before-live-query.json), [ảnh trước](before-live-query.jpg). Không thay cấu hình hoặc DB, nên không có ảnh tuyên bố trước một thay đổi setup mới.

## 3. Thực hiện trong lượt này

Kiểm lại có ảnh trước/sau trên endpoint chẩn đoán chỉ đọc /identity. Đối chiếu initial-runtime.json và runtime cũ; không khởi động lại tiến trình đúng đang chạy.

[Cổng/PID quan sát đầu lượt](initial-runtime.json). Windows process bảo vệ không trả executable/commandline cho PID7788; không tăng quyền để đọc, giữ theo PID/tên postgres.exe và listener5432.

## 4. Kết quả sau và đối chiếu

HEAD e556efb trên feat/stabilization-navigation; source app không đổi; JAR SHA256 trùng run-01. Java PID34340/18080, Node PID34000/15174; Docker5434 healthy, volume cũ giữ nguyên; Windows PostgreSQL5432/PID7788 giữ. Dev DB trước/sau cùng 2user/1class/0 các bảng được đếm khác.

[JSON sau](after-live-query.json), [ảnh sau](after-live-query.jpg). Hai ảnh cùng endpoint/công cụ và viewport; timestamp/phase khác vì hai lần đọc thật. JSON gốc giữ đủ nội dung nếu viewport ảnh không chứa hết dòng dài. Đây là bằng chứng trước/sau kiểm lại hiện trạng, không phải ảnh quá khứ trước bootstrap hoặc ảnh fix thành công. Công cụ chẩn đoán gọi lệnh/query khi request tới, không dựng màn hình từ kết quả giả hoặc ảnh log cũ.

## 5. Bảng test

| Mã | Expected | Actual | Kết quả / bằng chứng |
|---|---|---|---|
| GATE-STAB-01-01 | Đúng branch/HEAD/binary/PID/cổng/DB; không thay nhánh/source, giữ tài nguyên người dùng. | HEAD e556efb trên feat/stabilization-navigation; source app không đổi; JAR SHA256 trùng run-01. Java PID34340/18080, Node PID34000/15174; Docker5434 healthy, volume cũ giữ nguyên; Windows PostgreSQL5432/PID7788 giữ. Dev DB trước/sau cùng 2user/1class/0 các bảng được đếm khác. | Đạt; JSON/ảnh trước–sau và tài liệu liên kết tại mục2–4. |
| TC-STAB-BASE-01 (phần step) | Đúng bản/fixture/đường chạy/baseline theo phạm vi step | Đã kiểm như trên; chưa suy thành TC tính năng Đạt | Đạt phần step; toàn case chỉ chốt sau đủ4 GATE. |

Log kiểm: [test-results.txt](test-results.txt). Kết quả package/build cũ chỉ dùng lại khi chứng minh cùng source; không dùng PASS lịch sử để chứng nhận lỗi sản phẩm đã sửa.

## 6. Kết luận và tiếp tục

Step đủ kiểm và bằng chứng cho **lượt kiểm lại run-02**, GATE-STAB-01-01 Đạt. Tiến độ task sau mốc này: 1/4 GATE đã chốt. Báo cáo, evidence/results và CURRENT cập nhật cùng mốc; run-01 không bị ghi đè. Không có thay đổi app/schema hoặc phần PhầnB.

Giữ server app/DBtest và fixture để người dùng test tay. Công cụ chẩn đoán15176/PID4888 chỉ phục vụ lượt này, đã đối chiếu commandline rồi dừng cuối lượt; cổng15176 đã đóng. [Kiểm runtime/dọn cuối](../../run-02-final-runtime.json). Điều kiện dọn DB/file/PID được giữ như step02/run-01; không dọn tài nguyên người dùng. Next action: kiểm STAB-01.02 theo phạm vi bước1 đã giao.
