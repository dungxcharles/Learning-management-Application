# STAB-09.04 — Hồi quy và chốt Stream

Stream đã phản ánh nội dung thật, giờ giao bài và quyền hiện hành. Hồi quy đạt 73/73 browser, 36/36 đối chiếu dữ liệu, 9/9 test Publish và 88/88 frontend; build thành công.

Codex; run-01; bắt đầu 2026-12-12T00:17:48.811588+07:00; kết thúc kiểm 2026-12-12T11:26:22.690460+07:00; UTC+07:00. Nhánh codex/stab08-global, HEAD 348f35d và diff STAB-08/09 được giữ; không đổi source trong bước04.

[Báo cáo Word](report.docx).

## 1. Mục tiêu và phạm vi nghiệm thu

STAB-09.04 kiểm hồi quy cuối để chốt Stream theo AC-STAB-11: nội dung thật, đúng quyền và đích mở; giờ Publish thực; Created cho legacy; thứ tự ổn định và loại bỏ response cũ. Đối chứng GATE-STAB-09-04, STREAM-01..04 cùng QZ-03/QZ-10, AS-02 và CL-06.

Ba bước trước đã được kiểm và bàn giao Word trước bước này. Bước 04 không sửa source ứng dụng. Kiểm trên bản production tại localhost:15196, qua proxy QA đang chuyển tiếp API thật tới backend 18094. Backend integration dùng DB suite riêng; DB fixture và dữ liệu người dùng không bị reset.

Kết quả cuối: 73/73 kiểm browser, 36/36 đối chiếu API/DB/file/source, 9/9 test Publish và 88/88 test frontend; build Đạt, không skip. Chỉ chốt bước và task sau khi Word được render, xem mọi trang, kiểm ảnh/link/secret và gửi trong chat.

## 2. Baseline trước hồi quy

Lớp A có tám mục hợp lệ cho Teacher A/S1; Teacher B có ba mục riêng; Late Student chỉ có bảy mục được phép. Hai bài legacy vẫn thiếu publishedAt và có Created rõ ràng. Lớp rỗng, Draft và các target ngoài quyền được giữ làm đối chứng.

Lớp QA TIE có sáu mục mới với timestamp bằng nhau đã được kiểm ở bước 03. Quiz6 chưa có lượt làm trước bước 04. Chụp trạng thái Not Started trước khi S1 chủ động Start và Submit để kiểm điểm 0 cùng khóa đáp án. Đây là thay đổi dữ liệu thử có chủ đích, không phải lượt làm tự phát từ việc mở Stream.

Đợt hồi quy không có bản vá UI nên ảnh trước/sau thể hiện diễn biến kiểm trên cùng source. Cặp Quiz dưới đây giữ cùng S1, lớp5, Quiz6 và viewport; các ảnh bố cục khác ghi rõ kích thước từng biến thể. Không dùng ảnh Loading làm bằng chứng thành công.

![Trước Start; S1/lớp5/Quiz6; Not Started, mở từ Stream chưa tự tạo Attempt. Ảnh gốc 904 × 743 px, chụp 2026-12-12T00:20:31.571225+07:00; hash trong image-manifest.json.](before-student-quiz-not-started.jpg)

## 3. Các phép kiểm đã thực hiện

1) Chạy lại chín test tích hợp PublicationMetadataIntegrationTest trên DB suite09: giờ server/DB, legacy, lỗi Publish, rollback và hai request đồng thời. Source test/main khớp repo. Đây là lượt targeted 9 test; full backend 308/308 đã chạy ở 09.01 và không bị gọi là đã chạy lại trong 04.

2) Chạy npm run test:quiz, test:progress, test:auth, test:documents, test:overview, test:stream và build. Tổng 88 test qua; bundle build lại có cùng hash với bản production đã kiểm ở 09.02.

3) Kiểm Teacher A/B, S1, Late, NonMember và Guest trên browser. Mở Document/Quiz/Assignment bằng Enter, F5 giữ đúng item; điểm Assignment chưa chấm vẫn “—”, bài đã chấm vẫn 8. Publish của Draft tạo cũ vẫn xếp Assignment2 trước Quiz2 trước Document2, không dùng Deadline.

4) S1 làm Quiz6 QA, chọn đáp án sai và nộp chủ động. Student nhận 0/10 nhưng Review answers bị khóa trước Deadline + 5 giây, kể cả sau F5; Teacher được xem chi tiết bài đã nộp theo QZ-10. API Student không trả questions khi detailsUnlocked=false.

5) Gây lỗi có kiểm soát ở nguồn Documents: Stream báo Partial với sáu mục còn lại, Retry chỉ gọi lại nguồn lỗi và khôi phục đủ tám mục. Kiểm sai lớp, Guest, ngoài lớp và Late Quiz5 đều giữ đúng quyền.

6) Chỉ đổi title Doc6 QA thành chuỗi liền 180 ký tự hợp lệ. Kiểm Stream và trang metadata ở 1280, 768, 390 px cho Teacher/S1: 12 view, 24 đối chiếu title/root overflow. Sau đó khôi phục tên gốc; createdAt và PDF giữ nguyên. Download thật trả 200/1372 bytes.

7) Đọc lại metadata, điểm, lượt làm, file và source; bỏ chế độ lỗi của proxy, đăng xuất tài khoản QA, đóng tab QA và reset viewport. Giữ các server đang phục vụ thử ứng dụng và mọi dữ liệu người dùng.

## 4. Kết quả và ảnh sau kiểm

Teacher/S1 vẫn thấy đúng nội dung; target và F5 đúng. Điểm Quiz 0 là điểm đã chấm, khác Assignment chưa chấm. Student chưa được xem đáp án sớm; Teacher vẫn có quyền đọc chi tiết. Deadline/giờ Publish của fixture gốc không thay đổi.

Tên dài xuống dòng đầy đủ trong card và heading tài liệu ở các kích thước đã đo. Phép kiểm bố cục này dành cho nội dung Stream/Document mới, không thay nghiệm thu toàn bộ điều hướng của STAB-12. Ảnh 768 px minh họa chữ dài; toàn bộ 12 view có AX, ảnh và số đo trong hồ sơ.

DB QA cuối có đúng một Attempt mới của S1/Quiz6 do Start/Submit ở bước kiểm; Quiz2 gốc vẫn không có Attempt. Hai Submission cũ giữ nguyên, điểm lần lượt NULL và 8. Cả tám file được bảo vệ giữ hash; lớp Database/id4 và Document5 của người dùng không bị sửa.

![Sau Submit; cùng S1/lớp5/Quiz6; điểm 0/10 hiển thị, Review answers bị khóa trước hạn. Ảnh gốc 904 × 743 px, chụp 2026-12-12T00:20:54.061137+07:00; hash trong image-manifest.json.](after-student-zero-result-locked.jpg)

![Sau; Teacher A xem chi tiết Attempt đã Submitted, có lựa chọn của Student và đáp án đúng theo quyền. Ảnh gốc 904 × 743 px, chụp 2026-12-12T00:21:50.142856+07:00; hash trong image-manifest.json.](after-teacher-quiz-zero-detail.jpg)

![Sau; S1/lớp5; title Doc6 dài 180 ký tự xuống dòng trong Stream, viewport 768 px. Ảnh gốc 753 × 882 px, chụp 2026-12-12T00:25:06.408113+07:00; hash trong image-manifest.json.](after-S1-long-stream-768.jpg)

![Sau; S1 mở metadata Doc6 đúng title dài, file và thời điểm; viewport 1280 px. Ảnh gốc 1265 × 712 px, chụp 2026-12-12T00:25:05.874326+07:00; hash trong image-manifest.json.](after-S1-long-document-1280.jpg)

![Cuối lượt; Teacher A F5 Doc6, tên gốc đã được khôi phục. Ảnh gốc 1280 × 720 px, chụp 2026-12-12T11:21:47.468542+07:00; hash trong image-manifest.json.](after-document-original-title-restored.jpg)

![Cuối lượt; S1/lớp1 sau toàn bộ kiểm; tám mục thật, legacy Created còn đúng, không có Draft. Ảnh gốc 1265 × 1245 px, chụp 2026-12-12T11:22:49.104971+07:00; hash trong image-manifest.json.](after-final-student-stream.jpg)

## 5. Kết quả tự động và đối chiếu cuối

73/73 kiểm browser nghiệm thu và 36/36 đối chiếu cuối Đạt. Giữ riêng một probe văn bản sai giả định khoảng trắng trước dấu hai chấm: AX hiển thị khác DOM, trong khi UI thật là “Grade received: —”. Raw expected/actual được giữ, rồi xác minh dấu “—” và SQL NULL độc lập; không đổi expected nghiệp vụ.

Log Maven có stacktrace từ phép test chủ động gây lỗi lưu để kiểm rollback; chín test kết thúc thành công, không phải lỗi sử dụng bình thường. Che một mật khẩu framework tạm trong bản log/XML công khai; bản byte/XML gốc giữ ngoài repo. Các số test và kết quả không thay đổi.

Các nhóm kiểm được báo riêng để tránh cộng trùng: 24 đối chiếu layout nằm trong 73 browser; 12 test Stream nằm trong 88 frontend. Không cộng targeted 9 lần nữa vào full suite 308 của bước 01.

![Sau kiểm; ảnh trình xem log cục bộ, không phải UI ứng dụng; kết quả thực 9 backend, 88 frontend/build, 36 readback. Ảnh gốc 905 × 955 px, chụp 2026-12-12T11:23:42.748517+07:00; hash trong image-manifest.json.](automated-tests.jpg)

| Nhóm kiểm | Actual | Trạng thái |

|---|---|---|

| Browser vai trò/target/F5/legacy/Retry/layout | 73/73; không thiếu biến thể trong test-plan | Đạt |

| API/DB/file/source và quyền | 36/36; một Attempt QA chủ động, hai Submission giữ | Đạt |

| Backend Publish/metadata | 9/9; 0 fail/error/skip; DB suite riêng | Đạt |

| test:quiz | 45/45; 0 fail/skip | Đạt |

| test:progress | 6/6; 0 fail/skip | Đạt |

| test:auth | 9/9; 0 fail/skip | Đạt |

| test:documents | 9/9; 0 fail/skip | Đạt |

| test:overview | 7/7; 0 fail/skip | Đạt |

| test:stream | 12/12; 0 fail/skip | Đạt |

| Frontend tổng và build | 88/88; build thành công, hash khớp production | Đạt |

| Nguồn và dữ liệu bảo vệ | Source không đổi; 8 file, Database/Doc5 giữ nguyên | Đạt |

## 6. Chốt STAB-09 và hướng dẫn test tay

GATE-STAB-09-04 và AC-STAB-11 đạt kỹ thuật. Sau kiểm chất lượng và bàn giao Word này, STAB-09 đủ 4/4 GATE; toàn đợt 41/59 GATE và 13/20 AC. Đây là chốt triển khai/kiểm thử của phần được giao; không ghi rằng người dùng đã duyệt tay từng mục.

Mở http://localhost:15196/ và đăng nhập bằng tài khoản bạn đang tự thử. Cùng backend/DB với bản dev15194 nên dữ liệu Database hiện có vẫn dùng được. Kiểm bằng lớp/tài khoản của mình; không cần sửa trực tiếp DB hoặc dùng credential QA nội bộ.

Các báo cáo 09.01, 09.02 gồm bản bổ sung production, 09.03 và 09.04 được giữ riêng trong hồ sơ09. Tên thử đã khôi phục, proxy đang normal, viewport đã reset. Chưa commit/push/merge và chưa triển khai STAB-10. Chỉ chuyển tiếp khi người dùng giao việc sau khi xem báo cáo.

| Mục test tay | Thao tác | Kết quả cần thấy |

|---|---|---|

| Nội dung thật | Classes → lớp → Stream; so với Documents/Quizzes/Assignments | Có card hợp lệ; Draft không có trong Stream |

| Đúng item/F5 | Bấm card hoặc focus rồi Enter; nhấn F5 | Giữ đúng lớp, tên và loại bài/tài liệu |

| Document | Mở card, xem metadata rồi bấm Download | Mở trang không tự tải; nút tải đúng file hiện hành |

| Giờ giao bài | Tạo Draft, upload Document rồi Publish Quiz/Assignment | Mục mới nhất theo giờ upload/Publish; Deadline không giả làm giờ giao |

| Legacy | Nếu có bài cũ thiếu giờ Publish, xem nhãn của card | Created rõ ràng; không giả Published |

| Student/quyền | Dùng Student đúng lớp và ngoài lớp; thử bài đã đóng trước lúc tham gia | Chỉ thấy nội dung được phép; target ngoài quyền bị chặn |

| Quiz trước hạn | Student làm/nộp bài thử rồi mở kết quả/F5 | Thấy điểm; Review answers vẫn khóa tới điều kiện server |

| Assignment | Xem bài chưa chấm và bài đã được chấm | “—” khác điểm0; điểm/nhận xét giữ đúng sauF5 |

| Tên dài | Dùng title hợp lệ dài, mở card và metadata ở768/desktop | Chữ xuống dòng; link và Download vẫn dùng được |

[Plan và gate của STAB-09](../../../../../docs/tests/stabilization/05-toan-cuc-stream/stab-09-stream.md)

[Test-plan trước hồi quy](test-plan.json)

[73 kiểm browser và probe gốc](browser-results.json)

[Giải thích probe khoảng trắng](format-probe-note.json)

[36 đối chiếu dữ liệu cuối](readback-results.json)

[Request API cuối](readback-api.json)

[Proxy raw đã lọc theo lượt04](proxy-results.json)

[9 test Publish](backend-test-summary.json)

[Log Maven đầy đủ đã che secret](backend-publication-tests.txt)

[Surefire XML đã che secret](publication-test-results.xml)

[Nhật ký che mật khẩu framework](xml-log-redaction.json)

[88 test frontend](frontend-test-summary.json)

[Build frontend](build.txt)

[12 view layout và số đo](layout-results.json)

[Fixture title và lần khôi phục](long-title-fixture.json)

[Hash source/JAR/bundle/file cuối](source-after.json)

[Metadata giờ server cho bước Notifications sau](notifications-input-readiness.json)

[Dọn browser/viewport/proxy](browser-cleanup.json)

[Hash và kích thước ảnh gốc](image-manifest.json)

[Log viewer tạo từ kết quả thực](test-log-view.html)

Kiểm Word: đã xem 11/11 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
