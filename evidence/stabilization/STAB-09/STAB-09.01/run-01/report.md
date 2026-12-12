# STAB-09.01 — Giờ Publish thực

Đã lưu và trả đúng giờ Publish server cho Quiz/Assignment mới, giữ legacy NULL. Backend 308/308; API 29/29, restart 8/8, Document 3/3; frontend 76/76 và build Đạt. UI Stream chưa thuộc nghiệm thu bước 01.

Codex; run-01; bắt đầu 2026-12-11T19:36:47.857095+07:00; kết thúc kiểm 2026-12-11T19:52:36.978476+07:00; UTC+07:00. Nhánh codex/stab08-global; HEAD 348f35d và diff 5 file backend main, 1 lớp test mới. Giữ phần local 08.

[Báo cáo Word](report.docx).

## 1. Mục tiêu, yêu cầu và phạm vi

STAB-09.01 cung cấp thời điểm giao bài thật cho Stream: Quiz/Assignment Draft có publishedAt=null; lần Publish thành công đầu tiên lưu giờ server UTC và trả cùng API. Không lấy ngày tạo Draft hoặc Deadline làm giờ Publish. Đối chứng GATE-STAB-09-01 và TC-STAB-STREAM-02 phần metadata theo hợp đồng STAB-06 đã duyệt.

Điều kiện vào: STAB-08 đã đủ 4/4 bước, Word 08.04 đã gửi trước khi bắt đầu 09. Môi trường mới riêng gồm frontend 15194, backend 18094, proxy 19094, DB learnclass_stab09_20261211 trên Docker 15436. Toàn bộ test backend dùng DB suite 09 riêng; không chạy test xóa dữ liệu trên DB fixture hoặc dữ liệu người dùng.

Giữ nhánh codex/stab08-global và toàn bộ thay đổi local của 08. Sửa 5 file backend main, thêm 1 lớp test; không sửa schema, dependency hoặc quyền. Bước 01 chưa nghiệm thu giao diện, thứ tự hay target của Stream; các phần đó thuộc 09.02..04.

## 2. Hiện trạng trước sửa

Tạo Quiz/Assignment Draft trong DB thử mới và đặt createdAt cũ hơn 2 ngày để mô phỏng Draft cũ; upload Document mới rồi Publish hai bài bằng API thật. Publish trả 200/PUBLISHED nhưng DTO chưa có publishedAt và hai cột DB vẫn NULL. Đây là phần chức năng chưa được triển khai của 09.01; không nhận là lỗi mới ngoài phạm vi.

Ảnh dưới là ảnh trình duyệt trong chat mở tài liệu kết quả được xuất từ log API/DB thực, có nhãn “not application UI”; không dựng giao diện để thay ảnh ứng dụng. Log JSON/SQL gốc nằm cạnh báo cáo. Đồng thời đã mở ứng dụng QA09 và đăng nhập Teacher thành công trước sửa.

![Trước triển khai; STREAM-02 metadata; Teacher A, Quiz 1/Assignment 1 thuộc lớp 1; Publish thật nhưng thiếu trường API và DB null; trình xem log cục bộ; chụp 2026-12-11T19:39:14.418623+07:00; ảnh gốc 919 × 754 px.](before-metadata.jpg)

## 3. Các bước đã xử lý

Thao tác 1: ánh xạ nullable published_at trong hai entity Quiz/Assignment và bổ sung trường chỉ đọc publishedAt vào DTO của Teacher/Student, cả list và detail. Không backfill dữ liệu cũ.

Thao tác 2: ghi Instant.now() từ server, chuẩn hóa microsecond, sau khi điều kiện Publish đã hợp lệ. Giữ transaction và khóa hàng đang có; status và timestamp cùng commit hoặc rollback. Gọi lại Publish vẫn 409; request tạo/sửa không được tự đặt thời điểm này.

Thao tác 3: thêm 9 test tích hợp thực cho cả hai loại bài: giờ server/DB, lỗi quyền/validation, lỗi lưu có kiểm soát rồi rollback, hai request Publish đồng thời chỉ một thắng, và legacy NULL. Chạy toàn bộ Maven verify offline trên bản sao đúng source với DB suite 09 riêng.

Thao tác 4: kiểm API/DB trên JAR mới, sửa Title/Deadline, thử chấm 0 → 8 và restart riêng backend 09. Phép chấm đầu trên bài còn hạn trả 400 GRADING_NOT_OPEN đúng nghiệp vụ; giữ nguyên request/bài nộp và dùng bài thử mới có hạn 25 giây, nộp trước hạn rồi chờ giờ server để chấm. Không sửa expected sản phẩm hay nới khóa chấm.

Log Maven có một số byte Windows không phải UTF-8: giữ nguyên bản byte gốc ngoài repo, chuyển bản đọc thành UTF-8 với byte lạ được biểu diễn bằng ký hiệu hex. Che 8 mật khẩu framework tạm do Spring tạo cho test; không bỏ request, status hay số liệu test.

| Phần | Thay đổi | Đối chiếu |

|---|---|---|

| Quiz entity/service | publishedAt và chuyển trạng thái trong Publish sau validation | source-diff.patch |

| Assignment entity | Publish ghi timestamp microsecond trong transaction hiện có | source-diff.patch |

| Hai DTO | Trả publishedAt:string/null cho Teacher/Student | source-diff.patch |

| Test tích hợp mới | 9 case server time, DB, lỗi, rollback, concurrency và legacy | PublicationMetadataIntegrationTest.java |

## 4. Kết quả sau và đối chiếu ảnh

Quiz 2 và Assignment 2 có createdAt ngày 09/12 nhưng Publish thực ngày 11/12/2026; thời điểm khớp chính xác API/DB ở microsecond. Document mới được upload trước Quiz Publish, sau đó mới Assignment Publish. Giờ Publish khác Deadline đã đổi sang 14/12 và không thay đổi khi sửa metadata.

Baseline dùng Quiz 1/Assignment 1 trước triển khai; sau sửa dùng Quiz 2/Assignment 2 mới với cùng kiểu Draft cũ, cùng lớp/Teacher và thứ tự thao tác. Không sửa giờ Publish của hai hàng baseline để làm ảnh sau: chúng được giữ nguyên vớiNULL làm fixture legacy. Việc đổi resourceId là cần thiết vì Publish chỉ được thực hiện một lần.

Đã restart riêng backend 09 hai lần khi thay JAR rồi kiểm độ bền; lượt đọc lại cuối đạt 8/8, gồm giờ của hai vai trò, legacy, điểm 8 và không phát sinh Quiz Attempt. Document có thêm 3/3 đối chiếu: createdAt API/DB sau restart, thời điểm upload giữ đúng ở độ chính xác PostgreSQL và bytes file không đổi.

Ảnh sau vẫn là tài liệu từ log thực, không phải UI Stream. GATE09-01 không yêu cầu UI Stream. Giao diện danh sách lớp đã F5 sau restart, giữ đúng tài khoản Teacher; ảnh/AX readiness riêng được giữ trong hồ sơ.

![Sau triển khai và restart; STREAM-02 metadata; cùng Teacher A/lớp 1, Quiz 2/Assignment 2 mới; API/DB khớp, legacy 1 vẫn NULL; trình xem log cục bộ; chụp 2026-12-11T19:53:17.260077+07:00; ảnh gốc 919 × 755 px.](after-metadata.jpg)

| Nguồn | Created UTC | Published UTC | Đối chiếu |

|---|---|---|---|

| Quiz 2 | 2026-12-09T12:49:55.088561Z | 2026-12-11T12:49:56.193346Z | API=DB |

| Assignment 2 | 2026-12-09T12:49:55.088561Z | 2026-12-11T12:49:57.486350Z | API=DB |

| Quiz 1/Assignment 1 | Draft cũ tạo trong fixture | NULL | Giữ legacy |

## 5. Bảng kiểm và kết quả thực tế

Backend 308/308 test Đạt, gồm 9 test Publish mới; 0 failures, 0 errors, 0 skipped. Frontend 76/76, 0 fail/skip/cancel; build frontend và JAR thành công. API 29/29; đọc lại sau restart 8/8 và Document 3/3 Đạt. Các nhóm này được báo riêng, không cộng9 test mới lần nữa vào 308.

Các kiểm bắt buộc của 09.01 đã có kết quả thực tế, không còn skipped hoặc biến thể thiếu. Lỗi 500 trong hai test rollback là lỗi lưu được test chủ động gây ra và mong đợi, để kiểm status/timestamp cùng rollback; không phải lỗi 500 phát sinh trong luồng sử dụng bình thường.

![Sau kiểm; GATE09-01; log Maven/Surefire thực từ DB suite 09 riêng, 308/308 và 9 test mới; trình xem log cục bộ; chụp 2026-12-11T19:53:33.553325+07:00; ảnh gốc 919 × 754 px.](backend-tests.jpg)

| Kiểm | Expected | Actual | Trạng thái |

|---|---|---|---|

| Draft/legacy | Draftnull, legacy giữNULL | Teacher/Student API vàDB đúng | Đạt |

| Publish mới | Giờ server sau Document, khácCreated/Deadline | Quiz 2 rồi Assignment 2; API=DB | Đạt |

| Quyền/lỗi | 403/400/409 giữ trạng thái/thời điểm | Các lỗi đúng, không ghi giờ mới | Đạt |

| Metadata/điểm | Sửa Title/Deadline, 0 → 8 không đổi Publish | Timestamp giữ nguyên | Đạt |

| Rollback/đồng thời | Rollback cả status/time; 1 request thắng | Hai loại bài đều đúng | 9/9 test mới |

| API fixture | Đủ biến thể ghi trước sửa | 29/29 | Đạt |

| Restart | Timestamp/legacy/grade8 giữ nguyên | 8/8 | Đạt |

| Document | createdAt và bytes giữ nguyên | 3/3 | Đạt |

| Backend tổng | Verify không fail/skip | 308/308 | Đạt |

| Frontend/build | Quiz/Progress/Auth/Documents/overview không hỏng | 76/76 và build | Đạt |

## 6. Kết luận và tiếp tục

GATE-STAB-09-01 Đạt về triển khai và kiểm thử metadata. Bước chỉ đủ bàn giao sau khi Word đã được render, xem mọi trang, kiểm ảnh/link/secret và gửi trong chat. Trạng thái chốt và hash tài liệu nằm trong document-validation.json và handoff-validation.json.

Sau bàn giao01, STAB-09 đạt 1/4 GATE; toàn đợt 38/59 GATE, vẫn 12/20 AC. Chưa chốt AC-STAB-11 hoặc STREAM-02 toàn luồng: phải nối và kiểm UI Stream ở các bước sau.

Giữ app09 frontend 15194/backend 18094/proxy 19094 và DB/file thử để tiếp tục09.02. Backend 08/PID24216, frontend 08/PID14872 cùng DB/file cũ không bị dừng hoặc reset. Trình xem log15195 chỉ phục vụ tài liệu kết quả đã loại secret. Chưa commit/push/merge.

Cách xem/test phần01: Teacher giao Quiz/Assignment hợp lệ, đọc trường publishedAt trong response/list/detail; F5 hoặc restart vẫn cùng giờ. Thử Publish lại phải409; sửa tên/hạn không đổi publishedAt. Student vẫn chỉ đọc bài được phép; điểm 0 khác chưa chấm. Cách test Stream bằng click sẽ được bàn giao ở09.02..04.

Next action: sau khi gửi Word 01 và ảnh chính, thực hiện09.02 để nối Documents cùng Quiz/Assignment Published vào Stream và mở đúng mục. Chưa triển khai Notifications hoặc STAB-10.

[Plan STAB09](../../../../../plans/stabilization/05-toan-cuc-stream/stab-09-stream.md)

[Expected GATE09-01](../../../../../docs/tests/stabilization/05-toan-cuc-stream/stab-09-stream.md)

[Hợp đồng Publish đã duyệt](../../../../../docs/api.md)

[Nguồn và phạm vi trước sửa](before.json)

[Kế hoạch kiểm ghi trước sửa](test-plan.json)

[API/DB baseline](baseline-metadata.json)

[29 kiểm API](publish-api-results.json)

[8 kiểm restart](restart-readback-results.json)

[3 kiểm Document](document-readback-results.json)

[Log API ban đầu](publish-api-initial-requests.json)

[Log API tiếp tục](publish-api-resume-requests.json)

[Probe fixture chấm trước hạn](grading-fixture-probe-note.json)

[308 test backend](backend-test-summary.json)

[Log Maven đã che secret](backend-verify.txt)

[Chuyển mã hóa/che secret](backend-log-redaction.json)

[9 test mới](PublicationMetadataIntegrationTest.java)

[76 test frontend](frontend-tests.txt)

[Build frontend](frontend-build.txt)

[Diff source](source-diff.patch)

[Hash source/JAR cuối](source-after.json)

[Đọc lại API/DB và runtime cuối](after-metadata-final.json)

[Browser readiness trước/sau restart](browser-readiness.json)

[Hash và kích thước ảnh gốc](image-manifest.json)

Kiểm Word: đã xem 7/7 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
