# Plan UI Polish (vòng 3) — danh mục

Nguồn yêu cầu: người phụ trách UI/UX, 18/11/2026. Nối tiếp `plans/ui/` ở gốc repo (FE-VIS đã xong). Làm hoàn toàn trên `frontend/` bằng mock data, không backend.

**Thư mục này nằm trong `frontend/plans/ui-polish/`.** Toàn bộ tài liệu của vòng (quyết định, slot ảnh, chỉ mục code, TC, bằng chứng, bàn giao) ở **trong thư mục này**, để agent không phải ghi ra ngoài `frontend/`.

Mỗi case là một file riêng, **tự đủ để một agent chưa từng thấy repo vẫn làm được**: có hiện trạng đã kiểm trên code, yêu cầu cụ thể, step, danh sách không làm, TC, và mục **Bàn giao** để agent điền khi xong.

## Đọc trước khi làm (theo thứ tự)

1. [HANDOFF.md](HANDOFF.md) — mục trên cùng là việc agent trước vừa làm xong + `Next action`.
2. [FE-PL-00](fe-pl-00-decisions.md) — các quyết định của vòng này (FE-D-10..16). **Phải xong trước mọi case khác.**
3. File case được giao.
4. Tham chiếu **chỉ đọc** ở gốc repo (không sửa): [AGENTS.md](../../../../AGENTS.md), [docs/mockups/README.md](../../../../docs/mockups/README.md) và các ảnh `docs/mockups/*.png` (ảnh chỉ để tham chiếu bố cục), `docs/ui-spec.md`.

Tệp của vòng này, nằm cạnh README: [ASSETS.md](ASSETS.md) (slot ảnh mới), [INDEX.md](INDEX.md) (component/service/hàm mới), [TESTS.md](TESTS.md) (toàn bộ TC), [EVIDENCE.md](EVIDENCE.md) (kết quả chạy thật), [ROOT-SYNC.md](ROOT-SYNC.md) (việc đồng bộ ra gốc repo — **chỉ người phụ trách làm**).

## Quy tắc chung (cho mọi case)

- **Chỉ được GHI trong `frontend/`.** Mọi thứ ngoài `frontend/` — `backend/`, `docs/`, `plans/`, `evidence/`, `Skills/`, `Spec.md`, `CURRENT.md`, `AGENTS.md`, `docker-compose.yml` — là **chỉ đọc**. Kể cả tài liệu: ghi vào các tệp trong thư mục spec này, không ghi ra gốc repo. Cần sửa thứ gì ở ngoài → ghi vào [ROOT-SYNC.md](ROOT-SYNC.md), không tự sửa.
- Không đổi `src/services`, `src/mock` ngoài chỗ case ghi rõ.
- Không sửa `frontend/dist/` và `frontend/patches/` (artifact build và gói patch cũ).
- **Không đổi giá trị màu trong `src/styles/tokens.css`**. Không màu tím. Không hex ngoài `tokens.css`. Biến không phải màu (độ cao control, v.v.) được thêm vào `app.css`.
- **Không icon, không emoji, không ký tự trang trí, không thư viện icon.** Hình ảnh/icon luôn đi qua `AssetImage` với slot trong `src/assets/manifest.js`. Cần icon mới: thêm slot vào `src/assets/manifest.js` + một dòng vào [ASSETS.md](ASSETS.md), **chưa có file ảnh thì để `AssetImage` hiện placeholder** — người phụ trách sẽ làm ảnh. Liệt kê slot mới trong mục Bàn giao (id, kích thước, dùng ở đâu).
- Không thêm dependency. Chữ hiển thị **tiếng Anh**, đặt trong `src/constants/strings.js`. Dữ liệu chỉ import qua `src/services`.
- Spec mâu thuẫn hoặc thiếu quyết định: **dừng và hỏi**, ghi vào Bàn giao, không tự chọn (trừ mục "Mặc định đã chốt" bên dưới).
- File `.md` trong thư mục này dùng LF. File trong `src/` giữ kiểu xuống dòng đang có của file đó.
- Mỗi case: `npm run build` đạt (chạy trong `frontend/`), kiểm 1280px và 768px, `git grep` trong `frontend/src` hex ngoài tokens / màu tím / icon-emoji sạch.
- Trước khi kết thúc phiên chạy `git status --short`: **mọi đường dẫn thay đổi phải bắt đầu bằng `frontend/`**. Có đường dẫn khác = đã vi phạm, hoàn tác (`git checkout -- <path>`) rồi ghi vào ROOT-SYNC.

## Quy tắc bàn giao (BẮT BUỘC — để agent khác vào việc ngay)

Khi xong một case, hoặc khi dừng giữa chừng, làm đủ 4 việc:

1. **Điền mục `## Bàn giao` ở cuối file case** theo mẫu có sẵn: trạng thái thật, đã làm gì, file + tên component/hàm export + 1 dòng mô tả, hành vi agent tự chọn, slot ảnh mới, còn nợ gì, bẫy cho agent sau, cách chạy lại phép kiểm.
2. **Thêm một mục lên ĐẦU [HANDOFF.md](HANDOFF.md)** (mới nhất ở trên): 5–10 dòng tóm tắt + link tới mục Bàn giao của case.
3. **Cập nhật bảng trạng thái** bên dưới.
4. Ghi trong thư mục này (thay cho quy trình cũ `docs/ui-index.md`, `evidence/ui.md`, `CURRENT.md` ở gốc repo — **không ghi ra gốc**): [INDEX.md](INDEX.md) (file + tên export mới), [EVIDENCE.md](EVIDENCE.md) (phép kiểm + kết quả thật), và dòng `Next action` ở đầu mục HANDOFF mới.

Chỉ ghi PASS khi đã chạy phép kiểm thật. Chưa chạy thì ghi "Chưa chạy" kèm lý do.

## Thứ tự và trạng thái

| # | Case | Nội dung | Cần trước | Trạng thái |
|---|---|---|---|---|
| 00 | [FE-PL-00](fe-pl-00-decisions.md) | Quyết định của vòng (chuông, bảng tin, sidebar tổng hợp, v.v.), ghi tại chỗ, không sửa Spec gốc | — | PASS |
| 01 | [FE-PL-01](fe-pl-01-brand-logo.md) | Xóa chữ đen LearnClass, phóng to logo sidebar | 00 | PASS |
| 02 | [FE-PL-02](fe-pl-02-progress-fix.md) | Sửa lỗi trắng màn hình ở báo cáo tiến độ | 00 | PASS |
| 03 | [FE-PL-03](fe-pl-03-signin.md) | Trang Sign in theo mockup, có/không demo | 00 | PASS |
| 04 | [FE-PL-04](fe-pl-04-workspace-panel.md) | Khối nền toàn app, bỏ mô tả lớp, tab Stream | 00 | PASS |
| 05 | [FE-PL-05](fe-pl-05-documents-list.md) | Danh sách tài liệu đơn giản, menu "...", preview | 04 | PASS |
| 06 | [FE-PL-06](fe-pl-06-attach-alignment.md) | Nút Attach dùng chung + căn lề toàn app | 04 | PASS |
| 07 | [FE-PL-07](fe-pl-07-quiz-results.md) | Bỏ "Autosave active", màu điểm theo mức | 00 | PASS |
| 08 | [FE-PL-08](fe-pl-08-grading-save-all.md) | Chấm bài: box bằng nhau, Save all | 06 | PASS (prototype; đã thay bằng chấm từng dòng, CR `1c5194f` + `SUP-19`) |
| 09 | [FE-PL-09](fe-pl-09-sidebar-aggregate.md) | Sidebar Home/Classes/Documents/Quizzes/Results + 4 trang tổng hợp | 02, 04, 05, 07 | PASS |
| 10 | [FE-PL-10](fe-pl-10-notifications.md) | Chuông thông báo cạnh user | 04, 08, 09 | PASS |
| 11 | [FE-PL-11](fe-pl-11-empty-states.md) | Màn hình không có lớp / lớp trống + dữ liệu test | 09, 10 | PASS |
| 12 | [FE-PL-12](fe-pl-12-qa.md) | Chạy thử xuyên suốt, nghiệm thu, chốt vòng | tất cả | PASS |

## Làm song song và file dùng chung

01, 02, 03, 07 độc lập về nội dung, **nhưng có file trùng** (bảng dưới). Nhiều agent trên cùng nhánh: ghi "đang sửa file X" vào đầu [HANDOFF.md](HANDOFF.md) trước khi bắt đầu, và đọc `git diff` của file dùng chung trước khi sửa.

| File dùng chung | Các case chạm tới | Cách tránh đạp nhau |
|---|---|---|
| `components/Layout.jsx` | 01, 09, 10 | Làm tuần tự 01 → 09 → 10 |
| `pages/ClassDetailPage.jsx` | 02, 04 | **Không song song 02 và 04** (cùng sửa phần `Routes`/tab). Làm 02 trước |
| `components/class/AssignmentsTab.jsx` | 06, 07 | 06 trước (AttachButton), rồi 07 (màu điểm) |
| `components/class/DocumentsTab.jsx` | 05, 06 | 05 trước, rồi 06 |
| `styles/app.css` | 01, 04, 05, 06, 08, 09, 10 | Mỗi case thêm khối riêng, có comment đầu khối `/* FE-PL-xx */`, không sắp xếp lại file |
| `assets/manifest.js`, `constants/strings.js` | hầu hết | Chỉ thêm cuối nhóm, không đổi khóa cũ |
| `mock/db.js` | 04, 07, 11 | Chỉ thêm bản ghi/trường (xem từng case) |
| `pages/DemoStatesPage.jsx` | 03, 11 | 03 chỉ thêm 1 link; 11 thêm khối Test accounts |

Chuỗi phụ thuộc chính: `00 → 04 → 05 → 09 → 10 → 11 → 12`; `06 → 08`; `07 → 09`; `02 → 09`; `08 → 10`.

## Mặc định đã chốt (agent làm theo trừ khi người phụ trách đổi)

| # | Chỗ chưa rõ trong yêu cầu | Mặc định |
|---|---|---|
| M1 | Tên tab "Bảng tin" khi UI chỉ tiếng Anh | **Stream** |
| M2 | Tab mặc định khi mở một lớp | **Stream** (tab đầu tiên) |
| M3 | Trang Home chứa gì (Spec cấm dashboard riêng) | Chỉ **Recent activity** + **Upcoming deadlines**, không biểu đồ, không thống kê |
| M4 | Sidebar có mục Assignments không (mockup có, yêu cầu không liệt kê) | **Không**. Assignment nằm trong Home, Results và tab của lớp |
| M5 | Đăng nhập xong về đâu | Vẫn `/classes` (giữ TC cũ) |
| M6 | Trang Register có dùng layout chia đôi mới không | **Chưa**, chỉ Sign in. Layout viết thành component dùng chung để sau chuyển |
| M7 | Ngưỡng màu điểm (thang 10) | ≥ 8.0 xanh, 5.0–7.99 vàng, < 5.0 đỏ |
| M8 | Preview tài liệu khi chưa có file thật | Modal hiện nội dung mẫu, ghi rõ là prototype |
| M9 | Học sinh vào lớp muộn có thấy thông báo cũ không | Chỉ thấy sự kiện từ lúc `joinedAt` |

## Backlog — GHI NHẬN, KHÔNG LÀM Ở VÒNG NÀY

| ID | Việc | Lý do hoãn |
|---|---|---|
| BL-01 | Icon của **Document**, **Quiz**, **Assignment** đang quá giống nhau, phải vẽ lại cho dễ phân biệt | Người phụ trách yêu cầu làm sau, không phải lần này. Các case ở đây dùng **nhãn chữ** để phân biệt loại, không dựa vào icon |
| BL-02 | Preview file thật (PDF/DOCX render) | Cần backend/lưu trữ thật |
| BL-03 | Register dùng layout chia đôi | Xem M6 |
