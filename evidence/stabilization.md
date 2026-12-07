# Evidence đợt ổn định STAB

## STAB-00 — 07/12/2026 17:20 (UTC+07:00), chuẩn bị tài liệu

- **Nhánh/người thực hiện:** `feat/stabilization-navigation`, tách từ `SE-ver2`/`4d26bdc`; Codex, một worker. Nhánh được tạo theo yêu cầu người dùng; giữ CURRENT và các evidence/DOCX chưa commit từ phiên trước. Chưa commit/push/merge.
- **Phạm vi được giao:** lưu bộ AC đã duyệt thành đặc tả riêng, từ đó lập plan và test đối chiếu để sửa dần. Phiên này là chuẩn bị tài liệu và nhánh; chưa bắt đầu task code. Nguồn quyết định: người dùng chọn 1A–4A, 5B, 6A–8A, sau đó duyệt bộ AC cuối; bao gồm quy tắc score không đổi/feedback-only không notification.
- **Đầu ra:** [đặc tả nguồn](../docs/stabilization/spec.md), [bản Word](../docs/stabilization/spec.docx), [plan](../plans/stabilization/README.md), [ma trận AC/TC](../docs/tests/stabilization/README.md), [43 testcase](../docs/tests/stabilization/cases.md); Spec gốc/PLAN/test index được gắn đường dẫn và quy tắc áp dụng bổ sung. Không định nghĩa hai Spec ngang quyền, không rewrite baseline hoặc đổi mã AC cũ.
- **Đối chiếu source có giới hạn:** route `/home`, `/documents`, `/results` và account footer cũ; notificationService đọc mock và read state in-memory; Quiz/Assignment hiện chưa có publishedAt. Plan có task contract/migration trước code phụ thuộc. Đây là nhận định tĩnh, không phải test runtime.
- **Nghiệm thu STAB-00 — tài liệu Đạt:** kiểm 20 AC active trùng ma trận, 3 mã rút khỏi đợt giữ nguyên, 43 TC duy nhất, mọi TC được ma trận tham chiếu đều tồn tại; link nội bộ mới không thiếu đích. Plan có task/phụ thuộc/gate, tổng giờ 40–71 cơ sở, 50–89 sau dự phòng; không dùng estimate của gói cũ. `git diff --check` PASS; không có diff source backend/frontend.
- **Kiểm Word:** python-docx bundled tạo bản đọc từ spec.md, đủ 18 mục và 20 AC. Word chạy ẩn mở DOCX read-only, xuất PDF nội bộ; pypdfium2 bundled render và xem toàn bộ 8 trang PASS: bảng lặp header qua trang, nhãn/tiếng Việt/số trang đọc được, không clip/đè chữ, không trang trắng. Không sửa báo cáo Word nguồn hoặc ứng dụng đang chạy.
- **Bằng chứng nội bộ:** `logs/build_stab_spec.py`, `logs/stabilization-docs-20261207/content-checks.json`, `render-checks.json`, `spec-preview.pdf`, `page-1.png`..`page-8.png` (gitignore). Các kiểm này chứng minh tài liệu đầy đủ/hiển thị đúng, không chứng nhận hành vi ứng dụng.
- **Chưa chạy:** cả 43 TC ứng dụng, suite/backend/frontend, browser/runtime/migration. Đây mới là testcase mô tả, chưa tạo test code tự động; thiết kế hợp đồng và migration còn ở STAB-06. Không đánh dấu bất kỳ AC sản phẩm đã PASS, không dùng số PASS baseline làm kết quả đợt này.
- **Next action:** đọc STAB-01 trong plan, TC-STAB-BASE-01 và CURRENT khi bắt đầu lượt sửa; kiểm source/PID/cổng/DB thực tế, chuẩn bị DB thử UTF-8 riêng. Giữ mọi thay đổi local, dữ liệu và server người dùng; chưa commit/push.

## STAB-00 — 07/12/2026 17:55 (UTC+07:00), viết lại spec v1.1 theo mẫu người dùng

- **Nhánh/người thực hiện:** `feat/stabilization-navigation`, HEAD `4d26bdc`; Codex, một worker. Giữ toàn bộ thay đổi local từ trước; chưa commit/push.
- **Yêu cầu:** người dùng muốn mọi việc cần triển khai tập trung bên trên, việc để sau chỉ tổng hợp ở cuối, đồng thời viết rõ thanh bên NAV. Đối chiếu bản AC người dùng dán tại `C:/Users/Trung/.codex/attachments/56bb195e-975e-4f3f-a1d8-cb343d1b6faa/Pasted text.txt`; dùng làm tài liệu tham khảo, không coi các phát biểu lịch sử trong bản dán là lệnh thực hiện mới.
- **Đầu ra:** viết lại [spec nguồn v1.1](../docs/stabilization/spec.md) và tạo [Word v1.1](../docs/stabilization/spec-v1.1.docx). Phần A gồm các nhóm 1–7: đăng nhập/đăng ký; form/bố cục; sidebar/header; Quizzes/Assignments toàn cục; Stream; Notifications; điều kiện triển khai và nghiệm thu. AC đặt ngay trong nhóm liên quan. Phần B mục 8 ở cuối tổng hợp B07/B09/B10 và các mở rộng G/Notifications/roadmap, chưa triển khai. Bản Word v1.0 được giữ làm lịch sử.
- **Làm rõ NAV:** cùng sidebar trái cho Teacher/Student với đúng thứ tự Notifications → Classes → Quizzes → Assignments; Quiz/Assignment là danh sách toàn cục có lọc lớp. View profile / Sign out chuyển lên menu tài khoản trên header; Classes là trang mặc định và mục active cho nội dung trong lớp. Ghi rõ redirect ba URL cũ và giữ các tab/quyền bên trong lớp. Đây là diễn đạt cụ thể các lựa chọn đã duyệt, chưa sửa giao diện ứng dụng.
- **Phạm vi giữ nguyên:** đủ 20 AC active, mã không đổi, nội dung AC đã duyệt được đối chiếu với bản dán; câu về Change account/hộp thoại mới của NAV-03 được chuyển xuống backlog cuối tài liệu. Ba AC rút khỏi đợt chỉ ở Phần B, không được tính đã sửa. Không thay quyền, hợp đồng API/schema hoặc thêm tính năng ngoài phạm vi đã chốt.
- **Đồng bộ tham chiếu:** cập nhật nhãn v1.1 tại Spec gốc/plan, thay tham chiếu cấu trúc cũ bằng Phần A/B và mục 7.3; làm rõ expected của TC-STAB-NAV-01 theo sidebar/header. Giữ 43 TC duy nhất và ma trận AC/TC; đây vẫn là kịch bản mô tả, chưa phải test code.
- **Kiểm tài liệu — Đạt:** kiểm đủ 20 AC, 43 TC, mọi mã TC tham chiếu tồn tại, nội dung AC khớp bản duyệt, sidebar đúng thứ tự, việc để sau chỉ ở cuối và link nội bộ không thiếu đích. Tổng estimate vẫn 40–71 giờ cơ sở. Word có đủ Phần A/B và các nhóm 1–8. `git diff --check` PASS; không có diff backend/frontend.
- **Kiểm hiển thị — Đạt:** tạo DOCX bằng python-docx bundled; Word chạy ẩn mở bản này read-only và xuất PDF nội bộ, pypdfium2 render. Đã xem toàn bộ **7 trang cuối**: 6 trang Phần A, 1 trang Phần B; không clip/đè chữ, không trang trắng hoặc trang gần trống, bảng lặp header qua trang, tiếng Việt/số trang đọc được.
- **Bằng chứng nội bộ:** `logs/build_stab_spec_v11.py`, `logs/stabilization-docs-v11-20261207/content-checks.json`, `handoff-checks.json`; `final-render/render-checks.json`, `final-render/spec-preview.pdf`, `final-render/page-1.png`..`page-7.png` dưới cùng thư mục log. Bản trước sửa được lưu tại `before-rewrite-v10-spec.md` và `.docx` trong thư mục đó. Log/render là tài liệu nội bộ đã gitignore.
- **Lưu ý phép kiểm phụ:** lượt quét khoảng trắng ban đầu bao gồm cả xuống dòng Markdown có sẵn của toàn bộ Spec gốc nên báo lỗi ngoài phần sửa. Đã sửa phạm vi checker sang tài liệu mới/cập nhật và dùng `git diff --check` cho các dòng thay đổi; chạy lại PASS, không sửa định dạng baseline.
- **Chưa chạy/giới hạn:** không kiểm runtime, không chạy 43 TC hay suite/backend/frontend/browser/migration; không sửa source hoặc DB, không khởi động/dừng server. Kết quả Đạt chỉ áp dụng đầu ra tài liệu STAB-00, không chứng nhận AC sản phẩm đã đạt.
- **Next action:** người dùng review bản Word v1.1. Khi bắt đầu sửa code, mở STAB-01 và TC-STAB-BASE-01, xác minh runtime/DB thử UTF-8 riêng trước triển khai; giữ dữ liệu và server người dùng.

<a id="stab-plan-20261207"></a>

## STAB-00 — 07/12/2026 18:18 (UTC+07:00), plan 7 chặng và test từng task

- **Nhánh/người thực hiện:** `feat/stabilization-navigation`, HEAD `4d26bdc`; Codex, một worker. Giữ các thay đổi local từ các phiên trước; không commit/push/merge.
- **Phạm vi được giao:** từ spec v1.1 viết plan theo cây 7 chặng đã thống nhất, tạo thư mục test tương ứng; mỗi task phải đủ mọi test Đạt mới được qua; gặp khó khăn/chặn phải dừng hỏi và chờ ý kiến. Chỉ chuẩn bị tài liệu, chưa giao code hoặc chạy ứng dụng.
- **Đầu ra:** [mục lục plan](../plans/stabilization/README.md), 7 README chặng và 13 file task STAB-00..12, tổng 55 step. [Bộ test](../docs/tests/stabilization/README.md) có 7 thư mục tương ứng và 13 file task, tổng 59 phép kiểm GATE bắt buộc (5 tài liệu + 54 triển khai/nghiệm thu). Giữ [43 TC nguồn](../docs/tests/stabilization/cases.md), [ma trận kiểm đầy đủ TC→task](../docs/tests/stabilization/coverage.md) và [bảng kết quả hiện hành](../docs/tests/stabilization/results.md). PLAN/test index/CURRENT đã dẫn tới cấu trúc mới.
- **Cách thực hiện:** [execution-rules.md](../plans/stabilization/execution-rules.md) yêu cầu bám Phần A, đủ toàn bộ test/biến thể của step/task và evidence thực tế, không dùng N/A/skipped/Chưa chạy để qua; dừng và hỏi đúng quyết định khi test lỗi, thiếu điều kiện, mâu thuẫn, khó khăn ngoài phương án đã chốt hoặc cần đổi nghiệp vụ/hợp đồng/phạm vi. Chờ trả lời trước khi chạy tiếp hoặc chuyển task, không nhảy việc để né chặn; sau quyết định vẫn phải kiểm lại. Mỗi file task và test đều dẫn quy tắc và ghi yêu cầu này.
- **Ranh giới nghiệm thu:** STAB-06 kiểm thiết kế/schema/harness; DATA-02 production chạy đủ ở STAB-10/12. STAB-07 kiểm shell/account, chưa chốt trọn NAV-01/04; tích hợp trang ở STAB-08/11/12. STAB-10 kiểm backend thật, STAB-11/12 kiểm browser. STAB-09.01 chỉ kiểm metadata, không yêu cầu UI Stream chưa được nối; trọn STREAM-02 kiểm sau nối UI. Tất cả 43 TC đều có chỗ kiểm đầy đủ và đều quay lại STAB-12, không bỏ TC để vượt gate.
- **Giữ phạm vi/estimate:** spec Markdown, Word v1.1 và nội dung 43 TC gốc được so hash trước-sau, không đổi. Giữ đúng 20 AC; việc Phần B chưa đưa vào triển khai. STAB-10 thêm phụ thuộc kỹ thuật STAB-09 để kiểm producer trên luồng Publish thật. Tổng giờ cơ sở vẫn 40–71, có 25% dự phòng khoảng 50–89; không thêm tính năng bằng cách chia checklist.

### Kết quả kiểm bắt buộc STAB-00

| Mã kiểm | Expected | Actual và bằng chứng | Kết quả |
|---|---|---|---|
| GATE-STAB-00-01 | Phạm vi và mã yêu cầu/kịch bản giữ nguyên | 20 AC trong spec khớp ma trận và bảng kết quả; đủ 43 TC duy nhất. Hash spec.md, Word v1.1 và cases.md không đổi; Phần B không thành task triển khai. | Đạt |
| GATE-STAB-00-02 | Mỗi task/step có test, link tồn tại | 7 chặng; 13 file plan ↔ 13 file test; 55 step đều dẫn tới GATE tồn tại, 59 GATE duy nhất; 46 file Markdown và toàn bộ link nội bộ đã kiểm. Chi tiết tại structure-checks.json. | Đạt |
| GATE-STAB-00-03 | Phụ thuộc hợp lệ, chặn không bị bỏ qua | Rà thủ công thứ tự và nội dung gate 06/07/09/10/11/12; phụ thuộc đều về task trước, không vòng. Quy tắc hỏi/chờ có trong file chung và mọi task; gate thành phần không thay TC tích hợp. | Đạt |
| GATE-STAB-00-04 | Chỉ sửa tài liệu, không mất local/source | git diff --check PASS; không diff hoặc source mới trong backend/frontend; spec/Word/cases giữ hash. Không tác động runtime/DB hoặc Git ngoài đọc status/diff. Snapshot plan/test index cũ giữ trong log. | Đạt |
| GATE-STAB-00-05 | Tìm được việc tiếp theo và bằng chứng, không PASS giả sản phẩm | CURRENT có một Next action: review tài liệu; khi giao code bắt đầu STAB-01.01. Results chỉ STAB-00 Đạt, STAB-01..12 và 20 AC ứng dụng Chưa chạy; evidence phân biệt tài liệu/test sản phẩm. | Đạt |

- **Lệnh/phép kiểm:** Python bundled chạy `logs/stabilization-plan-20261207/check_plan.py`: kiểm tồn tại link, cột bảng Markdown, số/mã task-step-GATE, mỗi step có test, tập AC/TC, phụ thuộc không vòng, tổng estimate, lệnh npm có thật, hash nguồn, diff và source untracked. Rà thủ công mức kiểm/expected và các đường đi CURRENT→plan→test→spec/evidence. Log `structure-checks.json` ghi PASS; không phải test sản phẩm.
- **Lịch sử checker:** lượt đầu quét cấu trúc phát hiện chuỗi kiểm quá chặt (`chờ trả lời` so với câu thực tế `Chờ câu trả lời rõ ràng`) và console Python Windows không xuất được tiếng Việt. Nội dung đã có quy tắc chờ; sửa checker khớp câu đầy đủ và xuất UTF-8, chạy lại PASS. Bản kết quả đầu giữ `structure-checks-initial.json`; không thay expected sản phẩm hoặc bỏ kiểm.
- **Bằng chứng nội bộ:** `logs/stabilization-plan-20261207/write_plan.py`, `check_plan.py`, `manifest.json`, `structure-checks.json`; `plan-before.md`, `tests-before.md` lưu hai index cũ trước khi tách. Log đã gitignore, tài liệu chính ở plans/docs. Link `Skills/Plan_skill.md` trong AGENTS vẫn thiếu từ trước; lượt này tìm không có và dùng quy trình/plan hiện có, không tự sửa quy tắc chung.
- **Chưa chạy:** mọi GATE của STAB-01..12, cả 43 TC ứng dụng, test backend/frontend, build, browser, migration và runtime. Test mới là checklist/kịch bản; test code tự động phù hợp sẽ được viết khi triển khai task. Không cập nhật API/ERD/schema hoặc source ứng dụng trong phiên này.
- **Next action:** người dùng review plan/test. Khi được giao triển khai, bắt đầu STAB-01.01/GATE-STAB-01-01, kiểm actual runtime/DB trước bước setup; giữ dữ liệu/server người dùng và thay đổi local.

<a id="stab-evidence-standard-20261207"></a>

## 07/12/2026 18:37 (UTC+07:00) — Cập nhật quy chuẩn ảnh, báo cáo từng bước và CURRENT

- **Nhánh/người thực hiện:** `feat/stabilization-navigation`, HEAD `4d26bdc`; Codex, một worker. Giữ thay đổi local và toàn bộ lịch sử bàn giao; không commit/push/merge.
- **Phạm vi được giao:** người dùng đồng ý đề xuất báo cáo sáu phần, ảnh trước–sau theo loại bước, thư mục task/step/run, giữ các lượt cũ, cập nhật CURRENT theo mốc và chỉ qua bước khi đủ test lẫn bàn giao. Lượt này cập nhật quy chuẩn/tài liệu, không thực hiện một step ứng dụng hoặc tạo ảnh hồi tố cho các bước tài liệu đã chạy trước mốc duyệt.
- **Đầu ra:** [quy chuẩn chính](../plans/stabilization/evidence-rules.md), [hướng dẫn thư mục bằng chứng](stabilization/README.md), [mẫu report.md sáu phần](stabilization/templates/step-report.md). AGENTS có quy tắc bắt buộc cho STAB; TEAMWORK, execution-rules và mục lục plan/test dẫn tới cùng nguồn. Toàn bộ 13 file task và 13 file test được gắn điều kiện bàn giao của mỗi step. Results ghi rõ kết quả test và điều kiện chốt bước, CURRENT lưu mốc cuối và Next action.
- **Nội dung đã chốt:** trước/sau cùng tình huống/role/fixture/viewport khi áp dụng; đủ biến thể bắt buộc, ảnh thực và log/diff gốc theo loại UI/backend/tài liệu/chức năng mới. Thu trước khi sửa, giữ ảnh gốc, không dựng ảnh hoặc tạo ảnh hồi tố. Lưu `evidence/stabilization/<TASK>/<STEP>/run-nn/`, lượt kiểm lại giữ run mới. Mẫu có metadata source/build/môi trường, sáu phần và sáu điều kiện chốt.
- **CURRENT và dừng hỏi:** cập nhật khi bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên; ghi task/step, tiến độ test, link báo cáo, phần dở/tài nguyên thử và một Next action. Test đạt nhưng thiếu ảnh/báo cáo vẫn chưa được chốt bước. Thiếu ảnh/log, không tái hiện hoặc test lỗi phải dừng hỏi rồi chờ; bước đủ điều kiện được tiếp tục trong phạm vi đã giao, không thêm lần xin phép riêng cho từng bước đạt.

### Kiểm đầu ra tài liệu — Đạt

| Phép đối chiếu | Kết quả thực tế |
|---|---|
| Phạm vi đã được người dùng duyệt | Sáu phần báo cáo, bằng chứng trước–sau, thư mục từng lượt, giữ lịch sử, mốc CURRENT và điều kiện qua bước đều có trong quy chuẩn/mẫu. Rà thủ công tình huống UI, backend/tài liệu, test đã đạt nhưng thiếu ảnh, test lỗi và kiểm lại sau quyết định. |
| Áp dụng vào plan/test | 13 task và 13 file test dẫn đúng quy chuẩn/mẫu; đủ 55 step và 59 GATE giữ nguyên mã. Mỗi step kế thừa điều kiện test + ảnh/log + report + evidence/results/CURRENT. |
| Truy vết và link | Checker cấu trúc plan/test PASS: 7 chặng, 43 TC và 20 AC khớp ma trận; kiểm link/cột bảng Markdown, mẫu sáu phần và sáu checklist; quy tắc/mẫu/README/evidence link mở được. |
| Giữ nguồn và trạng thái thực | Hash spec.md, Word v1.1 và cases.md không đổi. Không diff hoặc file source mới trong backend/frontend; git diff --check PASS. STAB-01..12 và 20 AC ứng dụng vẫn Chưa chạy; chỉ có mẫu, không tạo run/ảnh/PASS giả. |
| Bàn giao | CURRENT có đúng một Next action: chờ giao triển khai STAB-01.01; báo rõ đây là lượt tài liệu. Results giữ kết quả STAB-00 lịch sử và dẫn bản kiểm quy chuẩn, không nhận là kết quả thực hiện step mới theo chuẩn ảnh. |

- **Lệnh/bằng chứng nội bộ:** Python bundled chạy `logs/stabilization-plan-20261207/check_plan.py` và `logs/stabilization-evidence-standard-20261207/check_standard.py`; kết quả `structure-checks.json` và `standard-checks.json` đều PASS. `baseline.json` chứa hash ba nguồn bảo toàn; `before/` giữ 52 tài liệu trước lượt sửa để đối chiếu, `update_references.py` chỉ gắn chuẩn vào 26 file task/test. Log đã gitignore.
- **Lưu ý checker:** lượt đầu bộ kiểm mới so cụm `giữ ảnh gốc` quá sát trong khi văn bản đã ghi `Giữ bản ảnh gốc`; điều chỉnh bộ kiểm chấp nhận câu đầy đủ cùng nghĩa rồi kiểm lại PASS, không đổi quy chuẩn hoặc bỏ điều kiện. Kết quả đầu giữ ở `standard-checks-initial.json`.
- **Chưa làm/chưa chạy:** không dựng/chạy backend/frontend/DB/browser, không chạy 43 TC sản phẩm, build hoặc migration; không chụp ảnh ứng dụng hoặc tạo report/run của step chưa làm. Không đổi API/ERD/schema/spec hoặc scope Phần B. Bằng chứng ảnh bắt buộc sẽ được thu khi thực hiện step thật; mẫu không phải actual.
- **Next action:** khi được giao triển khai ứng dụng, bắt đầu STAB-01.01/GATE-STAB-01-01, xác minh runtime/DB và tạo lượt bằng chứng thật theo chuẩn đã cập nhật. Giữ dữ liệu/server người dùng và các thay đổi local.

## 07/12/2026 18:41 (UTC+07:00) — Chuẩn bị lưu tài liệu lên GitLab

- **Yêu cầu:** người dùng cho phép push các phần vừa làm lên GitLab. Nhánh được giữ là `feat/stabilization-navigation`, nền `4d26bdc`; không merge vào main/SE-ver2.
- **Phạm vi commit:** spec nguồn và các bản Word, plan/test STAB, quy chuẩn AGENTS/TEAMWORK/báo cáo/ảnh/CURRENT, index và các evidence trước đó được CURRENT dẫn tới. Không có sửa source backend/frontend/schema. File Word khóa tạm `~$*.docx`, logs và dữ liệu local không đưa vào commit.
- **Kiểm trước lưu:** checker quy chuẩn PASS: 13 task/test, 55 step, 59 GATE, 20 AC/43 TC bảo toàn; git diff --check PASS. Các test ứng dụng vẫn Chưa chạy.
- **Trạng thái tại mốc:** chuẩn bị stage/commit/push theo ủy quyền; sẽ xác minh hash remote bằng ls-remote sau push và ghi kết quả thực tế. Không tác động runtime/DB.

### 18:42 — Đã push và xác minh GitLab

- Commit tài liệu: `bf6614a3b993ec2afed3a5aa570468c2b585e904` — `docs: add stabilization spec plans tests and evidence standards`, 63 file; không có backend/frontend/schema.
- `git push --set-upstream origin feat/stabilization-navigation` thành công, tạo nhánh remote và thiết lập upstream. `git ls-remote --heads origin refs/heads/feat/stabilization-navigation` trả đúng hash trên; HEAD so với origin là `0 0` tại mốc kiểm.
- `git diff --cached --check` PASS trước commit. File khóa Word `docs/stabilization/~$ec-v1.1.docx` giữ local, không stage/xóa; logs và dữ liệu local không push. Các bản Word/spec/plan/test và evidence được CURRENT tham chiếu đã có trong commit.
- Kết nối GitLab trong môi trường hạn chế lúc đầu lỗi DNS; kết nối được cấp quyền cho thao tác Git theo yêu cầu người dùng đã thành công. Không đổi URL remote, không force push, không tạo merge request/merge.
- CURRENT và mục bằng chứng Git này được lưu tiếp bằng commit bàn giao trên cùng nhánh; kiểm HEAD/remote sau push cuối để xác nhận bản mới nhất. Đây là cập nhật bàn giao, không chạy lại test ứng dụng.
- **Next action:** chờ giao triển khai STAB-01.01; giữ các điều kiện test/ảnh/báo cáo/CURRENT đã duyệt. 43 TC sản phẩm và STAB-01..12 vẫn Chưa chạy.

<a id="stab-01-run-20261207"></a>
## 2026-12-07 20:41 (UTC+07:00) — STAB-01: đã chạy local, khảo sát; chưa chốt hồ sơ

- Nhánh/HEAD: feat/stabilization-navigation / e556efb26bc053382edc2e1c10de9619c04d2c7c; phạm vi setup/baseline theo yêu cầu người dùng, không sửa source/API/schema/spec. Không commit/push.
- Người dùng cho phép lệnh Docker/Java/Maven/Node cần thiết và yêu cầu tự bootstrap trước browser. Đã dùng lệnh theo phạm vi và browser local; không Full Access/native desktop.
- [Báo cáo tổng và4 báo cáo step](stabilization/STAB-01/README.md): build FE/package BE thành công (BE skipTests), runtime200/401 đúng, DB riêng UTF8/11 bảng,6 account/4 class/1 document/2 quiz/3 assignment/3 submission,28 API kiểm chứng đúng expected;10 bug và NAV được ghi baseline có ảnh thật.
- Kết quả kiểm kỹ thuật4/4; thiếu ảnh trước bootstrap/setup tại01/02/03 nên chưa chốt step/task theo quy chuẩn. 0/4 GATE chốt, TC-BASE đã thực hiện nội dung nhưng chưa nghiệm thu hồ sơ.42 TC tính năng/20 AC chưa chạy/chưa nghiệm thu; tái hiện10 bug không phải sửa thành công.
- Đã ghi rõ helper Assignment-late sai kỳ vọng ban đầu, SQL alias lỗi và sửa mốc Deadline chỉ trên fixture, các ảnhB13crop không làm bằng chứng chính; không đổi spec/expected sản phẩm. Log an toàn được giữ cạnh report, secret ở local ignored.
- Bản chạy giữ http://127.0.0.1:15174/; backend18080, Docker5434, DBtest riêng; PostgreSQL Windows5432/DB dev/volume giữ. CURRENT/results cập nhật. Next action: chờ quyết định kiểm lại phần setup thiếu ảnh bằng lượt mới; chưa chạy STAB-02.

<a id="stab-browser-standard-20261207"></a>
## 07/12/2026 20:47 (UTC+07:00) — Bổ sung quy chuẩn môi trường và browser trong chat

- **Yêu cầu/phạm vi:** người dùng tạm dừng phần triển khai và yêu cầu ghi thành quy chuẩn việc tự mở cấu hình/dịch vụ cần thiết rồi thao tác trên browser trong chat. Đây là cập nhật tài liệu ngoài step ứng dụng; không chạy lại STAB-01 hoặc bắt đầu task sửa lỗi.
- **Nhánh/HEAD:** `feat/stabilization-navigation` / `e556efb26bc053382edc2e1c10de9619c04d2c7c`. Giữ các thay đổi CURRENT/results/evidence và ảnh từ lượt trước.
- **Đầu ra:** [mục 0 của quy chuẩn](../plans/stabilization/evidence-rules.md#0-chuẩn-bị-môi-trường-rồi-thao-tác-trên-trình-duyệt-trong-chat) quy định xác minh cấu hình/tài nguyên → tự khởi động đủ DB/backend/frontend/phụ thuộc → kiểm bản local → thao tác thật bằng trình duyệt trong chat → sửa/kiểm lại/bàn giao. AGENTS, TEAMWORK và execution-rules dẫn cùng nguồn.
- **Điều kiện bằng chứng:** ảnh UI trước sửa được lấy sau khi môi trường sẵn sàng; thay cấu hình/setup vẫn phải giữ bằng chứng trước thay đổi. Giữ quyền đã cho phép và tài nguyên người dùng, không tự chuyển Full Access/desktop. Không dùng web search/API/build để thay kiểm browser; lỗi kết nối browser phải ghi chặn/hỏi. Không đổi GATE/AC/TC hoặc chốt hồi tố run-01.
- **Kiểm tài liệu:** review diff và `git diff --check` Đạt; các liên kết mới/heading mục 0 và một Next action trong CURRENT đã đối chiếu. Không có thay đổi source backend/frontend/schema/spec/testcase; không chạy test ứng dụng, không tạo ảnh ứng dụng mới, không thay trạng thái nghiệm thu. Log kiểm tài liệu: `logs/stab-browser-standard-20261207/checks.json` (local).
- **Bàn giao:** CURRENT ghi tạm dừng/chờ giao việc tiếp theo. Lượt này không khởi động lại, kiểm lại hoặc dọn dịch vụ; thông tin runtime gần nhất vẫn là mốc 20:38:50. Không commit/push.

### 2026-12-07 20:51 (UTC+07:00) — STAB-01.01/run-02

- Nhánh/HEAD: feat/stabilization-navigation/e556efb26bc053382edc2e1c10de9619c04d2c7c; GATE-STAB-01-01 Đạt; tiến độ1/4. [Báo cáo6phần, ảnh/query trước–sau và test](stabilization/STAB-01/STAB-01.01/run-02/report.md).
- Actual: HEAD e556efb trên feat/stabilization-navigation; source app không đổi; JAR SHA256 trùng run-01. Java PID34340/18080, Node PID34000/15174; Docker5434 healthy, volume cũ giữ nguyên; Windows PostgreSQL5432/PID7788 giữ. Dev DB trước/sau cùng 2user/1class/0 các bảng được đếm khác.
- Run-01 giữ nguyên; run-02 kiểm hiện trạng bằng truy vấn thật/browser, không sửa app hoặc chốt hồi tố. Tiếp tục trong phạm vi bước1 đã được giao; không commit/push.

### 2026-12-07 20:54 (UTC+07:00) — STAB-01.02/run-02

- Nhánh/HEAD: feat/stabilization-navigation/e556efb26bc053382edc2e1c10de9619c04d2c7c; GATE-STAB-01-02 Đạt; tiến độ2/4. [Báo cáo6phần, ảnh/query trước–sau và test](stabilization/STAB-01/STAB-01.02/run-02/report.md).
- Actual: DB learnclass_stab_20261207 UTF8/11bảng; 6user,4class,1Document,2Quiz,3Assignment,3Submission,0Attempt; tên lớp150ký tự, file dài hợp lệ, score0/8/null. 28/28 request khớp status; kiểm membership/quyền, tải bytes đúng và mốc nộp/hạn/chấm hợp lệ. Không seed/reset hoặc sửa fixture trong lượt này.
- Run-01 giữ nguyên; run-02 kiểm hiện trạng bằng truy vấn thật/browser, không sửa app hoặc chốt hồi tố. Tiếp tục trong phạm vi bước1 đã được giao; không commit/push.

### 2026-12-07 20:55 (UTC+07:00) — STAB-01.03/run-02

- Nhánh/HEAD: feat/stabilization-navigation/e556efb26bc053382edc2e1c10de9619c04d2c7c; GATE-STAB-01-03 Đạt; tiến độ3/4. [Báo cáo6phần, ảnh/query trước–sau và test](stabilization/STAB-01/STAB-01.03/run-02/report.md).
- Actual: Frontend200; backend và proxy401 lúc chưa login đúng expected. Browser đăng nhập Teacher và Student thật, vào Classes và đọc dữ liệu đúng vai trò. Tái sử dụng build/package thành công run-01 theo cùng HEAD, app source không đổi và JAR hash trùng; không chạy suite BE (package gốc skipTests).
- Run-01 giữ nguyên; run-02 kiểm hiện trạng bằng truy vấn thật/browser, không sửa app hoặc chốt hồi tố. Tiếp tục trong phạm vi bước1 đã được giao; không commit/push.

### 2026-12-07 20:57 (UTC+07:00) — STAB-01.04/run-02

- Nhánh/HEAD: feat/stabilization-navigation/e556efb26bc053382edc2e1c10de9619c04d2c7c; GATE-STAB-01-04 Đạt; tiến độ4/4. [Báo cáo6phần, ảnh/query trước–sau và test](stabilization/STAB-01/STAB-01.04/run-02/report.md).
- Actual: B01/B02/B03/B04/B05/B06/B08/B11/B12/B13 và NAV/Notifications có bảng hiện trạng, ảnh gốc run-01 và kiểm lại browser run-02; không sửa app. Xem baseline.md cho nguồn/điều kiện/giới hạn từng mã, không nghiệm thu TC sửa bug.
- Run-01 giữ nguyên; run-02 kiểm hiện trạng bằng truy vấn thật/browser, không sửa app hoặc chốt hồi tố. Tiếp tục trong phạm vi bước1 đã được giao; không commit/push.

<a id="stab-01-run02-final-20261207"></a>
## 2026-12-07 20:59 (UTC+07:00) — Chốt STAB-01/run-02,4/4 GATE Đạt

- **Ủy quyền:** người dùng yêu cầu chạy nốt phần còn lại bước1, sau khi duyệt quy chuẩn tự chuẩn bị môi trường rồi thao tác bằng browser trong chat. Không triển khai STAB-02 hoặc sửa app.
- **Nhánh/HEAD:** feat/stabilization-navigation/e556efb26bc053382edc2e1c10de9619c04d2c7c. Giữ thay đổi local quy chuẩn và report run-01; không commit/push.
- **Đầu ra/kiểm:** [4report run-02](stabilization/STAB-01/README.md), ảnh query thực trước–sau và snapshot gốc, nhận diện nguồn/PID/cổng/DB, fixture UTF8/11bảng và28APIđạt, loginTA/S1 thật qua browser, baseline10mãB+NAV đủđiều kiện/giới hạn. Build/package cùngsource/hash được dùng lại có proof; packageBE gốcskipTests, không nhận đã chạy suite. TC-STAB-BASE-01 Đạt setup/khảo sát;20AC/42TC tính năng Chưa chạy/chưa nghiệm thu.
- **Phạm vi chứng minh:** run-02 kiểm lại hiện trạng đang chạy, không phải ảnh quá khứ trước bootstrap. Ảnh run-01 được dẫn lại theo cùng source/fixture, giữ nguyên trạng thái lịch sử thiếu ảnh. Công cụ chẩn đoán chỉ đọc thực thi query live khi browser gọi; không dựng screenshot từ log. Ảnh app mới viewport328×628 không thay bằng chứng responsive gốc768/1105/1920.
- **Sự cố công cụ:** full-page/clip screenshot có lúc không trả ảnh; dùng ảnh vùng hiển thị thực và rawJSON/DOM, giữ ảnh chụp sớm B04 và DB khi chưa ổn định viewport để truy vết; chỉ chọn ảnh settled/cặp cùng kích thước cho đối chiếu. Helper28API chạy lại sau khi lấy lại cặp ảnhDB, không đổi expected. Không có lỗi nghiệm thu sản phẩm mới được sửa trong lượt này.
- **Tài nguyên cuối20:58:01:** app15174/18080 vàDocker5434 giữ chạy; WindowsPostgreSQL5432/DBdev/volume giữ; công cụ15176/PID4888 đã dừng đúngcommandline, cổngđóng. [Runtime cuối](stabilization/STAB-01/run-02-final-runtime.json), [cleanup](stabilization/STAB-01/run-02-cleanup.json). Chưa dọn fixture để người dùng testtay.
- **Bàn giao:** CURRENT/results/cases-status cập nhật; expected của43TC và20AC không đổi. Rà diff/liên kết/báo cáo6phần/ảnh/secret và trạngthái tài nguyên theo logkiểm cuối, không coi kiểm tài liệu là backend suite. Nextaction: chờ giao STAB-02 hoặc phần việc khác.

### 2026-12-07 21:00 (UTC+07:00) — Kiểm hồ sơ bàn giao run-02

- [Kết quả kiểm cuối](stabilization/STAB-01/handoff-validation-run02.json) Đạt:4 báo cáo đủ6phần,4 cặp ảnh trước/sau cùng bitmap, mọi link evidence hiện hữu, không khớp password/JWT; một Next action trong CURRENT. `git diff --check` Đạt. Không có thay đổi app/spec hoặc expected43TC; cases.md chỉ cập nhật câu trạng thái ở đầu file. Giữ mọi thay đổi local và runtime đã bàn giao.

<a id="stab-docx-standard-20261207"></a>
## 2026-12-07 21:07 (UTC+07:00) — Bổ sung file Word báo cáo sau mỗi step

- **Yêu cầu/phạm vi:** người dùng yêu cầu sau mỗi step có file docs báo cáo lỗi/ảnh, các bước đã xử lý và kết quả. Quy định định dạng Word `.docx`, một file cho mỗi step/lượt mới, đặt cùng report.md trong evidence. Đây là cập nhật quy chuẩn ngoài step ứng dụng; không tạo DOCX cho bước chưa làm hoặc tự tổng hợp hồi tố run cũ.
- **Nhánh/HEAD:** feat/stabilization-navigation/e556efb26bc053382edc2e1c10de9619c04d2c7c. Giữ mọi thay đổi local và báo cáo/ảnh STAB-01 đã có; không commit/push.
- **Đầu ra:** [quy chuẩn mục1.1](../plans/stabilization/evidence-rules.md#11-file-word-báo-cáo-sau-mỗi-step), AGENTS/TEAMWORK/execution-rules, [mẫu report](stabilization/templates/step-report.md), [index evidence](stabilization/README.md). Word giữ đủ6phần, nhúng ảnh thực có chú thích trước–sau, bước xử lý đánh số, bảng expected/actual/test và kết luận/chặn/việc tiếp theo. Kiểm mở/render/xem từng trang, rà secret và đối chiếu kết quả với report.md/results trước bàn giao.
- **Báo trong chat:** ngay sau step gửi mã/trạng thái, phần đã làm, sốtest đạt/tổng/phần chưa chạy, ảnh chính hiển thị trực tiếp và link Word thực tế/report.md. CURRENT/evidence dẫn tới cả hai bản. Thiếu file/kiểm tài liệu thì chưa đủ bàn giao lượt mới, không biến test đã chạy thành Chưa chạy; giữ quy tắc dừng hỏi.
- **Kiểm tài liệu:** review diff, liên kết mới và mẫu sáu phần, phạm vi áp dụng lượt mới và thứ tự khởi chạy/browser vẫn giữ; `git diff --check` Đạt. Snapshot trước và kết quả kiểm: logs/stab-docx-report-standard-20261207/ (local). Các13task/13filetest vẫn dẫn tới quy chuẩn chung; không đổi55step/59GATE/43TC/20AC hoặc expected. Không tạo DOCX ở lượt chỉnh quy chuẩn này nên không có kiểm render một tài liệu Word mới.
- **Trạng thái giữ:** STAB-01/run-02 Đạt4/4 setup/khảo sát; chưa sửa bug hoặc chạySTAB-02,20AC/42TC tính năng chưa nghiệm thu. Không thao tác server/DB/browser hoặc kiểm lại runtime ở lượt tài liệu. CURRENT có một Nextaction: chờ giao việc tiếp theo, áp dụng Word từ step/lượt mới.

<a id="stab01-publish-20261207"></a>
## 2026-12-07 21:11 (UTC+07:00) — Chuẩn bị commit/push STAB-01 và quy chuẩn

- Người dùng yêu cầu commit rồi push lên GitLab. Nhánh giữ `feat/stabilization-navigation`; remote origin là repo learning-management-application của nhóm, không force push/merge hoặc chuyển main.
- Phạm vi133file khoảng2,5MB: báo cáo/ảnh/query/log đã loại secret của STAB-01/run-01/run-02, quy chuẩn tự khởi chạy/browser và báo cáo Word sau mỗi step, mẫu/index, CURRENT và bảng trạng thái test. Không có sửa app/API/schema/spec hoặc expected testcase.
- Kiểm trước lưu: diff-check Đạt; manifest ảnh khớp hash; không phát hiện password thử/JWT/password sinh bởi Spring trong file đưa lên; không có logs/, private-state, uploads, env, node_modules, binary build hoặc DBdump. Các file/helper trong evidence chỉ là công cụ kiểm và kết quả đã lọc. Log nội bộ: logs/stab01-publish-20261207/publication-scope.json.
- `git fetch origin feat/stabilization-navigation` thành công, HEAD và origin cùng e556efb, ahead/behind0/0. Các kiểm STAB-01 giữ kết quả cũ4/4; lượt lưu Git không chạy lại suite hoặc dịch vụ. Chuẩn bị stage/commit/push rồi kiểm hash remote; chưa coi bước chuẩn bị là push thành công.

- **Đối chiếu sau stage:** Git phát hiện17 cảnh báo whitespace trong3file output gốc: fixture-final-state.txt, backend-package.txt, backend-startup-sanitized.txt. Giữ nguyên output đã lọc secret, không sửa log lịch sử chỉ để bỏ padding của psql/Maven. `git diff --cached --check` trên các file còn lại Đạt; riêng3log kiểm với tùy chọn chỉ bỏ cảnh báo blank-at-eol/blank-at-eof Đạt, không thay config Git. Đây là kiểm định dạng khi lưu, không đổi test/expected sản phẩm.

### 2026-12-07 21:13 (UTC+07:00) — Đã push nội dung và đối chiếu GitLab

- Commit `8c06627a379be3498b67e7952035935a9026be50` — `docs: finalize STAB-01 evidence and reporting standards`;133file,3881insertions/16deletions, không có code ứng dụng.
- `git push origin HEAD:refs/heads/feat/stabilization-navigation` thành công; `git ls-remote --heads origin refs/heads/feat/stabilization-navigation` trả đúng hash trên. Giữ origin/main/SE-ver2, không force push hoặc tạo/merge MR.
- File Word khóa `docs/stabilization/~$ec-v1.1.docx` xuất hiện sau commit do tài liệu đang mở; giữ local, không stage hoặc xóa. Logs/secret/DB/uploads giữ ngoài Git. Lượt này không chạy lại test ứng dụng hoặc tác động dịch vụ.
- CURRENT đã ghi STAB-01/run-02 Đạt4/4 và chờ giaoSTAB-02; quy chuẩn Word áp dụng lượt mới. Lưu mục xác nhận Git và CURRENT bằng commit bàn giao tiếp theo, rồi push/kiểm remote cuối phiên; kết quả hash cuối được trả trong chat và log local `logs/stab01-publish-20261207/`.
