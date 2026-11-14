# Bổ sung cho AGENTS.md (phần UI prototype)

Thêm hai dòng vào bảng "Nguồn tra cứu" của AGENTS.md:

| Khi cần | Mở |
|---|---|
| Đặc tả UI/UX prototype (Welcome và toàn bộ màn hình, mock, animation) | [docs/ui-spec.md](docs/ui-spec.md), [plans/ui/README.md](plans/ui/README.md) |
| Tìm chức năng/component UI đã làm | [docs/ui-index.md](docs/ui-index.md) |

Thêm một đoạn vào mục "Triển khai và bàn giao":

- **Làm UI prototype:** mở đúng step trong `plans/ui/`, đọc mục tương ứng của `docs/ui-spec.md`, chọn TC trong `docs/tests/ui/`. Mọi chữ hiển thị là tiếng Anh, **không dùng icon** (dùng `AssetImage`), không thêm dependency, chỉ import dữ liệu qua `src/services`. Cuối phiên ghi `evidence/ui.md` và cập nhật `docs/ui-index.md`.

`Spec.md` trong gói này đã được cập nhật (nhóm màn hình 0 ở §9.1, mục §9.6, dòng Giao diện ở §3.3, `FE-D-01` đến `FE-D-07` ở §14). Chép đè lên `Spec.md` trong repo.
