# Test PB-06 — G07 (Trạng thái), G06 (Account), G11 (Preview/Batch), G02 (Mobile 390px)

[Plan PB-06](../../../../plans/part-b/pb-06-status-account-docs-mobile.md) · [Spec Phần B](../../../part-b/spec.md) · [18 TC](../cases.md) · [Kiến trúc Code Test](../test-architecture.md) · [Kết quả](../results.md)

**Tập bắt buộc:** 4 phép kiểm (`GATE-PB-06-01`..`04`) bên dưới. Phải đạt cả 4 GATE cùng đủ 2 file unit test mới, bảng đo 4 viewport (`390`/`768`/`1105`/`1920`) trên đủ 12 màn hình và full BE/FE suite mới qua `PB-06` và khép Wave 3.

**Ranh giới:** Không thêm thư viện DOCX converter hay thư viện UI/icon mới; bảo toàn bố cục `768`/`1105`/`1920` của `STAB-12`. Không tuyên bố đạt `QA-01`, `QA-02` (50 users) hay `REL-01` từ task này.

## GATE-PB-06-01 — Bộ lọc nhóm trạng thái nâng cao (`G07`)

- **Đối chứng:** `TC-PB-15`; `AC-PB-G07`; `NFR-PB-01`, `NFR-PB-02`.
- **Code test bắt buộc:** `frontend/test/globalStatusFilter.test.js` (phân nhóm theo `serverTime` cho Student & Teacher, kết hợp lọc lớp, không dùng `Date.now()`).
- **Cách kiểm:** Chạy unit test + kiểm trình duyệt thật trên `/quizzes` và `/assignments` bằng cả Student và Teacher với fixture đủ Draft, Upcoming, Past due, Submitted/Returned, Ready to grade; kiểm kết hợp bộ lọc lớp và F5.
- **Mong đợi để Đạt:** Mọi nhóm lọc khớp 100% dữ liệu và giờ server, kết hợp bộ lọc lớp chính xác, không fallback mock.

## GATE-PB-06-02 — Switch account & UX Profile (`G06`)

- **Đối chứng:** `TC-PB-16`; `AC-PB-G06`; hồi quy `AU-03`, `AU-05`, `AU-06`, `STAB-07`.
- **Code test bắt buộc:** chạy `npm run test:auth` + hồi quy `AuthLogoutIntegrationTest`.
- **Cách kiểm:** Đăng nhập S1 (có `JWT1` + dữ liệu đã tải), mở menu tài khoản bằng chuột/bàn phím → bấm **Switch account** → thử dùng `JWT1` gọi API riêng tư → đăng nhập Teacher A; kiểm đổi Display Name & mật khẩu trên `/profile`.
- **Mong đợi để Đạt:** `JWT1` bị `401`, storage/cache S1 bị dọn sạch, đăng nhập Teacher A không thấy dữ liệu S1; đổi hồ sơ & mật khẩu hoạt động đúng `AU-05/06`, 100% tiếng Anh.

## GATE-PB-06-03 — Preview TXT/PDF thật & Upload nhiều Documents (`G11`)

- **Đối chứng:** `TC-PB-17`; `AC-PB-G11`; `NFR-PB-03`.
- **Code test bắt buộc:** `frontend/test/documentPreviewAndBatch.test.js` (phân loại preview `.txt`/`.pdf`/`.docx`, trình tự batch upload xử lý lỗi từng file độc lập).
- **Cách kiểm:** Trên trình duyệt thật: mở Preview với `.txt` chứa `<script>alert(1)</script>`, `.pdf` hợp lệ, `.docx` hợp lệ (và thử file đã bị xóa `404` / mất lớp `403`); chọn đồng thời 3 file (2 hợp lệ + 1 `.png` hoặc quá 10 MB) để upload.
- **Mong đợi để Đạt:** `.txt` hiển thị text thật đã escape (0 XSS), `.pdf` hiển thị PDF thật từ blob JWT và `revokeObjectURL` khi đóng, `.docx` hiện metadata + Download (0 sample giả), lỗi `403` không tự logout; batch upload tạo thành công 2 file hợp lệ và báo lỗi riêng file sai.

## GATE-PB-06-04 — Responsive Mobile `390×844` (`G02`) & Hồi quy chốt Wave 3

- **Đối chứng:** `TC-PB-18`; `AC-PB-G02`; hồi quy `STAB-03`, `STAB-05`, `STAB-08`, `STAB-12`.
- **Code test bắt buộc:** `mvn clean verify` toàn backend + `npm run test:all` + `npm run build`.
- **Cách kiểm:** Đo tự động trên trình duyệt thật (`document.documentElement.scrollWidth <= window.innerWidth`) cho đủ 12 nhóm màn hình (`/`, `/login`, `/register`, `/home`, `/notifications`, `/classes`, `/classes/:id/*`, `/documents`, `/quizzes`, `/assignments`, `/results`, `/profile`) tại `390×844`, `768`, `1105`, `1920`; kiểm Sidebar drawer mở/đóng bằng chuột, bàn phím và `Escape`.
- **Mong đợi để Đạt:** 100% màn hình đạt `scrollWidth <= innerWidth` ở cả 4 viewport, Sidebar drawer/header/footer/bảng không cắt hay đè chữ, 0 console/pageerror, toàn bộ BE/FE tests + build PASS.

## Ghi kết quả và xử lý lỗi

Ghi bảng đo 4 viewport, kết quả từng GATE, lệnh test và ảnh đối chiếu vào `evidence/part-b.md`, `evidence/ui.md`, `docs/ui-index.md`, [results.md](../results.md) và `CURRENT.md`. Gặp lỗi hoặc vỡ bố cục `768`/`1105`/`1920` → dừng hỏi Supervisor theo [execution-rules.md](../../../../plans/part-b/execution-rules.md).
