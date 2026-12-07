# Test STAB-06 — Thiết kế hợp đồng và thử migration

[Plan và các step](../../../../plans/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

**Ranh giới:** STAB-06 chỉ nghiệm thu thiết kế và dữ liệu/harness. DATA-02 còn phần luồng nghiệp vụ ở STAB-10/12; không ghi TC đó đạt toàn bộ chỉ từ gate này.

## GATE-STAB-06-01 — Hợp đồng nguồn và Publish

- **Đối chứng:** TC-STAB-DATA-01; AC-STAB-08; AC-AS-GLOBAL-01; AC-STAB-11.
- **Cách kiểm:** Đọc API/ERD và nguồn hiện hành; lập đối chiếu trường/quyền/route/time; chốt phương án đọc nhiều lớp và sort ổn định.
- **Mong đợi để Đạt:** Có publishedAt nullable cho legacy, giờ Publish mới lấy server, fallback Created không lấy Deadline; DTO đủ cho global/Stream; không lọc quyền chỉ ở client.

## GATE-STAB-06-02 — Hợp đồng Notifications

- **Đối chứng:** TC-STAB-DATA-02 — thiết kế; AC-NOTI-01..06.
- **Cách kiểm:** Rà identity sự kiện, uniqueness event/recipient, target guard, readAt, activation cutoff bền vững, rollback/replay và grade null→0→8→0. Lưu quyết định của người phụ trách cho hợp đồng dùng chung.
- **Mong đợi để Đạt:** Đặc tả API/ERD khớp AC; feedback-only/cùng điểm không event; không Teacher events/backfill. Quyết định còn mở phải được hỏi và chốt, không tự điền để chạy migration.

## GATE-STAB-06-03 — Migration sạch và legacy

- **Đối chứng:** TC-STAB-DATA-01 — chạy DB.
- **Cách kiểm:** Tạo DB UTF-8 sạch và fixture legacy riêng; ghi số bản ghi/quan hệ/file, áp dụng schema/migration, khởi động ORM validate và đọc lại.
- **Mong đợi để Đạt:** Cả hai đường thành công; không mất dữ liệu/quan hệ/file, không gán Deadline thành Publish; không thay schema DB người dùng.

## GATE-STAB-06-04 — Ràng buộc dữ liệu và khả năng bàn giao

- **Đối chứng:** TC-STAB-DATA-02 — harness dữ liệu.
- **Cách kiểm:** Dùng transaction DB thật với fixture event/recipient: rollback, insert lặp identity, hai event khác nhau cùng timestamp/score, lưu readAt và restart cấu hình/cutoff; ghi kiểm thiết kế cho authorization.
- **Mong đợi để Đạt:** Rollback không để row thử; trùng một event/recipient bị ngăn, hai event độc lập giữ được; cutoff/readAt tồn tại sau restart. Đây là kiểm schema/harness, chưa chứng minh producer hay endpoint; DATA-02 trọn luồng phải chạy lại ở STAB-10/12.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
