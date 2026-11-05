# Kết quả kiểm tra bản sửa

Ngày xác nhận: **29/10/2026**. Kiểm tra mã nguồn Java 17 và gói đã giải nén vào một thư mục mới.

| Hạng mục | Kết quả |
|---|---|
| Biên dịch 33 file nguồn | Đạt với `--release 17 -encoding UTF-8 -Xlint:all`, không có cảnh báo |
| Bộ kiểm thử Java | **77 kiểm tra đạt**; chạy lại được bằng `test.bat` hoặc `bash test.sh` |
| Luồng console qua menu | **15 kịch bản đạt**; mã kiểm tra tùy chọn ở `tests/test_console.py` |
| Bài thi thật 1 phút | Tự lưu khi hết giờ dù nguồn nhập còn mở và chưa có đáp án |
| Kiểm tra sau 62 giây | Có kết quả mới 0 điểm, đủ chi tiết từng câu và đã quay về menu |
| Dòng nhập muộn | Được bỏ; nhập lựa chọn menu mới hoạt động bình thường |
| Chạy JAR độc lập | Nạp đúng 50 môn, 60 người, 80 câu, 50 đề, 150 kết quả và thoát bình thường |
| Script Linux | `run.sh` biên dịch/chạy được với thư mục dữ liệu riêng |
| Hai tiến trình | Phiên thứ hai bị chặn trong lúc phiên đầu giữ thư mục dữ liệu |
| 5 file dữ liệu mẫu trong gói | Giống từng byte với bộ mẫu ban đầu |
| Script Windows | Kiểm tra nội dung/lệnh và xuống dòng CRLF; chưa chạy trực tiếp trên Windows |

Môi trường kiểm tra: OpenJDK 17.0.20 trên Linux. Việc chạy script không cần Maven, Gradle, JUnit hay Internet. Windows cần JDK 17+ và UTF-8 theo README.

## Bộ kiểm thử Java bao phủ

- Constructor/setter và bộ đọc file từ chối mã/tên/tín chỉ/ngày/email/điểm không hợp lệ, gồm NaN và Infinity.
- Mã ổn định, danh sách và kết quả tìm kiếm trả bản sao, lựa chọn bất biến, chấm điểm từng phần và công thức thống kê.
- Ghi lỗi ở thao tác thêm/sửa/xóa trả false, bộ nhớ và file chính không thay đổi; sau xử lý lỗi có thể lưu lại.
- Sao lưu chứa phiên trước; không ghi đè file đã bị thay đổi bên ngoài.
- Mã đã xóa bị từ chối khi nhập lại; một JVM mới vẫn cấp mã tiếp theo dựa trên lịch sử đã lưu.
- File có dòng lỗi/UTF-8 sai không xóa bộ nhớ và không được ghi đè; sửa lỗi rồi đọc lại khôi phục hoạt động.
- Chặn xóa tham chiếu, đổi môn câu trong đề, đề thiếu/khác môn, sửa đề/câu đã có kết quả và điểm mâu thuẫn.
- Lưu/đọc chi tiết bài làm, giữ lớp cũ khi đổi lớp hiện tại, bảo vệ snapshot, chuyển đổi dữ liệu cũ có đánh dấu nguồn.
- Giữ kết quả chưa lưu trong bộ nhớ và thử lưu lại thành công sau khi xử lý lỗi.
- Thứ hạng ở bảng và chi tiết thống nhất; xuất báo cáo không đổi System.out và trả lỗi đúng khi đích ghi hỏng.
- Nạp đủ 150 kết quả mẫu; lỗi liên kết khóa ghi cả bộ dữ liệu.
- Hết giờ không đợi stdin, kết quả được lưu, dòng trả lời đến muộn không thành lệnh menu.

Các bài kiểm tra cố ý gây lỗi có thể in thông báo `Lỗi:`. Điều kiện xác nhận thành công là dòng cuối **ALL PASS: 77 kiểm tra**; dữ liệu dự án không bị thay đổi bởi bộ kiểm thử.

## 15 kịch bản qua menu

1. Mở danh sách của 5 nhóm, chạy cả 10 chức năng thống kê và đọc lại dữ liệu.
2. CRUD và tìm kiếm môn học.
3. CRUD và tìm kiếm thí sinh.
4. CRUD và tìm kiếm giáo viên.
5. CRUD và tìm kiếm câu hỏi.
6. Tạo câu nhiều đáp án và đúng/sai.
7. CRUD và tìm kiếm đề thi.
8. CRUD và tìm kiếm kết quả nhập thủ công, giữ thông tin tham chiếu đã lưu.
9. Từ chối giáo viên làm thí sinh, nhập lại đáp án sai, thi đạt 10 và xem lại bài đã lưu.
10. Thi có điểm từng phần: 9 điểm và 4/5 câu đúng hoàn toàn.
11. Bỏ toàn bộ câu: 0 điểm và đủ snapshot.
12. Đóng stdin khi đang thi: nộp các câu đã trả lời.
13. Chặn sửa/xóa dữ liệu đã dùng mà không làm hỏng tham chiếu.
14. Hủy xóa đối tượng chưa được dùng.
15. Đổi lớp hiện tại, kiểm tra lớp đã lưu trong kết quả không đổi.

## Những điều chưa thể kết luận từ kiểm thử

- Chưa chạy trực tiếp trên CMD/PowerShell/NTFS; hướng dẫn Windows dùng lệnh JDK tiêu chuẩn.
- Chưa kiểm tra mất điện hoặc lỗi thiết bị vật lý. Ghi file tạm + đồng bộ + thay thế nguyên tử và bản sao lưu giảm rủi ro, không thay thế sao lưu riêng.
- Không thể khôi phục đáp án hoặc lớp thực tế của kết quả cũ nếu trước đây chúng chưa được lưu. Các thông tin bổ sung từ dữ liệu hiện có được ghi chú rõ.
- Bộ kiểm thử xác nhận các tình huống đã liệt kê, không phải bảo đảm chương trình không còn mọi lỗi.
