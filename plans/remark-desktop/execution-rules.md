# Quy tắc thực hiện Đợt Hoàn Thiện UI/UX Desktop & Xử Lý Remark (`RMK v1.0`)

[Mục lục plan](README.md) · [Spec RMK v1.0](../../docs/remark-desktop/spec.md) · [Bộ test & GATE](../../docs/tests/remark-desktop/README.md) · [AGENTS](../../AGENTS.md)

## 1. Phạm vi & bất biến bắt buộc

- Chỉ thực hiện đúng **Phần I** của [Spec RMK v1.0](../../docs/remark-desktop/spec.md) (`RMK-D-01`..`RMK-D-04`).
- **Cấm tuyệt đối** làm các mục ở Phần II: `UI-08` (đã bỏ), nhóm Mobile/Tablet (`UI-03`, `UI-06`, `UI-10`, phần Mobile của `UI-01`/`UI-04`/`UI-14`), các mục `V003`.
- **Cấm tuyệt đối** sửa `schema.sql`, `V001`, `V002`, `backend/pom.xml`, hoặc thêm package vào `dependencies`/`devDependencies` của `frontend/package.json`; cấm dùng thư viện icon ngoài; giữ 100% tiếng Anh trên giao diện và chỉ dùng CSS token `var(--*)`.
- **Không đụng dữ liệu / server cá nhân của người dùng:** luôn dùng DB UTF-8 cô lập (container riêng hoặc DB thử riêng `learnclass_rmk_*`), cổng Backend/Frontend riêng và thư mục upload tạm riêng; dọn sạch hoàn toàn trước khi bàn giao.

## 2. Trình tự thực thi & điều kiện qua Step / Task

- Thực hiện tuần tự: `RMK-01` → `RMK-02` → `RMK-03` → `RMK-04` → `RMK-05`.
- Chỉ qua step/task khi **100% GATE bắt buộc của step/task đó Đạt**, gồm:
  1. Code test tự động (`node --test` cho các hàm thuần Frontend mới/sửa, `npm run test:all`, `npm run build`; với `RMK-05` thêm integration test Backend + full `mvn -B -o clean verify`).
  2. Kiểm chứng **trình duyệt thật trên Desktop (`1366×768` và `1920×1080`)** với đo đạc DOM thực tế (`getBoundingClientRect`, `scrollWidth <= clientWidth`, `scrollHeight <= clientHeight`, `naturalWidth > 0`) và `0` JS console error / `0` pageerror / `0` HTTP 5xx.
  3. Chụp ảnh **sau sửa** tại đúng màn hình tương ứng với ảnh lỗi gốc trong `docs/remark-desktop/image/`, lưu vào `evidence/test-logs/remark-desktop/<task>/` để đối chiếu trực quan trước–sau.
- Không giảm expected, không tắt/xóa test cũ để vượt GATE.

## 3. Dừng, hỏi và chờ quyết định

Dừng ngay tại step hiện tại khi gặp một trong các tình huống:
- Test tự động hoặc kiểm trình duyệt thật **Không đạt** hoặc **Chưa chạy** do thiếu môi trường.
- Phát hiện xung đột giữa yêu cầu UI/UX mới với một AC đã nghiệm thu trước đó (`STAB`, `PART-B`, CR `1c5194f`) mà chưa rõ hướng xử lý.
- Cần đổi hợp đồng API/schema hoặc chạm vào dữ liệu/server người dùng.

Báo cáo Supervisor theo mẫu chuẩn:
```text
Đang dừng tại: [task/step].
GATE / TC / AC liên quan: [...].
Mong đợi: [...].
Thực tế hoặc điều kiện thiếu: [...], bằng chứng: [...].
Ảnh hưởng nếu tiếp tục: [...].
Phương án đề xuất và lựa chọn khác: [...].
Cần Supervisor quyết định: [...].
```

## 4. Bàn giao cuối mỗi task / phiên

- Dọn sạch container/DB thử, tiến trình nền thử, file upload tạm.
- Cập nhật [docs/tests/remark-desktop/results.md](../../docs/tests/remark-desktop/results.md), `evidence/remark-desktop.md` (nhật ký từng lượt), `docs/ui-index.md` (khi thêm component mới như `Breadcrumb`), `evidence/ui.md` và [CURRENT.md](../../CURRENT.md).
- **Không tự commit / push / merge** khi chưa có lệnh của người phụ trách.
