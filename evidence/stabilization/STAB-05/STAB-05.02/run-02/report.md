# STAB-05.02 — Keyboard, quyền và lớp trống Đạt

Codex, 09/12/2026 00:17 UTC+07:00. STAB-05.02, run-02. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

TC-STAB-UI-05. Người dùng đồng ý chạy lại với điều kiện đợi Empty visible trước AX/count/ảnh. Không sửa mã ứng dụng,không đổi expected hoặc miễn test. Teacher1/Student4,lớp5 trống vàlớp6/Document8 trong localhost QA riêng.

## 2. Hiện trạng trước xử lý

Readiness09/12/2026 00:12 GMT+7 xác nhận frontend200,backend/proxy401 khi chưa login vàDBUTF8;metadata/membership5/6 đúng. Hash nguồn vàbundle index-D5aUYBGM.js trùngrun-01. Lượt cũ có9 quan sátĐạt,1 assertionfalse vìAX cònLoading dùảnh sau đãEmpty. Giữlog/báocáo cũ,phiên127.0.0.1 và dữ liệu người dùng.

## 3. Các bước thực hiện

1. Lưu quyết định run-02;kiểm nguồn/bundle/fixture không đổi,chỉ dùng lại9 quan sát đãĐạt. Không đưa assertionfalse cũ vào tậpĐạt.

2. Student Enter chọn Preview đúngDocument8,Escape đóng mẫu;Enter chọn Download nhậnPDF1458byte từbrowser,hashSHA-256 đúng bản gốc. Không dùngAPI thay thao tác bàn phím.

3. Từmenu đangmở,chuyểnSPA quaClasses vào lớp5/Documents. VớiStudent vàTeacher,đợi đúngtextEmpty visible trước chụp,rồireload/đợiEmpty lại. Cảhai lần menu0,options0,loading=false;không menu mồcôi.

4. Đối chiếu metadata sau kiểm trùng trước cho cảhai vai trò. Mã/bundle không đổi,không chạy lại test/build có kếtquả hợp lệ. Resetviewport,giữQA đểbước tênlớp dài;hoàn thiệnWord bằng xửlý nền.

## 4. Đối chiếu trước và sau

Trước Enter — Student4, lớp6/Document8,1105×720;09/12/2026 00:13:19 GMT+7. Mã không đổi.

![Trước Enter — Student4, lớp6/Document8,1105×720;09/12/2026 00:13:19 GMT+7. Mã không đổi.](before-student-preview-1105.jpg)

Sau Enter mở đúng Preview mẫu — Student4, lớp6/Document8,1105×720;09/12/2026 00:13:20 GMT+7. Mã không đổi.

![Sau Enter mở đúng Preview mẫu — Student4, lớp6/Document8,1105×720;09/12/2026 00:13:20 GMT+7. Mã không đổi.](after-student-preview-1105.jpg)

Trước reload, đã đợi Empty — Student4, lớp5 trống,1105×720;09/12/2026 00:14:25 GMT+7. Mã không đổi.

![Trước reload, đã đợi Empty — Student4, lớp5 trống,1105×720;09/12/2026 00:14:25 GMT+7. Mã không đổi.](before-student-empty-1105.jpg)

Sau reload, đã đợi Empty — Student4, lớp5 trống,1105×720;09/12/2026 00:14:27 GMT+7. Mã không đổi.

![Sau reload, đã đợi Empty — Student4, lớp5 trống,1105×720;09/12/2026 00:14:27 GMT+7. Mã không đổi.](after-student-empty-1105.jpg)

Trước reload, đã đợi Empty — Teacher1, lớp5 trống,1105×720;09/12/2026 00:14:50 GMT+7. Mã không đổi.

![Trước reload, đã đợi Empty — Teacher1, lớp5 trống,1105×720;09/12/2026 00:14:50 GMT+7. Mã không đổi.](before-teacher-empty-1105.jpg)

Sau reload, đã đợi Empty — Teacher1, lớp5 trống,1105×720;09/12/2026 00:14:51 GMT+7. Mã không đổi.

![Sau reload, đã đợi Empty — Teacher1, lớp5 trống,1105×720;09/12/2026 00:14:51 GMT+7. Mã không đổi.](after-teacher-empty-1105.jpg)

Ba cặp ảnh mới cùngrole/fixture/1105×720,trước–sau thao tác trên cùngmã. Preview làmetadata mẫu của prototype;không nghiệmthu renderPDF thật. Hai cặpEmpty đều thu sauwaitvisible,nênAX/count/ảnh phảnánh trạngthái đã ổnđịnh. Lỗi phépkiểm run-01 không đượcsửa hồi tố thànhPASS.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Teacher keyboard | Tab/Enter/Arrow/Escape/focus đúng | 5 quan sát từrun-01 được dùnglại cóhash khớp;4mục,Arrowvòng,Escape trảtrigger,EnterPreview đúng. | Đạt |
| Student keyboard/quyền | Chỉ2mục,Arrow/Escape/focus đúng | 4 quan sát từrun-01;Download/Preview,khôngEdit/Delete/Upload,Escape trảtrigger. | Đạt |
| Student Enter | ĐúngPreview vàPDF từ bànphím | 2/2 mới:PreviewDocument8,PDF1458byte/SHA-256 khớp bản gốc. | Đạt |
| Empty hai vai trò | Sauwait/reload khôngmenu thừa | 2/2 mới:Emptyvisible,loading=false,menu0/options0 choTeacher/Student. | Đạt |
| Dữliệu/nguồn | Không thay ngoài fixture | Metadata sauGET trùngtrước;nguồn/bundle khôngđổi,không sửa quyền/dependency. | Đạt |
| GATE05-02 | ĐủUI-05 vàhồsơ | 13/13 quan sát cùngsource/build;run-01 giữnguyên. Hồiquy05.04 cònchờ. | Đạt |

[Quyết định mở lượt mới](resume-decision.json), [Runtime/fixture trước](runtime-before.json), [Kết quả tổng13/13](browser-results.json), [Bốn quan sát chạy mới](new-observations.json), [Metadata sau kiểm](fixture-after.json), [Chứng minh dùng lại9kếtquả](reused-evidence.json), [PDF thật tải bằngEnter](student-enter-download.pdf), [Run-01 giữ nguyên](../run-01/report.md)

Không sửa ứng dụng hoặc nghiệmthu Preview renderPDF thật. Không chạy mới frontend/backend suite vìsource/build khôngđổi;không dùng test cũ thay bốn quan sát chạy mới. AC-STAB-05 đã cóUI-04/UI-05 Đạt,giữchờ hồiquy05.04 đểchốt. Không stage/commit/push,không đổi phiên/dữliệu127.0.0.1.

## 6. Kết luận và tiếp tục

GATE-STAB-05-02 Đạt sau kiểm tài liệu/bàn giao;STAB-05 đạt2/4GATE,tổng23/59kiểm gồm tài liệu/setup và6/20AC Đạt. Tiếp theo05.03 tênlớp150ký tự/chuỗi khôngkhoảngtrắng choTeacher/Student tại768/1105/1920. Giữrun-01,fixture/membership vàdịchvụ;QA localhost đangTeacher1,lớp5,viewportreset. Không commit/push.
