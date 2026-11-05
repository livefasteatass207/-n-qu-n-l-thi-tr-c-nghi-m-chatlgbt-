package tracnghiem;

/**
 * INTERFACE: hợp đồng đọc/ghi file text.
 * Được implement bởi lớp trừu tượng DanhSach<T>.
 */
public interface IFileIO {

    /**
     * Đọc trọn file UTF-8 vào vùng tạm; lỗi thì giữ dữ liệu cũ và khóa ghi.
     * Thành công mới thay danh sách và đường dẫn mặc định. File chưa có được tạo rỗng.
     *
     * @return số đối tượng đọc được, hoặc -1 khi file/số liệu không hợp lệ
     */
    int docFile(String duongDan);

    /**
     * Ghi toàn bộ danh sách ra file text UTF-8, mỗi dòng một đối tượng.
     *
     * @return true chỉ khi đã ghi thành công; false giữ nguyên bộ nhớ/file đích
     */
    boolean ghiFile(String duongDan);
}
