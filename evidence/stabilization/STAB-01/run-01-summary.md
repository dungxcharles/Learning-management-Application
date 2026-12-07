# STAB-01 — Bản chạy local và báo cáo khảo sát

Cập nhật 2026-12-07 20:41 (UTC+07:00), nhánh `feat/stabilization-navigation`, HEAD `e556efb26bc053382edc2e1c10de9619c04d2c7c`.

Mở [bản chạy local](http://127.0.0.1:15174/). Docker5434 healthy, backend18080/PID34340, frontend15174/PID34000; dùng DB riêng `learnclass_stab_20261207` UTF8/11 bảng. Giữ nguyên PostgreSQL Windows5432 và DB dev learnclass. Giữ server/fixture để người dùng test tay.

| Step | Báo cáo | Kết quả thực tế |
|---|---|---|
| STAB-01.01 | [run-01](STAB-01.01/run-01/report.md) | Đã kiểm đầu ra kỹ thuật; chưa chốt nghiệm thu hồ sơ toàn task. |
| STAB-01.02 | [run-01](STAB-01.02/run-01/report.md) | Đã kiểm đầu ra kỹ thuật; chưa chốt nghiệm thu hồ sơ toàn task. |
| STAB-01.03 | [run-01](STAB-01.03/run-01/report.md) | Đã kiểm đầu ra kỹ thuật; chưa chốt nghiệm thu hồ sơ toàn task. |
| STAB-01.04 | [run-01](STAB-01.04/run-01/report.md) | Đã kiểm đầu ra kỹ thuật; chưa chốt nghiệm thu hồ sơ toàn task. |

Build FE/package BE thành công (BE skipTests, không phải full suite). 28 request kiểm fixture/quyền/file khớp expected; 38 request seed có log đã loại secret. [Baseline10 lỗi và NAV](STAB-01.04/run-01/baseline.md), [trạng thái DB cuối](STAB-01.02/run-01/fixture-final-state.txt), [runtime cuối](STAB-01.01/run-01/final-runtime-check.json), [manifest ảnh](image-manifest.json).

**Chưa đủ điều kiện chốt STAB-01:** thiếu ảnh trước thao tác setup tại01/02/03; ảnh app chỉ được thu sau bootstrap theo trình tự người dùng yêu cầu. Không gắn ảnh sau thành ảnh trước. 4/4 đầu ra kỹ thuật đã kiểm,0/4 GATE chốt theo đầy đủ hồ sơ; chờ quyết định kiểm lại lượt mới. TC-STAB-BASE-01 đã thực hiện nội dung kỹ thuật, còn chờ hồ sơ;42 TC tính năng và20 AC chưa nghiệm thu. Không sửa code hoặc coi10 lỗi đã được fix.

Lưu ý kiểm: helper ban đầu kỳ vọng sai rằng Assignment đóng phải ẩn với Snew; Spec §5.5/CL-06 chỉ buộc ẩn Quiz, Assignment vẫn đọc được nhưng không bị tính phải làm. Đã sửa helper kiểm thành2 Assignment published với closed studentStatus/ownSubmission=null rồi chạy lại28/28; không đổi expected của spec/TC sản phẩm. SQL chẩn đoán lần đầu thiếu alias id được sửa s.id. Deadline fixture ban đầu lùi quá xa đã được sửa chỉ trên DB thử để submittedAt<=deadline<=gradedAt; trạng thái cuối được lưu riêng. Các lỗi công cụ và ảnh crop cũ giữ trong logs/ảnh lịch sử, không gọi là bug sản phẩm đã sửa.

Không chứa password/JWT. Trạng thái bí mật giữ local trong file ignored, không push. Dọn đúng DB/ID/file/PID theo báo cáo; chưa dọn để giữ bản test tay. Next action: chờ chốt lượt kiểm lại setup, chưa chuyển task sửa lỗi.
