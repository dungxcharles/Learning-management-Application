# STAB-07 — Sidebar, header và menu tài khoản

Đã hoàn thành **4/4 GATE** ở phạm vi khung điều hướng và tài khoản. AC-NAV-02/03 Đạt; nội dung global/Notifications và TC-NAV-01/04 toàn luồng chờ các task sau. STAB-08 chưa triển khai.

| Bước | Kết quả | Hồ sơ |
|---|---|---|
| 07.01 | 51/51 browser, build | [Word12trang](STAB-07.01/run-01/report.docx), [report](STAB-07.01/run-01/report.md) |
| 07.02 | 33/33 browser,22/22 API,build | [Word12trang](STAB-07.02/run-01/report.docx), [report](STAB-07.02/run-01/report.md) |
| 07.03 | 49/49 browser,17/17 API,9/9 Auth,build | [Word13trang](STAB-07.03/run-02/report.docx), [report](STAB-07.03/run-02/report.md), [kiểm13/13trang](STAB-07.03/run-02/document-validation.json) |
| 07.04 | 120/120 browser, 37/37 API/dữ liệu, 69/69 frontend, build | [Word 14 trang](STAB-07.04/run-01/report.docx), [report và test tay](STAB-07.04/run-01/report.md), [kiểm từng trang](STAB-07.04/run-01/document-validation.json) |

Lịch sử: [03/run-01 lỗiProfile](STAB-07.03/run-01/report.md) giữ Khôngđạt; userđãđồngýpatch, run-02kiểmlạiĐạt. [Wordcheckpoint10trangchờPassword](STAB-07.03/run-02/report-awaiting-password.docx) giữnguyên; thao tácngườidùngđãđượcxácnhậnởrun-02, khôngcònchờPassword. Gói mã nguồn/hồ sơ đã push lên origin/feat/stab07-complete tại4848f7c theo yêu cầu ngày10/12/2026; lượt ghi bàn giao Git nằm trong commit tài liệu tiếp theo.

Test tay ở http://localhost:15190/login; mở lớp STAB07 Shell Regression. Teacher id8 và Student id9 là tài khoản thử riêng, mật khẩu hiện hành lưu ngoài repo. Tên đã khôi phục; lớp5/join giữ để thử. Ba route global hiện trang chờ là đúng phạm vi07. [Kết quả hồi quy cuối](STAB-07.04/run-01/handoff-validation.json).
