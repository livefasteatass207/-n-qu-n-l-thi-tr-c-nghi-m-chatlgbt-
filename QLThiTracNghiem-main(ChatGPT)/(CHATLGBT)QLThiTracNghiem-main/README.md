# Quản lý thi trắc nghiệm — Java 17, console

Bản sửa ngày **29/10/2026**. Chương trình quản lý môn học, thí sinh/giáo viên, ngân hàng câu hỏi, đề thi, kết quả và thống kê. Có thi trực tiếp, chấm điểm từng phần, tự nộp khi hết giờ và xem lại bài làm đã lưu.

## 1. Chạy trên Windows

1. Cài **JDK 17 trở lên**; cả `java -version` và `javac -version` phải hoạt động.
2. Giải nén toàn bộ ZIP. Giữ `src/`, `data/` và các file chạy trong cùng thư mục.
3. Mở `run.bat`. Script chuyển vào đúng thư mục, bật UTF-8, biên dịch rồi chạy.

Nếu mở bằng cách bấm đúp, cửa sổ sẽ chờ ở cuối để bạn đọc thông báo. Khi chương trình đang chạy, chọn `0` để thoát.

Dùng PowerShell tại thư mục dự án:

```powershell
.\run.bat
```

Hoặc tự biên dịch và chạy:

```powershell
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
[Console]::InputEncoding = [System.Text.Encoding]::UTF8
javac --release 17 -encoding UTF-8 -Xlint:all -d out src\tracnghiem\*.java
java -Dfile.encoding=UTF-8 -cp out tracnghiem.Main
```

Có thể dùng bản JAR đã biên dịch trong gói, chỉ cần Java 17+:

```powershell
java -Dfile.encoding=UTF-8 -jar QLThiTracNghiem.jar
```

Chạy từ thư mục gốc dự án để sử dụng đúng `data/`. Khi sửa nguồn, dùng `run.bat` để biên dịch lại; JAR đính kèm không tự thay đổi theo file `.java`.

VS Code/IntelliJ: mở toàn bộ thư mục, dùng JDK 17 và đặt working directory là thư mục chứa `src/`, `data/`. Lớp khởi động là `tracnghiem.Main`.

## 2. Linux/macOS và thư mục dữ liệu riêng

```bash
bash run.sh
```

Các script không tải thư viện. `run.sh` ưu tiên `javac`, có thể gọi trình biên dịch tích hợp trong module JDK nếu môi trường không có lệnh `javac` trên PATH.

Để dùng một thư mục dữ liệu riêng:

```bash
java -cp out tracnghiem.Main "duong-dan-thu-muc-du-lieu"
# Hoặc: java -jar QLThiTracNghiem.jar "duong-dan-thu-muc-du-lieu"
```

Mỗi thư mục chỉ cho một phiên ứng dụng chạy. File `ungdung.lock` có thể còn trên đĩa sau khi thoát; khóa được hệ điều hành nhả khi tiến trình kết thúc, không cần xóa file này để mở lại.

## 3. Dữ liệu mẫu

| File | Số bản ghi |
|---|---:|
| `data/monhoc.txt` | 50 |
| `data/nguoidung.txt` | 60: 50 thí sinh + 10 giáo viên |
| `data/cauhoi.txt` | 80 |
| `data/dethi.txt` | 50 |
| `data/ketqua.txt` | 150 |

Bộ dữ liệu mẫu trong gói giữ nguyên nội dung của bản đã gửi. Lần khởi động đầu, chương trình kiểm tra cả năm file rồi bổ sung thông tin tham chiếu cho kết quả cũ. `ketqua.txt.bak` giữ bản ngay trước lần chuyển đổi.

**Giới hạn của dữ liệu cũ:** file trước đây không lưu lớp lúc thi và từng câu trả lời. Phần môn/lớp/tên được bổ sung một lần từ dữ liệu hiện có, có đánh dấu nguồn `DU_LIEU_CU` và có ghi chú trên báo cáo. Không thể xác nhận những thông tin này đúng tuyệt đối với quá khứ nếu trước đây đã sửa/xóa dữ liệu. Không tạo ra câu trả lời cũ chưa từng được lưu. Điểm, số câu đúng, ngày và mã kết quả được giữ nguyên.

Kết quả thi mới lưu đầy đủ nội dung câu hỏi, lựa chọn, đáp án và câu trả lời tại thời điểm thi. Kết quả nhập thủ công được ghi nguồn riêng.

## 4. Các thay đổi về sử dụng

- **Mã đã từng dùng không được cấp lại**, kể cả xóa đối tượng, mở lại chương trình hoặc nhập mã thủ công. Mã đã dùng được lưu trong dòng đầu `#MA_DA_DUNG|...` của từng file. Không xóa/sửa dòng này để “đặt lại” bộ đếm.
- **Không xóa môn còn câu hỏi/đề; không xóa câu còn trong đề; không xóa thí sinh/đề đã có kết quả.** Chương trình báo lý do. Muốn loại bỏ dữ liệu thử nghiệm, xử lý các liên kết từ kết quả/đề trước, và sao lưu dữ liệu thật.
- **Đề đã có kết quả được giữ cố định.** Câu hỏi thuộc đề đã có kết quả cũng không sửa nội dung dưới mã cũ. Để thay đổi, tạo câu/đề mới với mã mới.
- Có thể đổi lớp hiện tại của thí sinh; các kết quả đã lưu vẫn giữ lớp đã ghi kèm trước đó.
- Điểm chấm tự động không sửa bằng nhập điểm thủ công. Kết quả cũ/nhập tay có thể sửa điểm hợp lệ nhưng giữ nguyên thông tin tham chiếu đã lưu.
- **Xem lại bài:** menu chính `5` → `6` → mã kết quả. Bài mới hiển thị từng câu và câu trả lời; bản cũ/nhập tay thông báo không có đáp án gốc của thí sinh.

### Khi hết giờ

Bài được chấm và lưu mà không cần đợi người dùng nhấn Enter. Câu chưa làm được 0 điểm, câu trả lời đến sau hạn không được tính.

Console có thể còn một dòng người dùng đang gõ khi hết giờ. Chương trình thông báo bỏ dòng này: **nhấn Enter một lần, rồi nhập lại lựa chọn menu**. Không dùng dòng trả lời dở làm lệnh menu. Chỉ có một luồng đọc bàn phím cho mỗi nguồn nhập.

Nếu đóng nguồn nhập trong lúc thi (Ctrl+D trên Unix hoặc Ctrl+Z rồi Enter trên CMD), chương trình nộp phần đã làm trước khi kết thúc.

### Khi ghi/đọc file lỗi

- Thêm/sửa/xóa chỉ được báo thành công sau khi ghi thành công. Thất bại giữ trạng thái cũ trong bộ nhớ và file chính.
- File được ghi vào file tạm, đồng bộ xuống đĩa, rồi thay thế nguyên tử. Nếu hệ thống file không hỗ trợ, chương trình báo lỗi và giữ file chính.
- Mỗi lần thay đổi file có một bản `.bak`. Lưu lại nội dung không đổi không ghi đè bản sao này.
- File thay đổi bên ngoài sau lần đọc sẽ không bị bản dữ liệu cũ âm thầm ghi đè. Chọn `8` → `3` để đọc lại.
- Chỉ một dòng sai cũng làm việc nạp file thất bại; **không bỏ dòng rồi ghi mất nó**. Nếu bất kỳ file/liên kết nào lỗi, toàn bộ bộ dữ liệu mới chưa được nhận và việc ghi bị khóa. Sửa file rồi chọn `8` → `3`.
- Kết quả vừa thi nhưng chưa ghi được vẫn giữ trong bộ nhớ để thử lưu lại. Đọc lại dữ liệu không làm mất kết quả đang chờ. Chọn `8` → `2` để thử ghi. Thoát khi còn kết quả chưa lưu sẽ có cảnh báo.

Không sửa tay file dữ liệu trong lúc thi. Các bản `.bak` chỉ là phiên bản trước lần thay đổi gần nhất, không phải kho toàn bộ lịch sử. Nên chép riêng thư mục `data/` trước khi demo hoặc nhập dữ liệu thật.

## 5. Định dạng file

Mọi file dùng UTF-8. Dòng trống hoặc bắt đầu `#` là ghi chú. Không dùng `|` hoặc xuống dòng bên trong một trường văn bản.

```text
#MA_DA_DUNG|MH001,MH002,MH003
MONHOC|ma|tenMon|soTinChi
THISINH|ma|hoTen|dd/MM/yyyy|email|lop
GIAOVIEN|ma|hoTen|dd/MM/yyyy|email|chuyenMon
MOT|ma|noiDung|maMon|doKho|dapAn|luaChonA|luaChonB|...
NHIEU|ma|noiDung|maMon|doKho|cacDapAn|luaChonA|luaChonB|...
DUNGSAI|ma|noiDung|maMon|doKho|D_hoac_S
DETHI|ma|tenDe|maMon|soPhut|maCau1,maCau2,...
```

Bản kết quả mới gồm 14 trường:

```text
KETQUA|ma|maThiSinh|maDeThi|diem|soCauDung|tongCau|ngayThi|maMonDaLuu|tenDeDaLuu|tenThiSinhDaLuu|lopDaLuu|chiTiet|nguon
```

`nguon` nhận `DU_LIEU_CU`, `THU_CONG`, `TRUC_TIEP`. `chiTiet` rỗng khi không có câu trả lời gốc. Chi tiết dùng Base64 URL cho nội dung câu hỏi/câu trả lời để không xung đột dấu phân cách; đây là mã hóa biểu diễn, không phải mã hóa bảo mật. Chương trình vẫn đọc được định dạng kết quả cũ 8 trường và định dạng trung gian 13 trường.

Mã: 2–15 chữ Latin in hoa, chữ số hoặc `_`. Ngày hợp lệ theo lịch, từ năm 1900 đến hôm nay. Điểm hữu hạn trong [0,10], loại `NaN`/`Infinity`. Tín chỉ 1–10, độ khó 1–3, thời gian 1–180 phút. Câu có lựa chọn phải có 2–6 lựa chọn liên tiếp A–F.

Câu nhiều đáp án: chọn sai bất kỳ lựa chọn nào được 0; chỉ chọn đúng nhưng thiếu được điểm theo tỉ lệ. Số câu đúng là số câu **đúng hoàn toàn**, vì vậy không suy điểm chỉ từ số câu đúng.

## 6. Nội dung OOP và trách nhiệm từng nhóm

Có **33 file Java: 30 lớp ở mức cao nhất (tính cả Main), 3 interface; 4 lớp abstract**. Các lớp gốc và các cây kế thừa được giữ lại, thêm 6 lớp hỗ trợ tính đúng của dữ liệu và nhập có thời hạn.

| Nội dung | Ví dụ |
|---|---|
| Kế thừa người dùng | `NguoiDung` → `ThiSinh`, `GiaoVien` |
| Kế thừa câu hỏi | `CauHoi` → `CauHoiCoLuaChon` → một/nhiều đáp án; `CauHoi` → đúng/sai |
| Kế thừa generic | `DanhSach<T>` → 5 lớp danh sách |
| Đa hình | `BuoiThi` gọi hiển thị/kiểm tra/chấm trên `CauHoi`; `CauHoiNhieuDapAn` override chấm từng phần |
| Interface | `IQuanLy<T>`, `IFileIO`, `IChamDiem` có cài đặt và sử dụng thực |
| Đóng gói | Mã ổn định; lựa chọn bất biến; đối tượng vào/ra danh sách đều là bản sao được kiểm tra |
| Quan hệ chứa | Câu hỏi chứa lựa chọn; kết quả chứa chi tiết trả lời; các bộ điều khiển dùng chung danh sách |
| Static | Hằng số, hàm tiện ích và bộ đếm mã được khôi phục từ mã đã dùng |
| Overload | Constructor; `ThongKeDiem.them(double)` / `them(KetQuaThi)` |

Các lớp thêm:

- `KiemTra`: quy tắc chung cho dữ liệu đối tượng và dữ liệu đọc file.
- `FileAnToan`: khóa file, nhận ra phiên cũ, sao lưu và ghi thay thế nguyên tử.
- `QuyTacDuLieu`: ràng buộc môn/câu/đề/người/kết quả, khóa lịch sử, chuyển đổi dữ liệu cũ.
- `ChiTietTraLoi`: thông tin câu hỏi/câu trả lời bất biến của một lượt thi.
- `NguonNhap`: một luồng đọc, hàng đợi và giới hạn thời gian bằng `System.nanoTime()`.
- `KhoaDuLieu`: chỉ cho một phiên ứng dụng sửa cùng thư mục.

Constructor rỗng của thực thể có thể tạo bản nháp chưa đủ thông tin; bản nháp không được lưu khi chưa hợp lệ. Không khẳng định mọi đối tượng rỗng mặc nhiên là dữ liệu hợp lệ. Các lớp tiện ích không cần ép có constructor công khai chỉ để minh họa OOP.

## 7. Kịch bản demo ngắn

1. Khởi động: kiểm tra dòng đọc đủ `50/60/80/50/150`.
2. Menu `2` → `2` → `1`: thêm thí sinh, Enter nhận mã tự sinh; thử ngày sai và email sai rồi nhập đúng.
3. Sửa lớp của thí sinh mới, tìm họ tên không dấu.
4. Menu `3` → `2`: thêm câu một đáp án hoặc nhiều đáp án. Dùng câu **mới** để minh họa sửa/xóa; câu trong đề đã có kết quả sẽ bị chặn sửa để giữ lịch sử.
5. Menu `6` → thí sinh mới → `DT002` → `y`. Trả lời `C`, `B`, `A,C`, `D`, `A` để đạt 10. Chỉ chọn `A` ở câu thứ ba để đạt 9 và đúng hoàn toàn 4/5.
6. Menu `5` → `6` → mã kết quả vừa tạo: xem lại từng câu từ dữ liệu đã lưu.
7. Menu `7`: xem thống kê và xuất báo cáo. Đổi lớp hiện tại của thí sinh rồi xem lịch sử vẫn giữ lớp đã lưu.
8. Thử xóa `MH001`, `CH001`, `TS050`, `DT050`: thấy lý do bảo vệ liên kết/lịch sử.
9. Thêm thí sinh chưa thi rồi xóa; mở lại và thêm tiếp: mã mới không lặp lại mã vừa xóa.

Mọi demo ghi dữ liệu thật vào thư mục đang chọn. Để quay về mẫu, dùng bản sao của 5 file `.txt` gốc trong gói, hoặc dùng một thư mục dữ liệu khác. Không trộn lẻ file cũ/mới đang có liên kết với nhau.

## 8. Kiểm thử và giới hạn

Windows: chạy `test.bat`. Linux/macOS: `bash test.sh`.

Nếu có Python 3, sau khi biên dịch kiểm thử có thể chạy thêm `python tests/test_console.py` để thử 15 luồng qua menu trên bản sao tạm. Python không bắt buộc để chạy ứng dụng hoặc bộ kiểm thử Java.

Kiểm thử Java không cần JUnit hay Internet; dùng thư mục tạm, không thay đổi 5 file mẫu. Bao gồm lỗi I/O, đọc file hỏng, mã đã xóa trong JVM mới, ràng buộc liên kết, lịch sử, điểm từng phần, xếp hạng, xuất báo cáo và hết giờ. Bài kiểm tra nhanh dùng thời lượng 300 ms chỉ trong lớp kiểm thử; ứng dụng thật vẫn 1–180 phút.

Xem `KIEM_THU.md` và `CHANGELOG.md` để biết kết quả xác nhận của bản đóng gói. Bộ kiểm thử không chứng minh chương trình không còn mọi lỗi có thể có. Windows/PowerShell/CMD chưa được chạy trực tiếp trong môi trường kiểm tra; các script Windows dùng lệnh JDK tiêu chuẩn và cấu hình UTF-8.

Đây là ứng dụng console học OOP, lưu file cục bộ và chưa có đăng nhập/phân quyền hay cơ sở dữ liệu máy chủ. Nếu triển khai thi thật cho nhiều người, cần một kiến trúc ứng dụng khác cho phần truy cập và lưu trữ đồng thời.
