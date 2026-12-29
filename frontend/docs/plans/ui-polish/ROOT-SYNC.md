# ROOT-SYNC — việc đồng bộ ra ngoài `frontend/` (CHỈ người phụ trách làm)

[Danh mục](README.md)

Agent **không** thực hiện file này. Nó là danh sách để người phụ trách đưa kết quả của vòng UI Polish về các tài liệu ở gốc repo **sau khi review xong**, bằng một commit riêng. Agent chỉ được **sửa file này** (để danh sách đúng) khi phát hiện thêm chỗ cần đồng bộ.

## 0. Trạng thái đồng bộ (29/12/2026)

| Mục | Trạng thái |
|---|---|
| §14, §9.6, §9.1, §1.4, §3.3 của `Spec.md` | **Đã đồng bộ** theo cách khác: bảng "Các bổ sung có hiệu lực" đầu Spec thay các dòng baseline; §9.6 và §14 dẫn tới ui-spec §2 |
| `docs/ui-spec.md`: `FE-D-10..17`, §4.4, §6.7 | **Đã đồng bộ**: đủ mã ở §2, đã sửa chuông, Stream, sidebar |
| `docs/ui-spec.md`: Save all (`FE-D-15`), Sign in hai biến thể (`FE-D-16`) | **Không còn áp dụng**: hai quyết định đã bị thay thế |
| `FE-D-18..20` của [vòng 2](../ui-polish-r2/README.md) | **Đã đồng bộ** vào ui-spec §2 |
| `docs/ui-index.md`, `docs/ui-assets.md` | **Đã đồng bộ** qua các đợt STAB, Phần B, port UI |
| `docs/tests/ui/fe-pl.md` | **Không còn áp dụng**: các màn hình của vòng này đã có kịch bản ở STAB, Phần B, RMK và `docs/tests/ui/` |
| `docs/mockups/README.md` | **Đã đồng bộ**: ghi rõ Notifications và Stream chỉ đọc đã được duyệt |
| `CURRENT.md`, `evidence/ui.md`, chuyển thư mục | **Không còn áp dụng**: vòng đã kết thúc, thư mục giữ tại `frontend/docs/plans/` |

## 1. `Spec.md` (CRLF — giữ nguyên kiểu xuống dòng, chỉ sửa đúng dòng)

| Chỗ | Việc |
|---|---|
| Bảng quyết định §14 | Thêm 8 dòng `FE-D-10` … `FE-D-17` (nội dung ở [FE-PL-00](fe-pl-00-decisions.md)). Nếu đã có số cao hơn `FE-D-09` thì đánh tiếp. Ghi ngày 18/11/2026, người chốt = người phụ trách UI/UX |
| Câu "Bổ sung UI/UX" đầu file và §9.6 | Đổi `FE-D-01 … FE-D-09` thành `… FE-D-17` |
| §1.4 | Bỏ riêng vế "quả chuông" khỏi dòng "Không bổ sung AI, hệ thống thông báo (quả chuông)…" (FE-D-10). Giữ Out of Scope "Email/Push notification" |
| §3.3 Out of Scope, ô "Lớp học" | "bảng tin lớp" → "bảng tin thảo luận (đăng bài tự do, bình luận)" (FE-D-11) |
| §9.1 | Sidebar toàn cục, bỏ nhóm Current Class (FE-D-12) |

## 2. `docs/`

| File | Việc |
|---|---|
| `docs/ui-spec.md` | Thêm FE-D-10..17 vào bảng quyết định đầu file. §4.4 (FE-D-13). §6.2 Sign in hai biến thể (FE-D-16). §6.7: dòng "Biểu tượng chuông \| Bỏ" → "Giữ, theo FE-D-10"; dòng "Tab Bảng tin \| Bỏ" → "Giữ dạng chỉ đọc, theo FE-D-11"; sidebar (FE-D-12); màu điểm (FE-D-14); chấm bài Save all (FE-D-15) |
| `docs/mockups/README.md` | Dòng "Do NOT add features (AI, bell notifications, discussion board, standalone student dashboard)" → bell và Stream chỉ đọc được phép theo FE-D-10/11; AI, thảo luận, dashboard riêng vẫn không |
| `docs/ui-assets.md` | Chép các dòng từ [ASSETS.md](ASSETS.md) |
| `docs/ui-index.md` | Chép các dòng "Thực tế" từ [INDEX.md](INDEX.md) |
| `docs/tests/ui/` | Chép [TESTS.md](TESTS.md) thành `fe-pl.md`, thêm một dòng vào `docs/tests/ui/README.md` |

## 3. Ghi nhận tiến độ

| File | Việc |
|---|---|
| `evidence/ui.md` | Thêm mục "UI Polish" trỏ tới [EVIDENCE.md](EVIDENCE.md) (hoặc chép kết quả) |
| `CURRENT.md` | Thêm dòng bàn giao FE-PL-00..12 với trạng thái lấy từ bảng ở [README](README.md) và `Next action` lấy từ đầu [HANDOFF.md](HANDOFF.md) |
| `plans/ui/README.md` | Thêm liên kết tới vòng UI Polish |
| Vị trí thư mục này | Nếu muốn đúng quy ước repo, chuyển `frontend/plans/ui-polish/` thành `plans/ui-polish/` và sửa các liên kết `../../../` thành `../../` |

## 4. Kiểm sau khi đồng bộ

- `git grep -n "quả chuông" Spec.md docs/` không còn dòng nào cấm chuông.
- `git grep -n "Bảng tin" docs/ui-spec.md` không còn dòng "Bỏ".
- Đọc `Spec.md` §1.4, §9.1, §14: không có hai câu nào trái nhau.
