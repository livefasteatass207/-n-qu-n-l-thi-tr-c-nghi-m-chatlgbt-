package tracnghiem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Các ràng buộc liên kết được áp dụng cho mọi thao tác quản lý. */
public final class QuyTacDuLieu {
    private final DanhSachMonHoc mon;
    private final DanhSachNguoiDung nguoi;
    private final DanhSachCauHoi cau;
    private final DanhSachDeThi de;
    private final DanhSachKetQua ketQua;
    public QuyTacDuLieu(DanhSachMonHoc mon, DanhSachNguoiDung nguoi, DanhSachCauHoi cau,
                        DanhSachDeThi de, DanhSachKetQua ketQua) {
        this.mon = mon; this.nguoi = nguoi; this.cau = cau; this.de = de; this.ketQua = ketQua;
    }
    public void kiemTraToanBo() {
        for (CauHoi ch : cau.getTatCa()) { kiemTraCau(ch); }
        for (DeThi dt : de.getTatCa()) { kiemTraDe(dt); }
        for (KetQuaThi kq : ketQua.getTatCa()) { kiemTraKetQua(kq, false); }
    }
    /** Bổ sung thông tin tra cứu cũ, không tạo ra câu trả lời chưa từng được lưu. */
    public boolean boSungLichSuCu() {
        List<KetQuaThi> moi = new ArrayList<>();
        boolean canLuu = false;
        for (KetQuaThi kq : ketQua.getTatCa()) {
            if (!kq.coLichSu()) {
                kq = kq.voiLichSu((ThiSinh) nguoi.timTheoMa(kq.getMaThiSinh()), de.timTheoMa(kq.getMaDeThi()));
                canLuu = true;
            }
            moi.add(kq);
        }
        return !canLuu || ketQua.thayTheTatCa(moi);
    }
    public void ganQuyTac() {
        mon.datQuyTac(x -> { }, mh -> {
            can(cau.timTheoMonHoc(mh.getMa()).isEmpty() && de.timTheoMonHoc(mh.getMa()).isEmpty(),
                    "Không xóa môn " + mh.getMa() + " còn có câu hỏi/đề thi");
        }, (a, b) -> { });
        nguoi.datQuyTac(x -> { }, nd -> {
            can(ketQua.timTheoThiSinh(nd.getMa()).isEmpty(), "Không xóa người đã có kết quả thi; cần giữ lịch sử");
        }, (a, b) -> can(a.getClass().equals(b.getClass()), "Không được đổi loại người dùng dưới cùng mã"));
        cau.datQuyTac(this::kiemTraCau, ch -> {
            can(de.timDeChuaCauHoi(ch.getMa()).isEmpty(), "Không xóa câu hỏi còn nằm trong đề thi");
        }, (a, b) -> {
            List<DeThi> cacDe = de.timDeChuaCauHoi(a.getMa());
            can(cacDe.isEmpty() || a.getMaMonHoc().equals(b.getMaMonHoc()), "Không đổi môn câu hỏi đang được đề thi sử dụng");
            if (!a.toFileString().equals(b.toFileString())) {
                for (DeThi dt : cacDe) {
                    can(ketQua.timTheoDeThi(dt.getMa()).isEmpty(), "Câu hỏi đã dùng trong bài thi có kết quả; hãy tạo câu mới");
                }
            }
        });
        de.datQuyTac(this::kiemTraDe, dt -> {
            can(ketQua.timTheoDeThi(dt.getMa()).isEmpty(), "Không xóa đề đã có kết quả thi");
        }, (a, b) -> can(a.toFileString().equals(b.toFileString()) || ketQua.timTheoDeThi(a.getMa()).isEmpty(),
                "Đề đã có kết quả, không sửa nội dung dưới cùng mã; hãy tạo đề mới"));
        ketQua.datQuyTac(kq -> kiemTraKetQua(kq, true), x -> { }, (a, b) -> {
            can(a.getMaThiSinh().equals(b.getMaThiSinh()) && a.getMaDeThi().equals(b.getMaDeThi()), "Không chuyển kết quả sang người/đề khác");
            if (a.coLichSu()) {
                can(a.getNguon().equals(b.getNguon()) && a.getMaMonLucThi().equals(b.getMaMonLucThi()) && a.getTenDeLucThi().equals(b.getTenDeLucThi())
                        && a.getTenThiSinhLucThi().equals(b.getTenThiSinhLucThi()) && a.getLopLucThi().equals(b.getLopLucThi()),
                        "Không sửa thông tin lịch sử tại thời điểm thi");
            }
            can(!a.coChiTiet() || a.toFileString().equals(b.toFileString()), "Không sửa kết quả chấm tự động");
        });
    }
    private void kiemTraCau(CauHoi ch) {
        can(mon.timTheoMa(ch.getMaMonHoc()) != null, "Câu " + ch.getMa() + " tham chiếu môn không tồn tại");
    }
    private void kiemTraDe(DeThi dt) {
        can(mon.timTheoMa(dt.getMaMonHoc()) != null, "Đề " + dt.getMa() + " tham chiếu môn không tồn tại");
        for (String ma : dt.getDanhSachMaCauHoi()) {
            CauHoi ch = cau.timTheoMa(ma);
            can(ch != null && ch.getMaMonHoc().equals(dt.getMaMonHoc()), "Đề " + dt.getMa() + " có câu thiếu/khác môn: " + ma);
        }
    }
    private void kiemTraKetQua(KetQuaThi kq, boolean batBuocLichSu) {
        can(nguoi.timTheoMa(kq.getMaThiSinh()) instanceof ThiSinh, "Kết quả " + kq.getMa() + " thiếu thí sinh hợp lệ");
        DeThi dt = de.timTheoMa(kq.getMaDeThi());
        can(dt != null, "Kết quả " + kq.getMa() + " thiếu đề thi");
        can(kq.getTongSoCau() == dt.getSoCauHoi(), "Tổng số câu không khớp đề: " + kq.getMa());
        can(!batBuocLichSu || kq.coLichSu(), "Kết quả mới cần thông tin tại thời điểm thi");
        can(!kq.coLichSu() || kq.getMaMonLucThi().equals(dt.getMaMonHoc()), "Môn lịch sử không khớp đề: " + kq.getMa());
        if (kq.coChiTiet()) {
            for (int i = 0; i < kq.getTongSoCau(); i++) {
                CauHoi snapshot = kq.getChiTiet().get(i).getCauHoi();
                String ma = dt.getDanhSachMaCauHoi().get(i);
                can(snapshot.getMa().equals(ma) && snapshot.toFileString().equals(cau.timTheoMa(ma).toFileString()),
                        "Snapshot không khớp câu hỏi của đề: " + kq.getMa());
            }
        }
        // Cận điểm xét cả điểm từng phần; không dùng công thức số câu đúng/tổng câu.
        double diemMoiCau = 10.0 / dt.getSoCauHoi(), tongThieu = 0;
        List<Double> loiIchDungHet = new ArrayList<>();
        for (String ma : dt.getDanhSachMaCauHoi()) {
            CauHoi ch = cau.timTheoMa(ma);
            double diemThieu = ch instanceof CauHoiNhieuDapAn
                    ? diemMoiCau * (((CauHoiNhieuDapAn) ch).getDapAnDung().length() - 1)
                        / ((CauHoiNhieuDapAn) ch).getDapAnDung().length() : 0;
            tongThieu += diemThieu;
            loiIchDungHet.add(diemMoiCau - diemThieu);
        }
        loiIchDungHet.sort(Comparator.reverseOrder());
        double toiDa = tongThieu;
        for (int i = 0; i < kq.getSoCauDung(); i++) { toiDa += loiIchDungHet.get(i); }
        can(kq.getDiem() + 0.0051 >= diemMoiCau * kq.getSoCauDung() && kq.getDiem() <= toiDa + 0.0051,
                "Điểm không phù hợp số câu đúng/điểm từng phần: " + kq.getMa());
    }
    private static void can(boolean dieuKien, String thongBao) {
        if (!dieuKien) { throw new IllegalArgumentException(thongBao); }
    }
}
