# Test STAB-00 — Chuẩn bị spec, plan và test

[Plan và các step](../../../plans/stabilization/stab-00-chuan-bi-tai-lieu.md) · [Spec nguồn](../../stabilization/spec.md) · [43 TC gốc](cases.md) · [Kết quả thực tế](results.md)

**Tập bắt buộc:** 5 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

**Ranh giới:** Đây là gate tài liệu. Đạt STAB-00 không chứng minh bất kỳ AC ứng dụng đã đạt.

## GATE-STAB-00-01 — Phạm vi và truy vết

- **Đối chứng:** 20 AC; 43 TC-STAB trong cases.md.
- **Cách kiểm:** So Phần A/B với ma trận AC, danh sách TC và task. So hash spec/Word/cases trước-sau.
- **Mong đợi để Đạt:** Đủ đúng 20 AC active và 43 TC duy nhất; B07/B09/B10 chỉ là để sau; không sửa spec đã duyệt khi tổ chức plan.

## GATE-STAB-00-02 — Mỗi task và step có test

- **Đối chứng:** STAB-00..12.
- **Cách kiểm:** Mở 13 file task và 13 file test tương ứng; kiểm mã GATE từng step, đích link, mục lục, ma trận task và liên kết tới quy chuẩn/mẫu report.md.
- **Mong đợi để Đạt:** Có đúng 7 chặng; mỗi task có ít nhất một phép kiểm bắt buộc, mọi step dẫn tới phép kiểm tồn tại; mọi TC sản phẩm có task kiểm đầy đủ. Mọi task/test đều có điều kiện ảnh trước–sau, báo cáo, log và CURRENT theo cùng quy chuẩn.

## GATE-STAB-00-03 — Phụ thuộc và dừng hỏi

- **Đối chứng:** Spec §7.2; yêu cầu người dùng.
- **Cách kiểm:** Đọc tuần tự 01..12 và thử tình huống test lỗi/thiếu môi trường/mâu thuẫn/khó khăn; rà task 06/07/10/11 có chia lớp.
- **Mong đợi để Đạt:** Không vòng phụ thuộc; scope từng gate rõ; ghi Không đạt/Chưa chạy rồi hỏi và chờ trả lời; không tự bỏ test hoặc chốt AC tích hợp ở gate thành phần.

## GATE-STAB-00-04 — Chỉ thay tài liệu

- **Đối chứng:** Phạm vi phiên STAB-00.
- **Cách kiểm:** git diff --check; kiểm các file viết mới, status, diff backend/frontend/schema; đối chiếu file local có sẵn.
- **Mong đợi để Đạt:** Định dạng và link hợp lệ; không sửa source/runtime/DB, không mất thay đổi trước phiên, không commit/push ngoài yêu cầu.

## GATE-STAB-00-05 — Tiếp tục sau bàn giao

- **Đối chứng:** AGENTS.md; TEAMWORK.md.
- **Cách kiểm:** Từ CURRENT tìm việc được giao, plan/test và evidence; từ task tìm spec, điều kiện hoàn tất, mẫu báo cáo và các mốc cập nhật CURRENT; rà quy tắc giữ run cũ và dừng khi thiếu ảnh.
- **Mong đợi để Đạt:** CURRENT có một Next action và evidence mới; phân biệt tài liệu Đạt với mọi test sản phẩm Chưa chạy; mẫu đủ sáu phần, ảnh/log gắn đúng điều kiện/source, không tạo bằng chứng hồi tố. Khi được giao code bắt đầu STAB-01.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](results.md); bằng chứng chi tiết ở [evidence](../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
