# Giao việc cho AI — phiên 2 (lời chứng thực + bám mockup)

Theo mẫu trong [plans/ai-workflow.md](../ai-workflow.md). Làm **theo thứ tự**: Việc A rồi Việc B. Mỗi việc là một phiên riêng, xong thì dừng để người phụ trách review diff.

Quy tắc chung cho cả hai việc (nhắc lại cho model):
- Chỉ sửa trong `frontend/`. Không đụng backend, không đổi `src/services` hay `src/mock` ngoài chỗ plan ghi rõ.
- Giữ nguyên toàn bộ giá trị màu trong `src/styles/tokens.css`. Không dùng màu tím. Không thêm mã màu hex ngoài `tokens.css`.
- Không icon, không emoji, không thư viện icon: dùng `AssetImage` theo `docs/ui-assets.md`.
- Không thêm dependency. Chữ hiển thị tiếng Anh, lấy từ `src/constants/strings.js`.
- Đọc `CURRENT.md` trước; cập nhật `CURRENT.md` khi bắt đầu và sau mỗi case; cuối phiên ghi `evidence/ui.md` và cập nhật `docs/ui-index.md`.
- Thấy Spec hoặc `docs/ui-spec.md` mâu thuẫn nhau, hoặc thiếu quyết định: dừng và hỏi, không tự chọn.

---

## Việc A — Lời chứng thực trên Welcome

```text
Mục tiêu và đầu ra:
Thêm khối lời chứng thực "Trusted by teachers and students" vào trang Welcome, nằm giữa Hero và Feature switcher: hai hàng thẻ, hàng trên trôi sang trái, hàng dưới trôi sang phải, rất chậm, lặp liền mạch.

Mã yêu cầu hoặc tiêu chí nghiệm thu:
FE-D-08; docs/ui-spec.md §6.1 FE-WEL-07 và §4.5; nội dung ở docs/ui-sample-content.md (24 nhân vật hư cấu, chép nguyên văn, không sửa chữ, không thêm bớt).

Phạm vi file/module và các giới hạn:
frontend/src: constants/sampleTestimonials.js (mới, có comment đầu file "SAMPLE CONTENT: fictional people, replace before public release"), constants/strings.js (thêm tiêu đề và mô tả khối), components/welcome/TestimonialCard.jsx và TestimonialsMarquee.jsx (mới), pages/WelcomePage.jsx (chèn khối), file CSS liên quan. Animation bằng CSS keyframes, không JavaScript để dịch chuyển, không thư viện. Không ảnh mới: vòng tròn chữ cái đầu vẽ bằng CSS. Tên nhân vật không dấu, không nêu trường học hay doanh nghiệp thật.

Mã step cần làm:
FE-WEL-07.01 đến FE-WEL-07.05 (plans/ui/fe-wel-07-testimonials.md)

Mã TC/AC hoặc phép kiểm áp dụng:
TC-FE-WEL-07-01..06; sau đó chạy lại TC-FE-WEL-06-02 (thứ tự khối). Kèm npm run build, grep icon/emoji, grep chữ có dấu trong sampleTestimonials.js, kiểm 1280px, 768px, prefers-reduced-motion.
```

---

## Việc B — Bám mockup, giữ bảng màu hiện tại

```text
Mục tiêu và đầu ra:
Làm cho các màn hình trong app (sau đăng nhập) giống bố cục các ảnh trong docs/mockups/ (sidebar trái + topbar, hàng-thẻ danh sách lớp, bảng tài liệu, form nhãn ngang, thẻ làm quiz, thẻ kết quả, bảng chấm bài, tab tiến độ), nhưng GIỮ NGUYÊN bảng màu hiện tại (cam) trong tokens.css. Các ảnh dùng màu tím: KHÔNG chép màu.

Mã yêu cầu hoặc tiêu chí nghiệm thu:
FE-D-09; docs/ui-spec.md §6.7 (bảng đối chiếu từng thành phần của ảnh với Spec: cái nào bỏ, cái nào đổi, cái nào giữ); docs/mockups/README.md. Mockup chỉ là tham chiếu bố cục; chỗ nào mâu thuẫn Spec thì theo Spec (ví dụ: giới hạn file 10 MB, không chuông thông báo, không ảnh đại diện, không thêm cột điểm trung bình ở Progress, chấm bài vẫn có Feedback và khóa trước Deadline).

Phạm vi file/module và các giới hạn:
Đây là thay đổi GIAO DIỆN THUẦN TÚY: không đổi src/services, route, quy tắc nghiệp vụ, chuỗi chữ. Ngoại lệ duy nhất về hành vi: Quiz hiện một câu mỗi màn hình (Question X / N, Previous/Next, câu cuối thay Next bằng Submit quiz). Được sửa: components/Layout.jsx, pages/ClassListPage.jsx, pages/ClassDetailPage.jsx, components/class/*, styles (thêm src/styles/app.css), assets/manifest.js (thêm slot theo docs/ui-assets.md), thêm PageHeader, TabStrip, FileChip, StatusBadge. Nếu seed mock thiếu thời gian bắt đầu/nộp của Attempt để hiện "Time taken" thì được bổ sung trường đó vào src/mock/db.js, không đổi gì khác.

Mã step cần làm:
FE-VIS-01 (01 đến 06), rồi FE-VIS-02, FE-VIS-03, FE-VIS-04. Dừng sau mỗi case để báo kết quả.

Mã TC/AC hoặc phép kiểm áp dụng:
TC-FE-VIS-01-01..06, TC-FE-VIS-02-01..04, TC-FE-VIS-03-01..04, TC-FE-VIS-04-01..05; chạy lại các TC chức năng được nêu trong từng file TC. Sau cùng chạy lại FE-QA-01. Mỗi case: npm run build, so tokens.css không đổi giá trị màu, grep hex ngoài tokens.css, grep màu tím, grep icon/emoji, kiểm 1280px và 768px, chụp màn hình đặt cạnh ảnh mockup tương ứng.
```
