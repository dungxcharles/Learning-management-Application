# Test PB-02 — Gói UI/UX Polish không đổi Schema (`G01, G03, G04, G05, G11-nhẹ, G12-nhẹ, G13`)

[Plan PB-02](../../../../plans/part-b/pb-02-ui-polish.md) · [Spec Phần B](../../../part-b/spec.md) · [18 TC](../cases.md) · [Kiến trúc Code Test](../test-architecture.md) · [Kết quả](../results.md)

**Tập bắt buộc:** 4 phép kiểm (`GATE-PB-02-01`..`04`) bên dưới. Phải đạt cả 4 GATE cùng đủ 3 file unit test mới và kiểm trình duyệt thật mới qua `PB-02`.

**Ranh giới:** Không sửa backend, không sửa schema DB, không làm preview TXT/PDF thật (`PB-06`) hay nhiều file Assignment (`V003`). Bảo toàn 100% `STAB-02..05`, `AS-09`, `QZ-11`.

## GATE-PB-02-01 — Welcome Logo scroll (`G01`) & CTA Get started (`G03`)

- **Đối chứng:** `TC-PB-06`; `AC-PB-POL-01`, `AC-PB-POL-02`.
- **Cách kiểm:** Mở `/` trên trình duyệt thật, cuộn xuống cuối trang rồi bấm logo (thử cả mặc định và `prefers-reduced-motion: reduce`); bấm **Get started** và **Sign in** bằng chuột & bàn phím.
- **Mong đợi để Đạt:** Logo cuộn về đầu trang đúng hành vi chuyển động; **Get started** mở `/register`; **Sign in** mở `/login`; 0 console/pageerror.

## GATE-PB-02-02 — Đồng bộ Auth tiếng Anh (`G04`) & Show/Hide mật khẩu (`G05`) + Hồi quy `STAB-02`

- **Đối chứng:** `TC-PB-07`; `AC-PB-POL-03`, `AC-PB-POL-04`; hồi quy `STAB-02`.
- **Code test bắt buộc:** chạy `npm run test:auth`.
- **Cách kiểm:** Kiểm trực quan `/login` và `/register` ở `768`/`1280` (rà 0 chữ tiếng Việt trên UI/artwork); tại `/register` nhập cả 2 ô mật khẩu, bật/tắt Show/Hide bằng chuột & bàn phím; thử Login sai mật khẩu (`401 AUTH_INVALID`) và Register trùng username (kể cả khác hoa/thường).
- **Mong đợi để Đạt:** 100% tiếng Anh, layout đồng bộ, 2 nút Show/Hide độc lập có `aria-label`/`aria-pressed` và giữ nguyên text đang nhập; mọi hành vi `STAB-02` vẫn Đạt.

## GATE-PB-02-03 — Autofill Document Title & bỏ Sample Content giả (`G11-nhẹ`)

- **Đối chứng:** `TC-PB-08`; `AC-PB-POL-05`.
- **Code test bắt buộc:** `frontend/test/documentAutofill.test.js` (trống → autofill, đổi file khi chưa sửa tay → cập nhật, đã sửa tay → không ghi đè, tên file nhiều dấu chấm `a.b.pdf → a.b`).
- **Cách kiểm:** Chạy unit test + kiểm trình duyệt thật trên Upload/Edit Document và `DocumentPreviewModal`.
- **Mong đợi để Đạt:** Autofill đúng quy tắc không ghi đè tiêu đề đã gõ tay; `DocumentPreviewModal` không còn chuỗi `Sample Content` giả, hiển thị metadata trung thực + nút Open/Download; upload/edit/bytes file giữ nguyên.

## GATE-PB-02-04 — Save & Publish Assignment (`G12-nhẹ`), Quiz Presets & GMT+7 (`G13`) + Hồi quy

- **Đối chứng:** `TC-PB-09`, `TC-PB-10`; `AC-PB-POL-06`, `AC-PB-POL-07`; hồi quy `AS-09`, `QZ-11`.
- **Code test bắt buộc:** `frontend/test/assignmentSavePublish.test.js` (chống tạo trùng Draft khi Publish fail + chặn double-submit), `frontend/test/quizPresets.test.js` (preset `15/30/45/60/90`, nhập tay `1..180`, khóa `QZ-11`) + `npm run test:all` + `npm run build`.
- **Cách kiểm:** Trên trình duyệt thật thử **Save & Publish** khi thiếu Deadline rồi sửa & bấm lại (đối chiếu DB chỉ đúng 1 Assignment + Deadline microsecond đúng); kiểm preset Quiz trên bài 0 Attempt và >= 1 Attempt; kiểm nhãn `GMT+7` trên card Quiz/Assignment.
- **Mong đợi để Đạt:** 0 bản ghi trùng, khóa `AS-09`/`QZ-11` giữ nguyên, nhãn `GMT+7` rõ ràng, toàn bộ frontend tests + `npm run build` PASS, 0 console/pageerror.

## Ghi kết quả và xử lý lỗi

Ghi kết quả từng GATE, lệnh test, ảnh đối chiếu trước–sau vào `evidence/part-b.md`, `evidence/ui.md`, `docs/ui-index.md`, [results.md](../results.md) và `CURRENT.md`. Gặp lỗi hoặc mâu thuẫn → dừng hỏi Supervisor theo [execution-rules.md](../../../../plans/part-b/execution-rules.md).
