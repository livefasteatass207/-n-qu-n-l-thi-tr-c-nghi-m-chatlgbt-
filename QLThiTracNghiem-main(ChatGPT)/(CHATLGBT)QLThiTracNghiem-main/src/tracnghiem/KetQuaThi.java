package tracnghiem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Kết quả lưu thông tin tại thời điểm thi; không nối lịch sử vào dữ liệu hiện tại. */
public class KetQuaThi {
    public static final String KY_HIEU_LOAI = "KETQUA";
    public static final String TIEN_TO = "KQ";
    private static final String DINH_DANG_DONG = "%-7s %-10s %-8s %6s %10s   %-11s %s%n";
    private static long boDem;
    private String ma, maThiSinh, maDeThi;
    private double diem;
    private int soCauDung, tongSoCau;
    private LocalDate ngayThi;
    private String maMonLucThi = "", tenDeLucThi = "", tenThiSinhLucThi = "", lopLucThi = "";
    private String nguon = "THU_CONG";
    private final List<ChiTietTraLoi> chiTiet = new ArrayList<>();

    /** Đối tượng nháp; phải đủ dữ liệu hợp lệ trước khi được thêm vào danh sách. */
    public KetQuaThi() {
        ma = ""; maThiSinh = ""; maDeThi = ""; ngayThi = LocalDate.now();
    }
    /** Tương thích bản ghi cũ 8 trường, chưa có snapshot. */
    public KetQuaThi(String ma, String maThiSinh, String maDeThi, double diem,
                     int soCauDung, int tongSoCau, LocalDate ngayThi) {
        this.ma = KiemTra.ma(ma);
        this.maThiSinh = KiemTra.ma(maThiSinh);
        this.maDeThi = KiemTra.ma(maDeThi);
        this.diem = KiemTra.diem(diem);
        this.tongSoCau = KiemTra.soNguyen(tongSoCau, 1, 10000, "Tổng số câu");
        this.soCauDung = KiemTra.soNguyen(soCauDung, 0, tongSoCau, "Số câu đúng");
        this.ngayThi = KiemTra.ngay(ngayThi);
        capNhatBoDem(ma);
    }
    public KetQuaThi(String ma, String maThiSinh, String maDeThi, double diem,
                     int soCauDung, int tongSoCau, LocalDate ngayThi, String maMon,
                     String tenDe, String tenThiSinh, String lop, List<ChiTietTraLoi> chiTiet) {
        this(ma, maThiSinh, maDeThi, diem, soCauDung, tongSoCau, ngayThi);
        this.maMonLucThi = KiemTra.ma(maMon);
        this.tenDeLucThi = KiemTra.chuoi(tenDe, "Tên đề lúc thi");
        this.tenThiSinhLucThi = KiemTra.chuoi(tenThiSinh, "Tên thí sinh lúc thi");
        this.lopLucThi = KiemTra.chuoi(lop, "Lớp lúc thi");
        this.chiTiet.addAll(List.copyOf(chiTiet));
        this.nguon = chiTiet.isEmpty() ? "THU_CONG" : "TRUC_TIEP";
        kiemTraChiTiet();
    }
    private void kiemTraChiTiet() {
        if (chiTiet.isEmpty()) { return; } // File cũ và kết quả nhập thủ công không có câu trả lời gốc.
        if (chiTiet.size() != tongSoCau) { throw new IllegalArgumentException("Thiếu chi tiết câu trả lời"); }
        double tong = 0, toiDa = 0;
        int dung = 0;
        java.util.Set<String> cacMa = new java.util.HashSet<>();
        for (ChiTietTraLoi ct : chiTiet) {
            CauHoi ch = ct.getCauHoi();
            if (!ch.getMaMonHoc().equals(maMonLucThi) || !cacMa.add(ch.getMa())) {
                throw new IllegalArgumentException("Câu hỏi lịch sử khác môn hoặc trùng mã");
            }
            tong += ct.getDiem(); toiDa += ct.getDiemToiDa();
            if (ct.dungHoanToan()) { dung++; }
        }
        if (Math.abs(toiDa - 10) > 0.000001 || dung != soCauDung || Math.abs(NhapLieu.lamTron2(tong) - diem) > 0.000001) {
            throw new IllegalArgumentException("Điểm/số câu đúng không khớp chi tiết bài làm");
        }
    }
    public KetQuaThi voiLichSu(ThiSinh ts, DeThi de) {
        if (!ts.getMa().equals(maThiSinh) || !de.getMa().equals(maDeThi)) {
            throw new IllegalArgumentException("Snapshot không đúng thí sinh/đề");
        }
        return new KetQuaThi(ma, maThiSinh, maDeThi, diem, soCauDung, tongSoCau, ngayThi,
                de.getMaMonHoc(), de.getTenDe(), ts.getHoTen(), ts.getLop(), chiTiet).voiNguon(nguon);
    }
    public KetQuaThi voiMaMoi(String maMoi) {
        return new KetQuaThi(maMoi, maThiSinh, maDeThi, diem, soCauDung, tongSoCau, ngayThi,
                maMonLucThi, tenDeLucThi, tenThiSinhLucThi, lopLucThi, chiTiet).voiNguon(nguon);
    }
    public KetQuaThi suaThuCong(double diemMoi, int soDung, LocalDate ngay) {
        if (!chiTiet.isEmpty()) { throw new IllegalArgumentException("Bài chấm tự động không được sửa điểm thủ công"); }
        return new KetQuaThi(ma, maThiSinh, maDeThi, diemMoi, soDung, tongSoCau, ngay,
                maMonLucThi, tenDeLucThi, tenThiSinhLucThi, lopLucThi, chiTiet).voiNguon(nguon);
    }
    KetQuaThi voiNguon(String nguon) {
        if (!java.util.Set.of("DU_LIEU_CU", "THU_CONG", "TRUC_TIEP").contains(nguon)
                || coChiTiet() != nguon.equals("TRUC_TIEP")) {
            throw new IllegalArgumentException("Nguồn kết quả không phù hợp chi tiết bài làm");
        }
        this.nguon = nguon;
        return this;
    }
    public String getNguon() { return nguon; }
    public boolean tuDuLieuCu() { return nguon.equals("DU_LIEU_CU"); }
    public boolean coLichSu() { return !maMonLucThi.isEmpty(); }
    public boolean coChiTiet() { return !chiTiet.isEmpty(); }
    public String getMaMonLucThi() { return maMonLucThi; }
    public String getTenDeLucThi() { return tenDeLucThi; }
    public String getTenThiSinhLucThi() { return tenThiSinhLucThi; }
    public String getLopLucThi() { return lopLucThi; }
    public List<ChiTietTraLoi> getChiTiet() { return List.copyOf(chiTiet); }
    public static String sinhMa() { return NhapLieu.taoMa(TIEN_TO, boDem + 1); }
    public static void capNhatBoDem(String ma) { boDem = Math.max(boDem, NhapLieu.maThanhSo(ma, TIEN_TO)); }
    public static String xepLoai(double diem) {
        KiemTra.diem(diem);
        if (diem >= 8) { return "Giỏi"; }
        if (diem >= 6.5) { return "Khá"; }
        if (diem >= 5) { return "Trung bình"; }
        return "Yếu";
    }
    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = KiemTra.maCoDinh(this.ma, ma); }
    public String getMaThiSinh() { return maThiSinh; }
    public void setMaThiSinh(String ma) { this.maThiSinh = KiemTra.maCoDinh(this.maThiSinh, ma); }
    public String getMaDeThi() { return maDeThi; }
    public void setMaDeThi(String ma) { this.maDeThi = KiemTra.maCoDinh(this.maDeThi, ma); }
    public double getDiem() { return diem; }
    public void setDiem(double diem) { camSuaBaiTuDong(); this.diem = KiemTra.diem(diem); }
    public int getSoCauDung() { return soCauDung; }
    public void setSoCauDung(int n) { camSuaBaiTuDong(); this.soCauDung = KiemTra.soNguyen(n, 0, tongSoCau, "Số câu đúng"); }
    public int getTongSoCau() { return tongSoCau; }
    public void setTongSoCau(int n) { camSuaBaiTuDong(); this.tongSoCau = KiemTra.soNguyen(n, Math.max(1, soCauDung), 10000, "Tổng số câu"); }
    public LocalDate getNgayThi() { return ngayThi; }
    public void setNgayThi(LocalDate d) { camSuaBaiTuDong(); this.ngayThi = KiemTra.ngay(d); }
    private void camSuaBaiTuDong() {
        if (coChiTiet()) { throw new IllegalArgumentException("Không được sửa trực tiếp bài chấm tự động"); }
    }
    public void hienThi() {
        System.out.printf(DINH_DANG_DONG, ma, maThiSinh, maDeThi, String.format("%.2f", diem),
                soCauDung + "/" + tongSoCau, xepLoai(diem), NhapLieu.dinhDangNgay(ngayThi));
    }
    public void hienThiChiTiet() {
        System.out.printf("Lúc thi: %s | %s | Môn %s | Lớp %s%n", tenThiSinhLucThi, tenDeLucThi, maMonLucThi, lopLucThi);
        if (tuDuLieuCu()) { System.out.println("Lưu ý: thông tin môn/lớp/tên của kết quả cũ được bổ sung từ dữ liệu hiện có khi nâng cấp."); }
        if (chiTiet.isEmpty()) { System.out.println("Không có câu trả lời gốc (kết quả cũ/nhập thủ công)."); return; }
        int i = 0;
        for (ChiTietTraLoi ct : chiTiet) {
            CauHoi ch = ct.getCauHoi();
            ch.hienThiKhiThi(++i);
            System.out.printf("  Trả lời: %s | Đáp án: %s | Điểm: %.2f/%.2f%n",
                    ct.getTraLoi().isEmpty() ? "(bỏ)" : ct.getTraLoi(), ch.getDapAnDungHienThi(), ct.getDiem(), ct.getDiemToiDa());
        }
    }
    public String toFileString() {
        String s = KY_HIEU_LOAI + "|" + ma + "|" + maThiSinh + "|" + maDeThi + "|" + diem + "|"
                + soCauDung + "|" + tongSoCau + "|" + NhapLieu.dinhDangNgay(ngayThi);
        if (!coLichSu()) { return s; }
        List<String> cacCau = new ArrayList<>();
        for (ChiTietTraLoi ct : chiTiet) { cacCau.add(ct.toFileString()); }
        return s + "|" + maMonLucThi + "|" + tenDeLucThi + "|" + tenThiSinhLucThi + "|" + lopLucThi + "|" + String.join(";", cacCau) + "|" + nguon;
    }
    public static void inTieuDe() {
        System.out.printf(DINH_DANG_DONG, "Mã", "Thí sinh", "Đề thi", "Điểm", "Đúng/Tổng", "Xếp loại", "Ngày thi");
        System.out.println("-".repeat(95));
    }
}
