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
