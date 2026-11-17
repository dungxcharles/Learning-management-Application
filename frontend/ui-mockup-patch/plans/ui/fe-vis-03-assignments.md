# FE-VIS-03 — Assignment: soạn, Student, chấm bài (mockup 03, 04, 06)

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.7; `03-assignment-create-teacher.png`, `04-assignment-student.png`, `06-grading-teacher.png`; [Spec](../../Spec.md) AS-01..10, §9.4.
- **Cần trước:** [FE-VIS-02](fe-vis-02-classes-documents.md)
- **Đầu ra:** Ba màn hình Assignment đúng bố cục mockup, giữ nguyên quy tắc nghiệp vụ.

**Quy tắc chung của nhóm VIS:** thay đổi giao diện thuần túy. **Không** đổi `src/services`, route, quy tắc nghiệp vụ, chuỗi chữ (trừ chỗ ghi rõ); **không** sửa giá trị màu trong `tokens.css`, không dùng màu tím của ảnh; không icon (dùng ô ảnh), không thêm dependency.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-VIS-03.01` | `AssignmentsTab` danh sách: hàng-thẻ + `StatusBadge`; Teacher có nút **Create assignment** | Badge có chữ + màu. |
| `FE-VIS-03.02` | Form soạn (Teacher) theo ảnh 03: `PageHeader` `New assignment`; nhãn ở cột trái, ô nhập bên phải; **Deadline** gồm ô ngày và ô giờ (slot `ui-calendar`, `ui-clock`); **Attachment** là `FileChip` có nút bỏ; chân form: **Cancel** (viền) và **Create assignment** (nút chính) canh phải | Khớp ảnh 03; khóa sửa AS-09 giữ nguyên. |
| `FE-VIS-03.03` | Màn Student theo ảnh 04: một thẻ gồm tiêu đề + `StatusBadge` góc phải, dòng Deadline (slot `ui-calendar`), Instructions, Attachment (`FileChip` + Download), khối **Submit your work** (ô chọn file slot `ui-attach` kèm chữ `Supported formats: PDF, DOCX. Maximum size 10 MB.` + nút **Submit**); khi `Graded` hiện điểm và Feedback | Giới hạn là 10 MB, không phải 20 MB. |
| `FE-VIS-03.04` | Màn chấm bài theo ảnh 06 (`AssignmentGradingView`): `PageHeader` `Submissions: <title>`; bảng Student, File (`FileChip` + Download), Submitted at, Score (ô nhập) kèm Feedback; nút lưu canh phải dưới bảng; khóa trước Deadline giữ nguyên | Không đổi logic chấm điểm. |

## Điều kiện hoàn tất

Ảnh 03, 04, 06 đạt về bố cục, không đổi hành vi, bảng màu không đổi, build đạt. Chạy các TC ở [docs/tests/ui/fe-vis-03.md](../../docs/tests/ui/fe-vis-03.md), kiểm ở 1280px và 768px, cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md) (kèm ảnh chụp màn hình để đối chiếu mockup nếu có thể).
