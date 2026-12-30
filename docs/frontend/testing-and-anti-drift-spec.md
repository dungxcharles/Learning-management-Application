# LearnClass Frontend — Đặc tả Kiểm thử, Nghiệm thu & Cơ chế Chống AI Drift

**Mã tài liệu:** `FE-SDD-05` · **Phiên bản:** `v2.2` · **Bước SDD:** Bước 6 (*Testing, Validation & Anti-Drift Engineering*)  
**Lịch sử chốt đặc tả trước triển khai:** `v1.0` (14/11/2026 — quy chuẩn DoD UI & kịch bản `TC-FE-*` trong `docs/tests/ui/`) → `v1.1` (18/11/2026 — kiểm thử máy trạng thái thuần bằng `node:test` 0-dependency theo `FE-D-06`) → `v1.2` (07/12/2026 — cổng kiểm GATE `STAB` trên trình duyệt thật) → `v2.0` (27/12/2026 — bộ test `PART-B` & kiểm toán bundle `dist/`) → `v2.1` (29/12/2026 — kiểm thử 3 múi giờ & luật quét tĩnh `sourceRules.test.js` / `specCompliance.test.js`) → `v2.2` (30/12/2026 — đồng bộ RTM 39 file test / 236 TC)  
**Tệp thực thi chuẩn:** [package.json](../../frontend/package.json) · [sourceRules.test.js](../../frontend/test/sourceRules.test.js) · [specCompliance.test.js](../../frontend/test/specCompliance.test.js) · [docs/tests/ui/README.md](../tests/ui/README.md) · [final-report.md](../handover/final-report.md)

---

## 1. Kiến trúc Kiểm thử 3 Tầng trong Ràng buộc `FE-D-06` (Zero External Dependencies)

Trong quy trình Frontend SDD phổ biến, ba tầng kiểm thử thường được minh họa bằng *Vitest / React Testing Library / Playwright*. Tuy nhiên, dự án LearnClass chốt quyết định **`FE-D-06` (không thêm bất kỳ dependency ngoài nào vào `frontend/package.json`)** để giữ chuỗi phụ thuộc tối giản, không bị lệch phiên bản giữa các máy thành viên và đóng gói gọn nhẹ.

Nhóm vẫn đạt đủ **3 tầng kiểm thử tương đương và khắt khe hơn** bằng kiến trúc kiểm thử thuần chuẩn:

| Tầng kiểm thử | Công cụ & Cơ chế của LearnClass | Tương đương chuẩn SDD | Phạm vi kiểm chứng thực tế |
|---|---|---|---|
| **Tầng 1 — Tĩnh & Luật Kiến trúc** | `node:test` quét tĩnh toàn bộ mã nguồn (`sourceRules.test.js` + `specCompliance.test.js`) | Linter / Architecture Fitness Functions | Màu token, font WOFF2, asset trên đĩa, định dạng ngày giờ, ranh giới tầng, cô lập mock, 100% tiếng Anh, chống XSS, đồng bộ Spec ↔ Code. |
| **Tầng 2 — Đơn vị & Máy trạng thái Thuần Đa Múi Giờ** | `node --test test/*.test.js` chạy ở **3 múi giờ** (`UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles`) | Vitest + Component Logic Testing | **39 file test** phủ toàn bộ logic thuần tách khỏi JSX (timer, autosave, submit lost-response, grading, polling, modal focus trap, toast lift, filter `serverTime`, visibility). |
| **Tầng 3 — Trình duyệt Thật & Kiểm toán Bundle** | `vite build` + kiểm toán `dist/assets/*.js` + Chromium thật nối Spring Boot JAR & PostgreSQL 15 bảng (`ddl-auto=validate`) | Playwright E2E + Release Audit | **27 bộ kịch bản UI** (`docs/tests/ui/*.md`), **578+ phép kiểm trình duyệt**, Demo 8 bước `Spec §12.7`, lưu log & ảnh vào `evidence/`. |

---

## 2. Mô hình 4 Lớp Khóa Chống AI Drift (Trả lời Trọng tâm Hội đồng)

Khi phát triển phần mềm cùng AI theo nhiều Sprint, hai rủi ro lớn nhất là:
1. **Spec Drift (Trôi đặc tả):** Qua nhiều phiên làm việc, AI quên quy ước ban đầu (tự viết mã màu `#hex`, tự thêm icon/tiếng Việt, gọi thẳng `axios` từ JSX, dùng `Date.now()` so hạn nộp, hoặc tự tạo file ngoài thiết kế).
2. **Self-Confirming Test Trap (Bẫy AI tự viết test xác nhận code sai):** Nếu để AI tự viết code rồi nhìn vào chính code đó để viết unit test, code hiểu sai Spec sẽ sinh ra test cũng sai theo nhưng vẫn báo xanh.

LearnClass giải quyết triệt để bằng **Mô hình 4 Lớp Khóa Chống Drift (4-Layer Anti-Drift Harness)**:

```mermaid
flowchart TD
    L1["Lớp 1: Structured Context & Frozen Decisions\n(AGENTS.md + Spec > ui-spec > mockup + FE-D-01..36 + Dừng & Hỏi)"]
    L2["Lớp 2: Executable Spec-Guard Tests\n(sourceRules.test.js + specCompliance.test.js — quét tĩnh mã nguồn)"]
    L3["Lớp 3: Spec-Derived Boundary & 3-Timezone Unit Tests\n(Tách pure logic .js; test ca biên AC chạy trên UTC / GMT+7 / PST)"]
    L4["Lớp 4: Zero-Trust Audit, Bundle Audit & Live Browser GATE\n(dist/ audit + Chromium thật nối Spring Boot/PostgreSQL + evidence/)"]

    L1 --> L2 --> L3 --> L4
    L4 -.->|"Phát hiện lệch (AUD / SUP / KD / KT)"| L2
```

- **Lớp 1 — Khóa Ngữ cảnh Đầu vào:** Điều hướng qua `AGENTS.md` để AI chỉ nạp đúng tài liệu liên quan (tránh nhiễu ngữ cảnh theo Slide 12), cố định thứ tự ưu tiên nguồn sự thật và buộc **dừng hỏi** khi gặp quyết định mở (`Unresolved`).
- **Lớp 2 — Biến Spec thành Mã Kiểm Tra Bắt Buộc (`Executable Spec`):** Mọi quy tắc bất biến của Design Spec, Component Spec và Technical Spec được mã hóa thành test chạy tự động trong `npm run test:all`. AI không thể vô tình phá vỡ luật mà vẫn qua được bài kiểm.
- **Lớp 3 — Viết Test từ Bảng Điều kiện Biên của Spec & Ép 3 Múi Giờ:** Assertion xuất phát trực tiếp từ bảng AC và ngoại lệ (`Spec §11`, `§12`): `serverTime === deadline` vs `deadline + 1µs`, điểm `0` khác `null → "—"`, mất phản hồi mạng, `409 Conflict`, đổi tài khoản khi request cũ chưa về; chạy trên 3 múi giờ hệ điều hành để loại bỏ giả định môi trường.
- **Lớp 4 — Kiểm định Độc lập Zero-Trust & Cổng Bằng chứng (`evidence/`):** Tách biệt phiên code với các đợt kiểm định độc lập (`AUD-01..09`, `SUP-01..23`, `KD-01..13`, `KT-001..025`), kiểm gói build `dist/` không rò mock và xác minh trên trình duyệt thật nối Backend/DB thật trước khi chốt `CURRENT.md`.

---

## 3. Đặc tả Bộ Luật Kiểm tra Tự động Chống Drift (`sourceRules.test.js` & `specCompliance.test.js`)

| Mã luật | Quy tắc Spec được bảo vệ | File test thực thi | Cơ chế quét & Điều kiện PASS |
|---|---|---|---|
| `DRIFT-01` | Chỉ khai báo màu trong `tokens.css` (`FE-D-09`, `KT-024`) | `sourceRules.test.js` | Quét 0 kết quả `#hex`, `rgb()`, `hsl()` ngoài `tokens.css` (trừ bridge WebGL `HeroShaderBackground.jsx`). |
| `DRIFT-02` | Font tự phục vụ WOFF2 + giấy phép OFL, 0 Google Fonts (`KT-024`) | `sourceRules.test.js` | Kiểm `index.html`, `fonts.css`, header nhị phân `wOF2` của 4 file font và 2 file `*-OFL.txt`. |
| `DRIFT-03` | 100% slot trong `ASSET_MANIFEST` có file thật trên đĩa (`KT-024`) | `sourceRules.test.js` | Kiểm `existsSync` cho mọi `src` và `poster` trong `public/`. |
| `DRIFT-04` | Chỉ định dạng ngày giờ qua `utils/dateTime.js` (`KT-005`) | `sourceRules.test.js` | 0 lệnh gọi `toLocaleDateString` / `Intl.DateTimeFormat` trong `src/`. |
| `DRIFT-05` | Hàng bảng click được phải có `<button>` thật (`KT-004`) | `sourceRules.test.js` | Mọi `<tr onClick=...>` trong `.jsx` bắt buộc chứa `<button>`. |
| `DRIFT-06` | Bảo vệ hồi quy `KT-010`, `KT-016`, `PM-08`, `PM-09`, `PM-10` | `sourceRules.test.js` | Kiểm reset Edit Class modal, `@container` 3/6 cột KPI, canvas nền Welcome, `mascot.play('assign')` 1 lần, `overflow-x: clip` ở Tutorials. |
| `DRIFT-07` | Ranh giới phân tầng `UI → Service → Axios` (`Technical Spec §1`) | `specCompliance.test.js` | 0 file trong `src/pages/` hoặc `src/components/` import trực tiếp `api/axios`. |
| `DRIFT-08` | Cô lập `mock/db.js` chỉ ở `DemoStatesPage` & `import.meta.env.DEV` | `specCompliance.test.js` | Ngoài `src/mock/`, chỉ `DemoStatesPage.jsx` được tham chiếu `mock/db.js`; `routes.jsx` bắt buộc khóa bằng `import.meta.env.DEV`. |
| `DRIFT-09` | 0 dependency ngoài & 0 thư viện icon (`FE-D-05`, `FE-D-06`) | `specCompliance.test.js` | Khóa đúng tập gói đã duyệt trong `frontend/package.json` (`axios`, `react`, `react-dom`, `react-router-dom`, `@vitejs/plugin-react`, `vite`). |
| `DRIFT-10` | Giao diện sản phẩm 100% tiếng Anh (`FE-D-02`) | `specCompliance.test.js` | Quét toàn bộ mã thực thi sản phẩm trong `src/` (loại comment `//`, `/* */` và phần chỉ DEV `src/mock/`, `DemoStatesPage.jsx`) có **0 ký tự tiếng Việt có dấu** lọt ra UI. |
| `DRIFT-11` | Chống XSS trên giao diện (`Technical Spec §4`) | `specCompliance.test.js` | 0 xuất hiện `dangerouslySetInnerHTML` hoặc `eval(` trong toàn bộ `src/`. |
| `DRIFT-12` | Hạn nộp dùng `serverTime`, không dùng `Date.now()` (`Spec §5.2`) | `specCompliance.test.js` | `globalStatusFilter.js`, `quizEditPolicy.js`, `assignmentSavePublish.js` có 0 lệnh gọi `Date.now()`. |
| `DRIFT-13` | Đồng bộ 1-1 Mã nguồn Thực tế ↔ Hồ sơ Spec (`Component/Tech Spec`) | `specCompliance.test.js` | Đủ 6 file trong `docs/frontend/` và **100% file trong `src/{pages,components,hooks,services}`** đều có mặt trong `component-spec.md` hoặc `technical-spec.md`. |

---

## 4. Ma trận Truy vết Yêu cầu ↔ Kiểm thử (Frontend RTM)

### 4.1. Danh mục 39 file Unit & Spec-Guard Tests (`frontend/test/*.test.js`)

| Nhóm lệnh `npm run` | File test (`frontend/test/`) | Số TC | Miền & Mã yêu cầu được bảo vệ |
|---|---|---:|---|
| `test:auth` | `authErrorHandling.test.js` | 19 | `AU-01..06`, `STAB-02`, `G06`, `SUP-10`, `KD-04/05/11` |
| `test:classes` | `classVisibility.test.js` | 10 | `CL-01..06`, `PB-04 (G08)`, `AUD-03`, `SUP-09`, `KD-10` |
| `test:documents` | `documentFileSelection.test.js`, `documentMenuPosition.test.js`, `documentPreviewAndBatch.test.js` | 15 | `DOC-01..05`, `STAB-05`, `PB-06.03 (G11)` |
| `test:quiz` | `quizAutosaveQueue.test.js`, `quizDraftStorage.test.js`, `quizEditPolicy.test.js`, `quizResultAdapter.test.js`, `quizSubmitSnapshot.test.js`, `quizTimer.test.js` | 48 | `QZ-01..11`, `PM-01`, `PM-02`, `KD-08` |
| `test:grading` | `assignmentGrading.test.js` | 5 | `AS-07`, `AS-08`, `CR 1c5194f` (`fileVersion`) |
| `test:progress` | `assignmentProgress.test.js`, `quizProgress.test.js` | 8 | `LP-01..04`, `AUD-04` |
| `test:stream` | `streamData.test.js` | 12 | `FE-D-11`, `STAB-09` (`publishedAt ?? createdAt`) |
| `test:overview` | `overviewData.test.js`, `overviewDocumentsData.test.js`, `overviewHomeData.test.js`, `overviewResultsData.test.js`, `globalStatusFilter.test.js` | 26 | `STAB-08`, `PB-01 (B07/B09/B10)`, `PB-06.01 (G07)`, `AUD-05` |
| `test:notifications` | `notificationData.test.js` | 18 | `STAB-11`, `PB-05` (7 loại + `Mark all as read`) |
| `test:polish` | `documentAutofill.test.js`, `assignmentSavePublish.test.js`, `quizPresets.test.js` | 12 | `PB-02.03/04 (G11/G12/G13)` |
| Chỉ trong `test:all` (15 file) | `breadcrumbTrail.test.js` (4), `classFormErrors.test.js` (5), `clipboard.test.js` (2), `documentSaveError.test.js` (3), `formatCount.test.js` (2), `mascotAndWelcome.test.js` (5), `modalBehavior.test.js` (4), `passwordRules.test.js` (1), `progressPolling.test.js` (3), `quizSave.test.js` (5), `scoreAndDateFormat.test.js` (6), `sourceRules.test.js` (10), `toastPlacement.test.js` (3), `unsavedChangesRegistry.test.js` (3), **`specCompliance.test.js` (7)** | 63 | `RMK-03.01/04.03`, `PM-03..10`, `KT-002..024`, `SUP-16/19/21`, `FE-MO-03`, và **7 luật khóa đồng bộ Spec ↔ Code (`DRIFT-07..13`)** |

### 4.2. Ánh xạ 27 Bộ Kịch bản Kiểm thử Trình duyệt (`docs/tests/ui/*.md`)

| Nhóm kịch bản | File trong `docs/tests/ui/` | Wireframe liên kết | Bằng chứng thực thi |
|---|---|---|---|
| **Nền tảng & Hệ thống** | `fe-set-01.md`, `fe-sys-01.md`, `fe-qa-01.md` | `WF-04`, `WF-05`, `WF-25`, `WF-26` | [evidence/ui.md](../../evidence/ui.md) |
| **Welcome & Motion/Mascot** | `fe-wel-01.md`..`fe-wel-07.md`, `fe-wel-v2.md`, `fe-mo-03.md`, `fe-mo-04.md` | `WF-01` | [evidence/ui.md](../../evidence/ui.md), [evidence/kt-remediation.md](../../evidence/kt-remediation.md) |
| **Tài khoản & Lớp & Tài liệu** | `fe-auth-01.md`, `fe-cls-01.md`, `fe-doc-01.md` | `WF-02`, `WF-03`, `WF-06`, `WF-09`, `WF-13`, `WF-15`, `WF-23` | [evidence/sprint-1.md](../../evidence/sprint-1.md), [evidence/stabilization.md](../../evidence/stabilization.md) |
| **Quiz, Assignment & Progress** | `fe-qz-01.md`..`fe-qz-03.md`, `fe-as-01.md`..`fe-as-03.md`, `fe-prg-01.md` | `WF-16`..`WF-22`, `WF-24` | [evidence/sprint-2.md](../../evidence/sprint-2.md), [evidence/sprint-3.md](../../evidence/sprint-3.md) |
| **Bám Mockup Core UI** | `fe-vis-01.md`..`fe-vis-04.md` | `WF-04`, `WF-09`, `WF-13`, `WF-15`, `WF-18`..`WF-24` | [evidence/ui.md](../../evidence/ui.md), [evidence/part-b.md](../../evidence/part-b.md), [evidence/remark-desktop.md](../../evidence/remark-desktop.md) |

---

## 5. Quy trình Kiểm chứng Chuẩn cho Mọi Thay đổi Frontend (Verification Runbook)

```powershell
# Chạy tại thư mục frontend/
$env:TZ = "UTC"; npm run test:all
$env:TZ = "Asia/Ho_Chi_Minh"; npm run test:all
$env:TZ = "America/Los_Angeles"; npm run test:all
npm run build
```

- **Tiêu chí Đạt:** 100% test cases (bao gồm `sourceRules.test.js` và `specCompliance.test.js`) PASS trên cả 3 múi giờ; `vite build` thành công với `0` lỗi và `0` chunk `DemoStatesPage` trong `frontend/dist/assets/`.
- **Minh bạch phạm vi trình duyệt:** Toàn bộ kịch bản E2E đã kiểm đạt trên **Chromium**; **Microsoft Edge** và **Mozilla Firefox** giữ trạng thái **`Chưa chạy`** do giới hạn môi trường kiểm thử tự động (ghi rõ trong [final-report.md](../handover/final-report.md)).
