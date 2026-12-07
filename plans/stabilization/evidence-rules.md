# Quy chuẩn báo cáo từng bước, ảnh trước–sau và CURRENT

[Plan STAB](README.md) · [Quy tắc thực hiện](execution-rules.md) · [Nơi lưu bằng chứng](../../evidence/stabilization/README.md) · [Mẫu báo cáo](../../evidence/stabilization/templates/step-report.md) · [Kết quả test](../../docs/tests/stabilization/results.md)

Người dùng đã duyệt quy chuẩn này ngày 07/12/2026. Áp dụng cho mọi step STAB được thực hiện từ mốc duyệt, gồm bước chuẩn bị, tài liệu/thiết kế, backend và giao diện. Giữ nguyên bằng chứng lịch sử theo điều kiện nghiệm thu tại thời điểm đã chạy; không tạo ảnh hồi tố để coi việc cũ đã tuân thủ quy chuẩn mới. Lượt cập nhật quy chuẩn là công việc tài liệu, không tự khởi động STAB-01.

## 1. Một báo cáo cho mỗi bước, mỗi lượt thực hiện

Mỗi step có `report.md` trong thư mục riêng của lượt chạy. Báo cáo gồm đúng sáu phần theo mẫu:

1. Mã step, vấn đề cần giải quyết, AC/GATE/TC và đầu ra được giao.
2. Hiện trạng trước sửa: điều kiện, cách tái hiện, expected/actual, ảnh và log trước.
3. Thay đổi đã thực hiện: nội dung/cách sửa, file liên quan, quyết định được chốt nếu có.
4. Kết quả sau sửa: lặp lại tình huống trước đó, ảnh đối chiếu và nhận xét kết quả thực tế.
5. Bảng test: từng GATE/TC/biến thể bắt buộc, lệnh/thao tác, expected/actual, trạng thái và đường dẫn bằng chứng.
6. Kết luận: đủ điều kiện qua bước hay chưa, phần còn thiếu/chặn, tiến độ task và một việc tiếp theo.

Đầu báo cáo ghi thời điểm UTC+07:00, người thực hiện, branch/HEAD, phần diff/build trước và sau, môi trường/cổng/DB thử, vai trò/fixture và mốc thời gian server khi áp dụng. HEAD giống nhau nhưng có sửa chưa commit vẫn phải nhận diện được bản code/build tương ứng. Không ghi mật khẩu hoặc JWT.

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
            ├── before-768.png
            ├── after-768.png
            ├── before-1105.png
            ├── after-1105.png
            └── test-results.txt
```

Đây là ví dụ cấu trúc, không phải bằng chứng các file đã được tạo. Đặt tên bổ sung vai trò/TC khi có nhiều tình huống cùng viewport, ví dụ `before-768-student-menu.png`. Backend/tài liệu có thể dùng `before-api.png`, `after-api.png`, `before-doc.png`, `after-doc.png`.

Mỗi lần sửa hoặc kiểm lại sau một lượt đã kết luận dùng `run-02`, `run-03`…; giữ nguyên lượt cũ. Trong một lượt có thể cập nhật `report.md` từ đang làm đến kết luận, nhưng giữ ảnh/log đã thu. Sau khi kết luận, tạo lượt mới cho thay đổi/kết quả mới; bổ sung đính chính có ngày nếu cần, không ghi đè kết quả cũ. Lượt mới được dẫn lại ảnh trước gốc còn phù hợp, kèm lý do/source/fixture, không lấy ảnh sau giả làm ảnh trước.

Lưu ảnh và log cần để review bên cạnh báo cáo. `test-results.txt` ghi output thực tế và mã/lệnh kiểm; log dài có thể tách file, phải dẫn được tới bản còn giữ để review. Không chỉ dẫn tới log tạm đã xóa. Không tạo thư mục chạy hoặc điền PASS để giữ chỗ cho bước chưa làm.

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
Báo cáo và ảnh trước–sau: [link report.md của đúng lượt]
Thao tác/tài nguyên thử đang chạy: [trạng thái đã kiểm hoặc chưa xác minh]
Chặn / quyết định chờ: [...]
Next action: [một hành động hoặc một điều kiện chờ cụ thể]
```

Không đánh dấu cả task đạt chỉ vì một step đạt. Kết quả test đã chạy giữ đúng thực tế; nếu test đạt nhưng thiếu ảnh/báo cáo thì ghi rõ chưa đủ điều kiện qua bước, không đổi test thành Chưa chạy để che việc đã kiểm. Chưa đủ bằng chứng thì không chốt step/task Đạt.

## 5. Điều kiện được qua bước

Trước khi qua step phải đủ cả sáu điều kiện:

- Tất cả GATE/TC/biến thể bắt buộc của step và kiểm hồi quy áp dụng đều Đạt, đúng source/build.
- Có đủ cặp ảnh trước–sau và log gốc bắt buộc, điều kiện đối chiếu rõ, mọi link bằng chứng mở được.
- `report.md` hoàn chỉnh sáu phần, ghi actual và các quyết định liên quan.
- Nhật ký `evidence/stabilization.md` đã có mục và link tới báo cáo đúng lượt.
- Bảng kết quả đã cập nhật đúng test/tiến độ; không chốt task trước khi đủ mọi step và test của task.
- CURRENT đã ghi mốc mới, bằng chứng và đúng một Next action hoặc điều kiện chờ.

Thiếu một điều kiện thì chưa được qua bước. Bước đạt được tiếp tục trong phạm vi đã được giao; không cần một lần xin phép riêng cho mỗi bước đã đạt. Khi test lỗi/thiếu bằng chứng/có khó khăn ảnh hưởng nghiệm thu hoặc cần quyết định mới, dừng, hỏi và **chờ trả lời trước khi chạy tiếp hoặc chuyển task** theo [quy tắc thực hiện](execution-rules.md). Sự đồng ý tiếp tục không thay kết quả kiểm lại.

Quy chuẩn này bổ sung điều kiện bàn giao cho 55 step; không tạo AC sản phẩm mới, không thay 43 TC hoặc nới 59 GATE hiện có. Bằng chứng lịch sử trước mốc duyệt giữ rõ thời điểm/phạm vi; các lượt thực hiện mới phải theo chuẩn này.
