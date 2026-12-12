# STAB-09.02 — Stream dữ liệu thật

Đã nối Stream đúng nội dung và quyền, mở đúng Document/Quiz/Assignment. 73/73 kiểm browser, 36/36 đối chiếu dữ liệu, 88/88 frontend và build Đạt. Chưa nghiệm thu 09.03/04.

Codex; run-01; bắt đầu 2026-12-11T20:03:28.547242+07:00; kết thúc kiểm 2026-12-11T23:54:22.090008+07:00; UTC+07:00. Nhánh codex/stab 08-global, HEAD 348f35d và diff local. Báo cáo nguồn/ảnh/log thực.

[Báo cáo Word](report.docx).

## 1. Mục tiêu, yêu cầu và phạm vi

STAB-09.02 nối Stream trong lớp với dữ liệu API thật: Document được phép và Quiz/Assignment Published. Đối chứng GATE-STAB-09-02, TC-STAB-STREAM-01 và phần quyền/target của STREAM-03. Không hiển thị Draft kể cả với Teacher; không tự tạo lượt làm, bài nộp hoặc tải file khi mở mục.

Giữ backend/JAR đã đạt 09.01 và toàn bộ phần STAB-08. Nhánh codex/stab 08-global, HEAD 348f35d; thay đổi hiện tại chưa commit/push. QA riêng tại frontend 15194 → proxy 19094 → backend 18094, DB learnclass_stab09_20261211; không dùng dữ liệu người dùng. 09.03/04 chưa được nghiệm thu trong báo cáo này.

## 2. Hiện trạng trước sửa

Trước khi sửa UI, đã tạo nội dung bằng API thật, ghi snapshot quyền và chụp cùng fixture cho Teacher A, Teacher B, Student S1, Late Student và lớp rỗng. Stream cũ còn dùng mock nên các lớp có nội dung thật vẫn hiện “No posts yet.”. Đây là đầu ra cần triển khai của bước 02.

Ảnh trước–sau giữ cùng tài khoản, lớp, bộ dữ liệu và thời điểm nghiệp vụ. Viewport baseline 1280 × 720; một số ảnh gốc khi có thanh cuộn được browser trả 1265 ×712. Không cắt/đổi chữ/ghép hay phóng ảnh evidence. Ảnh 905 ×743 phát sinh khi cửa sổ đổi cỡ được giữ nguyên trong manifest, không dùng làm cặp đối chiếu chính.

![Trước; Teacher A/lớp 1; API có 8 mục Published/Document hợp lệ nhưng Stream mock empty. Ảnh browser gốc 1280 × 720 px; 2026-12-11T20:06:27.944303+07:00.](before-teacher-a-stream.jpg)

![Trước; S1/lớp 1; có quyền đọc 8 mục nhưng Stream mock empty. Ảnh browser gốc 1280 × 720 px; 2026-12-11T20:06:56.522135+07:00.](before-student-a-stream.jpg)

![Trước; Teacher B/lớp 2; có 3 mục riêng nhưng Stream mock empty. Ảnh browser gốc 1280 × 720 px; 2026-12-11T20:07:33.199113+07:00.](before-teacher-b-stream.jpg)

## 3. Các bước đã xử lý

1) Thay streamService mock bằng ba GET Documents, Quizzes và Assignments của lớp. Hàm thu thập kiểm đúng classId/ID/trạng thái; chỉ nhận Published cho bài; giữ key theo loại+ID. Nguồn lỗi được nêu rõ, không biến lỗi thành Empty; Retry chỉ gọi lại nguồn thất bại.

2) Render card dạng link chuẩn để dùng chuột hoặc Enter, với target đúng classId và documentId/quizId/assignmentId. Scope theo tài khoản/vai trò/lớp, hủy request khi đổi scope. Không thêm composer, @tag, quyền hoặc dependency. Helper mock cũ tách riêng để các prototype chưa được route vẫn hoạt động.

3) Bổ sung Document deep-link metadata bằng endpoint danh sách lớp có kiểm quyền sẵn có, vì backend chưa có GET metadata từng Document. Mở liên kết chỉ xem metadata; Download là nút riêng kiểm quyền lại ở server. ID sai, khác lớp hoặc mục đã xóa hiển thị unavailable và bỏ metadata cũ.

4) Thêm 12 test service/projection. Chạy toàn bộ 88 test frontend và build; kiểm browser thật các vai trò, F5, Enter, quyền, Empty, lỗi một/ba nguồn, Retry và tải PDF. Đối chiếu API/DB/files sau các thao tác. Backend không đổi ở bước 02.

| Nhóm file | Thay đổi | Kiểm |

|---|---|---|

| streamData / streamService | Projection đúng quyền, thời điểm, target; tải ba nguồn; Retry | 12 test mới |

| StreamTab / classStream.css | Card link thật, Loading/Empty/error, title wrap, scope/abort | Browser |

| DocumentLinkedView / DocumentsTab / documentService | Metadata đúng query; Download riêng; unavailable an toàn | Browser/API |

| legacyStreamService / legacyOverviewService | Giữ helper mock chỉ cho prototype chưa route | Hồi quy cũ |

| package.json / streamData.test.js | Thêm script test:stream, không thêm dependency | 88/88/build |

## 4. Kết quả sau và ảnh đối chiếu

Teacher A và S1 thấy đúng 8 mục; Teacher B thấy 3 mục của lớp mình; Late Student thấy 7 mục, không có Quiz 5 đã đóng trước lúc tham gia. Không có Draft hoặc nội dung lớp khác. Lớp 3 rỗng thật vẫn hiện Empty khi cả ba nguồn thành công. Published mới lấy giờ server; legacy có nhãn Created, phần legacy/order/race đầy đủ dành cho 09.03.

Mỗi loại mở đúng bài/tài liệu cho Teacher và Student, F5 giữ nguyên query. Quiz Student vẫn Not Started; Assignment 2 chưa chấm vẫn NULL, Assignment 4 vẫn 8/10. Document không tự download khi mở; click Download thật trả 200/1372 bytes cho Teacher/S1, API đọc bytes khớp SHA 256 PDF gốc.

Tạo riêng Doc 4 dùng tạm trong QA 09, lưu bằng chứng trước xóa và PDF gốc, rồi xóa đúng Doc 4. Download từ trang đang mở trả 404 và bỏ metadata cũ; F5 vẫn unavailable. Cả 5 file có sẵn giữ nguyên hash. Không xóa tài liệu người dùng.

![Sau; Teacher A/lớp 1; 8 mục thực, ảnh viewport thể hiện các card đầu; toàn bộ target nằm trong AX/log. Ảnh browser gốc 1265 × 712 px; 2026-12-11T23:45:03.136737+07:00.](after-teacher-a-stream-fixed-1280.jpg)

![Sau; S1/lớp 1; 8 mục được phép, không có nút quản trị. Ảnh browser gốc 1265 × 712 px; 2026-12-11T23:42:23.417879+07:00.](after-student-a-stream.jpg)

![Sau; Teacher B/lớp 2; 3 mục riêng, không lẫn lớp 1. Ảnh browser gốc 1280 × 720 px; 2026-12-11T23:48:31.239856+07:00.](after-teacher-b-stream-verified.jpg)

![Sau; Late/lớp 1; 7 mục, Quiz 5 không xuất hiện. Ảnh browser gốc 1265 × 712 px; 2026-12-11T23:43:24.286860+07:00.](after-late-student-stream.jpg)

![Sau; S1 mở Document 2; metadata thật, nút Download riêng. Ảnh browser gốc 1280 × 720 px; 2026-12-11T23:42:33.946331+07:00.](after-student-document-target.jpg)

![Sau; chủ động gây 503 ở nguồn Assignments; báo Partial results, giữ 5 mục nguồn thành công. Ảnh browser gốc 1265 × 712 px; 2026-12-11T23:44:44.110647+07:00.](after-partial-assignments-failure.jpg)

![Sau; Doc 4 QA đã xóa; metadata cũ đã bỏ, không còn nút Download. Ảnh browser gốc 1164 × 655 px; 2026-12-11T23:48:04.917153+07:00.](after-deleted-document-cleared.jpg)

## 5. Bảng kiểm và kết quả thực tế

73/73 kiểm browser nghiệm thu, 36/36 kiểm API/DB/source/files, 88/88 frontend và build Đạt; không skip/cancel. Log API cuối gồm 32 request; không cộng chúng lần nữa vào 36 phép đối chiếu. DB cuối vẫn 0 Quiz Attempt và 2 Submission; điểm NULL và 8 được giữ nguyên.

Giữ nguyên một probe đếm tổng 4 GET bị sai giả định: source shell cũ chạy hai lần do React.StrictMode ở môi trường Vite; ba GET dữ liệu Stream mỗi nguồn đúng một lần. Gate không quy định tổng request shell. Probe này được giữ nguyên expected/actual trong raw log, tách khỏi 73 kiểm nghiệm thu; source hash xác minh shell/main.jsx không đổi.

Hai trục trặc công cụ khác được lưu riêng: chờ sự kiện download treo trước khi click (không có GET download), sau đó bấm nút thật và kiểm response; lần Python loopback trong sandbox timeout trước mutation, chạy có quyền mới tạo Doc 4. Probe cleanup đầu giả định 204 nhưng DocumentController hiện hành trả 200; giữ DELETE 200 và chỉ đọc lại, không xóa lần hai. Không thay expected nghiệp vụ hoặc sửa backend để khớp probe.

| TC/biến thể | Mong đợi | Thực tế | Kết quả |

|---|---|---|---|

| STREAM-01 tập mục | TA/S1 = 8, TB = 3, Late = 7; chỉ hợp lệ | Đúng tập href/API; không Draft | Đạt |

| STREAM-03 target | Đúng class/item; Enter, F5 | Ba loại; TA/S1/TB | Đạt |

| Document | Metadata riêng, không auto-download | Đúng file/title, nút tải 200 | Đạt |

| Sai/mất mục | Khác lớp, ID sai, missing/deleted không lộ | Unavailable; metadata cũ bỏ | Đạt |

| Quyền | NonMember/TB ngoài lớp 403; GuestLogin | Đúng, không thấy dữ liệu | Đạt |

| Late | Không Quiz 5; Assignment cũ không bị tính thiếu | 7 mục, không Missing/điểm của S1 | Đạt |

| Empty/lỗi/Retry | Empty chỉ nguồn đủ; Retry nguồn lỗi | Partial 5, all-error 0; Retry khôi phục 8 | Đạt |

| Dữ liệu sau click | Không tạo Attempt/Submission mới | 0 Attempt, 2 Submission; NULL/8 | Đạt |

| Source/build | BE/shell/CSS 08 giữ; frontend đạt | 36/36 readback; 88/88; build | Đạt |

## 6. Kết luận, cách test tay và tiếp tục

GATE-STAB-09-02 đạt kỹ thuật; chỉ chốt bàn giao sau khi render Word và xem mọi trang, kiểm link/ảnh/secret rồi gửi trong chat. Sau chốt 02: STAB 09 đạt 2/4 GATE; toàn đợt 39/59 GATE, vẫn 12/20 AC. Chưa chốt AC-STAB-11, legacy/order/race hay hồi quy cuối 09.

Test tay bằng tài khoản thử tại http://localhost:15194/: vào Classes → chọn lớp có nội dung → Stream. So với Documents/Quizzes/Assignments, Draft không có card. Bấm card hoặc focus rồi Enter: đúng tên và loại; nhấn F5 vẫn giữ bài. Document mở metadata, chỉ nút Download tải file. Student không có nút sửa của Teacher.

Với Student vào muộn, Quiz đã hết hạn trước lúc tham gia không có trong Stream; Assignment cũ đọc được nhưng không tính Missing. Người ngoài lớp không được xem. Lớp chưa có nội dung hiện No posts yet. Lỗi 503 kiểm bằng harness QA có kiểm soát, không cần người dùng dừng server để test.

Next action sau bàn giao 02:09.03 kiểm Created legacy, sort/tie-break và đổi lớp/tài khoản khi response chậm; sau đó 09.04 hồi quy đầy đủ. Giữ DB, uploads, backend 08/09; proxy đã trở lại normal. Chưa commit/push/merge hoặc làm STAB 10.

[Plan và expected gate](../../../../../docs/tests/stabilization/05-toan-cuc-stream/stab-09-stream.md)

[Kế hoạch trước sửa](test-plan.json)

[Source và runtime trước sửa](before.json)

[Snapshot API trước UI](api-before-ui.json)

[73 kiểm nghiệm thu và probe giữ nguyên](browser-results.json)

[Tách probe khỏi nghiệm thu](acceptance-summary.json)

[Request proxy thực](browser-proxy.jsonl)

[36 kiểm API/DB/files/source](readback-results.json)

[32 request API đọc lại](readback-api.json)

[API sau UI](api-after-ui.json)

[Hash source/JAR/dữ liệu cuối](source-after.json)

[88 test frontend](frontend-tests.txt)

[Build frontend](frontend-build.txt)

[Diff source](source-diff.patch)

[Fixture Doc4 dùng tạm](deleted-target-fixture.json)

[Xác minh chỉ xóa Doc4 và giữ5file](deleted-target-cleanup.json)

[Probe/tool interruptions](tool-interruptions.json)

[Hash/kích thước ảnh gốc](image-manifest.json)

[Ảnh Late trước](before-late-student-stream.jpg)

[Ảnh lớp rỗng trước](before-student-empty-stream.jpg)

[Ảnh lớp rỗng sau](after-student-empty-stream.jpg)

[Ảnh lỗi cả ba nguồn](after-all-source-errors.jpg)

[Ảnh Retry khôi phục](after-retry-restored.jpg)

[Ảnh Doc4 trước xóa](before-disposable-document-deletion.jpg)

Kiểm Word: đã xem 9/9 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
