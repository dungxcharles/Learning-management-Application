# Quy chuẩn báo cáo từng bước, ảnh trước–sau và CURRENT

[Plan STAB](README.md) · [Quy tắc thực hiện](execution-rules.md) · [Nơi lưu bằng chứng](../../evidence/stabilization/README.md) · [Mẫu báo cáo](../../evidence/stabilization/templates/step-report.md) · [Kết quả test](../../docs/tests/stabilization/results.md)

Người dùng đã duyệt quy chuẩn này ngày 07/12/2026. Áp dụng cho mọi step STAB được thực hiện từ mốc duyệt, gồm bước chuẩn bị, tài liệu/thiết kế, backend và giao diện. Giữ nguyên bằng chứng lịch sử theo điều kiện nghiệm thu tại thời điểm đã chạy; không tạo ảnh hồi tố để coi việc cũ đã tuân thủ quy chuẩn mới. Lượt cập nhật quy chuẩn là công việc tài liệu, không tự khởi động STAB-01.

## 0. Chuẩn bị môi trường rồi thao tác trên trình duyệt trong chat

Bổ sung theo yêu cầu người dùng ngày 07/12/2026. Với phần việc cần chạy ứng dụng, AI chủ động thực hiện theo thứ tự sau trong phạm vi đã được giao:

1. **Xác minh cấu hình và trạng thái ban đầu.** Đọc cấu hình dự án, kiểm công cụ, DB, cổng, proxy, tiến trình và log hiện có. Nhận diện tài nguyên phải giữ; lưu cấu hình/trạng thái trước thay đổi, loại bỏ secret. Không suy trạng thái từ PID hoặc URL trong lịch sử.
2. **Khởi động đủ dịch vụ cần thiết.** Chuẩn bị cấu hình môi trường thử và tự khởi động database, backend, frontend cùng các dịch vụ phụ thuộc mà dự án thực sự cần. Dùng DB/fixture/cổng thử đã xác minh; tái sử dụng tiến trình đúng cấu hình đang hoạt động, không mở trùng hoặc reset dữ liệu người dùng. Thực hiện các lệnh cần thiết trong quyền đã được cho phép; không tự chuyển sang Full Access hoặc điều khiển desktop. Nếu thiếu quyền/công cụ, báo đúng thao tác bị chặn và chỉ hỏi phần còn thiếu.
3. **Xác nhận ứng dụng sẵn sàng.** Kiểm database hoạt động, backend/frontend và đường API qua proxy; xác nhận đúng source/build, DB và URL local. Ghi thời điểm, cổng/PID và log kiểm vào CURRENT/evidence. Không yêu cầu người dùng tự bật môi trường khi AI có công cụ và quyền để thực hiện.
4. **Mở bản local bằng trình duyệt trong chat.** Dùng URL local đã kiểm để đăng nhập tài khoản thử, thao tác các yêu cầu/TC được giao trên giao diện thật và chụp bằng chứng. Web search, chỉ gọi API hoặc chỉ kiểm build không thay cho thao tác browser. Nếu trình duyệt trong chat không kết nối được, ghi chặn và hỏi; không tự đổi sang công cụ điều khiển desktop.
5. **Sửa, kiểm lại và bàn giao.** Sau khi có bằng chứng trước sửa, thực hiện phần được giao rồi kiểm lại cùng tình huống, vai trò, dữ liệu và viewport; lưu ảnh sau, log, báo cáo và cập nhật kết quả/CURRENT theo các mục dưới đây. Cuối lượt ghi rõ dịch vụ nào giữ chạy để người dùng test và tài nguyên nào đã dọn.

Ảnh **trước sửa ứng dụng** được chụp sau khi môi trường đã sẵn sàng, trước khi sửa phần ứng dụng đang xét. Không cần ảnh một giao diện chưa thể mở để được phép khởi động dịch vụ. Nếu chính step đang thay đổi cấu hình/setup, vẫn lưu bằng chứng trước–sau tương ứng theo mục 2; không lấy ảnh UI sau bootstrap thay ảnh cấu hình trước thay đổi. Khởi động môi trường là điều kiện thực hiện, không tự cho qua GATE hoặc task phụ thuộc chưa được nghiệm thu.

Bổ sung này áp dụng cho các lượt tiếp theo; không tạo ảnh hồi tố hay tự đổi kết quả run-01 của STAB-01 thành Đạt. Công việc chỉ sửa tài liệu không yêu cầu khởi động lại ứng dụng để kiểm câu chữ.

## 1. Một báo cáo cho mỗi bước, mỗi lượt thực hiện

Mỗi step có `report.md` trong thư mục riêng của lượt chạy. Báo cáo gồm đúng sáu phần theo mẫu:

1. Mã step, vấn đề cần giải quyết, AC/GATE/TC và đầu ra được giao.
2. Hiện trạng trước sửa: điều kiện, cách tái hiện, expected/actual, ảnh và log trước.
3. Thay đổi đã thực hiện: nội dung/cách sửa, file liên quan, quyết định được chốt nếu có.
4. Kết quả sau sửa: lặp lại tình huống trước đó, ảnh đối chiếu và nhận xét kết quả thực tế.
5. Bảng test: từng GATE/TC/biến thể bắt buộc, lệnh/thao tác, expected/actual, trạng thái và đường dẫn bằng chứng.
6. Kết luận: đủ điều kiện qua bước hay chưa, phần còn thiếu/chặn, tiến độ task và một việc tiếp theo.

Đầu báo cáo ghi thời điểm UTC+07:00, người thực hiện, branch/HEAD, phần diff/build trước và sau, môi trường/cổng/DB thử, vai trò/fixture và mốc thời gian server khi áp dụng. HEAD giống nhau nhưng có sửa chưa commit vẫn phải nhận diện được bản code/build tương ứng. Không ghi mật khẩu hoặc JWT.

### 1.1. File Word báo cáo sau mỗi step

Bổ sung theo yêu cầu người dùng ngày 07/12/2026: sau mỗi step thực hiện từ mốc bổ sung này, AI tạo **một file Word `report.docx` cho đúng step/lượt**, đặt cạnh `report.md` tại `evidence/stabilization/<TASK>/<STEP>/run-nn/`. File Word là bản bàn giao dễ đọc cho người giao việc; `report.md`, ảnh/log gốc và results vẫn giữ vai trò đối chiếu kỹ thuật. Hai bản báo cáo phải cùng nguồn, cùng lượt và cùng kết luận.

File Word gồm sáu phần tương ứng mục 1, viết rõ bằng tiếng Việt:

1. **Step và vấn đề:** mã lỗi/yêu cầu, mục tiêu, phạm vi, AC/GATE/TC, phiên bản và môi trường kiểm.
2. **Hiện trạng ban đầu:** lỗi hoặc trạng thái đã quan sát, cách tái hiện, kết quả mong đợi và ảnh trước có chú thích.
3. **Các bước đã xử lý:** đánh số thao tác sửa/kiểm thực sự đã làm, giải thích cách xử lý, file/module liên quan và quyết định được chốt nếu có.
4. **Kết quả sau xử lý:** ảnh sau đặt cạnh hoặc ngay sau ảnh trước, cùng điều kiện đối chiếu; giải thích thay đổi và phần còn lỗi.
5. **Kết quả kiểm:** từng test/biến thể bắt buộc, expected/actual, Đạt/Không đạt/Chưa chạy, số đạt/tổng và liên kết log gốc. Không gộp skipped hoặc chưa chạy thành Đạt.
6. **Kết luận và tiếp tục:** đủ điều kiện qua step hay chưa, phần còn thiếu/chặn/để sau, trạng thái tài nguyên thử và việc tiếp theo.

Nhúng ảnh thực vào Word để người đọc xem trực tiếp, không chỉ liệt kê đường dẫn ảnh. Mỗi ảnh/cặp ảnh có mã lỗi hoặc TC, nhãn Trước/Sau, vai trò, fixture, thời điểm và viewport/công cụ; giữ ảnh gốc trong evidence. Với setup/khảo sát hoặc bước không sửa lỗi, ghi đúng là trước–sau kiểm/setup và nêu chưa sửa bug, không mô tả thành sửa thành công. Nếu step bị chặn, báo cáo phản ánh phần đã làm và điều kiện đang chờ, không điền kết quả giả để hoàn thành file.

Trước bàn giao, kiểm file mở được, render và xem từng trang bằng công cụ được phép: chữ/bảng/ảnh đọc được, không mất ảnh, cắt nội dung hoặc lỗi font; rà secret và đối chiếu kết luận với `report.md`/results. Ghi kết quả kiểm tài liệu trong evidence. Bản Word thiếu hoặc chưa kiểm xong thì chưa đủ bàn giao của step mới; không đổi kết quả test đã chạy để che phần thiếu.

Bổ sung theo yêu cầu người dùng ngày 08/12/2026: **không mở Word hoặc điều khiển desktop của người dùng để xử lý báo cáo**. Tạo, đọc và render tài liệu bằng công cụ chạy nền; vẫn phải chuyển đổi từ đúng DOCX cuối, xem từng trang và ghi hash/phương pháp kiểm. STAB-02.03 đã kiểm được phương án LibreOffice headless trong container tạm, không mạng, mount báo cáo/font chỉ đọc; xem [kết quả và phương pháp](../../evidence/stabilization/STAB-02/STAB-02.03/run-01/document-validation.json). Đây là cách thực hiện mới, không đổi yêu cầu nghiệm thu hoặc hồ sơ lịch sử.

Sau mỗi step, báo ngay trong chat: mã step/trạng thái, nội dung đã làm, kết quả đạt/tổng và phần chưa chạy, ảnh đối chiếu chính hiển thị trực tiếp, cùng link mở **file Word thực tế** và `report.md`. Không chỉ nói đã xong hoặc yêu cầu người dùng tự tìm trong thư mục. CURRENT và nhật ký evidence dẫn tới cả hai file; báo cáo Word không thay các điều kiện nghiệm thu trước đó.

Áp dụng cho các step/lượt tiếp theo. Không tự sửa trạng thái nghiệm thu của STAB-01/run-02 đã bàn giao trước mốc này, không tạo DOCX trống cho step chưa thực hiện. Chỉ bổ sung Word cho lượt cũ khi được giao, dựa đúng bằng chứng đã lưu và ghi ngày tạo bản tổng hợp.

## 2. Bằng chứng trước–sau bắt buộc

Thu bằng chứng trước khi sửa phần đang xét. Sau sửa chạy lại cùng tình huống để đối chiếu. Mỗi thay đổi cần quan sát có tối thiểu một cặp ảnh thực tế, kèm điều kiện và TC/biến thể; test yêu cầu nhiều vai trò/kích thước phải có bằng chứng đủ từng biến thể bắt buộc.

| Loại step | Trước | Sau | Bằng chứng gốc đi kèm |
|---|---|---|---|
| Giao diện | Ảnh tái hiện lỗi/trạng thái ban đầu | Ảnh cùng màn hình, vai trò, fixture và kích thước sau sửa | Thao tác browser, kết quả test và request cần thiết |
| Backend/API/DB | Ảnh màn hình kết quả request/query/test thể hiện hiện trạng | Ảnh màn hình kết quả tương ứng sau sửa | Request/response đã loại secret, kết quả truy vấn và log test thực |
| Tài liệu/thiết kế/setup | Ảnh phần tài liệu/cấu hình hoặc kết quả kiểm ban đầu | Ảnh phần thay đổi hoặc kết quả kiểm sau cập nhật | Diff/snapshot văn bản và log phép kiểm áp dụng |
| Chức năng mới | Ảnh trạng thái hiện tại hoặc phần còn thiếu | Ảnh chức năng chạy với dữ liệu thật | Kịch bản nghiệm thu và log/API/test liên quan |

Ảnh được chụp từ ứng dụng, công cụ hoặc kết quả thực. Không dựng giao diện/kết quả để thay ảnh chụp. Không chụp lại bản đã sửa rồi gắn nhãn trước. Giữ bản ảnh gốc; chú thích/cắt khoanh vùng bổ sung lưu thành bản riêng. Nếu cần tạo tài liệu kết quả để xem, ghi rõ đó là tài liệu từ log, không gọi là ảnh chụp màn hình thực tế.

Ảnh UI dùng cùng viewport, màn hình, vai trò và dữ liệu thử khi so sánh. Với step bố cục, chụp đủ các kích thước đã ghi trong test (ví dụ 768/1105/1920). Nếu dữ liệu hoặc thời gian bắt buộc thay đổi, ghi rõ khác biệt và cách bảo đảm hai trường hợp tương đương; không suy từ hai ảnh khác điều kiện. Ảnh có tên/TC, thời điểm, vai trò/fixture, kích thước hoặc loại công cụ và bản nguồn tương ứng trong bảng đối chiếu.

Ảnh hỗ trợ xem trực quan, không thay test quyền, trạng thái, transaction, thời gian hoặc tính bền vững. Các hành vi F5/login lại/đổi tài khoản/rollback phải thực sự được kiểm và ghi log. Tái hiện bug đã biết ở bước khảo sát không được tính là bug đã sửa.

Không tái hiện được lỗi, không có công cụ/điều kiện lấy ảnh bắt buộc hoặc thiếu bằng chứng tương đương thì dừng, ghi điều kiện thiếu và hỏi trước khi sửa/chạy tiếp. Không thay ảnh bắt buộc bằng lời mô tả hoặc dùng N/A để qua. Dùng fixture thử và màn hình không lộ mật khẩu/JWT.

## 3. Thư mục và phiên bản bằng chứng

```text
evidence/stabilization/
└── STAB-03/
    └── STAB-03.01/
        └── run-01/
            ├── report.md
            ├── report.docx
            ├── before-768.png
            ├── after-768.png
            ├── before-1105.png
            ├── after-1105.png
            └── test-results.txt
```

Đây là ví dụ cấu trúc, không phải bằng chứng các file đã được tạo. Đặt tên bổ sung vai trò/TC khi có nhiều tình huống cùng viewport, ví dụ `before-768-student-menu.png`. Backend/tài liệu có thể dùng `before-api.png`, `after-api.png`, `before-doc.png`, `after-doc.png`.

Mỗi lần sửa hoặc kiểm lại sau một lượt đã kết luận dùng `run-02`, `run-03`…; giữ nguyên lượt cũ. Trong một lượt có thể cập nhật `report.md` từ đang làm đến kết luận, nhưng giữ ảnh/log đã thu. Sau khi kết luận, tạo lượt mới cho thay đổi/kết quả mới; bổ sung đính chính có ngày nếu cần, không ghi đè kết quả cũ. Lượt mới được dẫn lại ảnh trước gốc còn phù hợp, kèm lý do/source/fixture, không lấy ảnh sau giả làm ảnh trước.

Lưu ảnh và log cần để review bên cạnh báo cáo. `test-results.txt` ghi output thực tế và mã/lệnh kiểm; log dài có thể tách file, phải dẫn được tới bản còn giữ để review. Không chỉ dẫn tới log tạm đã xóa. Không tạo thư mục chạy hoặc điền PASS để giữ chỗ cho bước chưa làm.

Với lượt áp dụng mục 1.1, `report.md` dẫn tới `report.docx` cùng thư mục. Giữ DOCX của các lượt đã kết luận; khi kiểm lại dùng thư mục run mới, không ghi đè báo cáo cũ. File mẫu minh họa trong cây trên chưa phải báo cáo đã tạo.

File [evidence/stabilization.md](../../evidence/stabilization.md) giữ mục lục/nhật ký: thời điểm, task/step, lượt, kết luận và link tới `report.md`. Không chép mọi ảnh/log vào CURRENT. Nếu sửa UI, vẫn cập nhật evidence UI và UI index theo phần việc được giao, dẫn lại cùng báo cáo để tránh hai kết luận khác nhau.

## 4. Cập nhật CURRENT theo từng mốc

CURRENT giữ trạng thái hiện hành ngắn gọn và một heading `Next action`. Lịch sử/ảnh/log chi tiết nằm ở báo cáo và nhật ký evidence; khi cập nhật không xóa lịch sử có sẵn ngoài phạm vi được giao.

| Mốc | Nội dung phải cập nhật |
|---|---|
| Bắt đầu step | Thời điểm, branch/HEAD, task/step đang làm, đầu ra/phạm vi file, GATE/TC cần chạy, thư mục lượt bằng chứng và việc đang làm |
| Sau ghi nhận hiện trạng | Kết quả tái hiện, link ảnh/log trước, phần còn thiếu; ghi việc tiếp theo trước khi sửa |
| Trước thao tác chạy lâu | Lệnh/thao tác, môi trường/log, PID/session/cổng khi có; cách kiểm trạng thái để tránh chạy trùng sau gián đoạn |
| Sau kiểm xong | Step vừa làm, từng kiểm Đạt/Không đạt/Chưa chạy, số GATE đã đạt của task, link báo cáo/ảnh sau, thiếu sót và Next action |
| Bị chặn | Giữ mã step hiện tại, expected/actual/điều kiện thiếu, bằng chứng, quyết định đang hỏi; Next action là chờ đúng quyết định đó |
| Kết thúc phiên | Việc hoàn tất/còn dở, tài nguyên thử đang chạy hoặc đã dọn, báo cáo/evidence/results đã cập nhật, một việc tiếp theo hoặc điều kiện chờ |

Mẫu trường hiện hành để điền bằng dữ liệu thực:

```text
Cập nhật: [thời điểm UTC+07:00]
Nhánh/HEAD và nhận diện diff/build: [...]
Đang làm / step vừa hoàn tất: [...]
Phạm vi file và phần còn dở: [...]
Kết quả kiểm của step: [mã GATE/TC, trạng thái, biến thể còn thiếu]
Tiến độ task: [số GATE đủ điều kiện Đạt / tổng GATE bắt buộc]
Báo cáo và ảnh trước–sau: [link report.md và report.docx của đúng lượt theo mục 1.1]
Thao tác/tài nguyên thử đang chạy: [trạng thái đã kiểm hoặc chưa xác minh]
Chặn / quyết định chờ: [...]
Next action: [một hành động hoặc một điều kiện chờ cụ thể]
```

Không đánh dấu cả task đạt chỉ vì một step đạt. Kết quả test đã chạy giữ đúng thực tế; nếu test đạt nhưng thiếu ảnh/báo cáo thì ghi rõ chưa đủ điều kiện qua bước, không đổi test thành Chưa chạy để che việc đã kiểm. Chưa đủ bằng chứng thì không chốt step/task Đạt.

## 5. Điều kiện được qua bước

Trước khi qua step phải đủ cả sáu điều kiện:

- Tất cả GATE/TC/biến thể bắt buộc của step và kiểm hồi quy áp dụng đều Đạt, đúng source/build.
- Có đủ cặp ảnh trước–sau và log gốc bắt buộc, điều kiện đối chiếu rõ, mọi link bằng chứng mở được.
- `report.md` hoàn chỉnh sáu phần, ghi actual và các quyết định liên quan; với lượt áp dụng mục 1.1 có `report.docx` đủ ảnh/nội dung và đã kiểm từng trang, hai bản nhất quán.
- Nhật ký `evidence/stabilization.md` đã có mục và link tới báo cáo đúng lượt; đã gửi link Word thực tế, ảnh chính và kết quả cho người dùng trong chat theo mục 1.1.
- Bảng kết quả đã cập nhật đúng test/tiến độ; không chốt task trước khi đủ mọi step và test của task.
- CURRENT đã ghi mốc mới, bằng chứng và đúng một Next action hoặc điều kiện chờ.

Thiếu một điều kiện thì chưa được qua bước. Bước đạt được tiếp tục trong phạm vi đã được giao; không cần một lần xin phép riêng cho mỗi bước đã đạt. Khi test lỗi/thiếu bằng chứng/có khó khăn ảnh hưởng nghiệm thu hoặc cần quyết định mới, dừng, hỏi và **chờ trả lời trước khi chạy tiếp hoặc chuyển task** theo [quy tắc thực hiện](execution-rules.md). Sự đồng ý tiếp tục không thay kết quả kiểm lại.

Quy chuẩn này bổ sung điều kiện bàn giao cho 55 step; không tạo AC sản phẩm mới, không thay 43 TC hoặc nới 59 GATE hiện có. Bằng chứng lịch sử trước mốc duyệt giữ rõ thời điểm/phạm vi; các lượt thực hiện mới phải theo chuẩn này.
