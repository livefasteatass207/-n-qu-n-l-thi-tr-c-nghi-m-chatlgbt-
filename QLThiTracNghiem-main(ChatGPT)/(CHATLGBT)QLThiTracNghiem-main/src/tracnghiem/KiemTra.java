package tracnghiem;

import java.time.LocalDate;
import java.util.Locale;

/** Quy tắc dữ liệu chung cho menu, đối tượng và file. */
public final class KiemTra {
    private KiemTra() { }
    public static String chuoi(String value, String ten) {
        if (value == null || value.isBlank()) { throw new IllegalArgumentException(ten + " không được trống"); }
        String s = value.trim();
        if (s.contains("|") || s.contains("\n") || s.contains("\r")) {
            throw new IllegalArgumentException(ten + " không được chứa | hoặc xuống dòng");
        }
        return s;
    }
    public static String ma(String value) {
        String s = chuoi(value, "Mã").toUpperCase(Locale.ROOT);
        if (!s.matches("[A-Z0-9_]{2,15}")) { throw new IllegalArgumentException("Mã phải gồm 2-15 chữ, số hoặc dấu _"); }
        return s;
    }
    public static String maCoDinh(String cu, String moi) {
        String m = ma(moi);
        if (cu != null && !cu.isBlank() && !cu.equals(m)) { throw new IllegalArgumentException("Không được đổi mã định danh đã cấp"); }
        return m;
    }
    public static int soNguyen(int value, int min, int max, String ten) {
        if (value < min || value > max) { throw new IllegalArgumentException(ten + " phải từ " + min + " đến " + max); }
        return value;
    }
    public static double diem(double value) {
        if (!Double.isFinite(value) || value < 0 || value > 10) { throw new IllegalArgumentException("Điểm phải là số hữu hạn từ 0 đến 10"); }
        return value;
    }
    public static LocalDate ngay(LocalDate value) {
        if (value == null || value.getYear() < 1900 || value.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày phải từ năm 1900 và không sau hôm nay");
        }
        return value;
    }
    public static String email(String value) {
        String s = chuoi(value, "Email");
        if (!NhapLieu.kiemTraEmail(s)) { throw new IllegalArgumentException("Email không hợp lệ"); }
        return s;
    }
}
