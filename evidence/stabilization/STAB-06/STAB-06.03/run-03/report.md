# STAB-06.03 — Kiểm lại, đang chờ xử lý build



Lượt kiểm lại chưa đủ điều kiện chốt. Frontend đạt 69/69 test và build thành công. Backend bị chặn ở bước dọn bản dựng vì Windows khóa file JAR của ứng dụng đang chạy; test backend mới chưa bắt đầu.



Codex; 2026-12-09T21:41:22.570206+07:00; nhánh feat/stabilization-navigation; HEAD 827bc51.



[Word](report.docx). Đã render/xem 4/4 trang bản cuối; [kiểm hash/trang](document-validation.json). Lượt kiểm kỹ thuật chưa chốt do build bị chặn.



## 1. Mục tiêu, yêu cầu và phạm vi



STAB-06.03/run-03, mở để kiểm lại trước khi chốt toàn STAB-06 theo yêu cầu mới của người dùng. Đối chiếu GATE-STAB-06-01..04, bổ sung hồi quy backend/frontend và bàn giao Word đã kiểm từng trang. Chưa chuyển STAB-07.

STAB-06 chỉ nghiệm thu hợp đồng dữ liệu, migration và bộ kiểm cơ sở dữ liệu. Producer, API và UI Notifications thuộc STAB-10/11/12. Kết quả 4/4 GATE của lượt cũ được giữ đúng lịch sử; lượt này chưa nhận thêm kết quả sản phẩm.



## 2. Hiện trạng trước kiểm



Nhánh feat/stabilization-navigation, HEAD 827bc51. Ứng dụng hiện có dùng frontend 15174 và backend 18080. Container PostgreSQL đang có dùng cổng 5433; dữ liệu ứng dụng được lưu dấu trước khi thao tác.

Đã tạo container thử riêng learnclass-stab06-harness-final-20261209, chỉ mở loopback 15436. Năm DB UTF-8 mới: clean và suite trống, legacy/guard có 11 bảng nền, harness trống. Chưa áp migration hoặc chạy bộ kiểm ràng buộc mới.

Trình duyệt trong chat ban đầu không khả dụng. Sau khi người dùng mở lại ứng dụng, công cụ đã kết nối và chụp được ảnh trước–sau. Không mở Word hoặc điều khiển desktop.



## 3. Các bước đã thực hiện



1. Đọc plan, tập kiểm bắt buộc, quyết định hợp đồng đã duyệt và quy chuẩn bằng chứng; đối chiếu log lịch sử, số kiểm và hash hai bản Word cuối của STAB-06.03/04.

2. Lưu dấu dữ liệu đang dùng, chuẩn bị DB/cổng riêng và chụp ảnh truy vấn trước kiểm bằng trình duyệt trong chat.

3. Chạy toàn bộ 69 test frontend: 69 đạt, 0 lỗi, 0 bỏ qua. Production build thành công. Cảnh báo bundle lớn hơn 500 kB được ghi nguyên trong log.

4. Chạy mvn -B -o clean verify trên backend. Maven dừng ở clean, mã thoát 1, vì không xóa được JAR đang được server sử dụng. Chưa chạy test backend; đã dừng các bước phụ thuộc theo quy tắc.

5. Chuẩn bị bản sao backend riêng gồm 173 file từ src và pom.xml; hash từng file khớp nguồn. Chưa chạy build/test trên bản sao. Dữ liệu ứng dụng trước–sau khớp; server hiện có được giữ nguyên.



## 4. Kết quả sau và ảnh đối chiếu



Ảnh dưới là ảnh gốc từ trình duyệt trong chat hiển thị metadata DB và log chạy thật của lượt mới. Đây là trước–sau kiểm, không phải ảnh một tính năng Notifications mới.

Trước: DB thử riêng được tạo; clean/suite/harness chưa có bảng, legacy/guard có 11 bảng. Chưa có kết quả test mới.

Sau: frontend đạt 69/69; Maven báo BUILD FAILURE ở clean do file JAR bị khóa. Cặp ảnh cùng tab, cùng kích thước 1105 × 840. Log gốc đi kèm báo cáo.



![Trước lượt kiểm mới](before.jpg)



![Sau — build bị chặn, frontend đạt](after-blocked.jpg)



## 5. Bảng kiểm và kết quả thực tế





| Kiểm | Actual | Kết quả |

|---|---|---|

| Frontend tự động | 69 đạt; 0 lỗi; 0 skipped | Đạt |

| Frontend build | Vite build thành công | Đạt |

| Backend clean verify | Thoát 1 ở clean, JAR bị khóa | Không đạt build |

| Backend test mới | Chưa bắt đầu do clean dừng | Chưa chạy |

| Migration/ORM/API mới | Chưa chạy sau chặn build | Chưa chạy |

| Constraint/restart mới | Chưa chạy sau chặn build | Chưa chạy |

| Dữ liệu ứng dụng | Hash/số bản ghi 11 bảng trước–sau khớp | Đạt bảo toàn |

| Chốt lượt kiểm lại | Còn build/test bắt buộc chưa đủ | Chưa chốt |



## 6. Kết luận, chặn và việc tiếp theo



Chưa chốt lại STAB-06. Lượt này giữ kết quả frontend đã đạt; backend regression, migration và kiểm restart mới chưa đủ điều kiện hoàn tất. Không tự chuyển STAB-07 và không commit/push.

Phương án đã chuẩn bị: chạy build/test backend trong C:\LMS-SE\.tools\stab06-final\backend-checkout, dùng DB suite riêng trên cổng 15436. Nguồn 173 file đã đối chiếu hash. Cách này giữ server đang chạy và dùng một thư mục target mới.

Cần người giao việc đồng ý tiếp tục theo phương án bản sao riêng sau lỗi build, đúng quy tắc dừng/hỏi. Sau khi được đồng ý: chạy đủ backend regression; tiếp migration/ORM/API và DB restart; tạo Word cho từng lượt, kiểm từng trang và gửi trước khi chốt.

Tài nguyên: container thử và DB mới giữ lại, viewer 15191 được dừng sau bàn giao; dữ liệu/file lịch sử không xóa. Ứng dụng 15174/18080 đang dùng được giữ nguyên.



Bằng chứng: [Log lỗi build](backend-build-failure.txt), [69 test frontend](frontend-tests.txt), [Log build frontend](frontend-build.txt), [Checkpoint và bản sao](checkpoint.json), [Truy vấn DB trước](environment-before.json), [Dữ liệu ứng dụng trước](original-user-db-before.json), [Dữ liệu ứng dụng sau](original-user-db-after.json).
