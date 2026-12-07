# STAB-01 — Hoàn tất kiểm lại setup và baseline

Cập nhật 2026-12-07 20:59 (UTC+07:00); nhánh `feat/stabilization-navigation`, HEAD `e556efb26bc053382edc2e1c10de9619c04d2c7c`.

**Run-02 Đạt 4/4 GATE; TC-STAB-BASE-01 Đạt ở phạm vi setup/khảo sát.** Bản local: [LearnClass](http://127.0.0.1:15174/). Chưa sửa bug,20 AC và42 TC tính năng còn Chưa chạy/chưa nghiệm thu.

| Step | Kết quả | Báo cáo hiện hành |
|---|---|---|
| STAB-01.01 | Đúng nguồn/binary/PID/cổng/DB; tài nguyên người dùng được giữ | [run-02](STAB-01.01/run-02/report.md) |
| STAB-01.02 | DBtest UTF8/11 bảng, fixture đủ vai trò/trạng thái/tên dài/thời gian/score;28 API đạt | [run-02](STAB-01.02/run-02/report.md) |
| STAB-01.03 | Build/package gốc cùng source/hash được dùng lại có chứng minh; runtime/proxy/login Teacher/Student đạt | [run-02](STAB-01.03/run-02/report.md) |
| STAB-01.04 | Baseline10 mã B+NAV đủ actual/ảnh/giới hạn; kiểm lại màn hình đại diện | [run-02](STAB-01.04/run-02/report.md) |

[Bảng lỗi nền và ảnh từng mã](STAB-01.04/run-02/baseline.md) phân biệt phần kiểm mới và ảnh gốc được dùng lại. Cùng HEAD, app diff rỗng, JAR hash7354B86B142881238B869C724D418B1141460B43A7CC914FBF25C76866DCAC44; fixture được đọc/kiểm lại, không seed/reset. BuildBE gốc skipTests; không nhận đã chạy full unit/integration suite.

Ảnh/query trước–sau của run-02 là **trước/sau kiểm lại hiện trạng đang chạy**, không phải ảnh trước bootstrap quá khứ. Công cụ chẩn đoán chỉ đọc15176 thực thi lệnh/query trên từng request và browser chụp kết quả thật; nguồn công cụ và rawJSON được giữ trong report. App được thao tác trực tiếp bằng trình duyệt trong chat; không dùng native desktop/Full Access. [Manifest ảnh mới](image-manifest-run02.json) ghi kích thước thật; ảnh app mới viewport328×628 không thay bằng chứng responsive gốc.

Run-01 vẫn giữ nguyên lịch sử thiếu ảnh setup: [tổng kết cũ](run-01-summary.md), các report/ảnh run-01 trong từng step. Lượt kiểm lại được người dùng giao sau khi bổ sung quy chuẩn; không chốt hồi tố run-01, không dựng ảnh. B01/B02/B05/B06/B13 dùng lại quan sát/ảnh gốc theo cùng source/fixture; B03/B04/B08/B11/B12 và NAV có browser/ảnh bổ sung run-02.

Runtime cuối20:58:01 UTC+7: Docker5434 healthy, backend18080/PID34340, frontend15174/PID34000, DB riêng learnclass_stab_20261207. Giữ PostgreSQL Windows5432/PID7788 và dev DB/volume. [Kiểm runtime cuối](run-02-final-runtime.json), [dọn công cụ riêng](run-02-cleanup.json). Chỉ công cụ chẩn đoánPID4888/cổng15176 đã dừng; app/DB/fixture giữ để test tay.

Khi dọn sau này: kiểm lại PID/commandline đúng hai server thử trước khi dừng; xác minh DB riêng và ID trong report02, chỉ xóa file UUID được DB đó tham chiếu ở logs/stab-01-20261207/uploads, không dọn DBdev/Windows PostgreSQL. Secret/tokens giữ local ignored, không đưa vào evidence/Git.

CURRENT, results và evidence đã cập nhật. Trạng thái commit/push hiện hành xem CURRENT và nhật ký evidence; kết quả chạy trong báo cáo này giữ nguyên mốc kiểm. Next action: chờ người dùng giao STAB-02 hoặc phần việc tiếp theo; không tự bắt đầu sửa Login/Register.

Kiểm hồ sơ cuối: [handoff-validation-run02.json](handoff-validation-run02.json) Đạt:4report đủ6phần,4cặp ảnh cùng kích thước bitmap, liên kết không thiếu, không phát hiện password/JWT trong evidence; source/spec và expected của43TC không đổi. Đây là kiểm hồ sơ, không phải chạy backend suite.
