# STAB-07.03 — Kiểm lại Profile và phiên

Lỗi lưu tên cũ đã sửa theo quyết định được duyệt. 42/42 kiểm browser,10/10 kiểmAPI,9/9Auth vàbuild đều Đạt. Teacher/Student lưu được tên mới,header đổi ngay,F5giữ đúng; JWTcũ sauSignout bị401. Bước03 vẫn đang kiểm: còn thao tác đổi mật khẩu tài khoản thử do người dùng thực hiện, chưa chốtGATE03 hoặc bắt đầu04.

Codex; feat/stabilization-navigation, HEAD827bc51 vàdiff local; bắt đầu2026-12-10T02:19:39.697621+07:00; checkpoint2026-12-10T02:27:01.771508+07:00; localhost15190/backend18090/DBthử15436. Đây là báo cáo tiến độ của lượt đang mở.

[Báo cáo Word](report-awaiting-password.docx).

## 1. Mục tiêu và phạm vi

Tiếp tục07.03/GATE-STAB-07-03 sau khi người dùng trả lời tôi đồng ý với phương án sửaProfile ởrun-01. Kiểm lạiTC-STAB-NAV-03 vàphần phiên hiện có củaNAV-04: menu/keyboard,Profile/password,Signout/tokeninvalid vàđổi tài khoản. Chưa chốt toàntask07 hoặcNAV01/04tích hợp toàncục.

## 2. Hiện trạng trước sửa

Giữ nguyênrun-01Khôngđạt. Đầu run-02 xác minh app200/APIunauth401, haiUserthử vẫn têncũ. Chụp ProfileTeacher/Student trước patch, lưu source/hash vàquyếtđịnh. Teacherid8/studentid9 nằm trênDBthử; không sửa tài khoảnngười dùng.

Nguyên nhân đã xác định: getCurrentUser tạoobjectJSONmới ởmỗi render; effectProfile phụthuộcobjectnênreset ôtên vềcachecũ khiđang nhập. Mật khẩu/JWT được giữ ngoài repository, không có trongbáocáo.

## 3. Thay đổi và kiểm lại

Chỉ áp bảnfix đãduyệt ởProfilePage.jsx: dependencycurrentUser được thay bằngcurrentUser?.id/currentUser?.displayName. Formđang nhập khôngbịreset vìmột objectmới có cùngid/tên; khi user hoặc tênđãlưu thayđổi, formvẫn đồngbộ. Khôngđổi endpoint/quyền/validation/passwordrule.

Mỗi vai trò: nhập tên mới vàđọc lại trướcSave; SaveProfile; kiểmheader đổi ngay; F5; mởmenu bằngchuột,Arrow/Home/End,Tab/Escape/focus vàViewprofile; Signout bằngkeyboard choTeacher,chuột choStudent. LoginStudent sauTeacher vàTeacher sauStudent khônglẫnaccount.

APIđộc lập: tokenđãxácnhận200 trướcSignout của từngUser đều401 sauUIlogout. Loginlại vàGET/users/me trảđúngUser,tênmới. ChuẩnbịtokenTeacher đanghợplệ đểđối chiếusauđổimậtkhẩu; chưa thực hiện đổi mật khẩu.

## 4. Ảnh và kết quả trước–sau

Hai cặpProfile dùngcùngUser vàảnhgốc cókíchthướcđượcghi rõ. Ảnhafterlấy sauSave thànhcông; F5 cóexpected/actualriêng, khôngchỉsuytừảnh. MenuvàLogin làkết quảthao tác thực, khôngảnhdựng.

![Trước sửa — ProfileTeacher giữ tên cũ. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:20:15+07:00; cùngfixturecho từngcặp.](before-teacher-profile.jpg)

![Sau sửa vàSaveProfile — Teacher lưu tên mới, header cập nhật ngay; F5 đã kiểm giữ đúng. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:21:30+07:00; cùngfixturecho từngcặp.](after-teacher-profile.jpg)

![Trước sửa — ProfileStudent giữ tên cũ. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:20:12+07:00; cùngfixturecho từngcặp.](before-student-profile.jpg)

![Sau sửa vàSaveProfile — Student lưu tên mới, header cập nhật ngay; F5 đã kiểm giữ đúng. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:22:43+07:00; cùngfixturecho từngcặp.](after-student-profile.jpg)

![Teacher — menu chỉViewprofile/Signout; keyboard/Tab/Escape vàfocus đã kiểm. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:22:05+07:00; cùngfixturecho từngcặp.](after-teacher-menu.jpg)

![Student — menu cùng hai mục; Signout bằngchuột đã kiểm. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:22:44+07:00; cùngfixturecho từngcặp.](after-student-menu.jpg)

![SauSignout — quay vềLogin; JWTcũ của cảhaiUser đã bịservertừ chối401. Ảnh gốc1105×840px, ghi lúc2026-12-10T02:22:47+07:00; cùngfixturecho từngcặp.](after-student-logout.jpg)

## 5. Bảng kiểm và phần còn thiếu

Tổng42/42browserđãchạy và10/10API đềuĐạt; khônggộp9unitAuththànhbrowser. Chưa chạyfullfrontend69/69ởhồi quy04 hoặcfullbackendvìbackendkhôngđổi. PhépkiểmPasswordbắt buộccònthiếu, khôngđiềnN/AhoặcĐạt thaychochưa thực hiện.

| Nhóm kiểm | Expected và Actual | Kết quả |

|---|---|---|

| TeacherProfile | Tênnhậpgiữđúng; Savecậpnhậtheader/input; F5giữtên;formpasswordcòntồn tại. | 5/5Đạt |

| TeacherMenu/logout | Đúng2mục; keyboard/Tab/Escape/focus; Viewprofile; nofooter; Signoutkeyboard→Login. | 14/14Đạt |

| StudentProfile/đổiaccount | KhôngcònTeacher; đúngStudent; tênnhập/Save/header/F5/formđúng. | 7/7Đạt |

| StudentMenu/logout | Hai mục/keyboardđúng; Signoutchuột→Login. | 14/14Đạt |

| Guard/vềTeacher | Loggedout/profile→Login; loginTeacherkhôngcóStudentcũ. | 2/2Đạt |

| APIđộc lập | 2JWTcũ→401; login/me/tênmới/Userkhớpcho2vai trò. | 10/10Đạt |

| Authvàbuild | Auth9test,0fail/skip; build thànhcông; gitdiff--check sạch. | Đạt |

| Đổi mật khẩu | Formđãmở đúngTeacher; chưa nhập/submithoặckiểm tokenxoay sauđổi. | Chưa chạy |

| GATE03/07.04 | GATE03chưachốt;04chưa bắt đầu. | Chờ |

## 6. Checkpoint và tiếp tục

LỗiProfile của run-01 đã được kiểm lạiĐạt trênhai vai trò. Task07 vẫn2/4GATE,31/59GATE toànđợt và8/20AC chođếnkhi03đủkiểmvàbàn giao. Đây làcheckpointđanglàm, khôngphảichốtnghiệmthu03.

Nextaction: người dùng tựnhậpCurrentPassword/NewPassword/ConfirmPassword vàbấmChangePassword trênTeacherfixture trongbrowser; sauđótrảquyền điều khiển. Tiếp theo đối chiếuJWTtrướcđổibị401, mật khẩucũ bịtừchối/newpasswordđăngnhậpđược vàProfilegiữđúng; hoànthiệnWord03 rồimới07.04.

Giữserver15190/18090/15436 vàbảnngười dùng15174/18080/5433. KhôngresetDB/xóadata, khôngcommit/push. Giữmậtkhẩuthửngoàirepo trongfilelocal đãchuẩnbị;khôngyêucầucungcấpmậtkhẩucánhân.

[Quyết định sửa đã được duyệt](approval.json)

[Expected GATE03 và phần còn thiếu](../../../../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md)

[42expected/actual browser](browser-results.json)

[10expected/actualAPI, JWTcũ vàtênserver](api-results.json)

[Auth9/9 thực tế](auth-tests.txt)

[Build thực tế](frontend-build.txt)

[Bản sửaProfile một dòng](profile-fix.diff)

[Nguồn vàUser trước sửa](before.json)

[Kết quả sau sửaProfile](after-profile.json)

[Ảnhgốc/hash/kích thước](image-manifest.json)

[Checkpoint chưa chốtGATE03](checkpoint.json)

[Tóm tắt browser/phần password chưa chạy](browser-summary.json)

[FormTeacher chờ kiểm mật khẩu](ready-password-form.jpg)

[Lượt01Khôngđạt giữ lịch sử](../run-01/report.md)

[UIgốc after-student-logout.ax](after-student-logout.ax.txt)

[UIgốc after-student-menu.ax](after-student-menu.ax.txt)

[UIgốc after-student-profile.ax](after-student-profile.ax.txt)

[UIgốc after-teacher-logout.ax](after-teacher-logout.ax.txt)

[UIgốc after-teacher-menu.ax](after-teacher-menu.ax.txt)

[UIgốc after-teacher-profile.ax](after-teacher-profile.ax.txt)

[UIgốc before-student-profile.ax](before-student-profile.ax.txt)

[UIgốc before-teacher-profile.ax](before-teacher-profile.ax.txt)

[UIgốc ready-password-form.ax](ready-password-form.ax.txt)

Kiểm Word: đã xem 10/10 trang bản cuối, [hash/trang/ảnh/link](document-validation-awaiting-password.json).
