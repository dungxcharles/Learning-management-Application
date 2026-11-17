# FE-VIS-02 — Danh sách lớp, khung lớp, Documents, Members (mockup 01, 02)

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.7; `docs/mockups/01-class-list.png`, `02-documents.png`; [Spec](../../Spec.md) CL-01..06, DOC-01..05.
- **Cần trước:** [FE-VIS-01](fe-vis-01-app-shell.md)
- **Đầu ra:** `/classes`, khung lớp, tab Documents và Members đúng bố cục mockup, màu hiện tại.

**Quy tắc chung của nhóm VIS:** thay đổi giao diện thuần túy. **Không** đổi `src/services`, route, quy tắc nghiệp vụ, chuỗi chữ (trừ chỗ ghi rõ); **không** sửa giá trị màu trong `tokens.css`, không dùng màu tím của ảnh; không icon (dùng ô ảnh), không thêm dependency.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-VIS-02.01` | `ClassListPage`: `PageHeader` tiêu đề `My classes`, nút **Create class** (Teacher) hoặc **Join class** (Student) ở góc phải; mỗi lớp là một hàng-thẻ bo góc: ô chữ cái đầu bằng CSS, tên lớp, dòng phụ (số học sinh hoặc tên Teacher) | Khớp bố cục `01-class-list.png`; Empty/Loading giữ nguyên. |
| `FE-VIS-02.02` | `ClassDetailPage`: `PageHeader` có nút quay lại và tên lớp, `TabStrip` Documents / Quizzes / Assignments (+ Members / Progress cho Teacher); Join Code và nút Copy nằm trong một thẻ nhỏ dưới header (Teacher) | Không có tab Bảng tin. |
| `FE-VIS-02.03` | `DocumentsTab`: nút **Upload document** góc phải (Teacher); bảng trong thẻ bo góc, cột Name (`FileChip` + tiêu đề), Date posted, Size, thao tác (**Download** cho mọi người; menu `ui-more` với Edit, Replace file, Delete cho Teacher) | Khớp bố cục `02-documents.png`; chức năng DOC-01..05 giữ nguyên. |
| `FE-VIS-02.04` | `MembersTab` dùng cùng kiểu bảng (không có mockup) | Cùng kiểu bảng với Documents. |

## Điều kiện hoàn tất

Hai ảnh 01, 02 và Members đạt về bố cục, không đổi hành vi, bảng màu không đổi, build đạt. Chạy các TC ở [docs/tests/ui/fe-vis-02.md](../../docs/tests/ui/fe-vis-02.md), kiểm ở 1280px và 768px, cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md) (kèm ảnh chụp màn hình để đối chiếu mockup nếu có thể).
