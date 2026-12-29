# Khắc phục KT-001..KT-026 (kiểm thử độc lập ngày 29/12/2026)

- **Nền:** `c180cd0d2a79d77e3a94b65b5d5ac80d90e2ed03`; nhánh `fix/kt-remediation`.
- **Nguồn:** báo cáo kiểm thử độc lập trên `c180cd0` (trả trong chat, chép bảng phát hiện bên dưới) và quyết định của người giao việc.
- **Trạng thái dùng trong file này:** Đạt / Không đạt / Chưa chạy. "Đạt" chỉ khi kịch bản tái hiện đã chạy lại trên bản đã sửa.
- **Không sửa:** `schema.sql`, `V001`, `V002`, `pom.xml`, `package.json`; không thêm dependency.
- **Log và ảnh:** `evidence/test-logs/kt-remediation/dot-N/`.

## Bảng 26 phát hiện

| Mã | Mức | Loại | Module | Tóm tắt | Đợt |
|---|---|---|---|---|---|
| KT-001 | Medium | Bug | Class | PUT đua DELETE lớp trả `503` | 1 |
| KT-002 | Medium | Lệch spec | Điểm | Định dạng điểm không thống nhất (`8.00` và `8`) | 3 |
| KT-003 | Medium | Bug | Document | Lỗi upload bị nuốt khi modal đóng | 2 |
| KT-004 | Medium | Bug | Quiz | Hàng kết quả Quiz của Teacher chỉ mở được bằng chuột | 2 |
| KT-005 | Medium | Lệch spec | Document, Class | Ngày kiểu en-US, có thể lệch ngày theo múi giờ máy | 3 |
| KT-006 | Medium | Lệch spec | Welcome | 24 ảnh chân dung thật gắn với nhân vật hư cấu, không ghi nguồn | 3 |
| KT-007 | Medium | Cần chốt | Quiz | Quiz đã giao, 0 Attempt nhận hạn mới trong quá khứ | 1 |
| KT-008 | Low | Bug | API | Ký tự NUL và năm quá lớn trả `409` thay vì `400` | 1 |
| KT-009 | Low | Lệch spec | Chấm bài, Class | Feedback không trim; mô tả lớp rỗng lưu `""` | 1 |
| KT-010 | Low | Bug | Class | Báo "Join code copied" dù sao chép thất bại | 2 |
| KT-011 | Low | Bug | Class | Edit Class giữ giá trị đã Cancel | 2 |
| KT-012 | Low | Bug | Progress | Một lần polling lỗi làm trắng bảng Progress | 2 |
| KT-013 | Low | Lệch spec | A11y | Ô câu hỏi thiếu nhãn; modal thiếu Escape/focus | 2 |
| KT-014 | Low | Bug | Quiz, Assignment | Theo dõi request đang xử lý chỉ trong một JVM | 4 |
| KT-015 | Low | Bug | Auth, Class, File | Đổi hoa/thường phụ thuộc locale máy chủ | 1 |
| KT-016 | Low | Bug (kỹ thuật) | API | Nhận JSON sai kiểu | 1 |
| KT-017 | Low | Bug | Progress | "10.00" tràn thẻ KPI ở khung 1211 px | 3 |
| KT-018 | Low | Tài liệu | UI | Port UI, linh vật không có trong spec/plan/TC | 4 |
| KT-019 | Low | Tài liệu | ui-spec | Còn mô tả prototype, tự đặt trên Spec | 4 |
| KT-020 | Low | Tài liệu | README, handover | Sai số test, nhánh, trạng thái commit | 4 |
| KT-021 | Low | Tài liệu | CURRENT | Nhiều mục "Hiện hành", Next action cũ | 4 |
| KT-022 | Low | Tài liệu | PLAN, Spec | Thiếu mốc, trùng mã, dẫn mục không tồn tại | 4 |
| KT-023 | Low | Tài liệu | Test Phần B | `cases.md` ghi "Chưa chạy", results ghi "Đạt" | 4 |
| KT-024 | Low | Tài liệu | ERD | Ghi ràng buộc mà DB không có | 4 |
| KT-025 | Low | Lệch spec | Frontend | Google Fonts, màu trực tiếp, mã chết | 3 |
| KT-026 | Low | Test | BE, FE | Thiếu test cho các lỗi trên; ngưỡng 1,5 giây phụ thuộc máy | 4 |

## Quyết định đã chốt

| Mã | KT | Quyết định |
|---|---|---|
| D1 | KT-007 | Quiz đã giao, 0 Attempt: được giữ nguyên hạn cũ dù đã qua, hoặc đổi sang hạn tương lai. Hạn mới không ở tương lai trả `400 VALIDATION_ERROR` ở trường `deadline`. Quiz đã có Attempt giữ nguyên quy tắc QZ-11. |
| D2 | KT-002 | Điểm hiển thị dạng gọn toàn hệ thống theo Spec §5.1: 8.00 → 8, 7.50 → 7.5, 6.67 → 6.67, 0 → 0, chưa có điểm → "—" (hoặc "Awaiting grade" ở chỗ đang dùng). API và DB không đổi. |
| D3 | KT-014 | Sản phẩm chỉ hỗ trợ MỘT tiến trình Backend. Chỉ ghi rõ trong tài liệu. |
| D4 | KT-018 | Giữ linh vật, PointerFx và Welcome v2 làm yêu cầu chính thức; bổ sung spec và TC. |
| D5 | KT-006 | Giữ khối lời chứng thực mẫu, bỏ 24 ảnh chân dung, dùng chữ cái đầu tên. FE-D-08 (thay hoặc gỡ trước khi công khai) vẫn mở. |
| D6 | KT-025 | Giữ Plus Jakarta Sans và JetBrains Mono, đặt file font trong `frontend/public/assets/fonts` kèm giấy phép, bỏ Google Fonts. |
| D7 | KT-016 | Từ chối JSON sai kiểu bằng `400`, mọi payload hợp lệ frontend đang gửi vẫn chạy. |
| D8 | KT-024 | Sửa ERD cho đúng thực tế. Không thêm CHECK, không tạo migration. |

## Đợt 1 — Backend (2026-12-29T20:37+07:00)

Nhánh `fix/kt-remediation`, nền `c180cd0`, đã commit tại `5bce99e`. Log và ảnh: [dot-1](test-logs/kt-remediation/dot-1/).

| KT | Nguyên nhân gốc | Cách sửa | Trước → sau | Trạng thái |
|---|---|---|---|---|
| KT-001 | `updateClass` đọc lớp không khóa rồi mới ghi; lỗi optimistic của Spring thuộc nhóm Transient nên bị coi là DB ngừng | Khóa bằng `lockById` trước khi kiểm chủ lớp; xung đột ghi thành `409`, không log "Database unavailable" (`DatabaseExceptions.isWriteConflict`) | PUT đua DELETE 60 vòng: `503` × 60 → `200` × 30, `404` × 30; đua PUT/join/hide/leave 40 vòng: 0 deadlock | Đạt |
| KT-007 | `updateMetadata` chỉ đòi hạn khác null | Hạn đổi (so ở micro giây) phải ở tương lai khi Quiz đã giao và 0 Attempt | Hạn hôm qua: `200` → `400 deadline`, DB không đổi; giữ hạn cũ `200`; hạn tương lai `200` và Student làm được | Đạt |
| KT-008 | NUL và năm ngoài miền chỉ bị PostgreSQL từ chối, rồi bị gộp thành `409` | Chặn NUL khi đọc JSON (`JacksonConfig`) và tham số multipart (`TextParameterAdvice`); `DeadlineRange` nhận năm 1–9999 | 23 vị trí NUL đều `400` kèm tên trường; năm ngoài miền `400`; log ERROR 0 | Đạt |
| KT-009 | Feedback và mô tả lớp không qua bước chuẩn hóa | `normalizeFeedback`, `normalizeDescription`; kiểm độ dài sau trim | `"   hi   "` → `"hi"`; khoảng trắng → `NULL`; chỉ đổi feedback không sinh thông báo | Đạt |
| KT-015 | `toLowerCase()`/`toUpperCase()` theo locale JVM | `Locale.ROOT` ở `AuthService`, `ClassService`, `AllowedType` | JVM `tr-TR`: `kt_ıstanbul` → `kt_istanbul`; nhập mã chữ thường có `i`: `400` → `200` | Đạt |
| KT-016 | Jackson mặc định ép kiểu; `InstantDeserializer` nhận epoch | Tắt ép kiểu chung, `deadline` chỉ nhận chuỗi ISO-8601 | 14 payload sai kiểu từng được nhận hoặc đi tiếp → `400`; toàn bộ luồng frontend vẫn chạy | Đạt |

**Kiểm chứng**

- Test mới chạy trên code chưa sửa: 11 test thất bại đúng lỗi ([log](test-logs/kt-remediation/dot-1/test-moi-tren-code-cu.log)).
- `mvn -B clean verify` trên bản sao, chia 3 phần song song, mỗi phần một PostgreSQL 16 riêng: **437/437** đạt, 71/71 lớp test, 0 skip (422 cũ + 15 mới) ([log](test-logs/kt-remediation/dot-1/backend-verify.log)).
- Frontend không đổi mã nguồn: `npm run test:all` 188/188 ở `UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles`; build đạt.
- Chromium 1366×768: 18/18 bước đạt, console sạch, chỉ có một `400` cố ý. Ảnh: [KT-007 trước](test-logs/kt-remediation/dot-1/kt007-truoc.png), [KT-007 sau](test-logs/kt-remediation/dot-1/kt007-sau.png), [KT-009 sau](test-logs/kt-remediation/dot-1/kt009-sau.png).
- Không đổi kỳ vọng của test cũ nào.

**Giới hạn và phát hiện mới**

- `AllowedType` không gây lỗi quan sát được trong locale `tr`/`az`/`lt` vì `pdf`, `docx`, `txt` không có chữ `i`; sửa để thống nhất.
- **PM-01 (mới, chưa sửa):** trong trình soạn Quiz, nhập hạn có năm 5 chữ số rồi bấm "Save & Publish" thì không có phản hồi, console báo `RangeError: Invalid time value` (`quizEditPolicy.js`, `resolveQuizDeadline`). "Save as Draft" chỉ báo lỗi chung. Lỗi có từ trước đợt này.

## Đợt 2 — Frontend hành vi (2026-12-29T21:11+07:00)

Nhánh `fix/kt-remediation`, nền `5bce99e`; người giao việc đã review và commit tại `f3465d4`. Chỉ đổi frontend, test frontend và tài liệu. Log và ảnh: [dot-2](test-logs/kt-remediation/dot-2/).

| KT | Nguyên nhân gốc | Cách sửa | Trước → sau | Trạng thái |
|---|---|---|---|---|
| KT-013 | Mỗi modal tự dựng nền và phím; `ConfirmModal` chạy lại effect focus khi `onCancel` đổi; ô soạn Quiz chỉ có placeholder | Khung chung `Modal.jsx`, hàm thuần `modalBehavior.js`; callback giữ bằng ref; nhãn riêng và liên kết lỗi trong `QuizzesTab` | Tab ra ngoài 7–11/12 lần → 0; hộp thoại thay bài sau 7,2 giây: focus nhảy về Cancel → giữ nguyên; 18 ô: 6 tên → 18 tên | Đạt |
| KT-003 | Modal đóng được khi đang gửi; sau khi chờ vẫn cập nhật hoặc điều hướng dù đã rời; mất phản hồi bị coi như thất bại chắc chắn | `busy` trong `Modal`; `useScreenGuard`; `classifyDocumentSaveError` | Lỗi `500` mất cùng form → hiện trong modal, giữ form; Back khi gửi: không thông báo → toast; mất phản hồi: báo có thể đã lưu và tải lại danh sách | Đạt |
| KT-011 | Giá trị form chỉ nạp khi tải lớp | Nạp từ lớp hiện tại mỗi lần mở; lỗi lưu hiện trong modal | Mở lại thấy bản nháp đã hủy → thấy giá trị đã lưu | Đạt |
| KT-010 | Báo thành công mà không chờ `writeText` | `utils/clipboard.js` dùng ở hai trang | Bị từ chối vẫn báo "copied", có unhandled rejection → báo lỗi, console sạch | Đạt |
| KT-012 | `catch` luôn xóa số liệu | `resolveProgressFailure` và cảnh báo `role="status"` | Một lần `503` làm trắng → giữ thẻ và bảng, cảnh báo tự mất | Đạt |
| KT-004 | Chỉ `tr` có `onClick` | Cột nút `View`, chặn nổi bọt, nhớ nút vừa dùng | Bàn phím không mở được → Enter/Space mở, mỗi lần 1 request | Đạt |
| PM-01 | `toISOString()` trên ngày không hợp lệ; ngày gõ dở có `value` rỗng | `readQuizDeadline` dùng `validity.badInput` | `RangeError` không thông báo, ngày gõ dở lưu hạn thành `NULL` → báo lỗi, 0 request, DB giữ hạn | Đạt |

**Kiểm chứng**

- Kịch bản tái hiện chạy trên bản cũ rồi bản mới, Chromium 1366×768, backend thật và PostgreSQL 16 riêng, proxy chèn lỗi: [trước](test-logs/kt-remediation/dot-2/tai-hien-truoc.log), [sau](test-logs/kt-remediation/dot-2/tai-hien-sau.log). Bản mới, gồm cả hồi quy giao diện: **239/239** phép kiểm đạt, console trống.
- Bản dev (React StrictMode) chạy lại phần modal, sửa lớp và upload: đạt; console chỉ có cảnh báo "Future Flag" sẵn có của React Router.
- `npm run test:all`: **202/202** ở `UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles` (188 cũ + 14 mới); `npm run build` đạt ([log](test-logs/kt-remediation/dot-2/frontend-test-build.log)).
- Test mới của `PM-01` và phân loại lỗi upload chạy với logic cũ: 5 test thất bại đúng lỗi ([log](test-logs/kt-remediation/dot-2/test-moi-tren-logic-cu.log)). Hai hàm chưa có ở bản cũ được nối tạm vào logic cũ để so sánh. Hàm mới tách ra (`modalBehavior`, `copyText`, `resolveProgressFailure`) không có bản cũ, nên lỗi được chứng minh bằng kịch bản trình duyệt.
- Không đổi kỳ vọng của test cũ nào. Không có file backend trong diff nên không chạy lại `mvn verify`.
- Chỉ kiểm bằng trình duyệt, không có test tự động trong repo: gắn focus/phím của `Modal.jsx`, `useScreenGuard`, toast khi rời màn hình, nhãn trong trình soạn Quiz, nút `View` của KT-004, nạp lại form của KT-011.

**Giới hạn và phát hiện mới (chưa sửa)**

- Phím bấm trong iframe PDF không tới trang, nên Escape không đóng được khi focus ở trong iframe. Trình xem PDF của Chromium tự lấy focus lúc tải xong; trong 2 giây đầu focus được trả về nút đóng.
- **PM-02:** đang nộp Quiz mà rời trang, nếu nộp lỗi thì không có thông báo (`QuizTakeView`). Bản nháp vẫn còn trên máy.
- **PM-03:** Edit Class, tên chỉ có khoảng trắng: bấm Save không có phản hồi.
- **PM-04:** tạo lớp mất phản hồi mạng chỉ báo thất bại, dù server có thể đã tạo lớp.
- **PM-05:** toast góc dưới phải che nút `Save & Publish` trong vài giây sau khi lưu nháp rồi mở sửa ngay.
- Khi kết nối keep-alive bị cắt trước header phản hồi, Chromium tự gửi lại POST và có thể tạo hai tài liệu. Ứng dụng không điều khiển được việc này nếu không đổi API.

## Đợt 3 — Định dạng, tài nguyên và PM-02..PM-05 (2026-12-29T21:50+07:00)

Nhánh `fix/kt-remediation`, nền `f3465d4`, chưa commit. Chỉ đổi frontend, test frontend và tài liệu. Log và ảnh: [dot-3](test-logs/kt-remediation/dot-3/).

| Mã | Nguyên nhân gốc | Cách sửa | Trước → sau | Trạng thái |
|---|---|---|---|---|
| KT-002 | Nhiều hàm định dạng điểm riêng, một số dùng `toFixed(2)` | Một hàm `utils/formatScore.js`; các hàm cũ gọi lại | `10.00`, `7.50`, `0.00` ở Progress, Results, chi tiết Assignment, ô chấm → `10`, `7.5`, `0`; 9 lỗi → 48/48 | Đạt |
| KT-005 | Màn hình tự gọi `toLocale*`/`Intl` kiểu en-US, có chỗ theo múi giờ máy | Dùng `utils/dateTime.js`, thêm nhãn `GMT+7` | `Dec 31, 2026` ở máy múi giờ khác → `01/01/2027 00:30` ở cả 3 múi giờ; 18 lỗi → 25/25 | Đạt |
| KT-006 | Ảnh chân dung thật gắn với nhân vật hư cấu | Xóa 24 ảnh và slot, dùng chữ cái đầu tên | 24 request ảnh → 0; đủ 24 lời chứng thực, tương phản ≥ 4.5:1 | Đạt |
| KT-017 | Số cột KPI theo bề rộng cửa sổ, không theo vùng nội dung còn lại cạnh sidebar | Container query 2/3/6 cột | Ở 1024 px chữ tràn thẻ → không tràn ở 7 bề rộng, cả Quiz và Assignment; 2 lỗi → 14/14 | Đạt |
| KT-025 | Font tải từ Google, màu viết ngoài `tokens.css`, mã không còn nơi gọi | Font tự phục vụ; token mới cho lớp phủ và kính; xóa mã chết | Request ra ngoài → 0; không còn mã màu ngoài `tokens.css`; ảnh so sánh trước/sau chênh ≤ 0,049% | Đạt |
| PM-02 | `QuizTakeView` dừng xử lý khi đã rời trang | `describeLeftSubmit`, kiểm trạng thái một lần, so phiên trước khi báo | Im lặng → toast đúng từng trường hợp, không nộp lại; 5 lỗi → 13/13 | Đạt |
| PM-03 | Tên chỉ có khoảng trắng qua được `required` rồi bị `return` không báo | `validateClassName`, lỗi trong modal | Không phản hồi → có lỗi, 0 request; 4 lỗi → 7/7 | Đạt |
| PM-04 | Mất phản hồi bị coi là thất bại chắc chắn | `isResponseLost`, tải lại danh sách, giữ form | Chỉ báo thất bại → báo lớp có thể đã tạo, không tự gửi lại; 5 lỗi → 10/10 | Đạt |
| PM-05 | Toast cố định ở góc dưới phải, trùng nút của form | Chuyển góc dưới trái vùng nội dung, `toastPlacement.js` nhấc lên khi trùng nút | Che `Save & Publish` → không che nút nào trong các màn đã kiểm; 9 lỗi → 18/18 | Đạt |

`KT-017`: báo cáo gốc nêu 1211 px. Trên `f3465d4` 1211 px không còn tràn, lỗi tái hiện được ở 1024 px, cùng nguyên nhân.

**Kiểm chứng**

- Kịch bản tái hiện, Chromium 1366×768, backend thật, PostgreSQL 16 riêng, proxy chèn lỗi: [trước](test-logs/kt-remediation/dot-3/tai-hien-truoc.log) 57 lỗi, [sau](test-logs/kt-remediation/dot-3/tai-hien-sau.log) **143/143**.
- Chạy lại kịch bản Đợt 2 và hồi quy giao diện: [239/239](test-logs/kt-remediation/dot-3/hoi-quy-dot-2.log). Trong lúc chạy đã bắt được một lỗi do đợt này gây ra (nhãn `(GMT+7)` làm bảng kết quả Quiz tràn 13–27 px) và đã sửa. Kịch bản "xác nhận thay bài nộp" được thêm 300 ms chờ, vì máy bấm trước lần đo lại vị trí của toast.
- `npm run test:all`: **220/220** ở `UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles` (202 cũ + 18 mới); `vite build` đạt ([log](test-logs/kt-remediation/dot-3/frontend-test-build.log)).
- Test mới chạy trên mã cũ: 23/217 đỏ, gồm 9 test cũ đổi kỳ vọng và 14 test mới ([log](test-logs/kt-remediation/dot-3/test-moi-tren-ma-cu.log)). Test mới còn lại giữ hành vi vốn đúng (polling không đổi chữ đang gõ). 3 test vị trí toast thêm sau lượt này; lỗi cũ của `PM-05` chứng minh bằng trình duyệt.
- Kỳ vọng test cũ đã đổi, chỉ vì D2 và D5: [danh sách từng dòng](test-logs/kt-remediation/dot-3/ky-vong-test-da-doi.txt).
- Không có file backend trong diff nên không chạy lại `mvn verify`.
- Chỉ kiểm bằng trình duyệt: vị trí thật của toast, số cột KPI, luồng rời trang của `PM-02` và `PM-04`, lỗi trong modal của `PM-03`, request ra ngoài, font được dùng, tương phản.

**File đã xóa (35)**

- 24 ảnh `frontend/public/assets/avatars/testimonials/01.jpg`..`24.jpg`; 5 file `frontend/public/assets/usecases/tab-*.svg`.
- `components/motion/Reveal.jsx`, `components/motion/RiseText.jsx`, `components/welcome/DrawnBox.jsx`, `components/welcome/FeatureSwitcher.jsx`, `components/welcome/UseCases.jsx`, `hooks/useScrollProgress.js`; hai export `RequireRole`, `PREVIEW_POSES`.
- Tìm toàn bộ `frontend/src`, `frontend/test`, `index.html`: không còn import hay slot nào trỏ tới. `art-*.svg` được giữ vì slot `media-*` đang dùng.

**Giữ lại có chủ đích**

- `mock/db.js`, `DemoStatesPage` theo yêu cầu.
- `FileStorageService.findOrphans`: Spec §8.4 không yêu cầu quét file mồ côi. Hàm này là đầu ra đã nghiệm thu của [STO-01.06](../plans/sprint-1/sto-01-shared-file-storage.md) và có test, chỉ liệt kê, không xóa. Vì vậy giữ nguyên.
- `FE-D-08` vẫn mở: phải thay nội dung thật hoặc gỡ khối lời chứng thực trước khi công khai. 24 ảnh vẫn còn trong lịch sử Git.

**Font:** nguồn, phiên bản, giấy phép ở [docs/ui-assets.md](../docs/ui-assets.md). Bản Plus Jakarta Sans lấy ở kho chính thức tại một commit cố định, vì gói phát hành 2.7.1 không có file woff2 biến thiên; glyph trùng bản 2.7.1, chỉ khác số đo dòng `hhea ascent` (1038 so với 972).

**Giới hạn và phát hiện mới (chưa sửa)**

- **PM-06:** ở 768 px, nút `Hide` của linh vật đè mép nút `Save & Publish`. Có từ trước, thuộc phạm vi `KT-018` ở Đợt 4.
- Ở 768 và 1024 px, thanh tab trong trang lớp phải cuộn ngang. Có từ trước.
- Toast đo lại vị trí mỗi 200 ms, nên có thể che nút tối đa khoảng 0,2 giây khi màn hình vừa đổi. Nếu không còn chỗ trống thì giữ vị trí mặc định. Chưa kiểm riêng dưới 768 px.
