# FE-SET-01 — Nền tảng frontend dùng chung

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §2, §4, §5; [Spec](../../Spec.md) §9.2, §9.5.
- **Cần trước:** [UI-01](../sprint-1/ui-01-shared-ui.md) (đã đạt)
- **Đầu ra:** Token CSS, kho chuỗi tiếng Anh, `AssetImage`, hooks, lớp mock + services, route map có guard.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-SET-01.01` | Tạo `src/styles/tokens.css` theo ui-spec §4.4 và import vào `index.css`; thay màu cứng cũ bằng token | Mọi màu/spacing dùng token, không còn mã màu trực tiếp ngoài tokens.css. |
| `FE-SET-01.02` | Tạo `src/constants/strings.js` chứa toàn bộ chữ ở ui-spec §6.1 và §6.4, nhóm theo màn hình | Không còn chuỗi tiếng Việt trong `src/` ngoài comment. |
| `FE-SET-01.03` | Tạo `AssetImage`, `MediaSlot` và `src/assets/manifest.js` theo `docs/ui-assets.md` | Thiếu file ảnh/video thì hiện khung nét đứt đúng kích thước, layout không vỡ. |
| `FE-SET-01.04` | Thay glyph/emoji đang có: `EmptyState` (emoji), `FieldError` (dấu cảnh báo), `Toast` (dấu nhân), `Loading` (SVG spinner) bằng `AssetImage` hoặc CSS thuần; dịch chuỗi mặc định của `ConfirmModal` sang tiếng Anh | grep glyph/emoji trong `src/` không còn kết quả. |
| `FE-SET-01.05` | Tạo hooks `useInView`, `usePrefersReducedMotion`, `useDocumentTitle` trong `src/hooks/` | Dùng được cho các step WEL, có ghi trong ui-index. |
| `FE-SET-01.06` | Tạo `src/mock/db.js` (seed theo ui-spec §6.5) và các `src/services/*Service.js` có độ trễ 300–700 ms, ném lỗi theo hợp đồng API | Seed phủ đủ trạng thái; service thực thi quy tắc 409 của Spec. |
| `FE-SET-01.07` | Cập nhật `routes.jsx` theo ui-spec §5: guard theo phiên/vai trò mock, `/403`, `/404`, route placeholder cho mọi đường dẫn | Mọi route mở được; chưa đăng nhập vào trang riêng thì về `/login`. |

## Điều kiện hoàn tất

Build đạt, grep ở step 4 sạch, mọi route mở được và `ui-index.md` có đủ dòng cho phần dùng chung. Chạy các TC ở [docs/tests/ui/fe-set-01.md](../../docs/tests/ui/fe-set-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
