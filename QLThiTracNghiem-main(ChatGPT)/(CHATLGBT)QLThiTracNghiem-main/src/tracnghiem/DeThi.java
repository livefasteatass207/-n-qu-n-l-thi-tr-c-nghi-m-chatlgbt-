package tracnghiem;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;

/**
 * Thực thể đề thi: thuộc một môn học, có thời gian làm bài và danh sách MÃ câu hỏi.
 * Dòng file: DETHI|ma|tenDe|maMonHoc|thoiGianLamBai|CH001,CH002,...
 */
public class DeThi {

    public static final String KY_HIEU_LOAI = "DETHI";
    public static final String TIEN_TO = "DT";
    private static final String DINH_DANG_DONG = "%-7s %-32s %-8s %-9s %-7s %s%n";

    // THUỘC TÍNH STATIC: bộ đếm sinh mã đề thi
    private static long boDem = 0;

    private String ma;
    private String tenDe;
    private String maMonHoc;
    private int thoiGianLamBai; // phút
    private ArrayList<String> danhSachMaCauHoi;

    public DeThi() {
        this.ma = ""; this.tenDe = ""; this.maMonHoc = "";
        this.thoiGianLamBai = 15; this.danhSachMaCauHoi = new ArrayList<>();
    }

    public DeThi(String ma, String tenDe, String maMonHoc, int thoiGianLamBai, List<String> danhSachMaCauHoi) {
        this.ma = KiemTra.maCoDinh(this.ma, ma);
        this.tenDe = KiemTra.chuoi(tenDe, "Tên đề thi");
        this.maMonHoc = KiemTra.ma(maMonHoc);
        this.thoiGianLamBai = KiemTra.soNguyen(thoiGianLamBai, 1, 180, "Thời gian làm bài");
        this.danhSachMaCauHoi = kiemTraCacMa(danhSachMaCauHoi);
        capNhatBoDem(ma);
    }

    // PHƯƠNG THỨC STATIC: sinh mã kế tiếp, ví dụ DT003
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

    public String getTenDe() {
        return tenDe;
    }

    public void setTenDe(String tenDe) {
        this.tenDe = KiemTra.chuoi(tenDe, "Tên đề thi");
    }

    public String getMaMonHoc() {
        return maMonHoc;
    }

    public void setMaMonHoc(String maMonHoc) {
        this.maMonHoc = KiemTra.ma(maMonHoc);
    }

    public int getThoiGianLamBai() {
        return thoiGianLamBai;
    }

    public void setThoiGianLamBai(int thoiGianLamBai) {
        this.thoiGianLamBai = KiemTra.soNguyen(thoiGianLamBai, 1, 180, "Thời gian làm bài");
    }

    public ArrayList<String> getDanhSachMaCauHoi() {
        return new ArrayList<>(danhSachMaCauHoi);
    }

    public void setDanhSachMaCauHoi(List<String> danhSachMaCauHoi) {
        this.danhSachMaCauHoi = kiemTraCacMa(danhSachMaCauHoi);
    }

    public int getSoCauHoi() {
        return danhSachMaCauHoi.size();
    }

    private static ArrayList<String> kiemTraCacMa(List<String> ds) {
        if (ds == null || ds.isEmpty()) { throw new IllegalArgumentException("Đề phải có ít nhất một câu hỏi"); }
        LinkedHashSet<String> ma = new LinkedHashSet<>();
        for (String m : ds) { ma.add(KiemTra.ma(m)); }
        return new ArrayList<>(ma);
    }

    public boolean coCauHoi(String maCauHoi) {
        for (String m : danhSachMaCauHoi) {
            if (m.equalsIgnoreCase(maCauHoi)) {
                return true;
            }
        }
        return false;
    }

    /** Gỡ một câu hỏi khỏi đề (dùng khi câu hỏi bị xóa). */
    public boolean xoaCauHoi(String maCauHoi) {
        ArrayList<String> moi = new ArrayList<>(danhSachMaCauHoi);
        boolean daXoa = moi.removeIf(m -> m.equalsIgnoreCase(maCauHoi));
        if (daXoa) { danhSachMaCauHoi = kiemTraCacMa(moi); }
        return daXoa;
    }

    public void hienThi() {
        System.out.printf(DINH_DANG_DONG, ma, tenDe, maMonHoc, thoiGianLamBai + " phút",
                getSoCauHoi() + " câu", String.join(",", danhSachMaCauHoi));
    }

    public String toFileString() {
        return KY_HIEU_LOAI + "|" + ma + "|" + tenDe + "|" + maMonHoc + "|" + thoiGianLamBai + "|"
                + String.join(",", danhSachMaCauHoi);
    }

    public static void inTieuDe() {
        System.out.printf(DINH_DANG_DONG, "Mã", "Tên đề", "Môn", "Thời gian", "Số câu", "Mã câu hỏi");
        System.out.println("-".repeat(110));
    }
}
