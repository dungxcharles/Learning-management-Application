# Quy tắc thực hiện đợt STAB

[Mục lục plan](README.md) · [Spec nguồn](../../docs/stabilization/spec.md) · [Bộ test](../../docs/tests/stabilization/README.md) · [AGENTS](../../AGENTS.md)

## 1. Thực hiện đúng spec và đúng việc được giao

Spec STAB v1.1 Phần A là nguồn hành vi của đợt; phần baseline không được thay vẫn áp dụng theo Spec gốc. Plan mô tả cách làm, test lấy expected từ spec. Không tự đưa Phần B vào code. Không sửa spec/AC để hợp thức hóa code đang có. Khi spec và thiết kế/code lệch nhau, ghi rõ điểm lệch để hỏi nếu ảnh hưởng nghiệm thu.

Mở CURRENT, kiểm branch/HEAD/diff và đúng task/step trước khi làm. Nhánh hiện có là `feat/stabilization-navigation`; không tạo nhánh hoặc đổi Git chỉ vì đọc plan. Giữ thay đổi local, dữ liệu và server người dùng; chạy trên DB thử UTF-8/cổng/fixture riêng đã nhận diện.

## 2. Trình tự và điều kiện được qua

Thứ tự mặc định: STAB-00 → 01 → 02 → 03 → 04 → 05 → 06 → 07 → 08 → 09 → 10 → 11 → 12. Cột Cần trước nêu phụ thuộc kỹ thuật; không dùng tính độc lập của task khác để né một chặn đang chờ quyết định. Chỉ thực hiện các task đã được giao trong chat; yêu cầu soạn tài liệu không tự cấp quyền code.

Mỗi step có mã và phép kiểm trong file task. Mỗi task có một file test với danh sách GATE bắt buộc. Đủ tất cả GATE, mọi biến thể TC trong phạm vi và test hồi quy đã xác định đều Đạt, có actual/evidence đúng source/build thì mới được qua task. Chặng chỉ đạt khi mọi task của chặng đạt. Đợt chỉ đạt sau STAB-12 với đủ 43 TC và 20 AC. Kết quả cũ chỉ dùng lại khi chứng minh cùng source/build và phần liên quan không đổi; thay đổi liên quan phải kiểm lại.

Mọi step thực hiện từ mốc duyệt 07/12/2026 còn phải đủ [quy chuẩn báo cáo, ảnh trước–sau và CURRENT](evidence-rules.md): report.md theo từng step/lượt, ảnh/log thực, nhật ký evidence, kết quả và CURRENT đã cập nhật. Từ mốc bổ sung [báo cáo Word sau mỗi step](evidence-rules.md#11-file-word-báo-cáo-sau-mỗi-step), có thêm report.docx cùng thư mục, nhúng ảnh trước–sau, ghi các bước xử lý/kết quả, kiểm từng trang rồi gửi link và ảnh chính ngay trong chat. Đạt test nhưng thiếu bàn giao thì chưa được qua step. Dùng [mẫu sáu phần](../../evidence/stabilization/templates/step-report.md); không tạo ảnh hồi tố hoặc thay trạng thái lượt cũ chỉ vì quy chuẩn mới.

Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc đều chặn việc qua step/task. Không dùng N/A, giảm expected, xóa test, mock dữ liệu nghiệm thu hoặc số PASS lịch sử để vượt gate. Nếu cần thay đổi tập test do phạm vi, dừng để người giao việc chốt bằng yêu cầu mới; không tự đổi tập rồi đánh dấu đạt.

Ở bước khảo sát/tái hiện, expected là thu được đúng hiện trạng và bằng chứng; quan sát bug đã biết không được ghi là bug đã sửa. Test hậu sửa phải đạt hành vi đúng spec. Lỗi bất ngờ của build/test nghiệm thu là chặn, cần hỏi; không âm thầm chạy tiếp hoặc sửa hàng loạt sau kết quả không đạt.

## 3. Dừng, hỏi và chờ quyết định

Dừng ngay tại step khi có một trong các tình huống:

- Test bắt buộc không đạt, không chạy được hoặc không tạo được điều kiện/fixture bắt buộc.
- Không tái hiện được lỗi hoặc không lấy được ảnh trước–sau/log/bằng chứng bắt buộc theo quy chuẩn.
- Spec, thiết kế API/ERD, testcase hoặc thực tế mâu thuẫn và ảnh hưởng kết quả nghiệm thu.
- Khó khăn chưa giải quyết được trong phạm vi/phương án đã chốt; cần đổi nghiệp vụ, quyền, API/schema dùng chung, dependency hoặc phạm vi để xử lý.
- Cần tác động dữ liệu/server có sẵn hoặc có rủi ro mất thay đổi của nhóm ngoài việc được giao.

Lưu kết quả là Không đạt hoặc Chưa chạy, ghi CURRENT và evidence rồi hỏi theo mẫu:

```text
Đang dừng tại: [task/step].
Test/AC liên quan: [...].
Mong đợi: [...].
Thực tế hoặc điều kiện thiếu: [...], bằng chứng: [...].
Ảnh hưởng nếu tiếp tục: [...].
Phương án đề xuất và lựa chọn khác (nếu có): [...].
Cần bạn quyết định: [...].
```

Chờ câu trả lời rõ ràng trước khi chạy tiếp step bị chặn hoặc chuyển task. Không tự coi im lặng/hết thời gian là đồng ý. Không chuyển việc khác để né chặn. Sau khi được chốt, cập nhật quyết định vào evidence/tài liệu bị ảnh hưởng, chỉ làm phần đã được đồng ý và chạy lại test cần thiết. Được đồng ý tiếp tục không đồng nghĩa test đã Đạt.

Những lựa chọn triển khai thông thường đã nằm trong spec/phạm vi và không gây chặn được xử lý trong step; không cần hỏi lại yêu cầu đã chốt. Hợp đồng dùng chung cần người phụ trách chốt theo AGENTS trước code phụ thuộc; trình phương án cụ thể có thể review.

## 4. Test và bằng chứng

Với phần việc cần chạy ứng dụng, thực hiện [trình tự chuẩn bị môi trường và browser trong chat](evidence-rules.md#0-chuẩn-bị-môi-trường-rồi-thao-tác-trên-trình-duyệt-trong-chat): xác minh cấu hình/tài nguyên → tự khởi động đủ database/backend/frontend và phụ thuộc cần thiết → kiểm đường chạy local → thao tác và lấy bằng chứng bằng trình duyệt trong chat → sửa và kiểm lại. Lưu hiện trạng cấu hình trước khi đổi; ảnh UI trước sửa lấy sau khi môi trường sẵn sàng. Dùng quyền đã được cho phép, giữ dữ liệu/server người dùng, không tự chuyển Full Access hay desktop. Quy trình này không miễn GATE, ảnh trước–sau hoặc điều kiện dừng hỏi.

43 TC trong `docs/tests/stabilization/cases.md` là kịch bản sản phẩm. GATE theo task tách rõ kiểm tài liệu, schema/harness, backend, shell và browser; không biến một gate thành PASS cho TC tích hợp chưa chạy. Đặc biệt STAB-06 chưa chốt producer/endpoint, STAB-07 chưa chốt trang toàn cục/Notifications, STAB-10 chưa chốt click/layout UI.

Khi triển khai code, bổ sung test tự động có ý nghĩa cho hành vi/quyền/transaction/state cần bảo vệ bằng công cụ sẵn có; ghi tên file và lệnh chạy trong evidence. UI form/menu/overflow/focus vẫn cần kiểm browser thật. Không viết test chỉ so tên khóa hoặc lặp đúng công thức của implementation. Không thêm dependency để chạy test khi chưa được chốt nếu đó là thay đổi ngoài phạm vi.

Các lệnh frontend hiện có chạy trong `frontend`: `npm run test:documents`, `npm run test:quiz`, `npm run test:progress`, `npm run build`. Test mới phải có lệnh cụ thể được ghi khi tạo. Backend `mvn test`/`mvn clean test` dùng Maven/JDK và cấu hình DB thử đã xác minh ở STAB-01; không đoán PATH, mật khẩu hoặc host/cổng từ lịch sử. Không chạy hai suite ghi cùng DB; không ghi secret vào log.

Mỗi phép kiểm lưu source/build/diff, môi trường/fixture, thao tác/lệnh, expected/actual, trạng thái, log/ảnh và người thực hiện. Testcase Markdown mới được soạn chưa phải test code hoặc kết quả thực thi. [Bảng kết quả](../../docs/tests/stabilization/results.md) giữ kết quả hiện hành; [evidence](../../evidence/stabilization.md) giữ lịch sử. CURRENT ghi mốc đang làm và một Next action hoặc điều kiện chờ.

[Bằng chứng từng step](../../evidence/stabilization/README.md) lưu ở `evidence/stabilization/<TASK>/<STEP>/run-nn/`. Thu trước khi sửa, sau đó chạy lại cùng tình huống; ghi đủ điều kiện/TC/biến thể, giữ ảnh gốc và log. UI có cặp ảnh đủ viewport/vai trò bắt buộc; backend/tài liệu có ảnh kết quả thực kèm output/diff gốc. Kiểm lại sau lượt đã kết luận dùng run mới, không ghi đè lịch sử. Báo cáo và CURRENT thực hiện theo các mốc trong [quy chuẩn](evidence-rules.md).

## 5. Kết thúc phiên

Review diff và kiểm output của step, lưu evidence theo TEAMWORK, cập nhật CURRENT và bảng kết quả. Khi có sửa UI, cập nhật chỉ mục UI/evidence UI phù hợp phần thực hiện. Chỉ dọn fixture/file/PID của lượt thử có nhận diện; giữ dữ liệu/server người dùng. Bàn giao để review, không tự commit/push/merge khi chưa được giao.

CURRENT cập nhật khi bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi bị chặn và cuối phiên: ghi step/tiến độ test, link báo cáo/ảnh, phần còn dở/tài nguyên đang chạy và đúng một Next action. Bước đủ test và bàn giao được tiếp tục trong phạm vi đã giao; gặp chặn phải hỏi và chờ, không tự chuyển task để né vấn đề.
