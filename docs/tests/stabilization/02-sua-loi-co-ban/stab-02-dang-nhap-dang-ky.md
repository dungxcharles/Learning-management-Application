# Test STAB-02 — Sửa Login/Register và xử lý phiên

[Plan và các step](../../../../plans/stabilization/02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

## GATE-STAB-02-01 — Login lỗi và thử lại

- **Đối chứng:** TC-STAB-AUTH-01; TC-STAB-AUTH-02; TC-STAB-AUTH-03.
- **Cách kiểm:** Browser với account thật: sai password, username không tồn tại, sau đó sửa credentials hợp lệ. Quan sát request, URL, form và loading.
- **Mong đợi để Đạt:** Hai lỗi trả 401 AUTH_INVALID và cùng lỗi chung tiếng Anh, giữ username, không reload/redirect mất lỗi; lần đúng đăng nhập vào Classes, hết lỗi cũ.

## GATE-STAB-02-02 — 401 phiên và 403

- **Đối chứng:** TC-STAB-AUTH-04.
- **Cách kiểm:** Từ vùng riêng làm JWT hết hạn/vô hiệu rồi gọi API; độc lập dùng account thử ngoài quyền tạo 403.
- **Mong đợi để Đạt:** 401 phiên xóa session/private cache và về Login; 403 báo không quyền, giữ phiên; không nhầm với lỗi credentials.

## GATE-STAB-02-03 — Register trùng và validation

- **Đối chứng:** TC-STAB-AUTH-05.
- **Cách kiểm:** Register username đã có và biến thể hoa/thường; đọc số User trước-sau; thử trống/password mismatch.
- **Mong đợi để Đạt:** 400 theo hợp đồng; lỗi tiếng Anh tại Username, giữ trường hợp lệ; không thêm User trùng và validation còn đúng.

## GATE-STAB-02-04 — Hồi quy auth

- **Đối chứng:** AUTH-01..05; TC-FE-AUTH-01-01/03; TC-AU-02-01/02.
- **Cách kiểm:** Bổ sung/chạy test xử lý lỗi có ý nghĩa bằng công cụ sẵn có, npm run build; browser kiểm login/logout/login và Profile trên account thử. Nếu sửa backend chạy test auth liên quan.
- **Mong đợi để Đạt:** Tất cả phép kiểm được chọn trước sửa và các biến thể AUTH đều đạt, có log build/test/browser; không đánh đồng unit test với quan sát lỗi trên UI.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
