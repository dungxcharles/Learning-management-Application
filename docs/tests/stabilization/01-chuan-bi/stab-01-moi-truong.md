# Test STAB-01 — Xác minh bản chạy và tái hiện lỗi

[Plan và các step](../../../../plans/stabilization/01-chuan-bi/stab-01-moi-truong.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

**Ranh giới:** Gate này xác nhận setup và báo cáo hiện trạng, không đòi ứng dụng hết lỗi trước khi bắt đầu sửa.

## GATE-STAB-01-01 — Đúng nguồn và tài nguyên

- **Đối chứng:** TC-STAB-BASE-01.
- **Cách kiểm:** Ghi branch/HEAD/diff, đường dẫn binary, PID/command line, cổng và DB thật; đối chiếu CURRENT lịch sử.
- **Mong đợi để Đạt:** Không suy PID/cổng cũ còn đúng; nhận diện được tài nguyên người dùng phải giữ. Không đổi nhánh hoặc ghi đè local ngoài phạm vi.

## GATE-STAB-01-02 — Fixture thử độc lập

- **Đối chứng:** TC-STAB-BASE-01.
- **Cách kiểm:** Tạo DB UTF-8 riêng; Teacher A/B, Student S1/S2/S3 và Snew, lớp rỗng/đủ dữ liệu, tên dài, Draft/Published, score null/0/8; ghi ID fixture.
- **Mong đợi để Đạt:** Không dùng/reset DB người dùng; fixture phân biệt được chủ lớp/ngoài lớp, trước/sau hạn và phiên bản file. Có kế hoạch dọn đúng ID, không ghi secret.

## GATE-STAB-01-03 — Build và đường chạy thật

- **Đối chứng:** TC-STAB-BASE-01.
- **Cách kiểm:** Build frontend và package backend bằng công cụ đã xác minh; chạy thử ở cổng riêng; gọi API trực tiếp/qua proxy và đăng nhập account thử.
- **Mong đợi để Đạt:** Build thành công, proxy và API dùng đúng source/DB; login hợp lệ vào được vùng riêng; server đang dùng được giữ nguyên.

## GATE-STAB-01-04 — Bảng lỗi nền

- **Đối chứng:** TC-STAB-BASE-01.
- **Cách kiểm:** Thử B01/B02/B03/B04/B05/B06/B08/B11/B12/B13; ghi tái hiện/không tái hiện/chưa kiểm cùng điều kiện và ảnh/log. Khảo sát NAV/Notifications hiện tại.
- **Mong đợi để Đạt:** Có kết quả hiện trạng từng mục; lỗi đã biết được quan sát ở bước baseline không được tính là TC sản phẩm Đạt. Nếu không tái hiện, không sửa đoán; nêu dữ liệu và xin ý kiến ở task sửa.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
