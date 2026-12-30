# Plan UI prototype — danh mục

> **Trạng thái (29/12/2026):** bộ plan đã làm xong ở giai đoạn prototype và giữ để truy vết. Sản phẩm nay gọi Backend thật. Case `FE-WEL-02`, `FE-WEL-04` bị thay thế; `FE-D-01`, `FE-D-07` hết hiệu lực. Welcome v2, linh vật và hiệu ứng con trỏ được port từ nhánh `UI-prototype_01` mà không có plan riêng ở đây: đặc tả ở [ui-spec](../../docs/ui-spec.md) §4.7, §4.8, §6.1, kịch bản ở [docs/tests/ui](../../docs/tests/ui/README.md).

Nguồn: [docs/ui-spec.md](../../docs/ui-spec.md) và bộ đặc tả Frontend 6 bước SDD [docs/frontend/README.md](../../docs/frontend/README.md) (`v1.0` `14/11/2026`). Bộ plan này dựng **prototype frontend bấm được bằng mock data**, không backend. Làm theo thứ tự bảng dưới; case sau cần case trước (cột Cần trước trong từng file).

## Quy tắc cho model khi làm một case

1. Đọc `CURRENT.md`, mở đúng file plan, đọc mục tương ứng trong `docs/ui-spec.md` và các TC trong `docs/tests/ui/`.
2. Mọi chữ hiển thị là tiếng Anh lấy từ `src/constants/strings.js`. **Không icon** (dùng `AssetImage`). Không thêm dependency. Chỉ import dữ liệu qua `src/services`.
3. Làm từng step, kiểm theo cột Kết quả để review, chỉ đánh dấu đạt khi có kết quả thật.
4. Dừng và hỏi nếu spec mâu thuẫn Spec.md hoặc cần quyết định chưa chốt.
5. Cuối phiên: cập nhật `docs/ui-index.md` (file + tên export), thêm mục vào `evidence/ui.md`, cập nhật `CURRENT.md`.

## Thứ tự thực hiện

| Nhóm | Case | Nội dung | Test |
|---|---|---|---|
| Nền tảng | [FE-SET-01](fe-set-01-foundation.md) | Nền tảng frontend dùng chung | [FE-SET-01](../../docs/tests/ui/fe-set-01.md) |
| Welcome | [FE-WEL-01](fe-wel-01-navbar-hero.md) | Welcome: Navbar và Hero | [FE-WEL-01](../../docs/tests/ui/fe-wel-01.md) |
| Welcome | [FE-WEL-02](fe-wel-02-feature-switcher.md) | Welcome: Feature switcher và gạch chân vẽ ra | [FE-WEL-02](../../docs/tests/ui/fe-wel-02.md) |
| Welcome | [FE-WEL-03](fe-wel-03-panels.md) | Welcome: Panel lợi ích và panel tính năng | [FE-WEL-03](../../docs/tests/ui/fe-wel-03.md) |
| Welcome | [FE-WEL-04](fe-wel-04-use-cases.md) | Welcome: Ứng dụng của app (use cases) | [FE-WEL-04](../../docs/tests/ui/fe-wel-04.md) |
| Welcome | [FE-WEL-05](fe-wel-05-faq.md) | Welcome: FAQ dạng accordion | [FE-WEL-05](../../docs/tests/ui/fe-wel-05.md) |
| Welcome | [FE-WEL-07](fe-wel-07-testimonials.md) | Welcome: Lời chứng thực (marquee hai hàng ngược chiều), làm trước FE-WEL-06 | [FE-WEL-07](../../docs/tests/ui/fe-wel-07.md) |
| Welcome | [FE-WEL-06](fe-wel-06-footer-assembly.md) | Welcome: Footer và ráp trang | [FE-WEL-06](../../docs/tests/ui/fe-wel-06.md) |
| Tài khoản | [FE-AUTH-01](fe-auth-01-auth-profile.md) | Đăng nhập, đăng ký, demo, hồ sơ, đổi mật khẩu | [FE-AUTH-01](../../docs/tests/ui/fe-auth-01.md) |
| Lớp và tài liệu | [FE-CLS-01](fe-cls-01-classes.md) | Lớp học: danh sách, khung lớp, thành viên, rời/xóa | [FE-CLS-01](../../docs/tests/ui/fe-cls-01.md) |
| Lớp và tài liệu | [FE-DOC-01](fe-doc-01-documents.md) | Tài liệu lớp học | [FE-DOC-01](../../docs/tests/ui/fe-doc-01.md) |
| Quiz | [FE-QZ-01](fe-qz-01-quiz-teacher.md) | Quiz (Teacher): danh sách, soạn, giao, khóa sửa | [FE-QZ-01](../../docs/tests/ui/fe-qz-01.md) |
| Quiz | [FE-QZ-02](fe-qz-02-quiz-student.md) | Quiz (Student): danh sách và làm bài | [FE-QZ-02](../../docs/tests/ui/fe-qz-02.md) |
| Quiz | [FE-QZ-03](fe-qz-03-quiz-results.md) | Kết quả Quiz | [FE-QZ-03](../../docs/tests/ui/fe-qz-03.md) |
| Assignment | [FE-AS-01](fe-as-01-assignment-teacher.md) | Assignment (Teacher): danh sách, soạn, giao, khóa sửa, xóa | [FE-AS-01](../../docs/tests/ui/fe-as-01.md) |
| Assignment | [FE-AS-02](fe-as-02-assignment-grading.md) | Assignment (Teacher): danh sách bài nộp và chấm điểm | [FE-AS-02](../../docs/tests/ui/fe-as-02.md) |
| Assignment | [FE-AS-03](fe-as-03-assignment-student.md) | Assignment (Student): xem, nộp, thay file, xem điểm | [FE-AS-03](../../docs/tests/ui/fe-as-03.md) |
| Tiến độ và hệ thống | [FE-PRG-01](fe-prg-01-progress.md) | Tiến độ học tập (Teacher) | [FE-PRG-01](../../docs/tests/ui/fe-prg-01.md) |
| Tiến độ và hệ thống | [FE-SYS-01](fe-sys-01-system-states.md) | Trạng thái hệ thống, trang 403/404, bảng demo-states | [FE-SYS-01](../../docs/tests/ui/fe-sys-01.md) |
| Bám mockup | [FE-VIS-01](fe-vis-01-app-shell.md) | Khung ứng dụng: sidebar, topbar, thành phần dùng chung | [FE-VIS-01](../../docs/tests/ui/fe-vis-01.md) |
| Bám mockup | [FE-VIS-02](fe-vis-02-classes-documents.md) | Danh sách lớp, khung lớp, Documents, Members | [FE-VIS-02](../../docs/tests/ui/fe-vis-02.md) |
| Bám mockup | [FE-VIS-03](fe-vis-03-assignments.md) | Assignment: soạn, Student, chấm bài | [FE-VIS-03](../../docs/tests/ui/fe-vis-03.md) |
| Bám mockup | [FE-VIS-04](fe-vis-04-quiz-progress.md) | Quiz làm bài, kết quả, Progress | [FE-VIS-04](../../docs/tests/ui/fe-vis-04.md) |
| Nghiệm thu | [FE-QA-01](fe-qa-01-walkthrough.md) | Chạy thử xuyên suốt và hoàn thiện bảng tra | [FE-QA-01](../../docs/tests/ui/fe-qa-01.md) |

Ghi chú: nhóm **Bám mockup** (`FE-D-09`) làm sau nhóm Welcome và các màn hình chức năng; làm xong thì chạy lại `FE-QA-01` làm nghiệm thu cuối. Việc giao cho AI nằm ở [giao-viec-phien-2.md](giao-viec-phien-2.md).
