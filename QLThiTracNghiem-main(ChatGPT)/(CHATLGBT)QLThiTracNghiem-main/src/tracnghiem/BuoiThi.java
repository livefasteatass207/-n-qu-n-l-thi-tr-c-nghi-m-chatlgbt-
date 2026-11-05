package tracnghiem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Tổ chức một buổi thi: chọn thí sinh, chọn đề, làm bài có tính giờ, chấm điểm, lưu KetQuaThi.
 * ĐA HÌNH: danh sách ArrayList<CauHoi> chứa đủ 3 loại câu hỏi; khi gọi
 * hienThiKhiThi(), laTraLoiHopLe(), kiemTraDapAn(), chamDiem() thì Java tự chọn
 * phiên bản của lớp con thực tế (dynamic binding).
 */
public class BuoiThi {

    private DanhSachNguoiDung dsNguoiDung;
    private DanhSachDeThi dsDeThi;
    private DanhSachCauHoi dsCauHoi;
    private DanhSachKetQua dsKetQua;
    private KetQuaThi ketQuaDangCho;

    /** Constructor không tham số: tự tạo các danh sách và đọc dữ liệu từ thư mục data/. */
    public BuoiThi() {
        this(new DanhSachNguoiDung(), new DanhSachDeThi(), new DanhSachCauHoi(), new DanhSachKetQua());
        dsNguoiDung.docLai();
        dsDeThi.docLai();
        dsCauHoi.docLai();
        dsKetQua.docLai();
    }

    /** Constructor có tham số: dùng chung các danh sách với chương trình quản lý. */
    public BuoiThi(DanhSachNguoiDung dsNguoiDung, DanhSachDeThi dsDeThi,
                   DanhSachCauHoi dsCauHoi, DanhSachKetQua dsKetQua) {
        this.dsNguoiDung = dsNguoiDung;
        this.dsDeThi = dsDeThi;
        this.dsCauHoi = dsCauHoi;
        this.dsKetQua = dsKetQua;
    }

    /** Luồng chính của buổi thi. */
    public KetQuaThi layKetQuaDangCho() {
        return ketQuaDangCho == null ? null : new DanhSachKetQua().phanTichDong(ketQuaDangCho.toFileString());
    }
    public void datKetQuaDangCho(KetQuaThi kq) { ketQuaDangCho = kq; }
    public boolean luuKetQuaDangCho() {
        if (ketQuaDangCho == null) { return true; }
        KetQuaThi daCo = dsKetQua.timTheoMa(ketQuaDangCho.getMa());
        if (daCo != null && daCo.toFileString().equals(ketQuaDangCho.toFileString())) {
            ketQuaDangCho = null; return true;
        }
        if (dsKetQua.maDaDuocDung(ketQuaDangCho.getMa())) { ketQuaDangCho = ketQuaDangCho.voiMaMoi(KetQuaThi.sinhMa()); }
        if (dsKetQua.them(ketQuaDangCho)) {
            System.out.println("Đã lưu kết quả " + ketQuaDangCho.getMa() + ".");
            ketQuaDangCho = null; return true;
        }
        System.out.println("Kết quả chưa lưu được, vẫn giữ trong bộ nhớ. Sửa lỗi file, chọn 8 để đọc lại/thử lưu.");
        return false;
    }
    public void toChucThi() {
        if (!luuKetQuaDangCho() || !dsKetQua.coTheGhi()) {
            System.out.println("Cần xử lý lỗi dữ liệu trước khi bắt đầu bài mới."); return;
        }
        System.out.println();
        System.out.println("----- LÀM BÀI THI -----");
        List<ThiSinh> cacThiSinh = dsNguoiDung.layDanhSachThiSinh();
        if (cacThiSinh.isEmpty()) {
            System.out.println("Chưa có thí sinh nào. Hãy thêm thí sinh trước.");
            return;
        }
        if (dsDeThi.soLuong() == 0) {
            System.out.println("Chưa có đề thi nào. Hãy tạo đề thi trước.");
            return;
        }
        ThiSinh thiSinh = chonThiSinh(cacThiSinh);
        if (thiSinh == null) {
            System.out.println("Đã hủy buổi thi.");
            return;
        }
        DeThi deThi = chonDeThi();
        if (deThi == null) {
            System.out.println("Đã hủy buổi thi.");
            return;
        }
        if (!NhapLieu.xacNhan("Thí sinh " + thiSinh.getHoTen() + " bắt đầu làm đề " + deThi.getMa() + "?")) {
            System.out.println("Đã hủy buổi thi.");
            return;
        }
        KetQuaThi ketQua = lamBai(thiSinh, deThi);
        if (ketQua != null) { ketQuaDangCho = ketQua; luuKetQuaDangCho(); }
    }

    private ThiSinh chonThiSinh(List<ThiSinh> cacThiSinh) {
        System.out.println("Danh sách thí sinh:");
        for (ThiSinh ts : cacThiSinh) {
            System.out.printf("  %-7s %-24s lớp %s%n", ts.getMa(), ts.getHoTen(), ts.getLop());
        }
        while (true) {
            String ma = NhapLieu.nhapChuoi("Nhập mã thí sinh (0 để hủy)").toUpperCase(java.util.Locale.ROOT);
            if (ma.equals("0")) {
                return null;
            }
            NguoiDung nd = dsNguoiDung.timTheoMa(ma);
            if (nd instanceof ThiSinh) {
                return (ThiSinh) nd;
            }
            if (nd == null) {
                System.out.println("Lỗi: không tìm thấy người dùng có mã " + ma + ".");
            } else {
                System.out.println("Lỗi: " + ma + " là " + nd.getVaiTro().toLowerCase(java.util.Locale.ROOT) + ", không phải thí sinh.");
            }
        }
    }

    private DeThi chonDeThi() {
        System.out.println("Danh sách đề thi:");
        for (DeThi de : dsDeThi.getTatCa()) {
            System.out.printf("  %-7s %-32s môn %-7s %3d phút, %d câu%n", de.getMa(), de.getTenDe(),
                    de.getMaMonHoc(), de.getThoiGianLamBai(), de.getSoCauHoi());
        }
        while (true) {
            String ma = NhapLieu.nhapChuoi("Nhập mã đề thi (0 để hủy)").toUpperCase(java.util.Locale.ROOT);
            if (ma.equals("0")) {
                return null;
            }
            DeThi de = dsDeThi.timTheoMa(ma);
            if (de != null) {
                return de;
            }
            System.out.println("Lỗi: không tìm thấy đề thi có mã " + ma + ".");
        }
    }

    protected long thoiLuongNano(DeThi de) { return TimeUnit.MINUTES.toNanos(de.getThoiGianLamBai()); }

    /** Làm bài và chấm điểm; trả về KetQuaThi hoặc null nếu đề không có câu hỏi hợp lệ. */
    private KetQuaThi lamBai(ThiSinh thiSinh, DeThi deThi) {
        // ĐA HÌNH: biến kiểu lớp cha CauHoi chứa đối tượng của các lớp con
        ArrayList<CauHoi> cacCauHoi = new ArrayList<>();
        for (String maCH : deThi.getDanhSachMaCauHoi()) {
            CauHoi ch = dsCauHoi.timTheoMa(maCH);
            if (ch == null || !ch.getMaMonHoc().equals(deThi.getMaMonHoc())) {
                System.out.println("Đề không hợp lệ: câu " + maCH + " thiếu hoặc khác môn. Không tổ chức thi.");
                return null;
            } else {
                cacCauHoi.add(ch);
            }
        }
        if (cacCauHoi.isEmpty()) {
            System.out.println("Đề thi không có câu hỏi hợp lệ, không thể thi.");
            return null;
        }

        int soCau = cacCauHoi.size();
        double diemMoiCau = 10.0 / soCau;
        String[] cacTraLoi = new String[soCau];
        long hetGioLuc = System.nanoTime() + thoiLuongNano(deThi);

        System.out.println();
        System.out.println("Đề: " + deThi.getTenDe() + " | " + soCau + " câu | " + deThi.getThoiGianLamBai() + " phút");
        System.out.println("Nhấn Enter để bỏ qua câu. Hết giờ thì các câu chưa làm được 0 điểm.");

        lamBai:
        for (int i = 0; i < soCau; i++) {
            CauHoi ch = cacCauHoi.get(i);
            long conLai = Math.max(0, (hetGioLuc - System.nanoTime() + 999_999_999L) / 1_000_000_000L);
            if (conLai <= 0) {
                System.out.println("HẾT GIỜ! Các câu còn lại không được tính.");
                break;
            }
            System.out.println();
            System.out.printf("(Còn %d phút %02d giây)%n", conLai / 60, conLai % 60);
            ch.hienThiKhiThi(i + 1); // ĐA HÌNH
            System.out.println("  Hướng dẫn: " + ch.getHuongDanTraLoi()); // ĐA HÌNH
            String traLoi;
            while (true) {
                try { traLoi = NhapLieu.nhapChuoiTruocHan("  Trả lời", hetGioLuc); }
                catch (NhapLieu.KetThucNhap e) {
                    System.out.println("Nguồn nhập đã đóng. Tự động nộp các câu đã làm.");
                    break lamBai;
                }
                if (traLoi == null) {
                    System.out.println("HẾT GIỜ! Tự động nộp bài, các câu chưa làm được 0 điểm.");
                    break lamBai;
                }
                if (traLoi.isEmpty() || ch.laTraLoiHopLe(traLoi)) { // ĐA HÌNH
                    break;
                }
                System.out.println("  Lỗi: câu trả lời không hợp lệ. " + ch.getHuongDanTraLoi());
            }
            cacTraLoi[i] = traLoi;
        }

        // ===== CHẤM ĐIỂM ĐA HÌNH =====
        double tongDiem = 0;
        int soCauDung = 0;
        List<ChiTietTraLoi> chiTiet = new ArrayList<>();
        System.out.println();
        System.out.println("===== KẾT QUẢ BÀI THI =====");
        System.out.printf("%-4s %-7s %-14s %-9s %-9s %-6s %s%n", "Câu", "Mã", "Loại", "Trả lời", "Đáp án", "Đúng?", "Điểm");
        for (int i = 0; i < soCau; i++) {
            CauHoi ch = cacCauHoi.get(i);
            String traLoi = cacTraLoi[i] == null ? "" : cacTraLoi[i];
            boolean dung = !traLoi.isEmpty() && ch.kiemTraDapAn(traLoi); // ĐA HÌNH
            IChamDiem boChamDiem = ch; // INTERFACE: biến kiểu interface trỏ tới đối tượng câu hỏi
            double diem = traLoi.isEmpty() ? 0.0 : boChamDiem.chamDiem(traLoi, diemMoiCau);
            if (dung) {
                soCauDung++;
            }
            tongDiem += diem;
            chiTiet.add(new ChiTietTraLoi(ch, traLoi, diemMoiCau));
            System.out.printf("%-4d %-7s %-14s %-9s %-9s %-6s %.2f%n", i + 1, ch.getMa(), ch.getLoai(),
                    traLoi.isEmpty() ? "(bỏ)" : traLoi.toUpperCase(java.util.Locale.ROOT), ch.getDapAnDungHienThi(),
                    dung ? "Đúng" : "Sai", diem);
        }
        tongDiem = Math.min(10.0, NhapLieu.lamTron2(tongDiem));
        System.out.println("---------------------------------------------");
        System.out.printf("Thí sinh: %s - %s%n", thiSinh.getMa(), thiSinh.getHoTen());
        System.out.printf("Số câu đúng: %d/%d | Điểm: %.2f | Xếp loại: %s%n",
                soCauDung, soCau, tongDiem, KetQuaThi.xepLoai(tongDiem));

        return new KetQuaThi(KetQuaThi.sinhMa(), thiSinh.getMa(), deThi.getMa(),
                tongDiem, soCauDung, soCau, LocalDate.now(), deThi.getMaMonHoc(), deThi.getTenDe(),
                thiSinh.getHoTen(), thiSinh.getLop(), chiTiet);
    }
}
