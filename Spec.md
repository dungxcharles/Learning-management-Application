# **Đặc tả sản phẩm Web App hỗ trợ quản lý và học tập**

**Trạng thái:** Bản đặc tả hoàn chỉnh (Baseline v2.0) — Đã chốt quyết định kỹ thuật và nghiệp vụ để triển khai  
**Nguồn:** Spec-prototype phiên bản 1.0 (30/10/2026) kết hợp chuẩn hóa kiến trúc hệ thống  
**Bổ sung UI/UX & Đặc tả SDD Frontend (14/11/2026):** Thêm nhóm màn hình 0 (Welcome) ở mục 9.1, mục 9.6 và các quyết định `FE-D-01` đến `FE-D-09` ở mục 14, do người phụ trách UI/UX (M2) chốt trước khi triển khai UI Prototype & Sprint 1. Toàn bộ hồ sơ đặc tả giao diện và kiến trúc Frontend theo 6 bước SDD nằm tại [docs/ui-spec.md](docs/ui-spec.md) và [docs/frontend/README.md](docs/frontend/README.md) (`v1.0` `14/11/2026`, nâng cấp đồng bộ qua các đợt đến `v2.2` `30/12/2026`).  
**Bối cảnh dự án:** 6 tuần, 6 thành viên, 3 Sprint × 2 tuần  
**Công nghệ cốt lõi:** Java Spring Boot, Spring Security + JWT, PostgreSQL, React.js, Docker (môi trường phát triển)

**Bổ sung đã duyệt ngày 07/12/2026:** [STAB v1.1 — đặc tả triển khai đợt ổn định](docs/stabilization/spec.md) là đặc tả bổ sung cho nhánh `feat/stabilization-navigation`. Phần A gom toàn bộ yêu cầu cần triển khai; Phần B cuối tài liệu gom việc để sau. Trong phạm vi đợt này, các quy tắc sidebar/trang toàn cục/Notifications/Stream và làm rõ 401 trong tài liệu bổ sung được ưu tiên trước mô tả baseline tương ứng. Các quy tắc khác của baseline giữ nguyên. Bản Word là bản đọc xuất từ Markdown. [Plan](plans/stabilization/README.md) và [test đối chiếu](docs/tests/stabilization/README.md) theo dõi riêng; đợt này đã triển khai và nghiệm thu ([kết quả](docs/tests/stabilization/results.md)).

**Các bổ sung có hiệu lực sau baseline (cập nhật 29/12/2026).** Khi baseline và tài liệu dưới đây khác nhau, áp dụng tài liệu ra sau, trong phạm vi của nó:

| Thứ tự | Bổ sung | Nguồn | Nội dung thay baseline |
|---:|---|---|---|
| 1 | `STAB v1.1` (07/12/2026) | [docs/stabilization/spec.md](docs/stabilization/spec.md) | Thông báo trong ứng dụng cho Student, trang Quizzes và Assignments toàn cục, tab Stream, menu tài khoản, xử lý `401` |
| 2 | CR `1c5194f` (27/12/2026) | [báo cáo](evidence/cr-grading-direct/report.md) | Teacher chấm và sửa điểm trực tiếp từng dòng, không cần tải file trước |
| 3 | `PART-B v1.0` (27/12/2026) | [docs/part-b/spec.md](docs/part-b/spec.md) | Sidebar 7 mục; Home, Documents, Results toàn cục; ẩn lớp cá nhân; xem trước `.txt` và `.pdf`; thông báo cho Teacher; giao diện `390×844` |
| 4 | `RMK v1.0` (29/12/2026) | [docs/remark-desktop/spec.md](docs/remark-desktop/spec.md) | Hoàn thiện Desktop, breadcrumb, sửa `FUNC-01`; tạm hoãn nhóm Mobile/Tablet (`RMK-D-04`) |
| 5 | Tham gia lại lớp `25f555f` (29/12/2026) | [docs/api.md](docs/api.md#response-post-classesjoin) | Nhập lại mã của lớp đã tham gia: báo rõ và mở lớp |
| 6 | Khắc phục audit `SUP-01..23` (29/12/2026) | [evidence](evidence/supervisor-audit-remediation.md) | `alreadyJoined`; mã lỗi `406`, `415`, `500 STORAGE_ERROR`, `503` (`405` có từ `MIN-02`); mật khẩu không quá 72 byte UTF-8 |
| 7 | Khắc phục `KT-001..025` (29/12/2026) | [evidence](evidence/kt-remediation.md) | Kiểm chặt kiểu JSON, ký tự NUL và năm của Deadline; một Backend cho mỗi database (§10.1); Welcome v2, linh vật và hiệu ứng con trỏ là yêu cầu chính thức (§9.6) |
| 8 | Cập nhật Welcome v2.3, `FE-STR-01` & hủy `KT-006` cũ (30/12/2026) | [ui-spec](docs/ui-spec.md), [FE-SDD v2.2](docs/frontend/README.md), [FE-STR-01](docs/ui-spec-stream-spotlight.md), [ui-assets](docs/ui-assets.md) | Nạp 6 video thực tế (`intro.mp4` + 5 feature videos) với player tối giản (`MediaSlot`), phát sớm `IntroVideo`, 5 figure động HTML/CSS khớp giao diện LearnClass thật, mèo cam bò vào tại `#testimonials` trên Welcome, hiệu ứng Fast Pop Spotlight từ Stream/Notifications (`FE-STR-01`), giữ 24 ảnh avatar thật cho Testimonials (hủy quy tắc `KT-006` cũ, lùi mã `KT-007..026` → `KT-006..025`) |

Các dòng baseline sau **không còn mô tả sản phẩm hiện tại**, được giữ nguyên để truy vết:

- **§1.4** (không có thông báo hoặc quả chuông): đã có trang Notifications theo `STAB v1.1` và `PART-B v1.0`. AI, bảng tin thảo luận và dashboard học sinh độc lập vẫn ngoài phạm vi.
- **§3.3** (không xem trước file, không giao diện dưới `768px`): đã có xem trước `.txt`, `.pdf` và giao diện `390×844`; phần Mobile/Tablet còn lỗi đã biết (`AC-PB-G02` Đạt có ngoại lệ). Các mục khác của §3.3 vẫn ngoài phạm vi.
- **§9.1** (9 nhóm màn hình, 4 tab lớp): đã thêm Home, Notifications, Documents, Quizzes, Assignments, Results toàn cục và tab Stream. Trang Welcome hiện theo bản v2, thứ tự khối ở `docs/ui-spec.md` §6.1.
- **§9.6, §14** (`FE-D-01` dữ liệu mock, `FE-D-07` nút Demo): hết hiệu lực; giao diện gọi API thật.

---

## **Mục lục**

1. Quy ước và căn cứ yêu cầu  
2. Tổng quan sản phẩm  
3. Phạm vi và tiêu chí thành công  
4. Vai trò và phân quyền  
5. Quy tắc nghiệp vụ và chuẩn hóa dữ liệu dùng chung  
6. Hành trình người dùng  
7. Yêu cầu chức năng  
8. Dữ liệu, kiến trúc lưu trữ và vòng đời  
9. Giao diện và tương tác  
10. Yêu cầu phi chức năng và chuẩn giao tiếp API  
11. Ngoại lệ và tình huống đồng thời  
12. Tiêu chí nghiệm thu  
13. Ràng buộc và sản phẩm bàn giao  
14. Bảng truy vết các quyết định nghiệp vụ & kỹ thuật đã chốt  
15. Tổng kết rà soát và lộ trình thực thi

---

## **1. Quy ước và căn cứ yêu cầu**

### **1.1. Phân loại thông tin**

| Nhãn | Ý nghĩa | Cách sử dụng trong bản v2.0 |
| :--- | :--- | :--- |
| **Explicit — E** | Được nêu trực tiếp trong tài liệu nguồn | Yêu cầu bắt buộc, giữ nguyên từ bản gốc |
| **Derived — D** | Suy ra cần thiết để thực hiện yêu cầu đã có | Làm rõ hành vi hệ thống, kiểm soát lỗi và luồng dữ liệu |
| **Approved — A** | Đề xuất (P) hoặc điểm mở (U) từ bản trước nay đã được chốt | Đưa vào phạm vi bắt buộc để tránh chặn tiến độ lập trình |

### **1.2. Mức ưu tiên**

* **Must:** Thuộc phạm vi MVP bắt buộc phải hoàn thành và vượt qua toàn bộ tiêu chí nghiệm thu tại mục 12.  
* **Should:** Các tối ưu hóa trải nghiệm giao diện không làm thay đổi logic lõi (ví dụ: hiệu ứng chuyển trang, thông báo nhắc nhở nhẹ).

### **1.3. Truy vết**

Giữ nguyên mã yêu cầu **AU, CL, DOC, QZ, AS, LP** từ nguồn. Tiêu chí nghiệm thu dùng mã tương ứng, ví dụ **AC-QZ-05** kiểm chứng **QZ-05**. Các quy tắc chung tại mục 5 và yêu cầu phi chức năng/API tại mục 10 áp dụng xuyên suốt cho mọi module.

### **1.4. Các giới hạn khi diễn giải**

* Hình giao diện (mockup) là tham chiếu bố cục; dữ liệu tên người, điểm, ngày và số học sinh trong hình chỉ là minh họa.  
* Tên hiển thị chính thức của sản phẩm trên giao diện được chốt là **LearnClass**.  
* Không bổ sung AI, hệ thống thông báo (quả chuông), bảng tin thảo luận hoặc dashboard học sinh độc lập chỉ vì có biểu tượng trên hình mẫu.

---

## **2. Tổng quan sản phẩm**

### **2.1. Mục đích**

Ứng dụng web **LearnClass** hỗ trợ giáo viên và học sinh thực hiện trọn vẹn quy trình học tập trực tuyến:

**Quản lý lớp → Chia sẻ tài liệu → Giao Quiz/Assignment → Học sinh thực hiện → Chấm điểm → Theo dõi kết quả.**

### **2.2. Vấn đề cần giải quyết**

Giáo viên cần một không gian tập trung để quản lý thành viên lớp, phân phối học liệu, giao bài kiểm tra trắc nghiệm (Quiz) hoặc bài tập nộp file (Assignment), chấm bài và theo dõi tiến độ theo từng hoạt động. Học sinh cần nơi truy cập tài liệu, làm bài trực tuyến, nộp bài và xem điểm cùng lời phê của giáo viên một cách minh bạch.

### **2.3. Người dùng mục tiêu**

| Nhóm | Nhu cầu chính |
| :--- | :--- |
| **Teacher** | Quản lý lớp sở hữu; đăng tài liệu; tạo và giao Quiz/Assignment; chấm Assignment; xem trạng thái và thống kê điểm theo từng bài |
| **Student** | Tham gia lớp bằng mã; tải tài liệu; làm bài Quiz; nộp file Assignment; xem điểm và nhận xét cá nhân của mình |

*Lưu ý:* Không có vai trò Admin hệ thống, phụ huynh hoặc đồng giáo viên (Co-teacher) trong MVP.

---

## **3. Phạm vi và tiêu chí thành công**

### **3.1. Phạm vi bắt buộc (6 Module)**

| Mã | Module | Phụ trách chính |
| :--- | :--- | :--- |
| **AU** | Authentication & User Management | M3 (Full-stack) |
| **CL** | Class Management | M3 (Full-stack) |
| **DOC** | Document Management | M5 (Full-stack) |
| **QZ** | Quiz Management | M4 (Full-stack) |
| **AS** | Assignment Management | M5 (Full-stack) & M6 (Chấm điểm) |
| **LP** | Learning Progress Tracking | M6 (Full-stack) |

### **3.2. Tiêu chí thành công**

MVP được nghiệm thu khi:

1. Teacher và Student hoàn thành trôi chảy kịch bản nghiệm thu tổng thể tại mục 12.7.
2. Phân quyền đúng theo vai trò, quyền sở hữu lớp và tư cách thành viên ở cả tầng giao diện lẫn API/File.  
3. Quiz chấm điểm tự động chính xác, bảo toàn thứ tự câu hỏi và lựa chọn khi bật trộn đề, xử lý đúng khi hết giờ.  
4. Assignment lưu đúng file hiện hành, bảo toàn file cũ nếu tải lên lỗi, lưu đúng điểm và nhận xét.  
5. Deadline, trạng thái bài làm và các chỉ số thống kê nhất quán trên mọi màn hình.  
6. Các thao tác vi phạm điều kiện khóa sửa/xóa bị hệ thống từ chối an toàn mà không làm hỏng dữ liệu.

### **3.3. Ngoài phạm vi (Out of Scope)**

| Nhóm | Không thuộc MVP |
| :--- | :--- |
| **AI** | Tóm tắt tài liệu, sinh câu hỏi Quiz tự động, chatbot AI, chấm bài tự luận tự động, phân tích học lực AI |
| **Tài khoản** | Xác thực email (Email verification), quên mật khẩu qua email, OAuth (Google/Facebook), xóa tài khoản, Admin |
| **Lớp học** | Nhiều giáo viên trong một lớp, phòng chờ duyệt thành viên, danh sách đen (blacklist), chia nhóm nhỏ, bảng tin lớp |
| **Tài liệu** | Xem trước file trực tiếp trên trình duyệt (Preview PDF/DOCX), thư mục con, phân loại theo chương, kho tài liệu cá nhân |
| **Quiz** | Giao một Quiz cho nhiều lớp cùng lúc, ngân hàng câu hỏi, import từ Excel/Word, câu hỏi tự luận/nhiều đáp án đúng |
| **Assignment** | Nộp nhiều file trong một lần nộp, lưu lịch sử các phiên bản nộp trước, kiểm tra đạo văn, chấm điểm theo tiêu chí (Rubric) |
| **Tiến độ** | Dashboard tổng hợp điểm độc lập theo từng học sinh xuyên suốt khóa học, bảng xếp hạng (Leaderboard), xuất báo cáo Excel |
| **Giao diện** | Chuyển đổi ngôn ngữ (giao diện chỉ có tiếng Anh), chế độ tối (dark mode), giao diện dưới `768px`, thư viện icon (dùng ô ảnh do nhóm tự chuẩn bị), thư viện animation bên ngoài |
| **Khác** | Gửi thông báo qua Email/Push notification, tài khoản phụ huynh, cổng thanh toán, ứng dụng di động (Mobile App) |

---

## **4. Vai trò và phân quyền**

### **4.1. Nguyên tắc cốt lõi (E — Must)**

* Mỗi tài khoản có duy nhất một vai trò (`TEACHER` hoặc `STUDENT`), được chọn lúc đăng ký.  
* Không cho phép thay đổi vai trò hoặc `Username` trong suốt vòng đời tài khoản.  
* Một lớp học thuộc quyền sở hữu của duy nhất một Teacher tạo ra lớp đó.  
* Một Teacher có thể tạo và sở hữu nhiều lớp; một Student có thể tham gia nhiều lớp khác nhau.  
* Mọi kiểm tra phân quyền phải được thực thi tại Backend (Spring Security / Service Layer), bao gồm cả các API tải file trực tiếp.

### **4.2. Ma trận phân quyền**

| Thao tác | Chưa đăng nhập | Teacher sở hữu lớp | Student thuộc lớp | Teacher khác / Student ngoài lớp |
| :--- | :---: | :---: | :---: | :---: |
| Đăng ký, đăng nhập | Có | Không áp dụng | Không áp dụng | Không áp dụng |
| Xem/sửa hồ sơ, đổi mật khẩu | Không | Hồ sơ của mình | Hồ sơ của mình | Hồ sơ của mình |
| Tạo lớp học mới | Không | Có | Không | Có (Teacher khác) |
| Sửa/xóa lớp học | Không | Theo điều kiện CL | Không | Không |
| Xem thông tin chung của lớp | Không | Có | Có | Không |
| Xem và xóa thành viên trong lớp | Không | Có | Không (Đã chốt U-14) | Không |
| Tham gia / Rời lớp | Không | Không | Theo điều kiện CL | Tham gia nếu là Student có mã |
| Tạo / Sửa / Xóa tài liệu | Không | Có | Không | Không |
| Xem danh sách / Tải tài liệu | Không | Có | Có | Không |
| Tạo / Giao / Sửa / Xóa Quiz & Assignment | Không | Theo điều kiện bài | Không | Không |
| Làm Quiz, nộp file Assignment | Không | Không | Bài của lớp còn hạn | Không |
| Xem bài nộp và kết quả toàn lớp | Không | Có | Không | Không |
| Xem kết quả & lời phê cá nhân | Không | Qua quản lý bài | Chỉ bài của mình | Không |
| Chấm điểm / Sửa điểm Assignment | Không | Có | Không | Không |
| Xem thống kê tiến độ theo bài | Không | Có | Không | Không |

---

## **5. Quy tắc nghiệp vụ và chuẩn hóa dữ liệu dùng chung**

### **5.1. Xác thực và Quy tắc kiểm tra dữ liệu đầu vào (Validation Rules — Chốt U-10)**

**E/D/A — Must**

* Hệ thống kiểm tra tính hợp lệ của JWT, vai trò và quyền truy cập đối tượng trước mọi thao tác đọc/ghi.  
* Dữ liệu chuỗi văn bản phải được cắt bỏ khoảng trắng thừa ở hai đầu (`trim()`) trước khi kiểm tra; trường bắt buộc không được rỗng hoặc chỉ chứa khoảng trắng. Trường tùy chọn chỉ có khoảng trắng được lưu là không có giá trị (`NULL`). Ký tự NUL (`\u0000`) trong mọi trường chữ trả `400`; xuống dòng và tab bên trong nội dung được giữ (`KT-007`, `KT-008`).
* Khi xảy ra lỗi nhập liệu, Backend trả về mã lỗi `400 Bad Request` kèm danh sách chi tiết từng trường lỗi; Frontend giữ nguyên các dữ liệu hợp lệ người dùng đã nhập trên form.

**Bảng quy chuẩn định dạng dữ liệu đầu vào:**

| Trường dữ liệu | Quy tắc bắt buộc (Validation) | Chuẩn hóa tại hệ thống |
| :--- | :--- | :--- |
| `Username` | Bắt buộc, duy nhất, độ dài `4–30` ký tự. Chỉ chứa chữ cái không dấu, chữ số và dấu gạch dưới (`^[a-zA-Z0-9_]+$`). | Tự động chuyển thành chữ thường (`lowercase`) trước khi lưu DB và khi kiểm tra đăng nhập. |
| `Password` | Bắt buộc, độ dài `6–72` ký tự, không chứa khoảng trắng ở đầu hoặc cuối. | Băm (Hash) bằng thuật toán `BCrypt` trước khi lưu DB. |
| `Display Name` | Bắt buộc, độ dài `2–100` ký tự. | Cắt khoảng trắng hai đầu (`trim`). |
| `Class Name` | Bắt buộc, độ dài `3–150` ký tự. | Cắt khoảng trắng hai đầu. |
| `Join Code` | Sinh tự động bởi hệ thống, duy nhất, độ dài đúng `6` ký tự chữ cái in hoa và số (`^[A-Z0-9]{6}$`). | Khi Student nhập mã, tự động `trim()` và chuyển thành chữ in hoa (`UPPERCASE`) trước khi đối chiếu. |
| `Title` (Doc/Quiz/Asg) | Bắt buộc, độ dài `3–200` ký tự. | Cắt khoảng trắng hai đầu. |
| `Description / Instructions / Feedback` | Tùy chọn (trừ `Instructions` của Assignment khi giao bài là bắt buộc), tối đa `5000` ký tự. | Lưu định dạng văn bản thuần (Plain text / xuống dòng cơ bản). |
| `Time Limit` (Quiz) | Bắt buộc khi giao Quiz. Số nguyên dương, tính bằng **phút**, giá trị từ `1` đến `180` phút. | Lưu dưới dạng số nguyên (`INTEGER`). |
| `Question Content` | Bắt buộc, độ dài `1–2000` ký tự. | Cắt khoảng trắng hai đầu. |
| `Option Content` | Bắt buộc đủ 4 lựa chọn/câu, mỗi lựa chọn `1–500` ký tự. | Cắt khoảng trắng hai đầu. |
| `Score` (Điểm số) | Từ `0` đến `10`. Điểm Assignment nhập tay chấp nhận tối đa **2 chữ số thập phân**. Nhập nhiều hơn trả lỗi kiểm tra dữ liệu. | Điểm Quiz và điểm trung bình được làm tròn đến **2 chữ số thập phân** (`HALF_UP`). Hiển thị gọn (ví dụ: `8.00` hiển thị là `8`, `7.50` hiển thị là `7.5`). |

### **5.2. Quy tắc thời gian và Deadline (Chốt U-04)**

**E/A — Must**

* **Nguồn thời gian duy nhất:** Mọi kiểm tra về hạn nộp (Deadline), thời gian bắt đầu và thời gian kết thúc đều dùng đồng hồ của máy chủ Backend (`Server System Time`), tuyệt đối không tin tưởng đồng hồ trên trình duyệt của người dùng.  
* **Chuẩn lưu trữ và trao đổi:** Cơ sở dữ liệu và API trao đổi thời gian theo chuẩn **UTC (ISO-8601, ví dụ: `2026-11-15T16:59:59Z`)**. Giao diện người dùng hiển thị theo múi giờ chuẩn Việt Nam (**GMT+7**, định dạng `DD/MM/YYYY HH:mm`).  
* **Quy tắc biên (Boundary Rule):** Backend ghi nhận thời điểm bắt đầu Quiz khi tạo Attempt. Với Assignment, Backend ghi nhận thời điểm nhận đủ file trước khi kiểm tra định dạng và lưu. Dùng mốc tương ứng để xét hạn:
  $$\text{Start Time hoặc File Received At} \le \text{Deadline}$$
  *Deadline có độ chính xác đến giây. So sánh bằng thời điểm thực tế do Backend ghi nhận, kể cả phần lẻ của giây.*
* **Thời điểm kết thúc Quiz thực tế (Effective End Time):** Giao diện khóa thao tác làm bài tại thời điểm nào đến trước giữa hạn đóng Quiz và thời gian giới hạn làm bài:
  $$\text{Effective End Time} = \min(\text{Deadline}, \text{Start Time} + \text{Time Limit})$$
* **Ân hạn mạng cho Quiz (Grace Period):** Với Attempt đang mở, Backend nhận các yêu cầu autosave và nộp thủ công đến hết `Effective End Time + 5 giây` để bù độ trễ mạng. Giao diện khóa chọn đáp án và nút Nộp khi đồng hồ về `00:00`. Ân hạn chỉ áp dụng cho yêu cầu lưu/nộp của Attempt đã bắt đầu. Backend chỉ tự thu bài sau mốc này và phải xử lý xong các yêu cầu lưu/nộp đã đến đúng hạn của Attempt trước khi tự thu.

### **5.3. Quy tắc quản lý và bảo mật File (Chốt U-05 & P-03)**

**E/D/A — Must**

* **Giới hạn dung lượng thống nhất:** Mọi tệp tải lên hệ thống (Tài liệu lớp học, File đề Assignment, File bài nộp của học sinh) đều có giới hạn dung lượng tối đa là **10 MB / file** ($10 \times 1024 \times 1024 = 10,485,760 \text{ bytes}$). Không cho phép tải lên file rỗng ($0 \text{ byte}$).  
* **Kiểm tra định dạng:** Hệ thống kiểm tra cả phần mở rộng (extension) lẫn định dạng MIME type:
  * **Document (`DOC`):** Chấp nhận `.pdf`, `.docx`, `.txt`.
  * **Assignment (`AS` - File đề và File bài nộp):** Chỉ chấp nhận `.pdf`, `.docx`.  
* **Cơ chế lưu trữ an toàn và thay thế nguyên tử (Atomic Replace):**
  * File vật lý được đổi tên thành chuỗi định danh ngẫu nhiên `UUID` khi lưu vào ổ cứng/lưu trữ đám mây để chống trùng lặp và lỗi ký tự tiếng Việt; tên file gốc (`original_file_name`) được lưu trong Database để trả về khi tải xuống.
  * Khi người dùng thay thế file mới (ở Document hoặc Submission), hệ thống phải lưu file mới thành công lên ổ đĩa trước, sau đó cập nhật đường dẫn mới vào Database trong một giao dịch (Transaction). Nếu quá trình tải lên thất bại hoặc bị ngắt quãng, bản ghi Database và file vật lý cũ được giữ nguyên 100%.
  * Sau khi cập nhật sang file mới hoặc xóa bản ghi thành công, file vật lý cũ phải bị thu hồi quyền truy cập ngay lập tức và xóa khỏi ổ đĩa.  
* **Bảo mật đường dẫn tải file:** Không cấu hình thư mục chứa file thành đường dẫn tĩnh công khai (Public static folder). Mọi yêu cầu tải file bắt buộc phải gọi qua REST API có đính kèm JWT để Backend kiểm tra quyền thành viên lớp hoặc quyền chủ sở hữu bài nộp trước khi truyền luồng dữ liệu (stream file) về trình duyệt.

### **5.4. Thao tác quan trọng và tính nhất quán**

**E/D — Must**

* Các thao tác **Xóa** (Lớp, Thành viên, Tài liệu, Quiz, Assignment) và **Nộp bài Quiz thủ công** bắt buộc phải có hộp thoại xác nhận (Confirmation Modal) trên giao diện.  
* Tại thời điểm Backend xử lý yêu cầu, phải truy vấn kiểm tra lại trạng thái mới nhất trong Database (ví dụ: kiểm tra lại xem đã có học sinh nào bắt đầu làm Quiz chưa trước khi cho phép sửa/xóa), không tin tưởng trạng thái cũ lưu trên màn hình của người dùng.  
* Sử dụng ràng buộc khóa duy nhất (Unique Constraint) ở tầng Database để đảm bảo việc bấm đúp chuột hoặc gửi lặp request không tạo ra 2 bản ghi thành viên lớp, 2 lượt làm Quiz (Attempt) hoặc 2 bài nộp (Submission) cho cùng một học sinh.  
* Phân biệt rõ ràng giữa trạng thái **chưa có điểm** (`score = NULL`, hiển thị là `"—"`) và **điểm 0** (`score = 0.0`, hiển thị là `"0"`).

### **5.5. Quy tắc xác định "Học sinh thuộc diện phải hoàn thành" (Chốt U-08)**

**E/D/A — Must**

Để đảm bảo tính công bằng cho học sinh vào lớp muộn và tính nhất quán của mẫu số thống kê:

* Một học sinh đang là thành viên hiện tại của lớp được tính vào danh sách **"Cần hoàn thành"** (Eligible Student) của một bài Quiz hoặc Assignment nếu và chỉ nếu thời điểm tham gia lớp (`Joined At`) của học sinh đó diễn ra **trước hoặc đúng bằng** hạn chót hiện hành (`Deadline`) của bài đó:
  $$\text{Joined At} \le \text{Current Deadline}$$
* Học sinh tham gia lớp sau khi bài đã quá hạn ($\text{Joined At} > \text{Current Deadline}$) không nằm trong mẫu số thống kê và không bị tính là chưa hoàn thành. Với Quiz, danh sách của học sinh này ẩn bài đã đóng, đồng thời API từ chối truy cập trực tiếp bài đó.
* *Trường hợp mở rộng hạn nộp:* Khi Teacher đổi hạn theo `QZ-11` hoặc `AS-09`, hệ thống tính lại danh sách cần hoàn thành theo `Joined At <= New Deadline`. Nếu Quiz được mở lại hợp lệ và còn hạn, Quiz xuất hiện cho học sinh mới thuộc diện phải làm.
* *Trường hợp rời lớp:* Vì hệ thống chỉ cho phép rời lớp hoặc xóa khỏi lớp khi học sinh chưa từng có bất kỳ hoạt động làm bài nào (`CL-04`), ngay khi rời lớp, học sinh đó rút khỏi danh sách thành viên lớp và không còn xuất hiện trong bảng tiến độ.

---

## **6. Hành trình người dùng**

| Luồng nghiệp vụ | Điều kiện vào và thao tác | Phản hồi và trạng thái cuối | Luồng ngoại lệ hoặc xử lý lỗi |
| :--- | :--- | :--- | :--- |
| **1. Tài khoản** | Người dùng chọn vai trò, điền form đăng ký hợp lệ, sau đó đăng nhập | Tạo tài khoản thành công; cấp JWT; chuyển hướng vào danh sách lớp theo vai trò | Trùng Username, sai định dạng hoặc sai mật khẩu: từ chối (`400`/`401`) và báo lỗi rõ ràng |
| **2. Tạo / Tham gia lớp** | Teacher tạo lớp và lấy mã 6 ký tự gửi cho học sinh; Student nhập mã vào hệ thống | Lớp có mã duy nhất; Student vào lớp ngay lập tức, hệ thống ghi nhận `Joined At` | Mã không tồn tại, sai vai trò hoặc đã ở trong lớp: từ chối và thông báo |
| **3. Tài liệu** | Teacher chọn file (PDF/DOCX/TXT $\le 10\text{MB}$) tải lên; thành viên bấm tải về | Tài liệu xuất hiện trong lớp; thành viên tải được đúng file hiện hành | File quá 10MB, sai định dạng hoặc lỗi mạng: hủy thao tác, không tạo bản ghi lỗi |
| **4. Làm bài Quiz** | Teacher tạo câu hỏi, bật cấu hình và giao bài (`PUBLISHED`); Student bấm bắt đầu làm | Khởi tạo 1 Attempt duy nhất; cố định thứ tự đề; nộp thủ công chấm theo đáp án trên màn hình khi xác nhận; tự thu sau ân hạn chấm theo đáp án đã autosave trên Server | Quá hạn hoặc đã nộp: chặn làm mới; quay lại khi còn giờ: khôi phục đáp án đã lưu của cùng Attempt |
| **5. Nộp Assignment** | Teacher giao bài kèm hạn nộp; Student tải đề và nộp file bài làm (PDF/DOCX $\le 10\text{MB}$) | Lưu 1 file bài nộp hiện hành và thời gian nộp mới nhất; cho phép thay thế file trước hạn | Quá hạn, sai loại file hoặc đứt mạng khi đang thay file: từ chối, giữ nguyên file và giờ nộp cũ |
| **6. Chấm Assignment** | Sau khi qua Deadline, Teacher mở danh sách nộp, tải bài về xem, nhập điểm (0–10) và nhận xét | Trạng thái bài nộp chuyển sang `GRADED`; Student xem được điểm và lời phê; thống kê cập nhật | Chưa đến Deadline, điểm ngoài khoảng 0–10 hoặc chấm cho học sinh chưa nộp bài: từ chối |
| **7. Theo dõi tiến độ** | Teacher vào tab Tiến độ, chọn một Quiz hoặc Assignment cụ thể trong lớp | Hiển thị bảng trạng thái từng học sinh diện phải làm cùng thống kê (Trung bình, Cao nhất, Thấp nhất) | Bài chưa có ai được chấm điểm: các chỉ số thống kê điểm hiển thị `"—"`, không hiển thị `0` giả |
| **8. Rời / Xóa dữ liệu** | Student bấm rời lớp, hoặc Teacher bấm xóa thành viên / xóa lớp / xóa bài | Xóa thành công nếu đối tượng hoàn toàn sạch ràng buộc theo quy định | Đã có dữ liệu phụ thuộc (đã làm bài, đã nộp bài, lớp còn người/bài): chặn xóa (`409`) và nêu rõ lý do |

---

## **7. Yêu cầu chức năng**

Toàn bộ yêu cầu dưới đây mang mức ưu tiên **Must** và tuân thủ các quy tắc nền tảng tại mục 5.

### **7.1. AU — Authentication & User Management**

| ID | Điều kiện và kích hoạt | Hành vi, quy tắc và kết quả bắt buộc |
| :--- | :--- | :--- |
| **AU-01** | Người dùng gửi form đăng ký tài khoản | Nhận `Username`, `Password`, `Confirm Password`, `Display Name`, `Role` (`TEACHER` / `STUDENT`). Kiểm tra theo quy chuẩn mục 5.1; `Username` (sau khi chuyển về chữ thường) phải chưa tồn tại; hai mật khẩu phải khớp nhau. Hợp lệ thì băm mật khẩu và lưu tài khoản. Không yêu cầu email. |
| **AU-02** | Người dùng gửi `Username` và `Password` đăng nhập | Chuẩn hóa `Username` về chữ thường và kiểm tra mật khẩu. Nếu đúng, sinh JWT chứa `userId`, `username`, `role` và `tokenVersion` hiện hành của User. Điều hướng Teacher vào trang quản lý lớp sở hữu, Student vào trang danh sách lớp đã tham gia. |
| **AU-03** | Người dùng tải lại trang hoặc chọn Đăng xuất (Chốt U-12) | Khi tải lại trang, nếu JWT còn hạn và `tokenVersion` trong JWT khớp với Database thì duy trì phiên. Khi bấm **Đăng xuất**, hệ thống gọi API tăng `tokenVersion` của User trong Database lên `1` đơn vị và xóa token ở trình duyệt, đảm bảo JWT cũ bị vô hiệu hóa hoàn toàn ở phía Backend ngay lập tức. |
| **AU-04** | Yêu cầu truy cập API chức năng, dữ liệu hoặc tải file riêng tư | Hệ thống kiểm tra JWT hợp lệ, đối chiếu `tokenVersion`, vai trò (`Role`), quyền sở hữu lớp (đối với Teacher) hoặc tư cách thành viên lớp (đối với Student) và quyền sở hữu bài nộp. Nếu vi phạm, trả về mã `401` hoặc `403` và tuyệt đối không trả dữ liệu. |
| **AU-05** | Người dùng đã đăng nhập xem hoặc cập nhật Hồ sơ cá nhân | Hiển thị `Username`, `Display Name`, `Role`. Chỉ cho phép cập nhật `Display Name` (2–100 ký tự). Mọi yêu cầu cố tình truyền `Username` hoặc `Role` mới lên API đều bị bỏ qua hoặc từ chối. |
| **AU-06** | Người dùng đã đăng nhập gửi yêu cầu Đổi mật khẩu (Chốt U-20) | Nhận `Current Password`, `New Password`, `Confirm New Password`. Chỉ cập nhật khi mật khẩu hiện tại chính xác và mật khẩu mới hợp lệ. Khi đổi thành công, hệ thống đồng thời tăng `tokenVersion` lên `1` để vô hiệu hóa mọi phiên đăng nhập cũ trên các thiết bị/tab khác, đồng thời cấp JWT mới cho phiên hiện tại. |

### **7.2. CL — Class Management**

| ID | Điều kiện và kích hoạt | Hành vi, quy tắc và kết quả bắt buộc |
| :--- | :--- | :--- |
| **CL-01** | Teacher gửi form tạo lớp học mới | Nhận `Class Name` (bắt buộc) và `Description` (tùy chọn). Hệ thống gán lớp cho Teacher hiện tại và tự động sinh mã `Join Code` ngẫu nhiên 6 ký tự in hoa/số duy nhất toàn hệ thống (nếu trùng hệ thống tự sinh lại trước khi lưu). |
| **CL-02** | Người dùng mở danh sách lớp hoặc chi tiết một lớp (Chốt U-14) | Teacher xem danh sách lớp mình sở hữu, xem mã `Join Code`, xem danh sách học sinh trong lớp (gồm `Display Name`, `Username`, thời điểm tham gia `Joined At`) và được sửa `Class Name`/`Description`. Student xem danh sách các lớp mình đã tham gia và thông tin chung của lớp (Tên lớp, Mô tả, Tên giáo viên), **không** hiển thị danh sách các học sinh khác trong lớp cho Student. |
| **CL-03** | Student nhập mã `Join Code` để tham gia lớp | Hệ thống chuẩn hóa mã về chữ in hoa, kiểm tra lớp tồn tại, người gọi là `STUDENT` và chưa nằm trong lớp. Hợp lệ thì thêm vào bảng thành viên ngay lập tức (không qua xét duyệt) và ghi nhận thời gian hệ thống vào trường `Joined At`. Gửi lặp yêu cầu không tạo bản ghi trùng. |
| **CL-04** | Student yêu cầu rời lớp hoặc Teacher yêu cầu xóa một Student khỏi lớp | Hệ thống kiểm tra trong phạm vi lớp đó: Student chỉ được rời hoặc bị xóa nếu **chưa từng bắt đầu bất kỳ Quiz nào** (không có bản ghi `QuizAttempt`) **VÀ chưa từng nộp bất kỳ Assignment nào** (không có bản ghi `Submission`). Nếu đã có ít nhất một trong hai hoạt động trên, từ chối thao tác (`409 Conflict`) và giữ nguyên tư cách thành viên. |
| **CL-05** | Teacher xác nhận xóa lớp học | Chỉ cho phép xóa lớp khi lớp đó hoàn toàn trống: **0 Student thành viên, 0 Document, 0 Quiz (kể cả Draft) và 0 Assignment (kể cả Draft)**. Nếu tồn tại bất kỳ dữ liệu nào trong 4 nhóm trên, hệ thống từ chối xóa và thông báo rõ lý do, tuyệt đối không tự động xóa dây chuyền (cascade delete). |
| **CL-06** | Student tham gia vào một lớp đã có sẵn hoạt động từ trước | Student được xem và tải toàn bộ Document hiện có. Quiz đã giao (`PUBLISHED`) và còn hạn tại thời điểm tham gia lớp được hiển thị và cho phép bắt đầu khi vẫn còn hạn. Nếu `Joined At > Deadline`, Quiz bị ẩn đối với Student đó, API cũng từ chối truy cập trực tiếp và hệ thống loại Student khỏi thống kê của bài. Với Assignment, Student được nộp bài đã giao và còn hạn, các bài đã đóng trước khi tham gia lớp không tính vào diện phải hoàn thành. |

### **7.3. DOC — Document Management**

| ID | Điều kiện và kích hoạt | Hành vi, quy tắc và kết quả bắt buộc |
| :--- | :--- | :--- |
| **DOC-01** | Teacher sở hữu lớp tải tài liệu mới lên lớp | Nhận `Title` (bắt buộc), `Description` (tùy chọn) và 1 `File` bắt buộc. Định dạng cho phép: `.pdf`, `.docx`, `.txt`; dung lượng tối đa **10 MB**. Chỉ trả về thông báo thành công khi cả file vật lý và bản ghi Database đã lưu hoàn tất. |
| **DOC-02** | Teacher sở hữu lớp hoặc Student thuộc lớp mở danh sách tài liệu | Hiển thị danh sách tài liệu thuộc lớp đó (sắp xếp mới nhất lên đầu), gồm: `Title`, `Description`, loại file (`PDF`/`DOCX`/`TXT`), tên file gốc, dung lượng và ngày đăng. |
| **DOC-03** | Thành viên hợp lệ của lớp bấm tải tài liệu | Backend kiểm tra quyền truy cập lớp, sau đó trả về đúng luồng dữ liệu của file hiện hành với tên gốc ban đầu. Không yêu cầu tính năng đọc file trực tiếp trên trình duyệt. |
| **DOC-04** | Teacher sở hữu lớp chỉnh sửa tài liệu | Cho phép sửa `Title`, `Description` và tùy chọn tải lên file mới để thay thế bất cứ lúc nào. Nếu người dùng không chọn file mới thì giữ nguyên file hiện hành. Nếu chọn file mới nhưng quá trình upload/validation thất bại, phải giữ nguyên toàn bộ thông tin và file cũ. Không lưu lịch sử phiên bản. |
| **DOC-05** | Teacher sở hữu lớp xác nhận xóa tài liệu | Sau khi xác nhận, hệ thống xóa bản ghi tài liệu khỏi danh sách lớp, thu hồi ngay lập tức khả năng tải file qua API và xóa file vật lý khỏi bộ nhớ lưu trữ. |

### **7.4. QZ — Quiz Management**

| ID | Điều kiện và kích hoạt | Hành vi, quy tắc và kết quả bắt buộc |
| :--- | :--- | :--- |
| **QZ-01** | Teacher tạo Quiz trong lớp sở hữu (Chốt U-10) | Một Quiz thuộc duy nhất một lớp và có 2 trạng thái phát hành: `DRAFT` (Bản nháp) và `PUBLISHED` (Đã giao). Khi lưu ở trạng thái `DRAFT`, chỉ bắt buộc có `Title` hợp lệ; các trường `Description`, `Deadline`, `Time Limit`, `Shuffle Questions`, `Shuffle Options` và danh sách câu hỏi có thể bổ sung sau. |
| **QZ-02** | Teacher thêm / sửa / xóa câu hỏi khi Quiz chưa bị khóa | Mỗi câu hỏi gồm nội dung câu hỏi, đúng **4 lựa chọn** trả lời và chỉ định đúng **1 lựa chọn là đáp án đúng**. Mọi câu hỏi trong cùng một Quiz có trọng số điểm bằng nhau. |
| **QZ-03** | Teacher thực hiện Giao Quiz (`Publish`) | Để chuyển từ `DRAFT` sang `PUBLISHED`, hệ thống kiểm tra bắt buộc: có `Title`, có `Deadline` lớn hơn thời điểm hiện tại, có `Time Limit` hợp lệ (1–180 phút), có **ít nhất 1 câu hỏi** và mọi câu hỏi đều có đủ 4 lựa chọn khác rỗng kèm đúng 1 đáp án đúng. Sau khi giao, Student trong lớp mới nhìn thấy Quiz. |
| **QZ-04** | Student bấm bắt đầu hoặc tiếp tục làm Quiz | Kiểm tra Student thuộc lớp, đủ điều kiện theo `CL-06` và Quiz đang `PUBLISHED`. Mỗi cặp `Student – Quiz` chỉ có tối đa **1 `QuizAttempt`**. Chỉ tạo Attempt khi `Start Time <= Deadline`. Tính `Effective End Time = min(Deadline, Start Time + Time Limit)`. Khi tải lại hoặc vào lại sau khi mất kết nối, Student tiếp tục đúng Attempt hiện tại nếu còn thời gian làm. Tại thời điểm hết giờ, chuyển giao diện sang chờ thu bài hoặc xem kết quả theo trạng thái Server. Attempt `SUBMITTED` không được làm lại. |
| **QZ-05** | Hệ thống khởi tạo Attempt và trộn đề | Khi tạo Attempt mới, nếu Quiz bật `Shuffle Questions` và/hoặc `Shuffle Options`, Backend xáo trộn ngẫu nhiên thứ tự ID câu hỏi và thứ tự ID 4 lựa chọn của từng câu, sau đó **lưu cố định cấu trúc thứ tự này vào trường JSON của Attempt**. Trong suốt quá trình làm bài và khi tải lại trang, thứ tự hiển thị giữ nguyên tuyệt đối. Khi chấm điểm, hệ thống đối chiếu theo `optionId` thực tế được chọn, không phụ thuộc vào nhãn hiển thị A/B/C/D. |
| **QZ-06** | Student chọn/thay đổi đáp án khi đang làm bài (Chốt U-01 & P-01) | Giao diện đếm ngược đến `Effective End Time` và tự động lưu lựa chọn về Backend, kèm bản tạm trong `localStorage` để thử gửi lại khi gián đoạn mạng. Chỉ báo *Đã lưu* xuất hiện khi Server xác nhận. Khi Student quay lại lúc còn giờ, hệ thống khôi phục cùng Attempt và đáp án đã lưu trên Server. Autosave cung cấp dữ liệu phục hồi và dữ liệu để tự thu bài theo `QZ-07`. Mỗi tab gửi tuần tự các thay đổi của cùng một câu để lần gửi lại của lựa chọn cũ không ghi đè lựa chọn mới từ tab đó. |
| **QZ-07** | Kiểm soát thời gian làm bài và tự động thu bài (Chốt U-02 & P-02) | Giao diện khóa chọn đáp án và nộp thủ công tại `Effective End Time`. Backend áp dụng cửa sổ nhận yêu cầu theo mục 5.2. Khi hết ân hạn và đã xử lý xong các yêu cầu đến đúng hạn, nếu Attempt vẫn `IN_PROGRESS` thì job hoặc API đọc Attempt tự chốt thành `SUBMITTED`, chấm từ các đáp án autosave đã lưu trên Server và ghi `Submit Time = Effective End Time`. Quy tắc áp dụng cả khi Student mất kết nối hoặc đóng trình duyệt. |
| **QZ-08** | Student xác nhận nộp bài thủ công khi còn thời gian làm | Khi xác nhận, giao diện gửi toàn bộ bộ đáp án đang hiện trên màn hình, gồm cả các lựa chọn chưa được autosave xác nhận. Backend kiểm tra các lựa chọn thuộc đề của Attempt, lưu bộ đáp án được gửi, chấm điểm và chuyển sang `SUBMITTED` trong cùng một giao dịch. Các câu bỏ trống được tính 0 điểm. `Submit Time` là thời điểm Backend nhận yêu cầu nộp hợp lệ. Khi đã chốt, request autosave hoặc nộp lặp không được thay đổi đáp án và kết quả. |
| **QZ-09** | Hệ thống tính điểm Quiz (Chốt U-13 & P-05) | Công thức tính điểm chuẩn: $$\text{Score} = \text{ROUND}\left(\frac{\text{Số câu trả lời đúng}}{\text{Tổng số câu hỏi}} \times 10,\; 2\right)$$ Điểm lưu ở thang 10, làm tròn chuẩn toán học (`HALF_UP`) đến **2 chữ số thập phân**. |
| **QZ-10** | Student và Teacher xem kết quả Quiz | Ngay khi Attempt `SUBMITTED`, Student thấy điểm, số câu đúng/tổng số câu và thời gian làm bài (`Time taken`, tính từ `Start Time` đến `Submit Time` của Server; định dạng `Xs` nếu dưới 1 phút hoặc `Xm Ys` nếu từ 1 phút trở lên). API chỉ trả chi tiết câu hỏi, lựa chọn của Student và đáp án đúng khi đã qua `Deadline + 5 giây` và đã xử lý xong các yêu cầu lưu/nộp của Quiz đến đúng hạn. Teacher xem được điểm, `Time taken` (`—` khi Attempt còn `IN_PROGRESS`) và chi tiết của mỗi Attempt ngay khi Attempt đó `SUBMITTED`. |
| **QZ-11** | Teacher sửa hoặc xóa Quiz (Chốt U-03 & U-11) | **Trường hợp 1 — Chưa có bất kỳ Student nào bắt đầu làm (0 Attempt):** Teacher được phép sửa toàn bộ thông tin, câu hỏi, cấu hình (kể cả khi Quiz đã qua Deadline nhưng chưa ai làm) và được phép xóa Quiz. Với Quiz đã giao, `Deadline` được giữ nguyên dù đã qua hoặc đổi sang một thời điểm trong tương lai; đổi sang hạn mới không ở tương lai trả `400` ở trường `deadline` (`KT-006`, quyết định `D1`). <br>**Trường hợp 2 — Đã có ít nhất 1 Student bắt đầu làm ($\ge 1$ Attempt):** Khóa hoàn toàn việc xóa Quiz; khóa chỉnh sửa danh sách câu hỏi, nội dung câu hỏi/lựa chọn, đáp án đúng, `Time Limit` và tùy chọn trộn đề. Teacher **chỉ được phép**: (a) Sửa `Title` và `Description` để đính chính câu chữ; (b) **Gia hạn `Deadline`** (chọn Deadline mới lớn hơn Deadline hiện tại) khi Quiz vẫn đang còn hạn (`Current Time <= Old Deadline`). Việc gia hạn Deadline chỉ áp dụng cho các học sinh chưa làm hoặc đang làm bị giới hạn bởi Deadline cũ (nhưng tổng thời gian làm của Attempt đang mở vẫn không vượt quá `Start Time + Time Limit`), tuyệt đối không mở lại các Attempt đã `SUBMITTED`. |

### **7.5. AS — Assignment Management**

| ID | Điều kiện và kích hoạt | Hành vi, quy tắc và kết quả bắt buộc |
| :--- | :--- | :--- |
| **AS-01** | Teacher tạo Assignment trong lớp sở hữu (Chốt U-10) | Một Assignment thuộc một lớp và có 2 trạng thái: `DRAFT` và `PUBLISHED`. Khi lưu `DRAFT`, chỉ bắt buộc có `Title`. Khi chuyển sang `PUBLISHED` (Giao bài), bắt buộc phải có đủ: `Title`, `Instructions` (yêu cầu đề bài) và `Deadline` hợp lệ trong tương lai. File đính kèm đề bài (`Attachment`) là tùy chọn, nếu có phải thuộc định dạng `.pdf` hoặc `.docx` và dung lượng $\le 10\text{ MB}$. |
| **AS-02** | Teacher giao Assignment (`Publish`) | Sau khi giao, Student thuộc lớp nhìn thấy Assignment gồm: `Title`, `Instructions`, `Deadline`, nút tải file đề (nếu có) và trạng thái nộp bài hiện tại của bản thân. Tuyệt đối không lộ thông tin hoặc file bài nộp của học sinh khác. |
| **AS-03** | Student nộp bài lần đầu | Kiểm tra Student thuộc lớp, bài đang `PUBLISHED` và Server nhận đủ đúng 1 file `.pdf` hoặc `.docx` không quá 10 MB vào hoặc trước `Deadline`. Nếu file hợp lệ và lưu thành công, tạo `Submission` và ghi `Submitted At` bằng thời điểm Server nhận đủ file, kể cả khi bước lưu hoàn tất sau hạn. |
| **AS-04** | Student nộp file thay thế | Giao diện cảnh báo file mới sẽ ghi đè file cũ. Áp dụng cùng mốc nhận đủ file và điều kiện hợp lệ như `AS-03`. Khi lưu thành công, cập nhật file hiện hành và `Submitted At` theo lần nhận mới. Nếu file đến trễ, không hợp lệ hoặc lưu thất bại, giữ nguyên file và `Submitted At` cũ. |
| **AS-05** | Kiểm soát sau hạn nộp (Deadline) | Từ chối (`400`, `DEADLINE_EXCEEDED`) nếu Server nhận đủ file sau `Deadline`, kể cả khi Student bắt đầu tải lên trước hạn. Sau hạn, các yêu cầu đến đúng hạn vẫn được xử lý theo `AS-03/04`. Khi không còn yêu cầu đúng hạn đang xử lý, Student thuộc diện phải làm nhưng không có `Submission` mang trạng thái `Missing` và điểm hiển thị `—`. |
| **AS-06** | Teacher xem danh sách và tải bài nộp của lớp | Teacher sở hữu lớp xem được danh sách toàn bộ học sinh thuộc diện phải nộp bài, trạng thái tương ứng, thời điểm nộp (`Submitted At`) và tải về file bài làm của những học sinh đã nộp. |
| **AS-07** | Teacher chấm điểm bài nộp (Chốt U-06 & P-04) | Teacher chỉ được chấm bài đã có `Submission` sau `Deadline` và sau khi mọi yêu cầu nộp/thay file đúng hạn của Student đó đã xử lý xong. Backend kiểm tra file đang được chấm vẫn là file hiện hành tại thời điểm ghi điểm. Nếu yêu cầu nộp/thay file còn đang xử lý hoặc file hiện hành đã đổi kể từ lúc mở màn hình chấm, trả `409` và yêu cầu tải lại bài nộp. Điểm nhập từ `0` đến `10`, tối đa **2 chữ số thập phân**. Điểm có nhiều hơn 2 chữ số thập phân trả `400`. `Feedback` là tùy chọn. Khi chấm xong, Student thấy trạng thái `Graded`, điểm và lời phê. |
| **AS-08** | Teacher sửa điểm và nhận xét đã chấm | Sau khi đã chấm, Teacher có thể cập nhật điểm và nhận xét bất cứ lúc nào. Điểm sửa tuân theo quy tắc nhập điểm của `AS-07`, bao gồm điểm `0`. Kết quả mới ghi đè kết quả hiện hành và cập nhật bảng thống kê. |
| **AS-09** | Teacher sửa thông tin Assignment (Chốt U-07) | **Trường hợp 1 — Chưa có bất kỳ học sinh nào nộp bài (0 Submission):** Teacher được phép sửa toàn bộ thông tin (`Title`, `Instructions`, thay/xóa file đề, thay đổi `Deadline` miễn là Deadline mới vẫn ở tương lai). <br>**Trường hợp 2 — Đã có ít nhất 1 bài nộp ($\ge 1$ Submission):** Khóa hoàn toàn việc sửa `Instructions` và thay/xóa file đề (chỉ cho phép sửa lỗi chính tả ở `Title`). Về `Deadline`: không được phép rút ngắn hạn nộp đã công bố; chỉ được phép **gia hạn (kéo dài) `Deadline`** nếu Assignment đó **chưa có bất kỳ bài nộp nào được chấm điểm (0 Graded)**. Khi đã có ít nhất 1 bài được chấm điểm, khóa hoàn toàn việc thay đổi Deadline. |
| **AS-10** | Teacher xác nhận xóa Assignment | Chỉ cho phép xóa Assignment khi **chưa có bất kỳ học sinh nào nộp bài (0 Submission)**. Nếu đã có từ 1 bài nộp trở lên (dù chưa chấm), hệ thống từ chối xóa (`409 Conflict`). |

### **7.6. LP — Learning Progress Tracking**

| ID | Điều kiện và kích hoạt | Hành vi, quy tắc và kết quả bắt buộc |
| :--- | :--- | :--- |
| **LP-01** | Teacher chọn xem tiến độ của một Quiz cụ thể | Hiển thị học sinh thuộc diện phải làm (`Joined At <= Deadline`), trạng thái và điểm từng em. Các trạng thái gồm `Not Started`, `In Progress`, `Submitted`, `Expired` theo mục 8.2. Attempt đang chờ tự thu vẫn thuộc `In Progress` cho đến khi chốt thành `Submitted`. |
| **LP-02** | Teacher chọn xem tiến độ của một Assignment cụ thể | Hiển thị học sinh thuộc diện phải làm (`Joined At <= Deadline`), trạng thái, thời điểm nộp, điểm và nhận xét. Các trạng thái gồm `Not Submitted`, `Submitted`, `Graded`, `Missing` theo mục 8.3. |
| **LP-03** | Teacher xem thẻ tổng hợp thống kê của bài đang chọn (Chốt U-09) | **Cần hoàn thành:** số học sinh thuộc lớp có `Joined At <= Deadline`. **Đã hoàn thành:** với Quiz, số học sinh có Attempt `SUBMITTED`; với Assignment, số học sinh đã có `Submission` (`Submitted` + `Graded`) và hiển thị thêm *Đã chấm: X / Đã nộp: Y*. **Chưa hoàn thành:** số cần hoàn thành trừ số đã hoàn thành. Một lượt nộp đầu tiên đang xử lý chỉ được tính đã hoàn thành khi lưu thành công. Hiển thị thêm điểm trung bình (`Average`), cao nhất (`Max`) và thấp nhất (`Min`). |
| **LP-04** | Quy tắc tính toán các chỉ số thống kê điểm | Các chỉ số `Average`, `Max`, `Min` **chỉ tính trên tập hợp các bài đã có điểm số thực tế** (`Submitted` đối với Quiz; `Graded` đối với Assignment). Tuyệt đối không đưa các bài chưa nộp (`Not Started`, `Expired`, `Not Submitted`, `Missing`) hoặc đã nộp nhưng chưa chấm (`Submitted` của Assignment) vào mẫu số tính trung bình. Điểm `0` đã chấm vẫn được tính bình thường vào thống kê. Nếu một bài chưa có bất kỳ học sinh nào có điểm, cả 3 chỉ số `Average`, `Max`, `Min` đều hiển thị `"—"`. Kết quả điểm trung bình làm tròn đến 2 chữ số thập phân. |

---

## **8. Dữ liệu, kiến trúc lưu trữ và vòng đời**

### **8.1. Mô hình thực thể nghiệp vụ và cấu trúc lưu trữ (PostgreSQL)**

Bảng dưới đây chuẩn hóa mô hình dữ liệu để đội ngũ Full-stack (M3–M6) thiết kế Database Schema đồng nhất:

| Entity (Bảng) | Các trường thuộc tính cốt lõi | Ràng buộc toàn vẹn & Ghi chú kỹ thuật |
| :--- | :--- | :--- |
| **User** | `id`, `username`, `password_hash`, `display_name`, `role`, `token_version` (int, default 1), `created_at` | `UNIQUE(username)`. Lưu `username` chữ thường. Không bao giờ trả `password_hash` qua API. |
| **Class** | `id`, `name`, `description`, `join_code`, `teacher_id`, `created_at` | `UNIQUE(join_code)`. `FK(teacher_id)` tham chiếu `User`. Chỉ xóa khi thỏa mãn `CL-05`. |
| **ClassMember** | `id`, `class_id`, `student_id`, `joined_at` | `UNIQUE(class_id, student_id)`. Lưu `joined_at` (UTC) để xét điều kiện `CL-06` và `LP`. |
| **Document** | `id`, `class_id`, `title`, `description`, `original_file_name`, `stored_file_path`, `content_type`, `file_size`, `created_at`, `updated_at` | Mỗi bản ghi gắn với 1 file hiện hành trên ổ đĩa (`stored_file_path` dùng UUID). |
| **Quiz** | `id`, `class_id`, `title`, `description`, `status` (`DRAFT`/`PUBLISHED`), `deadline`, `time_limit` (phút), `shuffle_questions`, `shuffle_options`, `created_at` | Khóa sửa cấu trúc/câu hỏi và khóa xóa ngay khi tồn tại ít nhất 1 bản ghi trong `QuizAttempt`. |
| **Question** | `id`, `quiz_id`, `content`, `order_index` | Thuộc một Quiz; trọng số điểm mọi câu bằng nhau. |
| **QuestionOption** | `id`, `question_id`, `content`, `is_correct` | Mỗi `Question` khi Publish phải có đúng 4 bản ghi `QuestionOption` và đúng 1 bản ghi có `is_correct = true`. |
| **QuizAttempt** | `id`, `quiz_id`, `student_id`, `start_time`, `effective_end_time`, `submit_time`, `status` (`IN_PROGRESS`/`SUBMITTED`), `score`, `presentation_order` (`JSONB`) | `UNIQUE(quiz_id, student_id)`. Cột `presentation_order` lưu chuỗi JSON cố định thứ tự câu hỏi và lựa chọn của riêng Attempt đó: `[{"questionId": 12, "optionIds": [48, 45, 47, 46]}, ...]`. |
| **QuizAnswer** | `id`, `attempt_id`, `question_id`, `selected_option_id`, `updated_at` | `UNIQUE(attempt_id, question_id)`. `question_id` phải thuộc đề của Attempt và `selected_option_id` phải thuộc câu đó. Autosave cập nhật khi Attempt còn mở. Khi nộp thủ công, bộ đáp án được gửi theo `QZ-08` thay thế bộ đáp án autosave trong cùng giao dịch chốt bài. |
| **Assignment** | `id`, `class_id`, `title`, `instructions`, `status` (`DRAFT`/`PUBLISHED`), `deadline`, `attachment_original_name`, `attachment_stored_path`, `attachment_size`, `created_at` | Các trường `attachment_*` có thể `NULL` nếu giáo viên không đính kèm file đề. Khóa sửa đề khi có `Submission`. |
| **Submission** | `id`, `assignment_id`, `student_id`, `original_file_name`, `stored_file_path`, `content_type`, `file_size`, `submitted_at`, `score` (nullable), `feedback` (nullable), `graded_at` (nullable) | `UNIQUE(assignment_id, student_id)`. Gộp thông tin chấm điểm (`score`, `feedback`, `graded_at`) trực tiếp vào `Submission` vì mỗi bài nộp chỉ có tối đa 1 kết quả chấm hiện hành (`1-1`). Khi chưa chấm thì `score = NULL`. |

### **8.2. Máy trạng thái (State Machine) của Quiz**

1. **Trạng thái của bản thân bài Quiz:** `DRAFT` $\longrightarrow$ `PUBLISHED`. (Một khi đã chuyển sang `PUBLISHED` thì không quay lại `DRAFT`).  
2. **Trạng thái của một Học sinh đối với Quiz đã `PUBLISHED`:**

| Trạng thái hiển thị | Điều kiện xác định logic |
| :--- | :--- |
| **Not Started** | Học sinh thuộc diện phải làm (`joined_at <= deadline`), chưa có bản ghi `QuizAttempt`, và `Current Time <= Deadline`. |
| **In Progress** | Có `QuizAttempt` với `status = IN_PROGRESS`. Sau `Effective End Time`, giao diện hiển thị đang thu bài cho đến khi có kết quả. |
| **Submitted** | Có `QuizAttempt` với `status = SUBMITTED` do nộp thủ công (`QZ-08`) hoặc tự thu sau ân hạn (`QZ-07`). Luôn có điểm từ `0` đến `10`. |
| **Expired** | Học sinh thuộc diện phải làm, chưa có bản ghi `QuizAttempt`, và `Current Time > Deadline`. |

### **8.3. Máy trạng thái của Assignment**

1. **Trạng thái của bản thân Assignment:** `DRAFT` $\longrightarrow$ `PUBLISHED`.  
2. **Trạng thái của một Học sinh đối với Assignment đã `PUBLISHED`:**

| Trạng thái hiển thị | Điều kiện xác định logic |
| :--- | :--- |
| **Not Submitted** | Học sinh thuộc diện phải làm (`joined_at <= deadline`), chưa có bản ghi `Submission`, và `Current Time <= Deadline`. |
| **Submitted** | Đã có bản ghi `Submission` hợp lệ và chưa được chấm điểm (`score IS NULL`). |
| **Graded** | Đã có bản ghi `Submission` và đã có điểm số (`score IS NOT NULL`). |
| **Missing** | Học sinh thuộc diện phải làm, chưa có `Submission`, `Current Time > Deadline` và không còn yêu cầu nộp đúng hạn của học sinh này đang xử lý. Trong lúc chờ xử lý, giao diện hiển thị thông báo đang xử lý bài nộp. |

### **8.4. Vòng đời dữ liệu và cơ chế dọn dẹp file**

* **Tài khoản (`User`):** Không có chức năng xóa tài khoản trong MVP.  
* **Lớp học (`Class`):** Chỉ cho phép xóa cứng (Hard delete) khi không còn bất kỳ bản ghi phụ thuộc nào theo `CL-05`.  
* **Thành viên lớp (`ClassMember`):** Xóa cứng bản ghi khỏi bảng `ClassMember` khi rời lớp hoặc bị giáo viên xóa theo điều kiện `CL-04`.  
* **Tài liệu (`Document`):** Khi xóa tài liệu hoặc thay file mới, Backend thực hiện xóa file vật lý cũ trên ổ đĩa ngay sau khi Transaction Database thành công.  
* **Quiz & Assignment:** Chỉ cho phép xóa cứng khi chưa có học sinh nào bắt đầu làm (Quiz) hoặc nộp bài (Assignment). Khi xóa một Assignment có đính kèm file đề, phải xóa luôn file đề vật lý trên ổ đĩa.

---

## **9. Giao diện và tương tác**

### **9.1. Danh sách màn hình chuẩn (9 nhóm màn hình)**

| Nhóm màn hình | Các thành phần và chức năng tương tác chính |
| :--- | :--- |
| **0. Welcome (Public)** | Trang giới thiệu tại `/` (Chốt FE-D-03): Navbar, Hero, lời chứng thực của giáo viên và học sinh (nội dung mẫu, Chốt FE-D-08), giới thiệu tính năng (chuyển đổi từng mục kèm video/mô phỏng), lợi ích nổi bật, các tình huống sử dụng, câu hỏi thường gặp (FAQ) và Footer. Nút **Sign in** tới `/login`, nút **Get started** tới `/register`. Chỉ nêu tính năng LearnClass có thật (Chốt FE-D-04). Chi tiết: `docs/ui-spec.md` §6.1. |
| **1. Public (Xác thực)** | Màn hình Đăng nhập và Đăng ký tài khoản (chọn Role `Teacher`/`Student`), chuyển đổi qua lại. |
| **2. Hồ sơ cá nhân** | Xem `Username`, `Role`; form cập nhật `Display Name`; form Đổi mật khẩu. |
| **3. Quản lý lớp (Teacher)** | Danh sách các lớp sở hữu, nút Tạo lớp mới (Modal). Trang chi tiết lớp hiển thị mã `Join Code` (có nút Copy), thông tin lớp và tab Quản lý danh sách học sinh (kèm nút Xóa thành viên). |
| **4. Lớp học (Student)** | Danh sách các lớp đã tham gia, nút Nhập mã `Join Code` để vào lớp. Trang chi tiết lớp hiển thị thông tin lớp, các tab hoạt động (Tài liệu, Quiz, Assignment) và nút Rời lớp. |
| **5. Tài liệu (Chung)** | Danh sách tài liệu trong lớp kèm nút Tải xuống. Nếu là Teacher sở hữu lớp sẽ có thêm nút Đăng tài liệu mới, Sửa/Thay file và Xóa tài liệu. |
| **6. Quiz (Teacher)** | Danh sách Quiz trong lớp (phân biệt nhãn `Draft` / `Published`), màn hình Soạn thảo câu hỏi & cấu hình Quiz, nút Giao bài (`Publish`), nút Gia hạn Deadline và xem Kết quả. |
| **7. Quiz (Student)** | Danh sách Quiz đã giao và thuộc diện làm theo `CL-06`, kèm trạng thái cá nhân. Màn hình Làm bài có đồng hồ đếm ngược, câu hỏi, chỉ báo autosave và nút Nộp bài. Màn hình Kết quả hiển thị điểm và mở chi tiết theo `QZ-10`. |
| **8. Assignment (Teacher)** | Danh sách Assignment trong lớp, form Tạo/Sửa/Giao bài. Màn hình Danh sách bài nộp của học sinh kèm nút Tải file bài làm và khung Nhập điểm (0–10) + Nhận xét (mở khóa chấm sau Deadline). |
| **9. Assignment (Student)** | Danh sách và chi tiết Assignment (Yêu cầu, Deadline, nút tải file đề). Khu vực tải file bài làm lên (Nộp bài / Thay thế file khi còn hạn) và khung xem Điểm số + Nhận xét của giáo viên. |
| **10. Tiến độ (Teacher)** | Màn hình trong phạm vi một lớp học: Bộ chọn (Dropdown/List) để chọn một Quiz hoặc Assignment cụ thể $\rightarrow$ Hiển thị các thẻ thống kê (`Cần hoàn thành`, `Đã hoàn thành`, `Chưa hoàn thành`, `Điểm TB`, `Cao nhất`, `Thấp nhất`) và bảng chi tiết từng học sinh. |

*(Lưu ý điều hướng - Chốt U-18):* Sau khi đăng nhập, trang chủ là **Danh sách lớp học**. Người dùng bấm vào một lớp cụ thể để truy cập vào không gian làm việc của lớp đó (gồm 4 tab ngang: **Tài liệu | Quiz | Assignment | Thành viên / Tiến độ**). Thiết kế này giúp định hình ngữ cảnh lớp học cực kỳ rõ ràng, tránh nhầm lẫn dữ liệu giữa các lớp.

*(Lưu ý Welcome - Chốt FE-D-03):* Truy cập `/` hiển thị trang Welcome cho mọi người dùng. Sau khi đăng nhập, trang chủ vẫn là **Danh sách lớp học** (U-18); người đã đăng nhập vẫn mở được Welcome và thấy nút **Open app** thay cho **Sign in**.

### **9.2. Các trạng thái giao diện bắt buộc (UI States)**

**E/D — Must**

* **Loading State:** Vô hiệu hóa nút bấm (`disabled`) và hiển thị biểu tượng chờ (spinner) trong lúc đang gửi form hoặc tải file để chống bấm đúp.  
* **Empty State:** Hiển thị thông báo thân thiện khi lớp chưa có học sinh, chưa có tài liệu, chưa có bài tập hoặc chưa có dữ liệu thống kê điểm.  
* **Validation Error State:** Hiển thị thông báo lỗi màu đỏ kèm biểu tượng cảnh báo ngay bên dưới trường nhập liệu bị sai.  
* **Permission / Session Error State:** Nếu API trả về `401` (hết hạn phiên/đăng xuất), tự động xóa dữ liệu lưu cục bộ và chuyển hướng về trang Đăng nhập. Nếu trả về `403`, hiển thị thông báo không có quyền truy cập.  
* **Conflict State (`409`):** Khi thao tác thất bại do dữ liệu trên server vừa thay đổi (ví dụ: Teacher bấm xóa Quiz đúng lúc vừa có học sinh bấm bắt đầu làm), hiển thị thông báo giải thích rõ nguyên nhân và tự động làm mới (refresh) lại dữ liệu trên màn hình.

### **9.3. Chuẩn tương tác màn hình Làm bài Quiz**

* Hiển thị rõ bộ đếm thời gian còn lại tính từ `Effective End Time` do Server trả về.  
* Hiển thị chỉ báo trạng thái lưu đáp án ở góc màn hình: *"Đang lưu..."* $\rightarrow$ *"Đã lưu tất cả thay đổi"* (chỉ báo *"Đã lưu"* khi API Backend trả về `200 OK`).  
* Khi bấm **Nộp bài**, nếu còn câu trống, hộp thoại cảnh báo: *"Bạn còn X câu chưa trả lời. Các câu bỏ trống sẽ bị tính 0 điểm. Bạn có chắc chắn muốn nộp bài?"* Khi Student xác nhận, giao diện gửi toàn bộ đáp án đang hiển thị ngay, kể cả khi autosave vẫn đang chờ phản hồi.
* Khi đồng hồ về `00:00`, giao diện khóa chọn đáp án và xác nhận nộp thủ công, hiển thị *"Đã hết thời gian làm bài, hệ thống đang thu bài..."* và kiểm tra trạng thái cho đến khi Backend trả kết quả. Yêu cầu đã gửi được Backend xử lý theo ân hạn tại mục 5.2.
* Trên màn hình Kết quả Quiz (`QuizResultView`), hiển thị nhãn **`Time taken`** (thời gian làm bài tính từ `startTime` đến `submitTime` do Server trả về: `Xs` khi dưới 1 phút, `Xm Ys` khi từ 1 phút trở lên, và `—` nếu thiếu mốc thời gian hoặc lượt làm chưa nộp) cho cả Student (thẻ kết quả) và Teacher (cột `Time taken` trên bảng Attempt và thẻ chi tiết lượt làm).

### **9.4. Chuẩn tương tác màn hình Assignment**

* Tại màn hình nộp bài của Student, ghi chú rõ dưới khung chọn file: *"Hỗ trợ định dạng PDF, DOCX. Dung lượng tối đa 10 MB."*  
* Khi Student đã có bài nộp và bấm chọn file mới để thay thế (khi còn hạn), hiển thị cảnh báo rõ: *"File mới sẽ thay thế hoàn toàn file đã nộp trước đó. Hệ thống không lưu lại lịch sử các file cũ."*  
* Tại màn hình chấm bài của Teacher, khóa ô nhập điểm đến khi qua Deadline và yêu cầu nộp/thay file đúng hạn của học sinh đã xử lý xong. Nếu nhận `409` do file đang được xử lý hoặc đã thay đổi, hiển thị lý do và tải lại thông tin bài nộp theo `AS-07`.

### **9.5. Hỗ trợ trình duyệt và khả năng truy cập cơ bản (Chốt U-15 & P-07)**

* Giao diện thiết kế tối ưu cho màn hình máy tính (Desktop/Laptop từ `1280x720` trở lên) và hiển thị tương thích không vỡ khung trên máy tính bảng/màn hình nhỏ (`Responsive` cơ bản từ `768px`).  
* Hỗ trợ các trình duyệt hiện đại: Google Chrome, Microsoft Edge, Mozilla Firefox (2 phiên bản mới nhất).  
* Mọi trường nhập liệu trong form phải có nhãn `<label>` rõ ràng; các trạng thái bài làm (`Submitted`, `Missing`, `Graded`, `Expired`) phải hiển thị bằng cả **chữ (Text Badge)** kết hợp màu sắc, không chỉ dùng mỗi màu sắc đơn thuần.

### **9.6. Quyết định giao diện (`FE-D`)**

Danh sách đầy đủ, trạng thái và nguồn của mọi mã `FE-D` nằm ở [docs/ui-spec.md §2](docs/ui-spec.md#2-quyết-định-chốt); đặc tả Wireframes, Design System, Component Contract, Technical State Matrix và Kiểm thử chống Drift nằm ở [docs/frontend/README.md](docs/frontend/README.md). Mục này chỉ nêu các điểm chính.

* **Mock data (`FE-D-01`) — hết hiệu lực từ Sprint 1–3:** mọi trang đã gọi Backend thật nên không còn lớp mock. Nội dung gốc giữ để truy vết: Giai đoạn prototype giao diện chạy hoàn toàn bằng dữ liệu mock thông qua `src/services`, không gọi HTTP thật. Mock phải thực thi các quy tắc nghiệp vụ trong tài liệu này (ví dụ `409` khi xóa lớp còn dữ liệu).
* **Ngôn ngữ (`FE-D-02`):** Giao diện chỉ có tiếng Anh, không có công tắc ngôn ngữ. Các câu cố định tiếng Việt ở mục 9.3 và 9.4 hiển thị bằng bản tiếng Anh tại `docs/ui-spec.md` §6.4. Tài liệu `.md` của dự án giữ tiếng Việt.  
* **Nội dung Welcome (`FE-D-04`):** Chỉ nêu tính năng có thật. Không nhắc AI, email, thanh toán, ứng dụng di động, tích hợp LMS ngoài, tuân thủ GDPR hay mã hóa; không có logo khách hàng, quyền riêng tư, bảng giá, liên hệ (theo mục 3.3).  
* **Không icon (`FE-D-05`):** Không dùng thư viện icon, emoji hay ký tự biểu tượng. Mọi vị trí cần icon dùng ô ảnh (`AssetImage`) trỏ tới đường dẫn cố định để nhóm bổ sung ảnh sau; danh sách tại `docs/ui-assets.md`. Hình trang trí của animation (nét gạch chân, khung vẽ bằng SVG) và spinner CSS thuần không tính là icon.  
* **Công nghệ và chuyển động (`FE-D-06`):** Không thêm dependency vào `frontend/package.json`. Animation dùng CSS và `IntersectionObserver`; tôn trọng `prefers-reduced-motion`.  
* **Truy cập demo (`FE-D-07`) — hết hiệu lực:** đăng nhập dùng tài khoản thật nên đã gỡ nút demo khỏi `/login` (`SUP-17`). Nội dung gốc: Màn hình Đăng nhập có hai nút **Demo as Teacher** và **Demo as Student** để vào thẳng từng vai trò khi review prototype.
* **Lời chứng thực mẫu (`FE-D-08`):** Welcome có khối **Trusted by teachers and students** gồm 24 lời chứng thực của nhân vật **hư cấu** (nội dung mẫu tại `docs/ui-sample-content.md`), chạy hai hàng ngược chiều rất chậm, kèm 24 ảnh avatar tròn 44×44 (`avatar-testimonial-01..24`, tự fallback sang vòng tròn chữ cái đầu khi lỗi tải ảnh). Tên viết không dấu, không nêu trường học hay doanh nghiệp có thật. Phải thay bằng nội dung thật hoặc gỡ khối trước khi công khai.  
* **Bám mockup, giữ bảng màu (`FE-D-09`):** Các màn hình có ảnh trong `docs/mockups/` bám theo bố cục của ảnh, nhưng **giữ nguyên bảng màu hiện tại** trong `src/styles/tokens.css`; không dùng màu tím của ảnh. Mockup chỉ là tham chiếu bố cục; chỗ nào mâu thuẫn Spec thì theo Spec (bảng đối chiếu ở `docs/ui-spec.md` §6.7).  
* **Welcome v2 (`FE-D-26` đến `FE-D-35`), hiệu ứng con trỏ (`FE-D-22`) và linh vật (`FE-D-25`, `FE-D-36`):** là yêu cầu chính thức từ 29/12/2026 (cập nhật v2.3 ngày 30/12/2026). Welcome sử dụng 6 video thực tế (`media-intro` 1080p 60fps và 5 video `TutorialRows` 1280×800) với trình phát tối giản (`MediaSlot`: bỏ controls mặc định, thanh tua cam khi hover, bấm giữa để tạm dừng/phát), `IntroVideo` phát ngay khi lộ diện, 5 figure động HTML/CSS khớp giao diện LearnClass thật. Linh vật trên Welcome ẩn ở Hero & IntroVideo và bò từ mép phải vào khi cuộn tới `#testimonials` (bò ra khi cuộn ngược lên); trong ứng dụng chỉ hiện khi nằm trong sidebar (`PM-06`), không che nút. Cả ba tôn trọng `prefers-reduced-motion`. Đặc tả: `docs/ui-spec.md` §4.7, §4.8, §6.1.

---

## **10. Yêu cầu phi chức năng và chuẩn giao tiếp API**

### **10.1. Danh mục Yêu cầu phi chức năng (NFR)**

| ID | Phân loại | Nội dung yêu cầu | Cách kiểm chứng / Nghiệm thu |
| :--- | :--- | :--- | :--- |
| **NFR-01** | E, Must | Mật khẩu phải được băm bằng `BCrypt`, tuyệt đối không lưu văn bản thuần (plain text) hoặc trả về qua API. | Kiểm tra bảng `users` trong PostgreSQL và kiểm tra JSON response của các API User. |
| **NFR-02** | E, Must | Kiểm tra xác thực (JWT + `tokenVersion`) và phân quyền ở tầng Backend cho mọi API chức năng và API tải file. | Dùng Postman/Curl gọi trực tiếp API bằng token của Role khác hoặc học sinh ngoài lớp $\rightarrow$ Phải nhận `403`. |
| **NFR-03** | E/D, Must | Kiểm tra định dạng file (`.pdf`, `.docx`, `.txt`) và giới hạn dung lượng $\le 10\text{ MB}$ tại Backend. | Thử tải lên file `.exe`, `.png` hoặc file nặng $12\text{ MB}$ $\rightarrow$ Backend từ chối (`400`/`413`). |
| **NFR-04** | E, Must | Chống trùng lặp dữ liệu khi gửi request đồng thời; đảm bảo tính điểm Quiz chính xác khi bật trộn đề. | Gửi 2 request bắt đầu Quiz cùng lúc $\rightarrow$ Chỉ tạo 1 Attempt. Kiểm tra chấm điểm theo `optionId`. |
| **NFR-05** | E, Must | Bảo toàn nguyên vẹn file hiện hành và dữ liệu cũ nếu quá trình tải file thay thế gặp lỗi. | Giả lập lỗi khi đang thay file B đè lên file A $\rightarrow$ File A vẫn tồn tại và tải về bình thường. |
| **NFR-06** | E, Must | Dữ liệu đã lưu được bảo toàn bền vững trong PostgreSQL sau khi tải lại trang hoặc khởi động lại ứng dụng. | Thực hiện thao tác, nhấn F5 trình duyệt và kiểm tra dữ liệu hiển thị. |
| **NFR-07** | E, Must | Mọi kiểm tra thời gian và hạn nộp đều dùng thời gian hệ thống trên Server (UTC). | Chỉnh lùi đồng hồ máy tính cá nhân về quá khứ rồi bấm nộp bài đã quá hạn $\rightarrow$ Hệ thống vẫn từ chối. |
| **NFR-08** | E, Must | Điểm số, trạng thái và các chỉ số thống kê phải nhất quán tuyệt đối; phân biệt rõ chưa có điểm (`"—"`) và điểm `0`. | Đối chiếu số liệu giữa màn hình chi tiết bài nộp và màn hình Tiến độ sau khi chấm điểm `0` và điểm `8`. |
| **NFR-09** | E, Must | Giao diện tách biệt rõ luồng Teacher/Student; thông báo lỗi cụ thể; có hộp thoại xác nhận trước khi xóa/nộp bài. | Kiểm thử giao diện (UI QA) theo danh sách kiểm tra từng màn hình. |
| **NFR-10** | A, Must | **Hiệu năng cơ bản (Chốt U-16):** Hệ thống đáp ứng tối thiểu 50 người dùng thao tác đồng thời (quy mô 1–2 lớp học làm bài cùng lúc); thời gian phản hồi API thông thường $< 1.5\text{ giây}$ và tải file 10MB $< 5\text{ giây}$ trong mạng nội bộ/tiêu chuẩn. | Kiểm thử tải cơ bản và đo thời gian phản hồi trên công cụ Developer Tools (Network). |

**Giới hạn triển khai (chốt 29/12/2026, `KT-013`): chỉ chạy một tiến trình Backend cho mỗi database.** Hệ thống theo dõi các yêu cầu lưu/nộp Quiz và nộp file đang xử lý trong bộ nhớ của một JVM (`QuizAttemptInFlightTracker`, `SubmissionProcessingRegistry`). Nếu chạy từ hai Backend trên cùng database, tiến trình này không thấy yêu cầu của tiến trình kia, nên một bài đến đúng hạn có thể bị tự thu, bị mở kết quả hoặc cho chấm sớm (trái `QZ-07`, `QZ-10`, `AS-07`). Muốn chạy nhiều Backend phải chuyển trạng thái này sang nơi dùng chung trước.

### **10.2. Chuẩn giao tiếp API (Standard API Contract)**

Để 4 thành viên Full-stack (M3–M6) và Frontend (M2) tích hợp nhanh chóng mà không xảy ra lệch chuẩn, toàn bộ REST API tuân thủ quy ước sau:

* **Định dạng dữ liệu:** `application/json` (trừ API upload file dùng `multipart/form-data` và API download file dùng `application/octet-stream`).  
* **Cấu trúc JSON phản hồi lỗi thống nhất:**
  ```json
  {
    "timestamp": "2026-11-09T11:45:00Z",
    "status": 400,
    "errorCode": "VALIDATION_ERROR",
    "message": "Dữ liệu đầu vào không hợp lệ",
    "fieldErrors": {
      "title": "Tiêu đề không được để trống",
      "timeLimit": "Thời gian làm bài phải từ 1 đến 180 phút"
    }
  }
  ```
* **Quy ước mã trạng thái HTTP (HTTP Status Codes):**
  * `200 OK` / `201 Created`: Thao tác thành công.
  * `400 Bad Request`: Lỗi kiểm tra dữ liệu đầu vào (Validation), sai định dạng file, hoặc nộp bài sau khi đã quá hạn (`DEADLINE_EXCEEDED`).
  * `401 Unauthorized`: Chưa đăng nhập, JWT hết hạn, hoặc JWT đã bị vô hiệu hóa do đăng xuất/đổi mật khẩu (`tokenVersion` không khớp).
  * `403 Forbidden`: Đã đăng nhập nhưng sai vai trò (`Role`) hoặc không phải là chủ sở hữu lớp / thành viên của lớp đó.
  * `404 Not Found`: Không tìm thấy tài nguyên (sai ID hoặc mã `Join Code` không tồn tại).
  * `409 Conflict`: Vi phạm quy tắc khóa trạng thái hoặc ràng buộc nghiệp vụ (ví dụ: xóa lớp khi vẫn còn học sinh, sửa câu hỏi Quiz khi đã có người làm, xóa thành viên đã làm bài).
  * `413 Payload Too Large`: File tải lên vượt quá giới hạn **10 MB**.

---

## **11. Ngoại lệ và tình huống đồng thời (Edge Cases & Concurrency)**

| Tình huống thực tế | Hành vi xử lý bắt buộc tại hệ thống |
| :--- | :--- |
| **1. Hai yêu cầu tham gia cùng một lớp gửi lên đồng thời** | Ràng buộc `UNIQUE(class_id, student_id)` trong Database chặn bản ghi thứ hai; chỉ tạo đúng 1 Membership. |
| **2. Học sinh mở 2 tab trình duyệt bấm "Bắt đầu Quiz" cùng lúc** | Ràng buộc `UNIQUE(quiz_id, student_id)` kết hợp khóa giao dịch (Transaction Lock) đảm bảo chỉ sinh ra 1 `QuizAttempt` duy nhất; tab thứ hai nhận về đúng Attempt vừa tạo ở tab đầu. |
| **3. Teacher bấm lưu sửa câu hỏi Quiz đúng lúc Student đầu tiên bấm bắt đầu** | Xử lý tuần tự trong Transaction: nếu yêu cầu bắt đầu của Student vào trước, Quiz lập tức bị khóa và yêu cầu sửa của Teacher bị từ chối với mã `409 Conflict`. |
| **4. Teacher bấm xóa Assignment đúng lúc Student bấm nộp bài đầu tiên** | Trước khi thực thi lệnh xóa Assignment, Backend kiểm tra lại `COUNT(Submission) == 0` trong cùng Transaction. Nếu vừa có bài nộp, hủy lệnh xóa và trả về `409 Conflict`. |
| **5. Teacher xóa thành viên đúng lúc Student đó bắt đầu làm Quiz / nộp bài** | Kiểm tra lại điều kiện `CL-04` trong Transaction trước khi xóa; nếu phát hiện vừa phát sinh Attempt hoặc Submission thì từ chối xóa thành viên (`409`). |
| **6. Học sinh chọn đáp án hoặc bấm nộp Quiz sát nút hết giờ** | Backend xét thời điểm nhận yêu cầu theo `Effective End Time + 5 giây`. Yêu cầu đến đúng hạn được xử lý trước khi tự thu. Khi nhiều tab autosave cùng một câu, dùng giá trị ghi thành công sau cùng trên Server. Nộp thủ công thành công chốt toàn bộ đáp án từ tab đã xác nhận, các yêu cầu đến sau khi chốt không sửa được bài. |
| **7. Rớt mạng ngay sau khi bấm nộp Quiz** | Khi kết nối lại, Frontend lấy trạng thái Attempt từ Server. Nếu đã `SUBMITTED`, hiển thị kết quả. Nếu còn giờ, khôi phục lượt đang làm và cho phép nộp lại. Nếu hết giờ, hiển thị đang thu bài cho đến khi có kết quả theo `QZ-07`. |
| **8. Học sinh tắt trình duyệt khi đang làm Quiz rồi hết giờ** | `@Scheduled` chạy mỗi phút và chỉ tự thu sau `Effective End Time + 5 giây` theo `QZ-07`. API đọc Attempt cũng áp dụng cùng điều kiện. Hai đường xử lý đều chỉ được chốt mỗi Attempt một lần. |
| **9. Nộp Assignment sát hạn hoặc đứt mạng giữa chừng** | Nếu Server nhận đủ file đúng hạn nhưng chưa lưu xong khi qua Deadline, yêu cầu tiếp tục xử lý và việc chấm bài của học sinh đó phải chờ theo `AS-07`. Nếu upload bị gián đoạn hoặc nhận đủ file sau hạn, giữ nguyên file hiện hành và `Submitted At` cũ. |
| **10. Phiên đăng nhập (JWT) hết hạn đúng lúc bấm tải file lên** | Backend từ chối yêu cầu với mã `401 Unauthorized`, không lưu file; Frontend thông báo phiên hết hạn và yêu cầu đăng nhập lại. |
| **11. Học sinh sửa ID trên URL/API để tải bài nộp của bạn cùng lớp** | API tải bài nộp (`GET /api/v1/submissions/{id}/download`) kiểm tra nếu người gọi là `STUDENT` thì `submission.student_id` bắt buộc phải bằng `currentUser.id`, nếu khác lập tức trả về `403 Forbidden`. |
| **12. Bài Quiz/Assignment chưa có bất kỳ học sinh nào có điểm** | Các chỉ số thống kê `Average`, `Max`, `Min` trả về `null` và hiển thị trên giao diện là `"—"`. |
| **13. Học sinh làm Quiz được 0 điểm hoặc bị giáo viên chấm 0 điểm** | Giá trị `0.0` được lưu vào cột `score` (khác `NULL`), hiển thị rõ số `0` trên bảng điểm và được đưa vào tính điểm trung bình, điểm thấp nhất của lớp. |
| **14. Teacher gia hạn Deadline cho một Quiz đang diễn ra** | Các học sinh đã `SUBMITTED` giữ nguyên kết quả, không được làm lại. Các học sinh chưa làm hoặc đang làm (nếu trước đó bị chặn bởi Deadline cũ sớm hơn `Start Time + Time Limit`) được cập nhật lại `Effective End Time = min(New Deadline, Start Time + Time Limit)`. |

---

## **12. Tiêu chí nghiệm thu (Acceptance Criteria)**

Toàn bộ các tiêu chí dưới đây là điều kiện bắt buộc (**Must**) để QA (M1) kiểm thử và nghiệm thu sản phẩm.

### **12.1. Authentication (AU)**

| Mã AC | Kịch bản kiểm thử (Given / When / Then) |
| :--- | :--- |
| **AC-AU-01** | **Given** dữ liệu đăng ký hợp lệ và Username chưa tồn tại; **When** gửi form đăng ký; **Then** tạo đúng 1 tài khoản với Role đã chọn, Username lưu chữ thường, mật khẩu được băm BCrypt. Nếu trùng Username (kể cả khác hoa/thường), thiếu trường hoặc mật khẩu xác nhận không khớp thì từ chối (`400`). |
| **AC-AU-02** | **Given** tài khoản đã tồn tại; **When** đăng nhập đúng Username và Password; **Then** cấp JWT hợp lệ và điều hướng đúng khu vực của Teacher hoặc Student. Sai thông tin thì từ chối (`401`). |
| **AC-AU-03** | **Given** người dùng đang đăng nhập; **When** tải lại trang (F5); **Then** phiên vẫn duy trì. **When** bấm Đăng xuất; **Then** `tokenVersion` tăng lên, mọi request dùng lại JWT cũ để gọi API riêng tư đều bị từ chối (`401`). |
| **AC-AU-04** | **Given** người dùng không có quyền đối với lớp hoặc bài nộp; **When** gọi trực tiếp API dữ liệu hoặc API tải file; **Then** nhận mã `403 Forbidden` và không nhận được dữ liệu. |
| **AC-AU-05** | **Given** người dùng đã đăng nhập; **When** sửa `Display Name` hợp lệ; **Then** lưu tên mới thành công. Mọi request cố tình sửa `Username` hoặc `Role` đều bị từ chối/bỏ qua. |
| **AC-AU-06** | **Given** người dùng nhập đúng mật khẩu hiện tại và mật khẩu mới hợp lệ; **When** xác nhận đổi mật khẩu; **Then** mật khẩu mới có hiệu lực, `tokenVersion` tăng lên làm các phiên cũ bị đăng xuất, mật khẩu cũ không còn dùng được. |

### **12.2. Class Management (CL)**

| Mã AC | Kịch bản kiểm thử (Given / When / Then) |
| :--- | :--- |
| **AC-CL-01** | **Given** tài khoản Teacher; **When** tạo lớp với `Class Name` hợp lệ; **Then** lớp được tạo thuộc quyền sở hữu của Teacher đó kèm mã `Join Code` 6 ký tự duy nhất. Student gọi API tạo lớp bị từ chối (`403`). |
| **AC-CL-02** | **Given** Teacher sở hữu lớp; **When** xem chi tiết lớp và sửa tên/mô tả; **Then** thấy danh sách học sinh kèm `Joined At` và lưu thay đổi thành công. Student trong lớp xem được thông tin lớp nhưng không xem được danh sách học sinh khác. |
| **AC-CL-03** | **Given** Student chưa thuộc lớp; **When** nhập mã `Join Code` hợp lệ (kể cả nhập chữ thường); **Then** tham gia lớp ngay lập tức và lưu `Joined At`. Gửi lặp request không tạo bản ghi thành viên thứ hai. |
| **AC-CL-04** | **Given** Student trong lớp chưa từng bắt đầu Quiz nào và chưa từng nộp Assignment nào của lớp; **When** Student bấm rời lớp hoặc Teacher bấm xóa thành viên; **Then** xóa khỏi lớp thành công. Nếu đã có ít nhất 1 Quiz Attempt hoặc 1 Submission trong lớp thì bị từ chối (`409`). |
| **AC-CL-05** | **Given** lớp học không có Student, không có Document, không có Quiz và không có Assignment; **When** Teacher xác nhận xóa lớp; **Then** lớp bị xóa. Nếu còn bất kỳ 1 phần tử nào trong 4 nhóm trên thì từ chối xóa (`409`). |
| **AC-CL-06** | **Given** Student vào lớp sau khi Quiz A đóng và Quiz B vẫn còn hạn; **When** mở danh sách Quiz; **Then** thấy và bắt đầu được B nếu vẫn còn hạn, không thấy hoặc truy cập trực tiếp được A, và không có tên trong bảng tiến độ của A. Student vẫn tải được tài liệu và làm được Assignment đã giao còn hạn. |

### **12.3. Document Management (DOC)**

| Mã AC | Kịch bản kiểm thử (Given / When / Then) |
| :--- | :--- |
| **AC-DOC-01** | **Given** Teacher sở hữu lớp; **When** tải lên 1 file `.pdf`, `.docx` hoặc `.txt` dung lượng $\le 10\text{ MB}$ kèm `Title`; **Then** tạo bản ghi tài liệu thành công. Nếu file sai định dạng hoặc $> 10\text{ MB}$ thì từ chối (`400`/`413`). |
| **AC-DOC-02** | **Given** Teacher sở hữu hoặc Student thuộc lớp; **When** mở tab Tài liệu; **Then** thấy đúng danh sách tài liệu của lớp đó gồm tiêu đề, mô tả, định dạng, dung lượng và ngày đăng. |
| **AC-DOC-03** | **Given** tài liệu tồn tại trong lớp; **When** thành viên lớp bấm tải về; **Then** nhận được đúng file hiện hành. Người ngoài lớp gọi API tải file trực tiếp bị từ chối (`403`). |
| **AC-DOC-04** | **Given** tài liệu đang dùng file A; **When** Teacher thay bằng file B nhưng file B sai định dạng hoặc lỗi upload; **Then** hệ thống báo lỗi và file A vẫn tải về bình thường. Khi thay bằng file B hợp lệ thành công thì tải về nhận được file B. |
| **AC-DOC-05** | **Given** Teacher sở hữu lớp xác nhận xóa tài liệu; **When** xóa thành công; **Then** tài liệu biến mất khỏi danh sách lớp và API tải file đó không còn truy cập được nữa (`404`). |

### **12.4. Quiz Management (QZ)**

| Mã AC | Kịch bản kiểm thử (Given / When / Then) |
| :--- | :--- |
| **AC-QZ-01** | **Given** Teacher sở hữu lớp; **When** tạo và lưu Quiz ở trạng thái `DRAFT`; **Then** Teacher xem và sửa được nhưng Student trong lớp hoàn toàn không nhìn thấy và không truy cập được. |
| **AC-QZ-02** | **Given** Quiz đang ở `DRAFT` nhưng chưa có câu hỏi, hoặc có câu hỏi thiếu lựa chọn / có số đáp án đúng khác 1; **When** Teacher bấm Giao bài (`Publish`); **Then** hệ thống từ chối (`400`) và chỉ rõ câu hỏi/trường cấu hình bị lỗi. |
| **AC-QZ-03** | **Given** Quiz có cấu hình hợp lệ và ít nhất 1 câu hỏi chuẩn; **When** Teacher bấm Giao bài; **Then** trạng thái chuyển sang `PUBLISHED`, Student thuộc lớp nhìn thấy và bắt đầu làm được nếu còn hạn. |
| **AC-QZ-04** | **Given** Student đủ điều kiện làm bài; **When** bấm bắt đầu làm từ 2 tab cùng lúc; **Then** hệ thống chỉ tạo đúng 1 `QuizAttempt`. Khi nhấn F5 tải lại trang thì tiếp tục đúng lượt đó; sau khi đã `SUBMITTED` thì không thể tạo lượt làm mới. |
| **AC-QZ-05** | **Given** Quiz bật trộn câu hỏi và trộn lựa chọn; **When** Student bắt đầu làm và nhấn F5 tải lại trang nhiều lần; **Then** thứ tự câu hỏi và thứ tự 4 lựa chọn của từng câu giữ nguyên không đổi trong suốt Attempt, và khi chọn đúng nội dung đáp án đúng vẫn được chấm điểm chính xác. |
| **AC-QZ-06** | **Given** Student đã chọn đáp án và Server xác nhận autosave; **When** tải lại hoặc vào lại sau khi mất kết nối trong lúc còn giờ; **Then** tiếp tục đúng Attempt với các đáp án đã được Server lưu. |
| **AC-QZ-07** | **Given** `Time Limit = 30 phút`, Deadline còn 10 phút và Student không nộp thủ công; **When** hết 10 phút; **Then** giao diện khóa thao tác, autosave đến đúng mốc `Effective End Time + 5 giây` vẫn được xử lý, autosave đến sau bị từ chối. Chỉ sau ân hạn và khi xử lý xong các request đến đúng hạn, Server tự thu và chấm theo dữ liệu autosave, kể cả khi đã đóng trình duyệt. |
| **AC-QZ-08** | **Given** Server đã autosave đáp án A nhưng màn hình đang chọn B và autosave B chưa xong; **When** Student xác nhận nộp khi còn giờ và request đến trước hoặc đúng `Effective End Time + 5 giây`; **Then** Server chốt B, tính điểm ngay và chuyển sang `SUBMITTED`. Autosave đến sau khi chốt và request nộp lặp không đổi kết quả. Nếu request nộp lần đầu đến sau ân hạn, hệ thống tự thu theo `QZ-07`. |
| **AC-QZ-09** | **Given** Quiz có 3 câu hỏi, Student trả lời đúng 2 câu và bỏ trống 1 câu; **When** chấm điểm; **Then** điểm số đạt `6.67` / 10. |
| **AC-QZ-10** | **Given** Student đã nộp Quiz; **When** xem kết quả đến hết `Deadline + 5 giây` hoặc vẫn có yêu cầu đúng hạn đang xử lý; **Then** API trả điểm và số câu đúng, không trả chi tiết. Sau cả hai điều kiện đó, Student xem được chi tiết. Teacher xem được toàn bộ ngay sau khi Attempt chuyển sang `SUBMITTED`. |
| **AC-QZ-11** | **Given** Quiz đã có ít nhất 1 Student bắt đầu làm; **When** Teacher thử xóa Quiz hoặc sửa câu hỏi, đáp án, `Time Limit`, cấu hình trộn; **Then** bị từ chối (`409`). Teacher chỉ sửa được `Title`/`Description` hoặc gia hạn `Deadline` (khi Quiz còn mở), và việc gia hạn không mở lại các Attempt đã `SUBMITTED`. |

### **12.5. Assignment Management (AS)**

| Mã AC | Kịch bản kiểm thử (Given / When / Then) |
| :--- | :--- |
| **AC-AS-01** | **Given** Teacher tạo và giao Assignment; **When** đính kèm file đề; **Then** hệ thống chỉ nhận file `.pdf` hoặc `.docx` $\le 10\text{ MB}$ (nếu không đính kèm file đề vẫn cho phép giao bài nếu có đủ `Title`, `Instructions`, `Deadline`). |
| **AC-AS-02** | **Given** Assignment đã `PUBLISHED`; **When** Student thuộc lớp mở xem; **Then** thấy đầy đủ tiêu đề, yêu cầu, hạn nộp, tải được file đề (nếu có) và thấy trạng thái bài nộp của chính mình. |
| **AC-AS-03** | **Given** Student thuộc lớp nộp một file hợp lệ; **When** Server nhận đủ file vào hoặc trước `Deadline` nhưng chỉ lưu xong sau hạn; **Then** bài vẫn được ghi nhận, `Submitted At` là thời điểm nhận đủ file và trạng thái chuyển sang `Submitted`. |
| **AC-AS-04** | **Given** Student đã nộp file A; **When** Server nhận đủ file B hợp lệ trước hoặc đúng hạn và lưu thành công; **Then** B trở thành file hiện hành và `Submitted At` cập nhật theo lúc nhận đủ B. Nếu B đến trễ, không hợp lệ hoặc lưu thất bại, A và thời gian nộp cũ vẫn giữ nguyên. |
| **AC-AS-05** | **Given** Student bắt đầu tải file trước `Deadline`; **When** Server chỉ nhận đủ file sau hạn; **Then** từ chối (`400`). Nếu không có bài nộp trước đó và không còn yêu cầu đúng hạn đang xử lý, hiển thị `Missing` và điểm `—`. |
| **AC-AS-06** | **Given** Teacher sở hữu lớp; **When** mở danh sách bài nộp; **Then** xem và tải được file bài làm của các học sinh trong lớp. Teacher khác hoặc Student gọi API danh sách/tải bài của người khác bị từ chối (`403`). |
| **AC-AS-07** | **Given** Assignment đã qua `Deadline`, bài nộp hiện hành đã lưu xong; **When** Teacher chấm đúng file hiện hành với điểm hợp lệ từ `0` đến `10`; **Then** lưu điểm và nhận xét nếu có, Student thấy kết quả. Từ chối khi chưa qua hạn hoặc chưa có bài nộp. Nếu file thay thế đến đúng hạn vẫn đang xử lý hoặc màn hình chấm đang dùng file cũ, trả `409`. Nếu nhập `7.125` hoặc điểm ngoài khoảng `0–10`, trả `400`. |
| **AC-AS-08** | **Given** bài nộp đã được chấm điểm; **When** Teacher sửa lại điểm hoặc nhận xét hợp lệ; **Then** điểm và nhận xét mới được cập nhật trên cả màn hình của Student lẫn bảng thống kê tiến độ. |
| **AC-AS-09** | **Given** Assignment đã có ít nhất 1 bài nộp; **When** Teacher thử sửa `Instructions`, thay file đề hoặc rút ngắn `Deadline`; **Then** bị từ chối (`409`). Khi đã có ít nhất 1 bài được chấm điểm thì không được phép gia hạn `Deadline` nữa. |
| **AC-AS-10** | **Given** Assignment chưa có bài nộp nào; **When** Teacher xác nhận xóa; **Then** xóa thành công. Nếu đã có từ 1 bài nộp trở lên thì từ chối xóa (`409`). |

### **12.6. Learning Progress Tracking (LP)**

| Mã AC | Kịch bản kiểm thử (Given / When / Then) |
| :--- | :--- |
| **AC-LP-01** | **Given** một Quiz có các học sinh thuộc diện phải làm ở 4 trường hợp: chưa làm (còn hạn), đang làm, đã hoàn thành và quá hạn chưa làm; **When** Teacher xem tiến độ Quiz đó; **Then** hiển thị chính xác 4 trạng thái `Not Started`, `In Progress`, `Submitted`, `Expired`. |
| **AC-LP-02** | **Given** một Assignment có các học sinh ở 4 trường hợp: chưa nộp (còn hạn), đã nộp chưa chấm, đã chấm và quá hạn chưa nộp; **When** Teacher xem tiến độ Assignment đó; **Then** hiển thị chính xác 4 trạng thái `Not Submitted`, `Submitted`, `Graded`, `Missing`. |
| **AC-LP-03** | **Given** lớp có 10 học sinh tham gia trước Deadline và 1 học sinh tham gia sau Deadline; **When** xem thống kê bài đó; **Then** Tổng số cần hoàn thành là `10` (loại học sinh vào muộn), tổng số Đã hoàn thành + Chưa hoàn thành khớp đúng bằng `10`. |
| **AC-LP-04** | **Given** một Assignment có 4 học sinh diện phải làm: HS1 được chấm `0` điểm, HS2 được chấm `8` điểm, HS3 đã nộp nhưng chưa chấm, HS4 quá hạn không nộp (`Missing`); **When** xem thống kê điểm; **Then** Điểm trung bình = `4`, Cao nhất = `8`, Thấp nhất = `0`. Nếu chưa có ai được chấm điểm thì cả 3 chỉ số đều hiện `"—"`. |

### **12.7. Kịch bản Demo nghiệm thu tổng thể (End-to-End Demo Script)**

1. **Khởi tạo tài khoản:** Đăng ký 1 tài khoản `Teacher` và 2 tài khoản học sinh (`Student A`, `Student B`).  
2. **Tạo và vào lớp:** Teacher đăng nhập, tạo lớp học mới và lấy mã `Join Code` 6 ký tự. `Student A` và `Student B` đăng nhập, nhập mã để tham gia lớp.  
3. **Tài liệu:** Teacher đăng 1 file tài liệu PDF ($\le 10\text{ MB}$); `Student A` vào lớp tải tài liệu về máy thành công.  
4. **Tạo và làm Quiz:** Teacher tạo, bật trộn và giao Quiz. `Student A` làm bài, nhấn F5 sau khi autosave hoàn tất để kiểm tra thứ tự đề và đáp án được khôi phục. Sau đó chọn đáp án mới và nộp, kiểm tra điểm được chấm theo bộ đáp án trên màn hình khi xác nhận. Chi tiết đáp án được mở theo `QZ-10`.
5. **Tạo và nộp Assignment:** Teacher tạo và giao 1 Assignment có đính kèm file đề DOCX và hạn nộp. `Student A` tải đề, nộp file bài làm PDF lần 1, sau đó chọn file PDF mới thay thế thành công trước hạn nộp.  
6. **Chấm điểm Assignment:** Sau khi Assignment qua hạn nộp (hoặc thiết lập Deadline ngắn 1–2 phút để demo), `Student B` không nộp bài chuyển sang `Missing`; Teacher tải bài của `Student A`, nhập điểm và lời phê.  
7. **Xem tiến độ và kết quả:** Teacher xem trạng thái và thống kê điểm của Quiz và Assignment. `Student A` xem điểm, lời phê Assignment và chi tiết Quiz khi đã qua cửa sổ nộp cuối cùng theo `QZ-10`.
8. **Kiểm thử phòng vệ (Negative Cases):** Demo trực tiếp việc chặn `Student A` rời lớp khi đã làm bài (`CL-04`), chặn Teacher xóa lớp khi đang có dữ liệu (`CL-05`), chặn tải file vượt quá 10MB và chặn truy cập chéo bằng URL.

---

## **13. Ràng buộc tổ chức và sản phẩm bàn giao**

### **13.1. Phân công trách nhiệm đội dự án (6 Thành viên)**

| Thành viên | Vai trò | Trách nhiệm cụ thể trong 3 Sprint |
| :--- | :--- | :--- |
| **M1** | Project Leader / BA / QA | Quản lý phạm vi Spec và Product Backlog; theo dõi tiến độ 3 Sprint; viết Test Cases từ mục 12; thực hiện kiểm thử tích hợp, kiểm thử phân quyền và điều phối kịch bản Demo nghiệm thu. |
| **M2** | Frontend / UI Lead | Xây dựng khung giao diện chung (Layout, Navigation, Modal, Toast, Error handling), cấu hình Router và Axios Interceptor (xử lý JWT), phối hợp ghép nối giao diện cho toàn bộ 6 module. |
| **M3** | Full-stack Developer | Phụ trách Backend & tích hợp Frontend cho module **AU** (Authentication, Security Filter, JWT `tokenVersion`) và **CL** (Class Management, Join Code, Membership rules). |
| **M4** | Full-stack Developer | Phụ trách Backend & tích hợp Frontend cho module **QZ** (Quiz CRUD, JSONB Shuffling, Attempt lifecycle, Autosave API và Scheduled Job tự động thu bài). |
| **M5** | Full-stack Developer | Phụ trách Backend & tích hợp Frontend cho module **DOC** (Document Management), **AS** (Assignment CRUD, Submission upload/atomic replace) và dịch vụ lưu trữ/bảo mật File dùng chung. |
| **M6** | Full-stack Developer | Phụ trách Backend & tích hợp Frontend cho chức năng **Chấm điểm Assignment** (`AS-07`, `AS-08`) và module **LP** (Learning Progress Tracking, tính toán thống kê); hỗ trợ M4/M5 xử lý các ca kiểm thử đồng thời. |

### **13.2. Quy định sử dụng Công nghệ và Docker (Chốt U-19)**

* **Backend:** Java 17/21, Spring Boot 3.x, Spring Security, Spring Data JPA (Hibernate), PostgreSQL Driver, thư viện `jjwt` (JSON Web Token).  
* **Frontend:** React.js (Vite/CRA), React Router, Axios, HTML5/CSS3 (hoặc thư viện UI như Tailwind/MUI/AntD tùy nhóm thống nhất).  
* **Quản lý mã nguồn:** Git / GitLab (sử dụng Merge Request và phân nhánh theo tính năng).  
* **Vai trò của Docker (`docker-compose.yml`):** Được sử dụng để **khởi tạo nhanh cơ sở dữ liệu PostgreSQL đồng nhất** trên máy cá nhân của cả 6 thành viên mà không cần cài đặt PostgreSQL thủ công. Không yêu cầu đóng gói toàn bộ ứng dụng Spring Boot và React thành Docker Image hay triển khai lên hạ tầng Cloud phức tạp trong phạm vi nghiệm thu môn học/dự án này.

### **13.3. Danh mục sản phẩm bàn giao (Deliverables)**

1. Ứng dụng Web **LearnClass** hoạt động hoàn chỉnh, phục vụ trực tiếp buổi Demo nghiệm thu.  
2. Toàn bộ mã nguồn (Source code) Backend, Frontend và file `docker-compose.yml` trên GitLab.  
3. Bản Đặc tả yêu cầu sản phẩm (tài liệu `Spec.md` này).  
4. Tài liệu Thiết kế hệ thống (Sơ đồ ERD cơ sở dữ liệu `docs/erd.md`, Hợp đồng REST API `docs/api.md`, Đặc tả UI/UX & Kiến trúc Frontend SDD `docs/ui-spec.md` + `docs/frontend/`).  
5. Bộ kịch bản kiểm thử (Test Cases), dữ liệu mẫu (Seed data) và báo cáo kết quả kiểm thử của M1.  
6. Tài liệu Hướng dẫn cài đặt, khởi chạy và sử dụng cơ bản kèm Báo cáo tổng kết dự án.

---

## **14. Bảng truy vết các quyết định nghiệp vụ & kỹ thuật đã chốt**

Bảng dưới đây tổng hợp toàn bộ 21 điểm mở (`U-01` đến `U-21`) và 8 đề xuất (`P-01` đến `P-08`) ở phiên bản trước đã được giải quyết dứt điểm trong tài liệu này. Bổ sung ngày 14/11/2026: các quyết định giao diện `FE-D-01` đến `FE-D-09` do người phụ trách UI/UX chốt. Từ 29/12/2026, bảng đầy đủ của mọi mã `FE-D` nằm ở [docs/ui-spec.md §2](docs/ui-spec.md#2-quyết-định-chốt).

| Mã cũ | Vấn đề trước đây | Quyết định đã chốt trong bản Baseline v2.0 | Mục tham chiếu |
| :--- | :--- | :--- | :--- |
| **U-01 / P-01** | Tự động lưu đáp án Quiz (Autosave) | Autosave để phục hồi Attempt và tự thu khi hết giờ. Nộp thủ công chốt theo đáp án trên màn hình tại thời điểm xác nhận. | `QZ-06`, `QZ-08`, `9.3` |
| **U-02 / P-02** | Hết giờ làm Quiz khi đã đóng trang | Job hoặc API đọc tự thu sau 5 giây ân hạn và sau khi xử lý các yêu cầu đến đúng hạn. Điểm tự thu dùng đáp án autosave trên Server. | `QZ-07`, `11.8` |
| **U-03** | Gia hạn Quiz đang có người làm | Cho phép gia hạn khi Quiz còn mở; các Attempt đã `SUBMITTED` giữ nguyên; Attempt đang mở cập nhật lại `min(New Deadline, Start + Limit)`. | `QZ-11`, `11.14` |
| **U-04 / P-06** | Ranh giới Deadline & Múi giờ | Dùng giờ Server (UTC), hiển thị GMT+7. Xét hạn Assignment theo lúc Server nhận đủ file. Quiz có 5 giây ân hạn cho yêu cầu của Attempt đang mở. Mở chi tiết kết quả theo `QZ-10`. | `5.2`, `AS-03/04`, `QZ-10` |
| **U-05 / P-03** | Mâu thuẫn dung lượng file 10MB vs 20MB | Chốt thống nhất tối đa **10 MB / file** ($10,485,760\text{ bytes}$) cho cả Document, File đề Assignment và File bài nộp Student. | `5.3`, `DOC-01`, `AS-01` |
| **U-06 / P-04** | Thời điểm bắt đầu chấm Assignment | Chấm sau Deadline, sau khi các yêu cầu nộp/thay file đúng hạn của học sinh đã xử lý xong và trên đúng file hiện hành. | `AS-07`, `9.4` |
| **U-07** | Sửa Assignment trước khi có bài nộp | Khi chưa có Submission nào (`0 Submission`), Teacher được phép sửa toàn bộ thông tin (kể cả đổi Deadline mới miễn là ở tương lai). | `AS-09` |
| **U-08** | Định nghĩa học sinh thuộc diện phải làm | Thành viên có `Joined At <= Current Deadline` thuộc diện phải làm. Quiz đã đóng trước lúc tham gia lớp được ẩn với học sinh đó. Nếu đổi hạn hợp lệ, hệ thống tính lại danh sách theo hạn mới. | `5.5`, `CL-06`, `LP-03` |
| **U-09** | Nghĩa "Đã hoàn thành" của Assignment | Trong thống kê LP, **Đã hoàn thành** = tổng số học sinh đã nộp bài (`Submitted` + `Graded`); hiển thị kèm bộ đếm phụ *"Đã chấm: X / Đã nộp: Y"*. | `LP-03` |
| **U-10** | Quy tắc Validation cơ bản | Chốt bảng giới hạn độ dài, regex `Username` chữ thường, `Join Code` 6 ký tự in hoa, `Time Limit` 1–180 phút, điều kiện lưu `DRAFT` vs `PUBLISHED`. | `5.1`, `QZ-01`, `AS-01` |
| **U-11** | Sửa Quiz sau khi khóa | Khi đã có $\ge 1$ Attempt: cho phép sửa `Title`/`Description` và gia hạn `Deadline` (nếu còn mở); khóa sửa câu hỏi, đáp án, `Time Limit` và cấu hình trộn. | `QZ-11` |
| **U-12 / U-20** | Đăng xuất và đổi mật khẩu với JWT | Thêm cột `token_version` vào bảng `User`; tăng `token_version` lên 1 khi đăng xuất hoặc đổi mật khẩu để vô hiệu hóa toàn bộ JWT cũ ngay lập tức. | `AU-03`, `AU-06`, `8.1` |
| **U-13 / P-05** | Độ chính xác điểm và làm tròn | Thang điểm 10. Điểm Quiz và điểm trung bình làm tròn `HALF_UP` đến 2 chữ số thập phân. Điểm Assignment nhập tay có tối đa 2 chữ số thập phân. | `5.1`, `QZ-09`, `AS-07`, `LP-04` |
| **U-14** | Quyền xem danh sách thành viên của Student | Student **không** xem được danh sách các học sinh khác trong lớp (chỉ Teacher sở hữu lớp mới xem và quản lý danh sách thành viên). | `4.2`, `CL-02` |
| **U-15 / P-07** | Responsive, trình duyệt & Accessibility | Tối ưu cho Desktop (`>= 1280px`), tương thích màn hình nhỏ (`>= 768px`), chạy trên Chrome/Edge/Firefox mới nhất; dùng nhãn text kèm màu sắc cho trạng thái. | `9.5` |
| **U-16 / U-17** | Hiệu năng và dọn dẹp file vật lý | Đáp ứng 50 người dùng đồng thời; phản hồi API $< 1.5\text{s}$; xóa ngay file vật lý cũ trên ổ đĩa khi xóa bản ghi hoặc thay file mới thành công. | `5.3`, `8.4`, `NFR-10` |
| **U-18 / P-08** | Tên sản phẩm, điều hướng & Hình tiến độ | Chốt tên **LearnClass**; điều hướng theo ngữ cảnh từng lớp; màn hình Tiến độ chọn từng bài Quiz/Assignment cụ thể (bỏ biểu đồ tổng hợp học sinh trên mockup). | `1.4`, `9.1`, `LP-01` |
| **U-19** | Mục đích sử dụng Docker | Dùng `docker-compose.yml` để dựng nhanh Database PostgreSQL đồng bộ trên máy local của các thành viên trong nhóm. | `13.2` |
| **FE-D-01** | Prototype giao diện không có backend | **Hết hiệu lực** sau khi nối Backend thật (Sprint 1–3). Bản gốc: Giai đoạn prototype chạy bằng dữ liệu mock qua `src/services`, không gọi HTTP thật; mock thực thi các quy tắc nghiệp vụ của tài liệu này. | `9.6`, `docs/ui-spec.md` §4.1 |
| **FE-D-02** | Ngôn ngữ giao diện | Giao diện chỉ có tiếng Anh, không có công tắc ngôn ngữ; các câu cố định ở `9.3`, `9.4` dùng bản tiếng Anh. Tài liệu `.md` giữ tiếng Việt. | `9.3`, `9.4`, `9.6`, `docs/ui-spec.md` §6.4 |
| **FE-D-03** | Trang giới thiệu cho người dùng chưa đăng nhập | Thêm trang Welcome tại `/` (nhóm màn hình 0, public). Sau đăng nhập trang chủ vẫn là Danh sách lớp học. | `9.1`, `U-18` |
| **FE-D-04** | Nội dung trang Welcome | Chỉ nêu tính năng có thật; không AI, email, thanh toán, app mobile, tích hợp LMS ngoài, GDPR/mã hóa; không logo khách hàng, quyền riêng tư, bảng giá, liên hệ. | `3.3`, `9.6` |
| **FE-D-05** | Icon và hình ảnh | Không dùng icon; dùng ô ảnh `AssetImage` trỏ tới đường dẫn cố định để bổ sung ảnh sau. | `9.6`, `docs/ui-assets.md` |
| **FE-D-06** | Dependency và animation | Không thêm dependency frontend; animation bằng CSS và `IntersectionObserver`, tôn trọng `prefers-reduced-motion`. | `9.6`, `docs/ui-spec.md` §4.5 |
| **FE-D-07** | Cách review prototype | **Hết hiệu lực**, đã gỡ khỏi `/login` (`SUP-17`). Bản gốc: Màn hình Đăng nhập có nút Demo as Teacher / Demo as Student. | `9.6` |
| **FE-D-08** | Lời chứng thực trên Welcome | Có khối Trusted by teachers and students gồm 24 nhân vật hư cấu (nội dung mẫu, tên không dấu, không nêu trường/doanh nghiệp có thật), hai hàng trôi ngược chiều rất chậm. Thay bằng nội dung thật hoặc gỡ khối trước khi công khai. | `9.1`, `9.6`, `docs/ui-spec.md` §6.1 |
| **FE-D-09** | Bám mockup nhưng giữ bảng màu | Màn hình có ảnh trong `docs/mockups/` bám bố cục ảnh; giữ nguyên bảng màu hiện tại (không dùng màu tím); chỗ ảnh mâu thuẫn Spec thì theo Spec. | `9.6`, `docs/ui-spec.md` §6.7 |
| **FE-D-10 .. FE-D-36** | Các quyết định giao diện sau 14/11/2026 | Xem bảng đầy đủ: mã nào hiệu lực, bị thay thế hoặc không áp dụng. | `docs/ui-spec.md` §2 |

---

## **15. Tổng kết rà soát và lộ trình thực thi (3 Sprints)**

Bản đặc tả **Baseline v2.0** này đã đóng toàn bộ các điểm mở và sẵn sàng làm căn cứ duy nhất (Single Source of Truth) cho cả 6 thành viên triển khai trong 6 tuần theo lộ trình khuyến nghị sau:

* **Sprint 1 (Tuần 1 – Tuần 2): Nền tảng, Xác thực, Lớp học & Tài liệu**
  * Khởi tạo GitLab repo, `docker-compose.yml` (PostgreSQL), cấu trúc project Spring Boot + React.js và Database Schema (`Mục 8.1`).
  * Hoàn thành module **AU** (`AU-01` $\rightarrow$ `AU-06`), **CL** (`CL-01` $\rightarrow$ `CL-06`), dịch vụ lưu trữ File bảo mật và module **DOC** (`DOC-01` $\rightarrow$ `DOC-05`).
* **Sprint 2 (Tuần 3 – Tuần 4): Luồng cốt lõi Quiz & Assignment**
  * Hoàn thành module **QZ** (`QZ-01` $\rightarrow$ `QZ-10`: tạo đề, trộn đề JSONB, làm bài, Autosave, nộp bài và tự động thu bài).
  * Hoàn thành module **AS** (`AS-01` $\rightarrow$ `AS-06`: tạo bài tập, đính kèm đề, học sinh nộp và thay thế file trước hạn).
* **Sprint 3 (Tuần 5 – Tuần 6): Chấm điểm, Thống kê tiến độ, Ràng buộc khóa & Kiểm thử nghiệm thu**
  * Hoàn thành chức năng chấm điểm Assignment (`AS-07`, `AS-08`), các quy tắc khóa sửa/xóa nâng cao (`QZ-11`, `AS-09`, `AS-10`) và module **LP** (`LP-01` $\rightarrow$ `LP-04`).
  * Thực hiện kiểm thử liên module, kiểm thử các tình huống đồng thời (`Mục 11`) và chạy thử kịch bản Demo tổng thể (`Mục 12.7`).
