# STAB-01.02 — Kiểm lại DB và fixture thử hiện có / run-02

- Người thực hiện: Codex. Hoàn tất: 2026-12-07 20:54 (UTC+07:00); thời điểm truy vấn trước/sau trong JSON tương ứng (UTC; cộng7h để đối chiếu UI).
- Nhánh/HEAD: `feat/stabilization-navigation` / `e556efb26bc053382edc2e1c10de9619c04d2c7c`. Source/backend/frontend/schema trước–sau không đổi; JAR hash7354B86B142881238B869C724D418B1141460B43A7CC914FBF25C76866DCAC44.
- Môi trường: app127.0.0.1:15174 → backend18080 → Docker5434/learnclass_stab_20261207. Công cụ chẩn đoán chỉ đọc15176 phục vụ kết quả query trực tiếp; không phải tính năng LearnClass, không phải ảnh UI sản phẩm. Không đọc secret lên trang.
- Quyết định: người dùng giao hoàn tất phần còn lại bước1 bằng run-02 sau khi duyệt quy trình tự chuẩn bị môi trường/browser trong chat. Run-01 giữ nguyên lịch sử thiếu ảnh setup, không chốt hồi tố.
- Phạm vi: evidence/CURRENT/results/nhật ký và công cụ kiểm local ignored; giữ các sửa quy chuẩn local sẵn có. Không commit/push hoặc sửa bug.

## 1. Mục tiêu, yêu cầu và phạm vi

GATE-STAB-01-02, đối chứng TC-STAB-BASE-01; [test task](../../../../../docs/tests/stabilization/01-chuan-bi/stab-01-moi-truong.md), [spec §7.1–7.2](../../../../../docs/stabilization/spec.md). Expected: DB thử UTF8 riêng, fixture đủ vai trò/lớp/trạng thái/thời gian/tên dài/score null0/8; ID và kế hoạch dọn rõ, không reset DB người dùng.

## 2. Hiện trạng trước kiểm lại

Ứng dụng/DBtest đã chuẩn bị ở run-01, đang hoạt động; lượt này là kiểm lại, không cố dựng lại trạng thái chưa setup. Trước khi kiểm phần này, browser gọi endpoint chẩn đoán và nhận kết quả lệnh/query thật. [JSON trước](before-live-query.json), [ảnh trước](before-live-query.jpg). Không thay cấu hình hoặc DB, nên không có ảnh tuyên bố trước một thay đổi setup mới.

## 3. Thực hiện trong lượt này

Chụp /fixtures trước; chạy lại helper kiểm quyền/trạng thái/file; chụp /fixtures sau. Giữ DB đã tạo ở run-01 thay vì tạo lại, có log tạo/ID gốc và truy vấn hiện tại đối chiếu.

[Kết quả28 API](verification.json), [helper kiểm đã loại đường dẫn secret trong output](verify.py), [ID seed gốc](../run-01/fixtures-public.json), [mốc cuối run-01](../run-01/fixture-final-state.txt). Snapshot seed gốc là lúc tạo, không thay snapshot deadline/score cuối. Cleanup: chỉ DB learnclass_stab_20261207, user1..6/class1..4/document1/quiz1..2/assignment1..3/submission1..3; đối chiếu UUID trong DB trước dọn logs/stab-01-20261207/uploads. Không dọn lúc giữ bản test tay.

## 4. Kết quả sau và đối chiếu

DB learnclass_stab_20261207 UTF8/11 bảng; 6 user,4 class,1Document,2Quiz,3Assignment,3Submission,0Attempt; tên lớp150 ký tự, file dài hợp lệ, score0/8/null. 28/28 request khớp status; kiểm membership/quyền, tải bytes đúng và mốc nộp/hạn/chấm hợp lệ. Không seed/reset hoặc sửa fixture trong lượt này.

[JSON sau](after-live-query.json), [ảnh sau](after-live-query.jpg). Hai ảnh cùng endpoint/công cụ và viewport; timestamp/phase khác vì hai lần đọc thật. JSON gốc giữ đủ nội dung nếu viewport ảnh không chứa hết dòng dài. Đây là bằng chứng trước/sau kiểm lại hiện trạng, không phải ảnh quá khứ trước bootstrap hoặc ảnh fix thành công. Công cụ chẩn đoán gọi lệnh/query khi request tới, không dựng màn hình từ kết quả giả hoặc ảnh log cũ.

## 5. Bảng test

| Mã | Expected | Actual | Kết quả / bằng chứng |
|---|---|---|---|
| GATE-STAB-01-02 | DB thử UTF8 riêng, fixture đủ vai trò/lớp/trạng thái/thời gian/tên dài/score null0/8; ID và kế hoạch dọn rõ, không reset DB người dùng. | DB learnclass_stab_20261207 UTF8/11 bảng; 6 user,4 class,1Document,2Quiz,3Assignment,3Submission,0Attempt; tên lớp150 ký tự, file dài hợp lệ, score0/8/null. 28/28 request khớp status; kiểm membership/quyền, tải bytes đúng và mốc nộp/hạn/chấm hợp lệ. Không seed/reset hoặc sửa fixture trong lượt này. | Đạt; JSON/ảnh trước–sau và tài liệu liên kết tại mục2–4. |
| TC-STAB-BASE-01 (phần step) | Đúng bản/fixture/đường chạy/baseline theo phạm vi step | Đã kiểm như trên; chưa suy thành TC tính năng Đạt | Đạt phần step; toàn case chỉ chốt sau đủ4 GATE. |

Log kiểm: [test-results.txt](test-results.txt). Kết quả package/build cũ chỉ dùng lại khi chứng minh cùng source; không dùng PASS lịch sử để chứng nhận lỗi sản phẩm đã sửa.

## 6. Kết luận và tiếp tục

Step đủ kiểm và bằng chứng cho **lượt kiểm lại run-02**, GATE-STAB-01-02 Đạt. Tiến độ task sau mốc này: 2/4 GATE đã chốt. Báo cáo, evidence/results và CURRENT cập nhật cùng mốc; run-01 không bị ghi đè. Không có thay đổi app/schema hoặc phần PhầnB.

Giữ server app/DBtest và fixture để người dùng test tay. Công cụ chẩn đoán15176/PID4888 chỉ phục vụ lượt này, đã đối chiếu commandline rồi dừng cuối lượt; cổng15176 đã đóng. [Kiểm runtime/dọn cuối](../../run-02-final-runtime.json). Điều kiện dọn DB/file/PID được giữ như step02/run-01; không dọn tài nguyên người dùng. Next action: kiểm STAB-01.03 theo phạm vi bước1 đã giao.
