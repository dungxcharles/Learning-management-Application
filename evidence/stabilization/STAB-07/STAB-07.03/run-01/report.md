# STAB-07.03 — Dừng tại lỗi lưu tên Profile

Chưa chốt bước03. Kiểm browser đã chạy11mục:10Đạt,1Khôngđạt. Sau khi nhập tên mới vàSaveProfile, input/header vàserver vẫn giữ tên cũ. BộAuth9/9 vàbuild đạt; các kiểm Teacher/logout/JWT/đổi mật khẩu còn chưa chạy. TaskSTAB-07 hiện2/4GATE.

Codex; feat/stabilization-navigation, HEAD827bc51 và diff local; bắt đầu2026-12-10T02:06:46.194055+07:00; dừng2026-12-10T02:14:24.364716+07:00; localhost15190/backend18090/DBthử15436. Khôngcommit/push.

[Báo cáo Word](report.docx).

## 1. Mục tiêu và phạm vi

Thực hiện07.03/GATE-STAB-07-03, đối chứng TC-STAB-NAV-03/04 ở phần phiên hiện có. Đưa menuViewprofile/Signout lênheader, giữProfile/formđổi mật khẩu vàlogout API; kiểmmouse/keyboard, sửa displayName, vô hiệuJWT cũ vàđổi tài khoản. Chỉchốt khi toàn bộ kiểm bắt buộc đạt vàđủWord/ảnh.

## 2. Hiện trạng trước sửa

Sau07.02, header chỉ làlinkViewprofile; footerđãgỡ ở07.01 nênSignout chờ được đưa vào menu03. Đã chụp Teacher vàStudent trước triển khai vàProfileStudent trước thao tác.

Tạo riêng haiUserfixture: s07_teacher_20261210/id8 vàs07_student_20261210/id9 trênDBthử; khôngsửa accountngười dùng hoặc dữ liệu06. Mật khẩu giữ tronglocalprivate ngoài repo, khôngđưa vào báo cáo.

## 3. Thay đổi đã thực hiện

ThêmAccountMenu.jsx có hai menuitem, mở bằng chuột/Enter/ArrowUp/Down, di chuyểnArrow/Home/End, Escapeđóng vàtrảfocus; Tab/clickngoàiđóng; Signout gọi lạiauthService.logout vàvềLogin. LayoutthaylinkheaderbằngAccountMenu. CSSgiữtoken/font, giới hạn tên dài vàkích thướcpopup.

authService thêm subscribe đểheader nhận thông tin sauupdateProfile/fetch/login/changePassword vàdọn saulogout. Khôngđổi endpoint hoặcJWT/storagekeys. ProfilePage chưa sửa; hashkhớp trước bước.

Bản sửaProfile đề xuất đã chuẩn bị thànhpatch riêng, chưaáp. Khi kiểmSaveProfilekhôngđạt, đãdừng, khôngsửa tiếp hoặcchạy07.04.

## 4. Actual và ảnh trước–sau

Student mở menu bằngchuột/bàn phím đúng, vàoProfileđúng. NhậpSTAB07StudentUpdated vàbấmSaveProfile, UI báo lưu thành công nhưng tên cònSTAB07Student. GET/users/me đọc lại cũng trảtêncũ. Đây làkiểmnghiệpvụkhôngđạt, khôngđổi thànhPASS bằng sửaexpected hoặcxóa log.

Chẩn đoán nguồn: getCurrentUser JSON.parse tạoobjectmới mỗi render; useEffectProfile phụthuộcobjectcurrentUser nên ghiđètêncũ lênform saukhi nhập. Đềxuất phụthuộc id/displayName đểkhôngreset khiobjectmới nhưngdữliệukhôngđổi.

![Trước — Student mới, header là linkViewprofile; chưa cómenu. Ảnh gốc1105×840px, ghi lúc2026-12-10T02:08:10+07:00; fixtures07_student_20261210.](before-student.jpg)

![Sau triển khai — Student mở menu cóViewprofile/Signout; bàn phím đã kiểm. Ảnh gốc1105×840px, ghi lúc2026-12-10T02:10:45+07:00; fixtures07_student_20261210.](after-student.jpg)

![Trước lưu — ProfileStudent vàformđổi mật khẩu hiện có. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:08:11+07:00; fixtures07_student_20261210.](before-profile.jpg)

![Sau thao tác nhập tên mới vàSaveProfile — tên vẫn làSTAB07Student, không đạt yêu cầu. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:11:56+07:00; fixtures07_student_20261210.](after-profile-failed.jpg)

## 5. Kiểm thử và kết quả

Kết quảbrowser10/11đãchạy;1Khôngđạt. KhôngcộngunitAuththành kiểmbrowser. Backendkhôngđổi vàkhôngchạyfullsuiteBE.

| Kiểm | Expected / Actual | Trạng thái |

|---|---|---|

| Studentmenu/keyboard | Đúng2mục; expanded; ArrowDown/wrap; Escape/focus; ArrowUp/Home. | 8/8Đạt |

| Profile route/form | Mở/profile; đủ3ôpasswordhiện có. | 2/2Đạt |

| SaveProfile | Expectedtênmới; actualinput/header/servervẫntêncũ. | Khôngđạt |

| Auth hiện có | npmruntest:auth9test,0fail/skip; dọncachevà401/403giữhợpđồng. | 9/9Đạt |

| Build | npmrunbuild thànhcông. | Đạt |

| TeacherMenu/logout/JWT/đổiaccount/password | Dừng saulỗiProfile; chưa kiểm đủcácmục này. | Chưa chạy |

| Hồi quy07.04 | Chưa bắt đầu. | Chưa chạy |

## 6. Chặn, phương án và quyết định cần chốt

STAB-07.03 chưa đủ điều kiện qua; task07 giữ2/4GATE và31/59GATE toànđợt,8/20AC. Hai báo cáo07.01/02 đã bàn giao trước các bước kế; khôngđánhdấu toàntaskhoàntất.

TheoAGENTS.md: Dừng tại step hiện tại nếu test không đạt. Quyết định cầnngười giao việc: đồng ý sửa dependency củaeffectProfile sangcurrentUser?.id/currentUser?.displayName, rồi kiểm lại toàn bộ07.03 cùngảnh/log/Wordlượt mới. Khôngđổi API/quyền/passwordrule.

Giữcácdịchvụ15190/18090/15436 vàbảnngười dùng15174/18080/5433; tabQAởProfiletài khoảnStudentfixture đượcgiữ, viewportđãreset. Lượt này chưa đổi mật khẩu hoặclogout/nghiệmthuJWTcũ. Nextaction: chờđồngýsửaProfile; chưasang07.04/commit/push.

[Expected GATE03/TC-NAV-03](../../../../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md)

[Quy tắc dừng khi kiểm không đạt](../../../../../AGENTS.md)

[11expected/actual browser, có1Khôngđạt](browser-results.json)

[Giá trị input/header không đạt](profile-save-failure.json)

[Server readback tên cũ](profile-server-readback.json)

[Chẩn đoán và phương án chưa áp](diagnosis.md)

[Diff sửaProfile đề xuất, chưa áp](proposed-profile-fix.patch)

[9kiểmAuth đạt thực tế](auth-tests.txt)

[Build thực tế](frontend-build.txt)

[Checkpoint dừng](checkpoint.json)

[Nguồn trước bước](before.json)

[Fixture hai tài khoản mới, không cósecret](profile-fixture.json)

[AX sau lưu không đạt](after-profile-failed.ax.txt)

[Teacher trước sửa, chưa kiểm sau](before-teacher.jpg)

Kiểm Word: đã xem 6/6 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
