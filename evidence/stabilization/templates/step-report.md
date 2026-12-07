# Báo cáo bước [STEP] — [Tên đầu ra]

ĐÂY LÀ MẪU, CHƯA PHẢI BẰNG CHỨNG THỰC HIỆN. Sao nội dung vào thư mục lượt chạy thật rồi điền thông tin và link file đã tồn tại. Xóa hướng dẫn/placeholder sau khi điền; không tạo kết quả hoặc ảnh để giữ chỗ. Quy chuẩn nguồn: `plans/stabilization/evidence-rules.md`.

- Task/step và lượt: [STAB-xx / STAB-xx.yy / run-nn]
- Người thực hiện và thời gian bắt đầu/kết thúc (UTC+07:00): [điền thực tế]
- Branch/HEAD: [điền thực tế]
- Nguồn/diff/build trước và sau: [nhận diện hai bản và link snapshot/diff khi cần]
- Môi trường thử: [ứng dụng/cổng/proxy/DB/công cụ; không ghi secret]
- Vai trò/tài khoản thử và fixture: [ID thử; không ghi mật khẩu/JWT]
- Mốc server/cutoff/joinedAt/Deadline nếu áp dụng: [giá trị và cách xác minh]
- Phạm vi file đang xử lý và thay đổi local cần giữ: [điền thực tế]
- Bản Word của đúng step/lượt theo quy chuẩn mục 1.1: [link report.docx thật sau khi tạo; không đặt link giữ chỗ]
- Kiểm Word: [công cụ render, số trang đã xem, kết quả chữ/bảng/ảnh/font và đối chiếu nội dung; chỉ ghi khi đã thực hiện]

## 1. Mục tiêu, yêu cầu và phạm vi

- Vấn đề/mã lỗi: [điền]
- Spec/AC: [mã và link tới nguồn]
- GATE/TC và các biến thể bắt buộc của step: [liệt kê đầy đủ]
- Đầu ra cần review và giới hạn: [điền theo plan]
- Điều kiện vào đã kiểm: [task trước, môi trường/fixture, quyết định cần thiết]

## 2. Hiện trạng trước sửa

- Thao tác/cách tái hiện: [các bước cụ thể]
- Kết quả đúng cần đạt: [theo spec]
- Actual trước sửa: [quan sát thực tế; tái hiện/không tái hiện/thiếu điều kiện]
- Ảnh gốc/log/snapshot trước: [link file thật, thời điểm và nhận diện nguồn]

| TC / biến thể | Vai trò và fixture | Viewport hoặc công cụ | Thời điểm chụp | Ảnh trước và log gốc |
|---|---|---|---|---|
| [điền] | [điền] | [điền] | [điền] | [điền link thật] |

Nếu không tái hiện được hoặc thiếu bằng chứng bắt buộc: ghi chặn và câu hỏi ở phần 6, chưa tự sửa/chạy tiếp. Không lấy ảnh sau làm ảnh trước.

## 3. Thay đổi đã thực hiện

| File/phần thay đổi | Nội dung sửa | Vì sao đáp ứng AC | Diff/snapshot liên quan |
|---|---|---|---|
| [điền] | [điền] | [điền] | [link thật] |

- Quyết định được người giao việc chốt: [nội dung, thời điểm, nguồn; chỉ ghi khi có]
- Phần ngoài phạm vi được giữ lại: [nếu cần ghi rõ]

## 4. Kết quả sau và đối chiếu ảnh

- Bản code/build và thời điểm kiểm sau: [điền thực tế]
- Thao tác lặp lại: [cùng tình huống với trước]
- Khác biệt điều kiện trước/sau và cách bảo đảm tương đương: [ghi rõ nếu có]
- Actual sau sửa: [quan sát thực tế]

| TC / biến thể | Điều kiện đối chiếu | Ảnh trước | Ảnh sau | Log gốc và nhận xét thực tế |
|---|---|---|---|---|
| [điền] | [vai trò/fixture/viewport hoặc công cụ] | [link thật] | [link thật] | [link và nhận xét] |

Chèn cặp ảnh trước–sau có chú thích để xem trực tiếp khi file thật đã tồn tại. Lặp bảng/ảnh cho đủ mọi biến thể bắt buộc. Ảnh API/DB/test/tài liệu phải là ảnh kết quả thực và có output/diff gốc đi kèm.

Khi tạo `report.docx`, giữ đủ sáu phần và nhúng các ảnh này vào tài liệu, không chỉ đưa link. Chú thích Trước/Sau, mã lỗi/TC, vai trò/fixture, thời điểm và viewport/công cụ; bước setup/khảo sát ghi đúng trước–sau kiểm/setup, không tự gọi là bug đã sửa.

## 5. Bảng test và kết quả thực tế

| GATE / TC / biến thể | Lệnh hoặc thao tác | Expected | Actual | Trạng thái | Log/ảnh |
|---|---|---|---|---|---|
| [điền] | [điền] | [theo spec/test] | [kết quả thực] | [Đạt / Không đạt / Chưa chạy] | [link thật] |

- Các phép kiểm hồi quy áp dụng và kết quả: [liệt kê và link log]
- Test bắt buộc còn thiếu/skipped hoặc không đủ điều kiện: [liệt kê, lý do]
- File output test gốc: [link test-results.txt hoặc các file output thật]
- Test đã chạy đạt nhưng bằng chứng/bàn giao còn thiếu: [ghi rõ; chưa được chốt bước]

Không điền Đạt khi chưa kiểm. Không dùng ảnh thay test quyền/transaction/trạng thái/thời gian. Nếu test lỗi hoặc thiếu điều kiện, ghi đúng trạng thái, dừng hỏi và chờ quyết định.

## 6. Kết luận, chặn và tiếp tục

- Kết quả test của step: [mã/trạng thái và biến thể còn thiếu]
- Bước đủ điều kiện qua chưa: [có/chưa; lý do và bằng chứng]
- Tiến độ task: [số GATE đủ điều kiện Đạt / tổng GATE bắt buộc]
- Khó khăn/chặn: [expected, actual hoặc điều kiện thiếu, ảnh hưởng]
- Phương án và quyết định đang hỏi: [câu hỏi cụ thể nếu có; chờ trả lời]
- Kết quả kiểm lại sau quyết định: [chỉ ghi khi đã chạy thật, dẫn đúng lượt]
- Tài nguyên thử đang chạy/đã dọn và phần còn dở: [PID/cổng/fixture đã xác minh]
- Next action: [một hành động trong phạm vi được giao hoặc chờ đúng quyết định]

Checklist trước khi chốt:

- [ ] Đủ mọi test/biến thể bắt buộc và hồi quy áp dụng Đạt, đúng source/build.
- [ ] Đủ ảnh trước–sau, log gốc và điều kiện đối chiếu; link đều mở được.
- [ ] Báo cáo đủ sáu phần, actual và quyết định có nguồn.
- [ ] Với lượt áp dụng quy chuẩn Word: report.docx đã tạo, đủ ảnh/nội dung, đã render/xem từng trang, không lộ secret và kết luận khớp report.md/results.
- [ ] Đã gửi trong chat trạng thái step, việc đã làm, kết quả đạt/tổng/phần chưa chạy, ảnh đối chiếu chính và link Word thực tế/report.md.
- [ ] Nhật ký evidence có mục đúng task/step/lượt và link báo cáo này.
- [ ] Bảng kết quả phản ánh đúng tiến độ; chưa chốt task khi còn step/test thiếu.
- [ ] CURRENT đã cập nhật mốc, bằng chứng và một Next action/điều kiện chờ.

Chỉ được qua bước khi đủ toàn bộ checklist. Thiếu điều kiện thì giữ kết quả thực, ghi chặn, hỏi và chờ trả lời; không tự chuyển task. Mẫu này không phải một lượt chạy, các ô trống không phải kết quả kiểm.
