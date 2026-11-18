# Danh mục kiểm thử UI prototype

Nguồn: [docs/ui-spec.md](../../ui-spec.md) §7. Các TC là kịch bản chạy tay trên prototype (frontend chưa có test runner và không được thêm dependency). Ghi kết quả thật (Đạt / Không đạt / Chưa chạy) vào [evidence/ui.md](../../../evidence/ui.md).

## Kiểm tra chung cho mọi case

- `npm run build` trong `frontend/` thành công.
- Kích thước 1280px và 768px không vỡ khung, không cuộn ngang.
- Bật `prefers-reduced-motion: reduce`: mọi animation hiện trạng thái cuối ngay.
- `grep` không thấy icon/emoji/glyph và chữ tiếng Việt trong `frontend/src` (ngoài comment).

## Danh mục

| Case | Test |
|---|---|
| Nền tảng frontend dùng chung | [FE-SET-01](fe-set-01.md) |
| Welcome: Navbar và Hero | [FE-WEL-01](fe-wel-01.md) |
| Welcome: Feature switcher và gạch chân vẽ ra | [FE-WEL-02](fe-wel-02.md) |
| Welcome: Panel lợi ích và panel tính năng | [FE-WEL-03](fe-wel-03.md) |
| Welcome: Ứng dụng của app (use cases) | [FE-WEL-04](fe-wel-04.md) |
| Welcome: FAQ dạng accordion | [FE-WEL-05](fe-wel-05.md) |
| Welcome: Lời chứng thực (marquee hai hàng ngược chiều) | [FE-WEL-07](fe-wel-07.md) |
| Welcome: Footer và ráp trang | [FE-WEL-06](fe-wel-06.md) |
| Đăng nhập, đăng ký, demo, hồ sơ, đổi mật khẩu | [FE-AUTH-01](fe-auth-01.md) |
| Lớp học: danh sách, khung lớp, thành viên, rời/xóa | [FE-CLS-01](fe-cls-01.md) |
| Tài liệu lớp học | [FE-DOC-01](fe-doc-01.md) |
| Quiz (Teacher): danh sách, soạn, giao, khóa sửa | [FE-QZ-01](fe-qz-01.md) |
| Quiz (Student): danh sách và làm bài | [FE-QZ-02](fe-qz-02.md) |
| Kết quả Quiz | [FE-QZ-03](fe-qz-03.md) |
| Assignment (Teacher): danh sách, soạn, giao, khóa sửa, xóa | [FE-AS-01](fe-as-01.md) |
| Assignment (Teacher): danh sách bài nộp và chấm điểm | [FE-AS-02](fe-as-02.md) |
| Assignment (Student): xem, nộp, thay file, xem điểm | [FE-AS-03](fe-as-03.md) |
| Tiến độ học tập (Teacher) | [FE-PRG-01](fe-prg-01.md) |
| Trạng thái hệ thống, trang 403/404, bảng demo-states | [FE-SYS-01](fe-sys-01.md) |
| Khung ứng dụng: sidebar, topbar, thành phần dùng chung | [FE-VIS-01](fe-vis-01.md) |
| Danh sách lớp, khung lớp, Documents, Members (bám mockup) | [FE-VIS-02](fe-vis-02.md) |
| Assignment: soạn, Student, chấm bài (bám mockup) | [FE-VIS-03](fe-vis-03.md) |
| Quiz làm bài, kết quả, Progress (bám mockup) | [FE-VIS-04](fe-vis-04.md) |
| Chạy thử xuyên suốt và hoàn thiện bảng tra | [FE-QA-01](fe-qa-01.md) |
