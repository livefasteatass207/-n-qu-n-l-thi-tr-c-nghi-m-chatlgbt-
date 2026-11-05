package tracnghiem;

/**
 * Thực thể môn học. Câu hỏi và đề thi đều thuộc về một môn học (qua mã môn).
 */
public class MonHoc {

    public static final String KY_HIEU_LOAI = "MONHOC";
    public static final String TIEN_TO = "MH";
    private static final String DINH_DANG_DONG = "%-7s %-40s %s%n";

    // THUỘC TÍNH STATIC: bộ đếm sinh mã môn học
    private static long boDem = 0;

    private String ma;
    private String tenMon;
    private int soTinChi;

    public MonHoc() {
        this.ma = ""; this.tenMon = ""; this.soTinChi = 1;
    }

    public MonHoc(String ma, String tenMon, int soTinChi) {
        this.ma = KiemTra.maCoDinh(this.ma, ma);
        this.tenMon = KiemTra.chuoi(tenMon, "Tên môn học");
        this.soTinChi = KiemTra.soNguyen(soTinChi, 1, 10, "Số tín chỉ");
        capNhatBoDem(ma);
    }

    // PHƯƠNG THỨC STATIC: sinh mã kế tiếp, ví dụ MH004
    public static String sinhMa() {
        return NhapLieu.taoMa(TIEN_TO, boDem + 1);
    }

    public static void capNhatBoDem(String ma) {
        long so = NhapLieu.maThanhSo(ma, TIEN_TO);
        if (so > boDem) {
            boDem = so;
        }
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = KiemTra.maCoDinh(this.ma, ma);
    }

    public String getTenMon() {
        return tenMon;
    }

    public void setTenMon(String tenMon) {
        this.tenMon = KiemTra.chuoi(tenMon, "Tên môn học");
    }

    public int getSoTinChi() {
        return soTinChi;
    }

    public void setSoTinChi(int soTinChi) {
        this.soTinChi = KiemTra.soNguyen(soTinChi, 1, 10, "Số tín chỉ");
    }

    public void hienThi() {
        System.out.printf(DINH_DANG_DONG, ma, tenMon, soTinChi);
    }

    public String toFileString() {
        return KY_HIEU_LOAI + "|" + ma + "|" + tenMon + "|" + soTinChi;
    }

    public static void inTieuDe() {
        System.out.printf(DINH_DANG_DONG, "Mã", "Tên môn học", "Số tín chỉ");
        System.out.println("-".repeat(60));
    }
}
