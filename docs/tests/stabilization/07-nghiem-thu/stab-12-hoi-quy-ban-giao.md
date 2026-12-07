# Test STAB-12 — Nghiệm thu toàn đợt và bàn giao

[Plan và các step](../../../../plans/stabilization/07-nghiem-thu/stab-12-hoi-quy-ban-giao.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 6 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

**Ranh giới:** Chỉ STAB-12 mới chốt cả đợt. Nếu một TC/biến thể hoặc gate còn Không đạt/Chưa chạy thì đợt chưa đạt, dù các task trước đã đạt.

## GATE-STAB-12-01 — 43 TC trên bản cuối

- **Đối chứng:** Toàn bộ 43 TC-STAB trong cases.md.
- **Cách kiểm:** Lập bảng từng TC/biến thể, chạy trên bản tích hợp cuối với source/build/DB/fixture ghi rõ; kiểm cả DATA-02 sản xuất và NAV-01/04 trọn trang.
- **Mong đợi để Đạt:** Đủ 43 TC thực sự đạt; không dùng gate shell/schema hoặc kết quả lịch sử thay test tích hợp; test thiếu điều kiện giữ Chưa chạy và task không qua.

## GATE-STAB-12-02 — Suite và build

- **Đối chứng:** NFR-STAB-01..04; hồi quy baseline liên quan.
- **Cách kiểm:** Backend full suite với DB test riêng; frontend test:documents, test:quiz, test:progress và test mới đã thêm, npm run build; git diff --check. Chốt danh sách/lệnh trước chạy.
- **Mong đợi để Đạt:** Tất cả suite/test mới/build/diff đạt; không failures/errors/skipped bắt buộc; không hai suite cùng ghi một DB. Log không chứa secret.

## GATE-STAB-12-03 — Browser nghiệm thu

- **Đối chứng:** UI-01..09; NAV-01..04; GLOBAL-01..05; STREAM-01..04; NOTI-01..13.
- **Cách kiểm:** Browser Teacher/Student/ngoài quyền ở 768/1105/1920, keyboard/mouse, tên dài, F5, logout/login, mạng chậm/lỗi/Retry, routes trực tiếp và trong lớp.
- **Mong đợi để Đạt:** UI và dữ liệu đúng spec; không dùng unit test thay chứng cứ click/focus/overflow. Không lộ dữ liệu khi đổi account/filter/lớp; score 0 khác null.

## GATE-STAB-12-04 — 20 AC và phạm vi

- **Đối chứng:** 20 AC Phần A; ba AC rút khỏi đợt ở Phần B.
- **Cách kiểm:** Đối chiếu từng AC→TC→log/ảnh; rà diff tính năng, quyền/API/ERD và kết quả nhận được.
- **Mong đợi để Đạt:** Đủ 20 AC đạt, đủ biến thể; B07/B09/B10 chỉ ghi rút khỏi đợt, không tính PASS sửa lỗi; không tuyên bố hoàn tất LP/QA tải/REL hoặc backlog G.

## GATE-STAB-12-05 — Dọn môi trường thử

- **Đối chứng:** TC-STAB-BASE-01; Spec §7.2.
- **Cách kiểm:** Theo danh sách ID fixture/PID/cổng/file đã ghi ở STAB-01: dọn từng mục, đối chiếu trước-sau tài nguyên test và tài nguyên có sẵn.
- **Mong đợi để Đạt:** Chỉ tài nguyên thử có nhận diện được dọn; dữ liệu/server người dùng còn nguyên; không xóa theo suy đoán PID cũ hoặc quét rộng.

## GATE-STAB-12-06 — Bàn giao review

- **Đối chứng:** AGENTS.md; TEAMWORK.md; quy tắc thực hiện STAB.
- **Cách kiểm:** Review diff cuối, cập nhật UI index/API/ERD nếu thay liên quan; ghi kết quả, giới hạn, log và một Next action; người phụ trách review/merge theo quy trình.
- **Mong đợi để Đạt:** Bằng chứng đủ để review và tiếp tục, mọi gate bắt buộc đạt; CURRENT/results không ghi PASS giả; không tự commit/push/merge ngoài phạm vi được giao.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
