# LearnClass — Đặc tả triển khai đợt ổn định

Ngày cập nhật: 07/12/2026. STAB v1.1. Nhánh `feat/stabilization-navigation`, nền `SE-ver2`/`4d26bdc`.

**Phần A là toàn bộ yêu cầu cần triển khai trong đợt này. Phần B ở cuối là các việc để sau, chưa triển khai.** Bộ AC và các lựa chọn 1A–4A, 5B, 6A–8A đã được duyệt; phiên này viết lại cách trình bày theo mẫu người dùng, chưa sửa ứng dụng.

Nguồn yêu cầu của đợt là `docs/stabilization/spec.md`; `spec-v1.1.docx` là bản Word để đọc. Tài liệu bổ sung các phần tương ứng của [Spec gốc](../../Spec.md); các quy tắc quyền, file, Deadline và chấm điểm còn lại tiếp tục áp dụng. Phần bố cục, component và hợp đồng kỹ thuật Frontend của đợt này được đồng bộ trong [Đặc tả SDD Frontend v1.2](../frontend/README.md) (`07/12/2026`). [Plan triển khai](../../plans/stabilization/README.md) và [43 testcase](../tests/stabilization/README.md) đối chiếu các mã AC ngay trong từng nhóm bên dưới.

## PHẦN A. CẦN TRIỂN KHAI TRONG ĐỢT NÀY

### 1. Đăng nhập và đăng ký

Lỗi cần sửa: B01 làm mất thông báo khi đăng nhập sai; B02 hiển thị lỗi trùng username khác ngôn ngữ giao diện.

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| AC-STAB-01 | Khi đăng nhập sai mật khẩu hoặc username không tồn tại và API trả 401 AUTH_INVALID, giao diện giữ username, hiển thị lỗi chung bằng tiếng Anh, kết thúc trạng thái chờ và không tải lại/chuyển trang làm mất lỗi. Người dùng có thể sửa thông tin rồi đăng nhập lại. |
| AC-STAB-02 | Khi đăng ký bằng username đã tồn tại, kể cả khác hoa/thường, giao diện hiển thị lỗi tiếng Anh gắn với trường Username. Các trường hợp lệ khác được giữ lại và không tạo thêm tài khoản. |

Phải phân biệt hai trường hợp: `401 AUTH_INVALID` ở Login giữ form và báo lỗi; `401` do phiên hết hạn/vô hiệu khi gọi API riêng tư xóa thông tin phiên và về Login. Với `403`, thông báo không có quyền và giữ phiên đăng nhập.

### 2. Form, bố cục và thao tác trong lớp

Các lỗi thuộc đợt này: B03, B04, B05, B06, B12 và B13. Sửa giao diện phải giữ nguyên validation, phân quyền, nội dung file và quy tắc chấm điểm đang áp dụng.

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| AC-STAB-03 | Create Class hiển thị đầy đủ tiêu đề, nhãn Class Name/Description và chữ trên nút xác nhận. Nhãn liên kết đúng input, nút có tên truy cập rõ ràng; tạo lớp hợp lệ vẫn hoạt động. |
| AC-STAB-04 | Upload/Edit Document có tiêu đề, nhãn Title/Description và chữ trên các nút phù hợp bằng tiếng Anh. Các trường có tên truy cập rõ ràng; upload/sửa hợp lệ vẫn hoạt động. |
| AC-STAB-05 | Menu Actions của Document không bị bảng hoặc viewport cắt mất, kể cả bảng chỉ có một dòng. Mọi lựa chọn đúng quyền đều nhìn thấy, bấm được; dùng được bằng bàn phím và đóng bằng Escape. |
| AC-STAB-06 | Tên lớp hợp lệ đến 150 ký tự, gồm chuỗi dài không có khoảng trắng, không tràn hoặc che Enter/mã lớp ở màn hình từ 768px. Nếu rút gọn tên, phải có cách xem tên đầy đủ. |
| AC-STAB-12 | Hai ô ngày và giờ của Deadline có nhãn/tên truy cập riêng, phân biệt được bằng bàn phím và công cụ hỗ trợ. Ngữ cảnh nhập ghi rõ GMT+7; việc bổ sung nhãn không làm thay đổi Deadline đã lưu. |
| AC-STAB-13 | Trong Submissions, tên/nút tải file dài không đè lên Submitted at, Score, Feedback hoặc Save Grade. Có cách xem tên đầy đủ; tải bằng chuột/bàn phím đều đúng. Thông báo khóa/lỗi đọc được và không che form. Các điều kiện tải file hiện hành trước khi chấm và khóa chấm trước hạn vẫn được giữ nguyên. |

B13 được kiểm với filename 111 ký tự hoặc dài hơn nếu hợp lệ, tại 768px, 1105px và desktop. Đây là dữ liệu kiểm thử, không đặt thêm giới hạn tên file. Sau sửa bố cục, vẫn phải kiểm tải đúng file hiện hành, khóa trước hạn, lỗi file đang xử lý/đã đổi, lưu điểm 0 rồi sửa 8.

### 3. Thanh bên, header và menu tài khoản

#### 3.1. Thanh bên trái

**Teacher và Student đều có cùng bốn mục trên thanh bên trái, theo đúng thứ tự dưới đây.** Bấm một mục mở trang tương ứng trong vùng nội dung chính, không thay bằng panel thông báo nhỏ hoặc danh sách chỉ thuộc lớp đang chọn.

| Thứ tự | Mục trên sidebar | Nội dung khi bấm |
|---:|---|---|
| 1 | Notifications | Mở `/notifications`. Student xem thông báo liên quan tới mình; Teacher mở được trang và thấy trạng thái chưa có thông báo. |
| 2 | Classes | Mở `/classes`. Teacher thấy lớp sở hữu; Student thấy lớp đã tham gia. Từ đây mở một lớp và các tab trong lớp đó. |
| 3 | Quizzes | Mở `/quizzes`. Đây là danh sách Quiz toàn cục từ các lớp người dùng có quyền truy cập, có bộ lọc lớp. |
| 4 | Assignments | Mở `/assignments`. Đây là danh sách Assignment toàn cục từ các lớp người dùng có quyền truy cập, có bộ lọc lớp. |

Sau đăng nhập, trang mặc định là **Classes**. Sidebar có trạng thái mục đang chọn và dùng được bằng bàn phím. Khi đang ở nội dung bên trong một lớp, mục **Classes** được chọn; khi ở `/quizzes` hoặc `/assignments`, mục toàn cục tương ứng được chọn.

**Home, Documents toàn cục và Results toàn cục được bỏ khỏi sidebar. Profile và Sign out cũng được chuyển khỏi chân sidebar lên menu tài khoản trên header.** Các mục trong lớp không bị chuyển thành mục sidebar riêng.

#### 3.2. Header và tài khoản

Vùng tài khoản nằm trên header, tách khỏi sidebar. Bấm vùng tài khoản mở menu có hai lựa chọn:

- **View profile:** mở `/profile`, dùng lại trang Profile và form đổi mật khẩu hiện có.
- **Sign out:** đăng xuất theo cơ chế hiện hành, vô hiệu hóa phiên, xóa dữ liệu phiên phía trình duyệt và về Login.

Notifications là một trang được mở từ sidebar. Panel thông báo mock cũ trên header không được dùng thay cho trang này hoặc tiếp tục hiển thị thông báo Teacher trái yêu cầu ở mục 6.

#### 3.3. URL cũ và nội dung trong lớp

| URL toàn cục cũ | Hành vi cần triển khai |
|---|---|
| `/home` | Người đã đăng nhập được chuyển về `/classes`. |
| `/documents` | Người đã đăng nhập được chuyển về `/classes`; Documents bên trong từng lớp vẫn hoạt động. |
| `/results` | Người đã đăng nhập được chuyển về `/classes`; điểm và nhận xét trong Quiz/Assignment vẫn xem được đúng quyền. |

Người chưa đăng nhập vẫn đi qua cơ chế yêu cầu đăng nhập. Việc chuyển ba URL trên không xóa dữ liệu, không đổi API tải file và không làm mất các đường dẫn nội dung trong lớp.

Trong từng lớp, tiếp tục giữ **Stream, Documents, Quizzes, Assignments**; **Members và Progress** theo quyền Teacher hiện hành. Student không được cấp thêm quyền xem roster. Khi mở bài từ danh sách toàn cục hoặc thông báo, phải tới đúng bài trong đúng lớp.

#### 3.4. AC đối chứng điều hướng

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| AC-NAV-01 | Sau đăng nhập, sidebar có đúng bốn mục điều hướng chính theo thứ tự Notifications → Classes → Quizzes → Assignments. Mỗi mục mở đúng trang, có trạng thái đang chọn và dùng được bằng bàn phím. Classes tiếp tục là trang mặc định sau đăng nhập. |
| AC-NAV-02 | Home, Documents toàn cục và Results toàn cục không còn trên sidebar. Khi truy cập URL của ba trang này, hệ thống chuyển về Classes. Các URL tài liệu, Quiz, Assignment và kết quả bên trong lớp vẫn hoạt động theo quyền hiện hành. |
| AC-NAV-03 | Bấm tài khoản trên header mở menu View profile / Sign out. View profile mở trang Profile hiện có, giữ form đổi mật khẩu. Sign out vô hiệu hóa phiên theo quy tắc hiện hành, xóa dữ liệu phiên phía trình duyệt và đưa về Login. |

### 4. Quizzes và Assignments toàn cục

Cả hai trang là danh sách bài từ các lớp được phép truy cập, có tên bài, tên lớp, Deadline, trạng thái và bộ lọc lớp thật. Dữ liệu sau F5 phải khớp với màn hình trong lớp.

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| AC-STAB-08 | Quizzes toàn cục dùng dữ liệu thật, hiển thị tên bài, lớp, Deadline và trạng thái phù hợp với vai trò. Teacher thấy Draft/Published của lớp mình quản lý; Student chỉ thấy Quiz được phép xem theo quy tắc hiện hành. Có bộ lọc lớp thật; chọn bài mở đúng Quiz trong lớp. Giữ nguyên quy tắc khóa chi tiết đáp án. |
| AC-AS-GLOBAL-01 | Assignments toàn cục dùng dữ liệu thật, hiển thị tên bài, lớp, Deadline và trạng thái phù hợp với vai trò. Teacher thấy Draft/Published của lớp mình quản lý; Student chỉ thấy bài đã giao theo cùng quy tắc với màn hình trong lớp, kèm trạng thái bài nộp cá nhân. Có bộ lọc lớp; chọn bài mở đúng Assignment trong lớp. |

Teacher xem dữ liệu lớp mình quản lý và phân biệt Draft/Published. Student xem theo cùng quy tắc danh sách trong lớp, gồm tư cách thành viên, thời điểm tham gia, trạng thái bài làm/bài nộp và quy tắc mở chi tiết đáp án. Các giá trị này lấy từ server, không suy bằng dữ liệu mock hoặc đồng hồ máy người dùng.

### 5. Stream trong từng lớp

Giữ tab Stream để tổng hợp nội dung thực tế trong chính lớp đang mở.

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| AC-STAB-11 | Giữ tab Stream. Stream phản ánh Documents và Quiz/Assignment Published mà người dùng được phép xem trong lớp, không hiện Draft cho Student. Mỗi mục mở đúng nội dung. Nội dung mới được xếp theo thời điểm đăng tài liệu/giao bài, mới nhất lên đầu. |

Quy tắc thời gian và sắp xếp:

- Tài liệu mới dùng thời điểm đăng tài liệu; Quiz/Assignment mới giao dùng thời điểm Publish thực tế. Mục mới nhất nằm trên cùng.
- Quiz tạo Draft từ trước nhưng hôm nay mới Publish phải được xếp theo thời điểm giao bài hôm nay.
- Không lấy Deadline làm giờ đăng hoặc giao bài.
- Dữ liệu cũ thiếu giờ giao chính xác dùng ngày tạo và ghi rõ **Created**; không hiển thị như đã biết giờ Publish.
- Mỗi mục mở đúng tài liệu hoặc bài trong lớp, theo quyền truy cập hiện hành.

### 6. Notifications

Notifications là trang thông báo trong ứng dụng. Student là người nhận thông báo ở đợt này; Teacher vẫn có mục Notifications trên sidebar nhưng trang hiển thị trạng thái chưa có thông báo.

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| AC-NOTI-01 | Student nhận thông báo khi có tài liệu mới, Quiz/Assignment được giao, hoặc Assignment của mình được chấm lần đầu/sửa điểm. Không tạo thông báo từ lưu Draft hoặc thao tác thất bại. |
| AC-NOTI-02 | Thông báo chỉ đến Student có quyền nhận sự kiện đó. Thông báo điểm chỉ đến chủ bài nộp. Chỉ ghi nhận sự kiện mới kể từ khi tính năng hoạt động; thành viên mới không được tạo bù thông báo cho sự kiện trước khi tham gia lớp. |
| AC-NOTI-03 | Thông báo mới có trạng thái chưa đọc. Bấm một thông báo đánh dấu thông báo đó đã đọc và mở nội dung liên quan. Trạng thái được lưu theo từng tài khoản và giữ sau F5 hoặc đăng nhập lại. |
| AC-NOTI-04 | Nếu nội dung còn tồn tại và người dùng còn quyền, thông báo mở đúng nội dung. Nếu nội dung đã bị xóa hoặc mất quyền truy cập, hiển thị thông báo phù hợp; không hiển thị dữ liệu ngoài quyền. |
| AC-NOTI-05 | Một sự kiện thành công chỉ tạo một thông báo cho mỗi người nhận, kể cả khi request được gửi lại. Sau khi đổi tài khoản, không hiển thị thông báo hoặc trạng thái đọc của tài khoản trước. |
| AC-NOTI-06 | Teacher vẫn mở được Notifications nhưng đợt này chưa có sự kiện thông báo riêng; hiển thị trạng thái chưa có thông báo. Không tạo thông báo khi Student nộp/thay file Assignment và không gửi thông báo cho Teacher về thao tác do chính Teacher thực hiện. |

Quy tắc cụ thể cần thực hiện cùng các AC:

- Tài liệu mới hoặc Quiz/Assignment được giao chỉ gửi tới Student có quyền nhận sự kiện trong lớp. Chấm/sửa điểm Assignment chỉ gửi chủ bài nộp.
- Chấm lần đầu từ chưa có điểm thành 0 vẫn tạo thông báo. Sửa 0 → 8 → 0 là hai lần sửa khác nhau, mỗi lần có một sự kiện mới.
- Lưu lại cùng điểm hoặc chỉ sửa nhận xét không tạo thông báo; Draft hoặc thao tác thất bại không tạo thông báo.
- Chỉ ghi nhận sự kiện mới kể từ khi tính năng hoạt động. Thành viên mới không được tạo bù thông báo cho thời gian trước khi tham gia lớp.
- Bấm một thông báo đánh dấu chính mục đó đã đọc và mở nội dung liên quan. Trạng thái lưu theo tài khoản, giữ sau F5 hoặc đăng nhập lại; không lẫn dữ liệu khi đổi tài khoản.
- Một sự kiện thành công chỉ tạo một thông báo cho mỗi người nhận, kể cả khi xử lý lại sự kiện đó. Hai tài nguyên được tạo thành công độc lập vẫn là hai sự kiện riêng, dù trùng tên file.
- Teacher không nhận thông báo Student nộp/thay file, tham gia lớp hoặc thao tác do chính Teacher thực hiện.

### 7. Điều kiện triển khai và nghiệm thu chung

#### 7.1. Dữ liệu, quyền và khả năng sử dụng

- **NFR-STAB-01:** các màn hình thuộc đợt này dùng dữ liệu thật. Phân biệt Loading, Empty và lỗi tải; lỗi có thông báo và cách thử lại, không bị trình bày thành danh sách rỗng hoặc chuyển sang mock.
- **NFR-STAB-02:** giữ quyền hiện hành, Deadline theo server, phiên bản file và sự khác nhau giữa điểm 0 với chưa có điểm. Không tải dữ liệu ngoài quyền về client rồi mới lọc. Đăng xuất vẫn vô hiệu hóa JWT theo AU-03.
- **NFR-STAB-03:** kiểm Teacher/Student, chuột/bàn phím, nhãn trường/focus và bố cục từ 768px; bổ sung 1105px/desktop và tên dài. Nhãn/thông báo trong phần sửa dùng tiếng Anh.
- **NFR-STAB-04:** xử lý đúng khi tải chậm hoặc đổi bộ lọc/tài khoản; dữ liệu phản hồi cũ không ghi đè nội dung mới. Ghi số request khi tổng hợp nhiều lớp để chọn giải pháp phù hợp.

#### 7.2. Chuẩn bị để sửa và kiểm đúng bản

Kiểm branch, commit, bản build, tiến trình, cổng và DB thực tế trước khi chạy. Dùng DB thử UTF-8, tài khoản/lớp/file thử riêng; giữ dữ liệu và server người dùng. Không suy rằng PID hoặc cấu hình bàn giao cũ vẫn đúng.

Từng AC phải có kết quả thực tế, mã test và bằng chứng. Trạng thái chỉ dùng Đạt, Không đạt hoặc Chưa chạy kèm lý do. Test tự động xanh không thay kiểm trình duyệt. Nếu thiếu điều kiện bắt buộc, test không đạt hoặc cần đổi quy tắc chung, dừng task đó và hỏi theo AGENTS.

#### 7.3. Phần dữ liệu và API cần chuẩn bị trong đợt này

Giữ base API `/api/v1`, dùng các service của frontend để đọc nguồn thật. Trước khi sửa các phần phụ thuộc dữ liệu mới, hoàn tất thiết kế hợp đồng/migration và đối chiếu AC:

- Lưu và trả thời điểm Publish thực cho Quiz/Assignment mới; giữ dữ liệu cũ thiếu thời điểm dưới dạng chưa xác định, dùng ngày tạo có nhãn thay thế.
- Lưu Notifications trên server: nhận diện sự kiện, người nhận, loại, thời điểm, nội dung đích và trạng thái đã đọc. Không suy lịch sử sửa điểm chỉ từ điểm hiện tại.
- Giữ mốc bật Notifications bền vững qua restart; không lấy lại thời điểm khởi động để làm mất các sự kiện mới đã có.
- Bảo đảm thao tác nghiệp vụ rollback không để thông báo giả; một sự kiện/người nhận không tạo trùng. Nhận diện sự kiện không chỉ dựa vào giá trị điểm hoặc timestamp.
- Kiểm người dùng hiện tại khi đọc/đánh dấu thông báo, và kiểm lại quyền khi mở nội dung đích. Nội dung bị xóa/mất quyền có thông báo phù hợp.
- Tái dùng API hiện có; nếu cần API/DTO hoặc schema mới thì cập nhật [API](../api.md) và [ERD](../erd.md) trước phần code phụ thuộc. Thử migration trên DB riêng, bảo toàn dữ liệu cũ và các quy tắc khóa/file hiện hành.

## PHẦN B. ĐỂ SAU — CHƯA TRIỂN KHAI

### 8. Tổng hợp các phần rút khỏi đợt và mở rộng về sau

Chỉ ghi nhận các việc dưới đây để làm ở đợt sau; hiện chưa triển khai hoặc thay đổi quyền/dữ liệu cho các mục này.

#### 8.1. Các trang toàn cục rút khỏi đợt

| AC / mã lỗi | Phần rút khỏi đợt |
|---|---|
| AC-STAB-07 / B07 | Documents toàn cục. |
| AC-STAB-09 / B09 | Home và hoạt động/deadline tổng hợp tại Home. |
| AC-STAB-10 / B10 | Results toàn cục. |

Ba mã trên chưa được đánh dấu đã sửa. Redirect URL cũ, Documents và kết quả cá nhân trong lớp được giữ theo Phần A.

#### 8.2. Các yêu cầu mở rộng còn lại

| Mã / nhóm | Phần để sau, chưa triển khai |
|---|---|
| G01 | Logo cuộn về đầu trang. |
| G02 | Responsive 390px, header/footer dưới 768px. |
| G03 | Đổi luồng Get started. |
| G04 | Đồng bộ Login/Register và artwork; vẫn giữ yêu cầu UI tiếng Anh của Spec gốc. |
| G05 | Show/Hide mật khẩu Register. |
| G06, mở rộng | Change account, hộp thoại Profile/đổi mật khẩu mới. |
| G07, mở rộng | Upcoming, Ready to grade, Past due, Returned và các nhóm trạng thái nâng cao. |
| G08 | Bố cục lớp, Description, Hide/Archive và danh sách lớp ẩn. |
| G09 | Note, @tag, file bài đăng trong Stream và thông báo từ bài đăng/tag. |
| G10 | Student upload Document/xem Members; cần chốt lại quyền. |
| G11 | Autofill Title khi đổi file, nhiều Documents, Preview TXT/PDF/DOCX thật. |
| G12 | Publish ngay, cách nhập ngày giờ mới, nhiều file Assignment. |
| G13 | Preset Time Limit, nhãn múi giờ card ngoài phạm vi AC hiện tại. |
| Notifications mở rộng | Sự kiện Teacher, email/push, realtime, tạo bù thông báo cũ, mark-all hoặc xóa thông báo. |
| Roadmap còn lại | LP-02–LP-04, thống kê Teacher, QA-01/QA-02 và REL-01. |
