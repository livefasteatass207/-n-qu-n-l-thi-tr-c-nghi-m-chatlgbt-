# Thay đổi bản sửa 29/10/2026

## Các lỗi đã xử lý

| Mã từ báo cáo rà soát | Thay đổi |
|---|---|
| F01 — Lưu lỗi vẫn thành công | CRUD tạo vùng dữ liệu ứng viên, ghi thành công mới cập nhật bộ nhớ; báo lỗi thật; kết quả chưa lưu có thể thử lại |
| F02 — Dùng lại mã đã xóa | Ghi lịch sử mã trong cùng file; nạp lại bộ đếm từ lịch sử; từ chối cả mã nhập tay đã dùng |
| F03 — Mất dòng lỗi | Nạp trọn file, một dòng lỗi thì không nhận bản mới và khóa ghi; giữ nguyên file nguồn và trạng thái cũ |
| F04 — Lịch sử đổi theo dữ liệu hiện tại | Kết quả lưu môn/tên đề/tên thí sinh/lớp và chi tiết lúc thi; thống kê dùng thông tin đã lưu; đề có kết quả không sửa dưới cùng mã |
| F05 — Câu đổi môn làm sai đề | Quy tắc dùng chung chặn đổi môn khi câu đang nằm trong đề; kiểm tra lại các liên kết sau nạp file |
| F06 — Hết giờ chờ nhập | Một luồng nhập và hàng đợi có thời điểm nhận; hạn bằng đồng hồ đơn điệu; tự chấm/lưu, bỏ dòng muộn trước menu |
| F07 — NaN | Từ chối số không hữu hạn ở constructor, đọc file và bộ thống kê |
| F08 — Kiểm tra không thống nhất | Lớp KiemTra; constructor/setter/bộ đọc cùng quy tắc; kiểm tra tham chiếu và tính phù hợp số câu/điểm |
| F09 — Lộ đối tượng | Mã không đổi; LuaChon bất biến; sao chép đối tượng khi đưa vào/lấy ra; kết quả tìm kiếm cũng không lộ tham chiếu |
| F10 — Báo cáo ghi lỗi | Tạo nội dung qua đích in riêng và ghi bằng FileAnToan; không đổi System.out; không báo thành công khi ghi lỗi |
| F11 — Lệch thứ hạng | Một comparator và một hàm tạo thứ hạng cho bảng, chi tiết, tổng quan |
| D01 — Xóa tham chiếu | Chặn xóa dữ liệu còn liên kết; giữ người/đề đã có kết quả |

## Bổ sung để sử dụng ổn định

- Kiểm tra trọn 5 file và liên kết trước khi thay bộ dữ liệu đang sử dụng.
- Khóa phiên theo thư mục; kiểm tra dấu vân tay file trước khi ghi, tránh ghi đè dữ liệu cũ.
- File tạm được đồng bộ xuống đĩa và thay thế nguyên tử; file .bak giữ phiên bản trước lần thay đổi. Không ghi lại nội dung không đổi.
- Giữ kết quả chờ khi ghi lỗi và khi đọc lại bộ dữ liệu; chặn bắt đầu bài mới khi còn lỗi cần xử lý.
- Xem lại bài đã lưu tại menu 5 → 6, kể cả sau khi khởi động lại.
- Nguồn nhập đóng trong lúc thi vẫn nộp phần đã làm; lớp nhập không tự kết thúc tiến trình.
- Hỗ trợ thư mục dữ liệu qua đối số Main; xuất báo cáo vào thư mục đang sử dụng.
- Định dạng kết quả mới 14 trường, vẫn đọc bản cũ 8 trường và bản trung gian 13 trường.
- Phân biệt nguồn dữ liệu cũ, nhập thủ công và thi trực tiếp. Không bịa đáp án đã mất; ghi chú những thông tin chỉ có thể bổ sung từ dữ liệu hiện có.
- Có script chạy/kiểm thử trên Windows và Linux/macOS, JAR biên dịch sẵn, kiểm thử Java không cần thư viện ngoài.

## Những thay đổi về thao tác cần biết

- Không còn xóa câu rồi âm thầm gỡ khỏi mọi đề; sửa/xóa sẽ bị chặn khi ảnh hưởng lịch sử/liên kết.
- Muốn sửa đề đã có kết quả: tạo đề mới với mã mới. Muốn sửa câu đã dùng trong bài có kết quả: tạo câu mới.
- Không sửa điểm thủ công của bài đã chấm tự động; số liệu được đối chiếu với chi tiết bài làm.
- Sau hết giờ, nhấn Enter để hủy dòng đang gõ rồi nhập lựa chọn menu.
- Khi file lỗi hoặc bị sửa bên ngoài, xử lý lỗi rồi dùng menu 8 → 3 để nạp lại; không cố ghi đè.
