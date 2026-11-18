# FE-PL-07 — Bỏ "Autosave active", màu điểm theo mức

[Danh mục](README.md) · **Cần trước:** [FE-PL-00](fe-pl-00-decisions.md) · **Đầu ra:** màn làm quiz không còn chữ "Autosave active"; điểm không còn xanh cố định.

## Hiện trạng

- `components/class/QuizTakeView.jsx` ~dòng 189: `{saveStatus === 'idle' && <span>Autosave active</span>}` trong `subtitle` của `PageHeader`. Hai trạng thái còn lại: "saving" (màu accent) và "saved" (màu success) từ `STRINGS.quizzes.savingIndicator/savedIndicator`.
- `components/class/QuizResultView.jsx` dòng ~80–150: **banner kết quả luôn xanh** (`--color-success-bg`, `--color-success-border`, tiêu đề và số điểm `--color-success`, đường kẻ trong banner `--color-success-border`). Điểm thấp vẫn xanh → sai.
- `components/class/AssignmentsTab.jsx` ~dòng 407: `Score: x / 10` cũng luôn `--color-success`.
- Thang điểm là 0–10.

## Yêu cầu

### A. Quiz làm bài

1. Xóa chữ "Autosave active". Trạng thái idle **không hiện gì**.
2. Giữ "Saving…" và "Saved" (phản hồi tạm thời có ích). Vùng subtitle giữ `min-height` một dòng để khi chữ hiện/ẩn thì tiêu đề không nhảy; khi idle không để lại node rỗng gây lệch căn (truyền `null`, đặt chiều cao bằng CSS).
3. Chuỗi "Autosave active" nếu nằm trong `strings.js` thì xóa luôn; marketing text ở Welcome ("Take quizzes with autosave"…) **giữ nguyên**, đó là mô tả tính năng thật.

### B. Màu điểm (FE-D-14, M7)

1. Tạo `src/utils/scoreTone.js`: `getScoreTone(score, max = 10)` → `'success' | 'warning' | 'danger' | 'neutral'` (null/undefined/NaN → `neutral`; tỉ lệ `score/max`: ≥ 0.8 success, ≥ 0.5 warning, còn lại danger) và `scoreToneVars(tone)` → `{ color }` bằng biến token. Không hex.
2. `QuizResultView`: **banner trung tính** (`--color-surface-subtle`, viền `--color-border`, tiêu đề `--color-text`). Chỉ **con số điểm** được tô theo `getScoreTone`. Đường kẻ nội bộ banner dùng `--color-border`.
3. `AssignmentsTab` (Student xem điểm): `Score: x / 10` tô theo cùng hàm. Khối điểm/feedback nền trung tính.
4. **Không đổi** màu đúng/sai của từng đáp án trong "Review answers" (xanh = đáp án đúng, đỏ = chọn sai là ngữ nghĩa đúng/sai, không phải điểm).
5. Bảng Teacher (Attempts) và thẻ thống kê Progress: giữ màu accent hiện tại.
6. Mock cần có ca điểm thấp để kiểm: nếu seed chưa có attempt có điểm < 5 và 5–7.99 thì **bổ sung attempt vào `mock/db.js`** (chỉ thêm bản ghi) cho `student1_demo`/`student2_demo`.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-07.01` | Bỏ "Autosave active", giữ chỗ subtitle | Làm quiz: idle không chữ, saving/saved vẫn hiện, không nhảy bố cục. |
| `FE-PL-07.02` | `scoreTone.js` + sửa `QuizResultView` | Banner trung tính, điểm đổi màu theo mức. |
| `FE-PL-07.03` | Áp tone cho điểm assignment của Student | Cùng quy tắc với quiz. |
| `FE-PL-07.04` | Bổ sung attempt điểm thấp/trung bình vào mock (nếu thiếu) | Có đủ ca xanh/vàng/đỏ để test. |

## Không làm

Không đổi quy tắc tính điểm, không đổi chế độ hiện chi tiết đáp án (`isDetailedAnswersUnlocked`), không thêm bảng xếp hạng.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-07-01 | Vào làm quiz, chưa chọn đáp án | Không có chữ "Autosave active" |
| TC-FE-PL-07-02 | Chọn đáp án | "Saving…" rồi "Saved", rồi biến mất, tiêu đề không nhảy |
| TC-FE-PL-07-03 | Kết quả điểm 9.0 | Số điểm xanh, banner trung tính |
| TC-FE-PL-07-04 | Kết quả điểm 6.0 | Số điểm vàng |
| TC-FE-PL-07-05 | Kết quả điểm 2.5 | Số điểm đỏ |
| TC-FE-PL-07-06 | Điểm assignment của Student (8 / 6 / 3) | Xanh / vàng / đỏ theo cùng quy tắc |
| TC-FE-PL-07-07 | Review answers | Đáp án đúng vẫn xanh, chọn sai vẫn đỏ |
| TC-FE-PL-07-08 | `git grep -n "Autosave active" frontend/src` | Không còn |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 13:22, nhánh: feature/UI-prototype_01
- **Đã làm gì:**
  - Xóa dòng text `{saveStatus === 'idle' && <span>Autosave active</span>}` trong `QuizTakeView.jsx`, khi idle không hiện gì; đặt `minHeight: 18px` cho subtitle để header không bị nhảy giật.
  - Tạo `src/utils/scoreTone.js` xuất `getScoreTone(score, max = 10)` và `scoreToneVars(tone)` theo ngưỡng FE-D-14: >= 0.8 success, >= 0.5 warning, < 0.5 danger, null/NaN neutral; sử dụng CSS custom property tokens, không hex.
  - Sửa `QuizResultView.jsx`: chuyển banner hoàn thành sang nền trung tính (`--color-surface-subtle`, viền `--color-border`, tiêu đề `--color-text`), chỉ tô màu con số điểm theo `scoreToneVars`. Giữ nguyên màu xanh/đỏ đúng/sai cho các đáp án câu hỏi chi tiết.
  - Sửa `AssignmentsTab.jsx`: hiển thị điểm assignment cho Student theo `scoreToneVars`, chuyển khung feedback sang nền trung tính.
  - Thêm seed data vào `mock/db.js`: thêm attempt điểm trung bình (5.0) và điểm thấp (2.5) cho `qz-3` để test đủ 3 mức màu.
  - Kiểm tra `git grep -n "Autosave active" frontend/src` hoàn toàn sạch.
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `src/components/class/QuizTakeView.jsx` — QuizTakeView — bỏ Autosave active, giữ minHeight.
  - `src/utils/scoreTone.js` — getScoreTone, scoreToneVars — tiện ích màu điểm theo ngưỡng FE-D-14.
  - `src/components/class/QuizResultView.jsx` — QuizResultView — banner trung tính, màu điểm theo tone.
  - `src/components/class/AssignmentsTab.jsx` — AssignmentsTab — áp dụng màu điểm theo tone cho assignment.
  - `src/mock/db.js` — bổ sung attempt trung bình & thấp cho qz-3.
  - `INDEX.md` — cập nhật trạng thái scoreTone.js và seed attempt thành Xong.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: Subtitle giữ minHeight 18px để không gây layout shift khi chuyển saving/saved/idle.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): Không.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): Giữ nguyên màu đúng/sai của các câu hỏi (xanh lá/đỏ) trong Review answers vì mang ý nghĩa đáp án, không phải thang điểm.
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường): TC-FE-PL-07-01..08 PASS, `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:** `npm run build` và kiểm tra `QuizTakeView`, `QuizResultView` trên trình duyệt.
