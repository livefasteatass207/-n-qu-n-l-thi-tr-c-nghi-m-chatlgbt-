package tracnghiem;

/**
 * INTERFACE: hợp đồng quản lý chung (thêm, sửa, xóa, tìm, hiển thị).
 * Được implement bởi lớp trừu tượng DanhSach<T>, nên mọi lớp danh sách đều có đủ 5 thao tác này.
 *
 * @param <T> kiểu đối tượng được quản lý
 */
public interface IQuanLy<T> {

    /** Thêm bản sao hợp lệ và lưu file; false nếu lỗi/quy tắc/mã đã dùng, không đổi dữ liệu. */
    boolean them(T doiTuong);

    /** Thay bằng bản sao giữ mã cũ, chỉ chấp nhận sau khi kiểm tra và lưu thành công. */
    boolean sua(String ma, T doiTuongMoi);

    /** Xóa nếu không vi phạm liên kết; vẫn ghi nhớ mã đã dùng để không tái cấp. */
    boolean xoa(String ma);

    /** Trả bản sao theo mã không phân biệt hoa thường, hoặc null; không lộ tham chiếu nội bộ. */
    T timTheoMa(String ma);

    /** In toàn bộ danh sách ra màn hình. */
    void hienThiTatCa();
}
