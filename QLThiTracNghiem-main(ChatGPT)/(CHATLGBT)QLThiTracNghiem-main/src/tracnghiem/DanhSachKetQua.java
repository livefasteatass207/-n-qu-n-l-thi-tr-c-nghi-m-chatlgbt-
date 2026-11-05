package tracnghiem;

import java.util.ArrayList;
import java.util.List;

/**
 * KẾ THỪA: lớp danh sách kết quả thi, extends DanhSach<KetQuaThi>.
 * Tìm kiếm: theo mã, theo thí sinh, theo đề thi, theo khoảng điểm.
 */
public class DanhSachKetQua extends DanhSach<KetQuaThi> {

    public static final String TEN_FILE = "ketqua.txt";

    public DanhSachKetQua() {
        super(THU_MUC_MAC_DINH + "/" + TEN_FILE);
    }

    public DanhSachKetQua(String duongDanFile) {
        super(duongDanFile);
    }

    @Override
    protected void capNhatBoDemTuMa(String ma) { KetQuaThi.capNhatBoDem(ma); }

    @Override
    protected String layMa(KetQuaThi doiTuong) {
        return doiTuong.getMa();
    }

    @Override
    protected KetQuaThi phanTichDong(String dong) {
        String[] t = tachTruong(dong, 8);
        kiemTraLoai(t[0], KetQuaThi.KY_HIEU_LOAI);
        if (t.length != 8 && t.length != 13 && t.length != 14) { throw new IllegalArgumentException("Kết quả cần 8, 13 hoặc 14 trường"); }
        double diem = KiemTra.diem(Double.parseDouble(t[4]));
        int dung = Integer.parseInt(t[5]), tong = Integer.parseInt(t[6]);
        if (t.length == 8) {
            return new KetQuaThi(t[1], t[2], t[3], diem, dung, tong, NhapLieu.docNgay(t[7])).voiNguon("DU_LIEU_CU");
        }
        List<ChiTietTraLoi> chiTiet = new ArrayList<>();
        if (!t[12].isEmpty()) {
            for (String ct : t[12].split(";", -1)) { chiTiet.add(ChiTietTraLoi.doc(ct)); }
        }
        return new KetQuaThi(t[1], t[2], t[3], diem, dung, tong, NhapLieu.docNgay(t[7]),
                t[8], t[9], t[10], t[11], chiTiet).voiNguon(t.length == 14 ? t[13] : chiTiet.isEmpty() ? "DU_LIEU_CU" : "TRUC_TIEP");
    }

    @Override
    protected String chuyenThanhDong(KetQuaThi doiTuong) {
        return doiTuong.toFileString();
    }

    @Override
    protected void hienThiPhanTu(KetQuaThi doiTuong) {
        doiTuong.hienThi();
    }

    @Override
    protected void inTieuDe() {
        KetQuaThi.inTieuDe();
    }

    public List<KetQuaThi> timTheoThiSinh(String maThiSinh) {
        List<KetQuaThi> ketQua = new ArrayList<>();
        for (KetQuaThi kq : getTatCa()) {
            if (kq.getMaThiSinh().equalsIgnoreCase(maThiSinh.trim())) {
                ketQua.add(kq);
            }
        }
        return ketQua;
    }

    public List<KetQuaThi> timTheoDeThi(String maDeThi) {
        List<KetQuaThi> ketQua = new ArrayList<>();
        for (KetQuaThi kq : getTatCa()) {
            if (kq.getMaDeThi().equalsIgnoreCase(maDeThi.trim())) {
                ketQua.add(kq);
            }
        }
        return ketQua;
    }

    public List<KetQuaThi> timTheoKhoangDiem(double tu, double den) {
        List<KetQuaThi> ketQua = new ArrayList<>();
        for (KetQuaThi kq : getTatCa()) {
            if (kq.getDiem() >= tu && kq.getDiem() <= den) {
                ketQua.add(kq);
            }
        }
        return ketQua;
    }
}
