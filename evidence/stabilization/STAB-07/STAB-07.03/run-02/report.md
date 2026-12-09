# STAB-07.03 — Profile, menu tài khoản và đăng xuất

GATE-STAB-07-03 đạt: 49/49 kiểm browser, 17/17 kiểm API, 9/9 Auth và build thành công. Teacher/Student lưu tên mới đúng; menu dùng được bằng chuột và bàn phím. Sau khi người dùng đổi mật khẩu thử, token trước đổi và mật khẩu cũ bị từ chối; mật khẩu mới, phiên trình duyệt và đăng nhập lại đều đúng.

Codex; nhánh feat/stabilization-navigation, HEAD 827bc51 và diff local. Bắt đầu 2026-12-10T02:19:39.697621+07:00; hoàn tất kiểm 2026-12-10T02:43:10.590468+07:00. Môi trường: localhost15190, backend18090, DB thử15436.

[Báo cáo Word](report.docx).

## 1. Mục tiêu và phạm vi

Thực hiện GATE-STAB-07-03 theo TC-STAB-NAV-03 và phần phiên hiện có của NAV-04. Người dùng đã đồng ý sửa lỗi Profile ở run-01. Phạm vi gồm menu tài khoản, Profile/password, đăng xuất, token cũ và đổi tài khoản; giữ hợp đồng API và quyền hiện có.

## 2. Hiện trạng trước sửa

Giữ nguyên run-01 Không đạt để đối chiếu. Đầu run-02, app trả 200/API unauth trả 401; Teacher id8 và Student id9 vẫn có tên cũ. Đã chụp Profile trước patch, lưu nguồn và quyết định được duyệt.

Nguyên nhân: getCurrentUser tạo object JSON mới ở mỗi render; effect Profile phụ thuộc object đó nên trả ô tên về cache cũ trong lúc nhập. Hai tài khoản đều là fixture riêng trên DB thử; mật khẩu/JWT giữ ngoài repository.

## 3. Thay đổi và kiểm lại

Chỉ áp bản sửa đã duyệt tại ProfilePage.jsx: thay dependency currentUser bằng currentUser?.id và currentUser?.displayName. Việc tạo object mới với cùng dữ liệu không còn reset ô đang nhập; form vẫn đồng bộ khi người dùng hoặc tên đã lưu thay đổi.

Cả hai vai trò đã được kiểm nhập tên, Save Profile, cập nhật header ngay, F5, menu chuột/keyboard, Arrow/Home/End, Tab, Escape và trả focus. Teacher đăng xuất bằng bàn phím; Student bằng chuột. Đổi tài khoản theo cả hai chiều không lẫn dữ liệu.

Lần trả điều khiển đầu chưa ghi nhận đổi mật khẩu; quan sát 200/401/200 được giữ riêng, không nhận PASS. Sau lần tiếp theo, server xác nhận đổi thành công: token trước đổi401, mật khẩu cũ401 và mật khẩu mới200. Người dùng tự nhập và gửi thao tác đổi mật khẩu; agent chỉ kiểm sau đó.

Browser sau đổi: ba ô password đã xóa, Profile đúng người dùng, F5 giữ phiên, Classes gọi API được, Sign out về Login và đăng nhập lại bằng mật khẩu mới thành công. Token của phiên mới cũng bị401 sau Sign out. Không đổi backend, quyền hoặc quy tắc mật khẩu.

## 4. Ảnh và kết quả trước–sau

Các cặp Profile dùng cùng fixture và kích thước ảnh gốc. Ảnh sau Save và sau đổi mật khẩu có log expected/actual riêng; ảnh không thay bằng chứng API/token. Ảnh sau đổi mật khẩu cùng kích thước được chụp sau khi đăng nhập lại để đối chiếu trạng thái hoàn tất.

![Trước sửa — ProfileTeacher giữ tên cũ. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:20:15+07:00; cùngfixturecho từngcặp.](before-teacher-profile.jpg)

![Sau sửa vàSaveProfile — Teacher lưu tên mới, header cập nhật ngay; F5 đã kiểm giữ đúng. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:21:30+07:00; cùngfixturecho từngcặp.](after-teacher-profile.jpg)

![Trước sửa — ProfileStudent giữ tên cũ. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:20:12+07:00; cùngfixturecho từngcặp.](before-student-profile.jpg)

![Sau sửa vàSaveProfile — Student lưu tên mới, header cập nhật ngay; F5 đã kiểm giữ đúng. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:22:43+07:00; cùngfixturecho từngcặp.](after-student-profile.jpg)

![Teacher — menu chỉViewprofile/Signout; keyboard/Tab/Escape vàfocus đã kiểm. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:22:05+07:00; cùngfixturecho từngcặp.](after-teacher-menu.jpg)

![Student — menu cùng hai mục; Signout bằngchuột đã kiểm. Ảnh gốc1090×829px, ghi lúc2026-12-10T02:22:44+07:00; cùngfixturecho từngcặp.](after-student-menu.jpg)

![SauSignout — quay vềLogin; JWTcũ của cảhaiUser đã bịservertừ chối401. Ảnh gốc1105×840px, ghi lúc2026-12-10T02:22:47+07:00; cùngfixturecho từngcặp.](after-student-logout.jpg)

![Trước thao tác đổi mật khẩu — Teacher fixture, tên mới đã lưu. Ảnh gốc 1090×829px, ghi lúc 2026-12-10T02:23:24+07:00.](ready-password-form.jpg)

![Sau đổi mật khẩu và đăng nhập lại — Profile đúng Teacher, form password trống; API đã xác nhận xoay token. Ảnh gốc 1090×829px, ghi lúc 2026-12-10T02:42:14+07:00.](after-password-matched-view.jpg)

![Đăng nhập lại bằng mật khẩu mới — đúng Teacher và tên đã lưu. Ảnh gốc 1090×829px, ghi lúc 2026-12-10T02:39:46+07:00.](after-password-relogin.jpg)

## 5. Kiểm thử và kết quả

Tổng browser49/49 và API17/17 đều Đạt, không có fail/skipped trong tập kiểm bắt buộc của bước03. Auth9/9 và build được giữ theo đúng nguồn đã sửa; nguồn sau đó không đổi. Không chạy full backend vì backend không đổi. Full frontend và hồi quy shell tiếp tục ở bước04.

| Nhóm kiểm | Expected và Actual | Đạt |

|---|---|---|

| Teacher Profile | Nhập/Save/header/F5 và form password đúng. | 5/5 |

| Teacher menu, Sign out | Hai mục, keyboard/Tab/Escape/focus, Profile và Sign out về Login. | 14/14 |

| Student Profile và đổi tài khoản | Đúng Student, không còn Teacher; lưu tên/header/F5 đúng. | 7/7 |

| Student menu, Sign out | Hai mục/keyboard đúng; Sign out bằng chuột. | 14/14 |

| Guard và trở lại Teacher | Logged out mở Profile về Login; Teacher không lẫn Student. | 2/2 |

| Browser sau đổi mật khẩu | Form xóa; Profile/F5/Classes API đúng; Sign out và đăng nhập mật khẩu mới thành công. | 7/7 |

| API độc lập | 10 kiểm tên/token logout trước đó và7 kiểm password/rotation/phiên mới. | 17/17 |

| Auth và build | 9 test Auth,0fail/skip; build thành công; diff sạch. | Đạt |

## 6. Kết luận và bước tiếp theo

GATE-STAB-07-03 đủ kiểm và được bàn giao bằng Word đã render/xem từng trang. Task07 đạt3/4 GATE, toàn đợt32/59 GATE; số AC sản phẩm giữ8/20 cho đến khi chốt hồi quy task. Không nhận NAV-01/04 tích hợp toàn cục trước các bước08/11/12.

Giữ run-01 Không đạt và bản Word checkpoint chờ password trong cùng run-02. Lượt02 đã tiếp tục sau thao tác người dùng và hoàn tất kiểm, không ghi đè lịch sử lỗi hoặc giả định rằng lần trả điều khiển đầu đã đổi mật khẩu.

Giữ dịch vụ thử15190/18090/15436 và dịch vụ người dùng15174/18080/5433; không reset DB, xóa dữ liệu hoặc commit/push. Next action: gửi Word cuối03 trong chat, sau đó bắt đầu07.04 trong phạm vi đã giao.

[Quyết định sửa đã được duyệt](approval.json)

[Expected GATE03 và phần còn thiếu](../../../../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md)

[49 expected/actual browser](browser-results.json)

[17 expected/actual API, JWT cũ và tên server](api-results.json)

[Auth9/9 thực tế](auth-tests.txt)

[Build thực tế](frontend-build.txt)

[Bản sửaProfile một dòng](profile-fix.diff)

[Nguồn vàUser trước sửa](before.json)

[Kết quả sau sửaProfile](after-profile.json)

[Ảnhgốc/hash/kích thước](image-manifest.json)

[Form Teacher trước thao tác đổi mật khẩu](ready-password-form.jpg)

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

[Lần trả điều khiển đầu, password chưa đổi](password-action-observed.json)

[Lần sau xác nhận password đã đổi](password-action-observed-02.json)

[Browser cuối49/49](browser-summary-final.json)

[Word checkpoint trước đổi mật khẩu, giữ lịch sử](report-awaiting-password.docx)

Kiểm Word: đã xem 13/13 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
