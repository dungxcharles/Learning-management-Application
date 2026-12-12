# STAB-09.02 — Bổ sung kiểm production

Production đạt đúng 4 GET cold / 3 GET warm, Teacher và Student đúng nội dung. 5/5 kiểm Đạt. Đính chính cách diễn giải probe request dev trong báo cáo run-01.

Codex; run-02; 2026-12-12T00:02:06.326210+07:00; UTC+07:00. Nhánh codex/stab08-global, HEAD348f35d; source/bundle giữ nguyên từ09.02 run-01.

[Báo cáo Word](report.docx).

## 1. Mục tiêu và phạm vi

Bổ sung kiểm tổng request cho GATE-STAB-09-02 theo bảng hợp đồng docs/api.md: Stream cần ba nguồn Documents/Quizzes/Assignments, cộng một GET lớp khi shell cần tải. Kiểm bản build production, cùng Teacher A/Student S1, lớp 1 và bộ tám mục đã nghiệm thu.

Không sửa code, dependency, backend hoặc dữ liệu. Dùng chính dist đã build ở run-01, kiểm hash trước/sau; mở preview localhost15196 qua cùng proxy19094/backend18094. Tạm dừng09.03 trước fixture/code để hoàn tất bổ sung này.

## 2. Hiện trạng và điều cần đính chính

Word run-01 đã được gửi và giữ nguyên. Câu giải thích rằng gate không có giới hạn request shell chưa phản ánh đầy đủ bảng hợp đồng. Lượt dev thực tế có năm GET: hai GET lớp do React.StrictMode và ba nguồn Stream. Kết quả này không dùng để chứng nhận giới hạn production.

Chụp lại dev hiện hành trước khi kiểm production; cùng code/tài khoản/lớp. Giữ nguyên probe expected4/actual5 và log, không thay expected sản phẩm. Tag đo đầu có request đang dở từ trước; giữ riêng, đo lại một cold reload sau khi trang ổn định để xác định đúng phạm vi.

![Trước đối chiếu; Vite dev15194; Teacher A/lớp1; tổng năm GET trong cold reload sạch. Ảnh browser gốc 1265 × 712 px; SHA256 ghi trong document-validation.json.](before-dev-stream.jpg)

## 3. Cách kiểm đã thực hiện

Mở preview của bundle production đã build, không build lại hoặc sửa source. Đăng nhập Teacher A, mở lớp 1 và nhấn F5 sau khi trang đã ổn định; đặt tag proxy riêng để đếm mỗi request received một lần. Không đếm backend-response/completed như request mới.

Sau đó vào Documents rồi quay về Stream trong cùng shell để kiểm ba GET. Đăng xuất, đăng nhập Student S1 và đo lại cold reload; so khớp đủ tám target với snapshot API của run-01. Mọi phản hồi nghiệp vụ đến từ backend thật.

## 4. Kết quả production và ảnh sau

Teacher cold reload có đúng bốn GET: class detail một lần và mỗi nguồn Documents/Quizzes/Assignments một lần. Warm Stream có đúng ba GET, không tải lại class detail. Student cold reload cũng đúng bốn GET. Hai vai trò vẫn thấy đúng tám mục được phép.

Kết luận đính chính: production đáp ứng giới hạn 3/4 GET; dev StrictMode có thêm một lượt gọi shell. Không miễn giới hạn hợp đồng và không coi phép đo dev 5 là kết quả production. Các kiểm nội dung/quyền/target,88 test frontend và build của run-01 vẫn áp dụng vì source/bundle không đổi.

![Sau; production15196; Teacher A/lớp1; cùng tám mục, cold4/warm3 GET. Ảnh browser gốc 1265 × 712 px; SHA256 ghi trong document-validation.json.](after-production-stream.jpg)

![Sau; production15196; S1/lớp1; tám mục hợp lệ và cold4 GET. Ảnh browser gốc 1265 × 712 px; SHA256 ghi trong document-validation.json.](after-student-production.jpg)

## 5. Bảng kiểm thực tế

5/5 kiểm production Đạt. Bản bổ sung này không cộng thêm một GATE mới; STAB09 vẫn 2/4, toàn đợt 39/59 GATE và 12/20 AC. Không phát sinh skip hoặc lỗi ứng dụng trong năm kiểm này.

| Phép kiểm | Mong đợi | Thực tế | Kết quả |

|---|---|---|---|

| Teacher cold | 3 nguồn +1 shell | 4 GET đúng endpoint | Đạt |

| Teacher nội dung | 8 target được phép | Khớp snapshot API | Đạt |

| Teacher warm | 3 nguồn, shell giữ | 3 GET | Đạt |

| Student cold | 3 nguồn +1 shell | 4 GET đúng endpoint | Đạt |

| Student nội dung | 8 target được phép | Khớp snapshot API | Đạt |

## 6. Kết luận và tiếp tục

GATE-STAB-09-02 được chốt cùng báo cáo run-01 và bản đính chính production run-02 này sau khi Word được render, xem mọi trang và gửi trong chat. Giữ Word 9 trang run-01 và lịch sử probe; không ghi đè báo cáo đã gửi.

Next action: trở lại 09.03 để kiểm legacy Created, sort/tie và response chậm/mất quyền; chỉ sang 09.04 sau khi bàn giao Word03. Preview 15196 được giữ cho các lượt kiểm tiếp; các server/DB/file cũ được giữ. Chưa commit/push/merge hoặc triển khai STAB 10.

[Bảng hợp đồng số request](../../../../../docs/api.md)

[Báo cáo09.02 run-01 được giữ](../run-01/report.docx)

[Source/bundle trước đối chiếu](before.json)

[Raw request dev và tag đầu](dev-requests.json)

[Năm kiểm production](production-results.json)

[Raw proxy các lượt](proxy-results.json)

[73 kiểm nội dung/quyền trước](../run-01/browser-results.json)

[36 kiểm dữ liệu/source trước](../run-01/readback-results.json)

Kiểm Word: đã xem 4/4 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
