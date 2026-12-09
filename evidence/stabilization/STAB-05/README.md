# STAB-05 — Menu Document và tên lớp dài

Tiến độ **4/4 GATE Đạt**, hoàn tất09/12/2026:menu,keyboard/quyền/Empty,tên lớp150ký tự vàhồi quy cuối đủ bằng chứng. AC-STAB-05/06 Đạt; tổng25/59kiểm gồm tài liệu/setup,8/20AC sản phẩm.

| Step/lượt | Kết quả | Hồ sơ |
|---|---|---|
| 05.01/run-01 | Chưa đủ nghiệm thu do công cụ Download ngắt; giữ nguyên lịch sử | [Report](STAB-05.01/run-01/report.md), [Word8trang](STAB-05.01/run-01/report.docx) |
| 05.01/run-02 | Đạt:24/24 thao tác,scroll4/4,6 cặp ảnh khớp điều kiện; metadata giữ nguyên | [Report](STAB-05.01/run-02/report.md), [Word8trang](STAB-05.01/run-02/report.docx), [kiểm Word](STAB-05.01/run-02/document-validation.json), [bàn giao](STAB-05.01/run-02/handoff-validation.json) |
| 05.02/run-01 | Chưa nghiệm thu:9/10 quan sát,Teacherempty cần wait/kiểm lại;StudentEnter/empty chưa chạy | [Report](STAB-05.02/run-01/report.md),[Word5trang](STAB-05.02/run-01/report.docx),[đề xuất](STAB-05.02/run-01/resume-proposal.json),[kiểm bàn giao](STAB-05.02/run-01/handoff-validation.json) |
| 05.02/run-02 | Đạt13/13:4 mới+9 cùngsource/build;Empty sauwait/reload đúng,StudentEnterPreview/Download đúng | [Report](STAB-05.02/run-02/report.md),[Word5trang](STAB-05.02/run-02/report.docx),[kiểmWord](STAB-05.02/run-02/document-validation.json),[bàn giao](STAB-05.02/run-02/handoff-validation.json) |
| 05.03/run-01 | Đạt:12biến thểlist+12Enter/detail,tên150/validation giữnguyên,FE69/69/build | [Report](STAB-05.03/run-01/report.md),[Word12trang](STAB-05.03/run-01/report.docx),[kiểmWord](STAB-05.03/run-01/document-validation.json),[bàn giao](STAB-05.03/run-01/handoff-validation.json) |
| 05.04/run-01 | Chưa chốt:24/24chuột,6layout,4scroll,2rolekeyboard,API10/10 đạt;chờxóaQA20 | [Report](STAB-05.04/run-01/report.md),[Word8trang](STAB-05.04/run-01/report.docx),[kiểmWord](STAB-05.04/run-01/document-validation.json),[bàn giao](STAB-05.04/run-01/handoff-validation.json) |
| 05.04/run-02 | Đạt:đã xóa đúngQA20theo xác nhận;6/6kiểm sauxóa,giữ mọi dữliệu khác;dùng lại hồi quy cùng mã | [Report](STAB-05.04/run-02/report.md),[Word4trang](STAB-05.04/run-02/report.docx),[kiểmWord](STAB-05.04/run-02/document-validation.json),[bàn giao](STAB-05.04/run-02/handoff-validation.json) |

Người dùng đồng ý mở lượt mới; không miễn test. Mã/bundle không đổi nên dùng lại8 thao tác và log Documents9/9,frontend69/69 (9 là tập con),build từrun-01 có hash xác minh.16 thao tác còn thiếu chạy mới qua browser;4 Download nhận file thật/hash đúng. Preview chỉ prototype metadata; Edit/Delete-Confirm rồi Cancel, không xóa vĩnh viễn.

Giữ lớp6/7/8,Document8–18 và toàn dữ liệu/phiên127.0.0.1 người dùng. Runtime đầu lượt23:40 ngày08/12/2026 GMT+7:15174/18080/Docker5433 healthy,DBUTF8;không restart/reset. Metadata sau kiểm trùng trước. QA localhost/tab5 được giữ để05.02,viewport reset. Word xử lý nền container không mạng,không mở Word/desktop. Không stage/commit/push STAB-03/04/05.

05.02 không sửa source/build.ẢnhsauTeacherempty đã hiệnEmpty nhưngAX lấytrướcảnhcònLoading;giữrawassertionfalse,không gánlỗiứngdụng.Chờngườidùngchốt mởrun-02 vớiwait Empty visible rồi kiểmTeacherempty/StudentEnterPreview/Download/empty,không qua05.03.Student4 đãjoinhai lớpQA5/6,giữmembershipvàphiênlocalhostđểkiểmtiếp.

Lượt05.02/run-02 hoàn tất theo đồngý người dùng:đợi Emptyvisible rồi mớiAX/count/ảnh,cảhai vai trò khôngLoading/menu/options saureload.PDFStudent1458byte/hash đúng.Quyếtđịnh/nguồn/logtrongrun-02;run-01khôngghiđè.Không sửa ứngdụng,khôngmởWord/desktop;tiếp05.03.

05.03 sửaClassListPage/ClassDetailPage vàCSSscoped riêng;không đổiCSS/service/backend chung. Ảnhgốc trước sửa đượcgiữ;12frame sau chậm khôngdùng chốt,đã chụp mới đủ18nhóm bằngTab.screenshot trong cùngbrowser. Runtime cũ đãdừng sau giánđoạn;khởi động lại đúngcontainer/DB/file-store cũ,khôngreset/schema. Lượt09/12xácnhận69test/build,12/12trangWord/24ảnh vànguồnasset. Tiếp05.04,khôngcommit/push.
