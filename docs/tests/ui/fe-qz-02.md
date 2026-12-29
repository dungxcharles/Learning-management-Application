# FE-QZ-02 — Quiz (Student): danh sách và làm bài

[Danh mục kiểm thử UI](README.md) · [Plan FE-QZ-02](../../../plans/ui/fe-qz-02-quiz-student.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) QZ-04..08, CL-06, §5.2, §9.3, mockup `05-quiz-take-student.png`; [ui-spec](../../../docs/ui-spec.md) §6.4.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-QZ-02-01` | Quiz Quick Check chưa làm | Bắt đầu, chọn vài đáp án, F5 | Quay lại đúng Attempt, đáp án và thứ tự giữ nguyên. |
| `TC-FE-QZ-02-02` | Đang làm, còn 1 câu trống | Bấm Nộp bài | Hiện cảnh báo đúng câu có số câu trống; Hủy thì tiếp tục làm. |
| `TC-FE-QZ-02-03` | Đang làm Quick Check | Chờ hết giờ | Đáp án khóa, hiện thông báo thu bài, rồi sang kết quả. |
| `TC-FE-QZ-02-04` | Quiz đã `Submitted` | Mở lại link làm bài | Không làm lại được, chuyển tới kết quả. |
| `TC-FE-QZ-02-05` | Student bấm nộp rồi sang trang khác ngay | Server trả `500`; mất mạng; server đã nhận nhưng mất phản hồi; hết giờ; thành công; đăng xuất giữa chừng | `500`: báo chưa nộp, mở lại Quiz để nộp. Mất mạng: báo có thể đã nộp. Server đã nhận: báo nộp thành công. Hết giờ: báo đang thu bài. Đăng xuất: không có toast. Chỉ có một request nộp. |
