package tracnghiem;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Kiểm thử không cần JUnit; mọi thao tác ghi đều dùng thư mục tạm. */
public final class KiemThuHoiQuy {
    private static int soKiemTra;
    private static final LocalDate NGAY = LocalDate.of(2026, 1, 1);
    private static void dung(boolean dieuKien, String ten) {
        if (!dieuKien) { throw new AssertionError(ten); }
        System.out.println("PASS " + (++soKiemTra) + ": " + ten);
    }
    private static void tuChoi(Runnable r, String ten) {
        try { r.run(); } catch (IllegalArgumentException | UnsupportedOperationException | java.time.DateTimeException e) { dung(true, ten); return; }
        throw new AssertionError("Chưa từ chối: " + ten);
    }
    private static String java() {
        return Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java").toString();
    }
    private static final class BoDuLieu {
        final Path thuMuc;
        final DanhSachMonHoc mon;
        final DanhSachNguoiDung nguoi;
        final DanhSachCauHoi cau;
        final DanhSachDeThi de;
        final DanhSachKetQua kq;
        BoDuLieu() throws IOException {
            thuMuc = Files.createTempDirectory("oop-test-");
            mon = new DanhSachMonHoc(thuMuc.resolve("monhoc.txt").toString());
            nguoi = new DanhSachNguoiDung(thuMuc.resolve("nguoidung.txt").toString());
            cau = new DanhSachCauHoi(thuMuc.resolve("cauhoi.txt").toString());
            de = new DanhSachDeThi(thuMuc.resolve("dethi.txt").toString());
            kq = new DanhSachKetQua(thuMuc.resolve("ketqua.txt").toString());
            mon.them(new MonHoc("MH001", "OOP", 3)); mon.them(new MonHoc("MH002", "CSDL", 3));
            nguoi.them(new ThiSinh("TS001", "An", LocalDate.of(2005, 1, 1), "an@example.com", "LOP_CU"));
            nguoi.them(new ThiSinh("TS002", "Bình", LocalDate.of(2005, 1, 1), "binh@example.com", "LOP_CU"));
            List<LuaChon> lc = List.of(new LuaChon('A', "A"), new LuaChon('B', "B"), new LuaChon('C', "C"));
            cau.them(new CauHoiMotDapAn("CH001", "Một đáp án", "MH001", 1, lc, 'B'));
            cau.them(new CauHoiNhieuDapAn("CH002", "Nhiều đáp án", "MH001", 2, lc, "AC"));
            cau.them(new CauHoiDungSai("CH003", "Đúng sai", "MH001", 1, true));
            de.them(new DeThi("DT001", "Đề thử", "MH001", 1, List.of("CH001", "CH002", "CH003")));
            QuyTacDuLieu qt = new QuyTacDuLieu(mon, nguoi, cau, de, kq);
            qt.kiemTraToanBo(); qt.ganQuyTac();
        }
        KetQuaThi ketQua(String ma, String ts, double diem, int dung) {
            return new KetQuaThi(ma, ts, "DT001", diem, dung, 3, NGAY)
                    .voiLichSu((ThiSinh) nguoi.timTheoMa(ts), de.timTheoMa("DT001"));
        }
        ThongKe thongKe(PrintStream out) { return new ThongKe(mon, nguoi, cau, de, kq, out); }
    }
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("next")) {
            DanhSachNguoiDung ds = new DanhSachNguoiDung(args[1]);
            if (ds.docLai() < 0) { throw new AssertionError("Đọc mã đã dùng"); }
            System.out.println(ThiSinh.sinhMa()); return;
        }
        if (args.length > 0 && args[0].equals("timer")) { chayTienTrinhThi(Path.of(args[1])); return; }
        kiemTraKhoa(); kiemTraDoiTuong(); kiemTraLuuFile(); kiemTraDocFile(); kiemTraLienKet();
        kiemTraLichSu(); kiemTraXepHangBaoCao(); kiemTraDuLieuMau(); kiemTraHetGio();
        System.out.println("ALL PASS: " + soKiemTra + " kiểm tra. Dữ liệu dự án không bị thay đổi.");
    }
    private static void kiemTraKhoa() throws Exception {
        Path dir = Files.createTempDirectory("oop-lock-");
        try (KhoaDuLieu mot = KhoaDuLieu.mo(dir)) {
            dung(mot.conHieuLuc(), "Giữ khóa thư mục dữ liệu");
            try {
                KhoaDuLieu hai = KhoaDuLieu.mo(dir);
                hai.close();
                throw new AssertionError("Hai phiên dùng chung thư mục");
            } catch (IOException | java.nio.channels.OverlappingFileLockException e) {
                dung(true, "Không cho hai phiên cùng sửa thư mục");
            }
        }
        try (KhoaDuLieu moi = KhoaDuLieu.mo(dir)) { dung(moi.conHieuLuc(), "Thoát phiên trước nhả khóa"); }
    }
    private static void kiemTraDoiTuong() throws Exception {
        tuChoi(() -> new MonHoc("bad code!", "Tên", 3), "Mã sai bị từ chối tại constructor");
        tuChoi(() -> new MonHoc("MH001", "", 3), "Tên rỗng bị từ chối");
        tuChoi(() -> new MonHoc("MH001", "Tên", 0), "Tín chỉ không hợp lệ bị từ chối");
        tuChoi(() -> new ThiSinh("TS001", "An", LocalDate.of(2099, 1, 1), "a@b.com", "L"), "Ngày sinh tương lai bị từ chối");
        tuChoi(() -> new ThiSinh("TS001", "An", NGAY, "sai", "L"), "Email sai bị từ chối");
        tuChoi(() -> new KetQuaThi("KQ001", "TS001", "DT001", Double.NaN, 0, 1, NGAY), "NaN bị từ chối");
        tuChoi(() -> new KetQuaThi("KQ001", "TS001", "DT001", Double.POSITIVE_INFINITY, 0, 1, NGAY), "Infinity bị từ chối");
        tuChoi(() -> new DeThi("DT001", "Tên", "MH001", 0, List.of("CH001")), "Thời gian sai bị từ chối");
        tuChoi(() -> new DeThi("DT001", "Tên", "MH001", 1, List.of()), "Đề rỗng bị từ chối");
        tuChoi(() -> NhapLieu.docNgay("31/02/2005"), "Ngày lịch sai bị từ chối");
        BoDuLieu b = new BoDuLieu();
        MonHoc m = b.mon.timTheoMa("MH001");
        tuChoi(() -> m.setMa("MH999"), "Mã định danh không thay đổi");
        m.setTenMon("Tên ở bản sao");
        dung(b.mon.timTheoMa("MH001").getTenMon().equals("OOP"), "Sửa đối tượng trả về không sửa kho dữ liệu");
        b.mon.getTatCa().get(0).setTenMon("Tên khác");
        dung(b.mon.timTheoMa("MH001").getTenMon().equals("OOP"), "Danh sách chỉ đọc trả bản sao thực thể");
        tuChoi(() -> b.mon.getTatCa().clear(), "Không thay cấu trúc danh sách trả về");
        b.mon.timTheoTen("oop").get(0).setTenMon("Ngoài");
        dung(b.mon.timTheoMa("MH001").getTenMon().equals("OOP"), "Tìm kiếm cũng không lộ tham chiếu nội bộ");
        MonHoc moi = new MonHoc("MH003", "Mới", 2);
        b.mon.them(moi); moi.setTenMon("Sửa sau thêm");
        dung(b.mon.timTheoMa("MH003").getTenMon().equals("Mới"), "Đối tượng đầu vào được sao chép");
        CauHoiCoLuaChon ch = (CauHoiCoLuaChon) b.cau.timTheoMa("CH001");
        ch.getDanhSachLuaChon().clear();
        dung(ch.laTraLoiHopLe("B"), "Sửa danh sách lựa chọn ngoài không ảnh hưởng câu hỏi");
        dung(Arrays.stream(LuaChon.class.getMethods()).noneMatch(x -> x.getName().startsWith("set")), "LuaChon bất biến");
        tuChoi(() -> new CauHoiMotDapAn("CH090", "Q", "MH001", 1, List.of(new LuaChon('A', "A"), new LuaChon('C', "C")), 'C'), "Ký hiệu không liên tiếp bị từ chối");
        CauHoi nhieu = b.cau.timTheoMa("CH002");
        dung(nhieu.chamDiem("A", 2) == 1 && nhieu.chamDiem("AB", 2) == 0 && nhieu.kiemTraDapAn("c,a,a"), "Chấm điểm nhiều đáp án vẫn đúng");
        dung(b.cau.timTheoMa("CH003").kiemTraDapAn("Đúng"), "Đúng/sai hỗ trợ tiếng Việt");
        ThongKeDiem tk = new ThongKeDiem(); tk.them(4); tk.them(8);
        dung(tk.getTrungBinh() == 6 && tk.getDoLechChuan() == 2 && tk.getTiLeDat() == 50, "Công thức thống kê");
        tuChoi(() -> tk.them(Double.NaN), "Bộ cộng dồn từ chối NaN");
    }
    private static void kiemTraLuuFile() throws Exception {
        BoDuLieu b = new BoDuLieu();
        String duongDan = b.mon.getDuongDanFile();
        String truoc = Files.readString(Path.of(duongDan));
        b.mon.setDuongDanFile(b.thuMuc.toString());
        dung(!b.mon.them(new MonHoc("MH009", "Lỗi thêm", 3)) && b.mon.soLuong() == 2, "Thêm lỗi ghi: false và không đổi bộ nhớ");
        dung(!b.mon.sua("MH001", new MonHoc("MH001", "Lỗi sửa", 4)) && b.mon.timTheoMa("MH001").getTenMon().equals("OOP"), "Sửa lỗi ghi không làm lệch bộ nhớ");
        dung(!b.mon.xoa("MH002") && b.mon.soLuong() == 2, "Xóa lỗi ghi không làm mất trong bộ nhớ");
        dung(Files.readString(Path.of(duongDan)).equals(truoc), "File gốc giữ nguyên sau lỗi ghi");
        b.mon.setDuongDanFile(duongDan); b.mon.docLai();
        dung(b.mon.them(new MonHoc("MH003", "Khôi phục", 2)), "Có thể lưu sau xử lý lỗi và đọc lại");
        dung(Files.readString(Path.of(duongDan + ".bak")).equals(truoc), "Bản sao lưu chứa đúng phiên bản trước");
        DanhSachMonHoc cu = new DanhSachMonHoc(duongDan); cu.docLai();
        b.mon.them(new MonHoc("MH004", "Một phiên khác", 3));
        dung(!cu.them(new MonHoc("MH005", "Cũ", 3)) && cu.timTheoMa("MH005") == null, "Phát hiện phiên dữ liệu cũ, không ghi đè thay đổi ngoài");
        dung(Files.readString(Path.of(duongDan)).contains("MH004"), "Phiên bản mới trên đĩa không bị ghi đè");
        dung(b.nguoi.them(new ThiSinh("TS003", "Mới", NGAY, "moi@example.com", "L")) && b.nguoi.xoa("TS003"), "Xóa người chưa có kết quả hợp lệ");
        DanhSachNguoiDung docLai = new DanhSachNguoiDung(b.nguoi.getDuongDanFile()); docLai.docLai();
        dung(docLai.maDaDuocDung("TS003") && !docLai.them(new ThiSinh("TS003", "Người khác", NGAY, "khac@example.com", "L")), "Mã đã xóa không được nhập lại");
        Process p = new ProcessBuilder(java(), "-cp", System.getProperty("java.class.path"), KiemThuHoiQuy.class.getName(), "next", b.nguoi.getDuongDanFile()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        dung(p.waitFor() == 0 && out.trim().equals("TS004"), "Khởi động JVM mới vẫn cấp TS004, không dùng lại TS003");
        dung(b.de.them(new DeThi("DT002", "Đề mới", "MH001", 1, List.of("CH001"))) && b.de.xoa("DT002"), "Xóa đề chưa có kết quả");
        DanhSachDeThi deLai = new DanhSachDeThi(b.de.getDuongDanFile()); deLai.docLai();
        dung(deLai.maDaDuocDung("DT002") && !deLai.them(new DeThi("DT002", "Khác", "MH001", 1, List.of("CH001"))), "Mã đề đã xóa được giữ lại");
    }
    private static void kiemTraDocFile() throws Exception {
        Path dir = Files.createTempDirectory("oop-read-"); Path p = dir.resolve("mon.txt");
        Files.writeString(p, "MONHOC|MH001|Đúng|3\n", StandardCharsets.UTF_8);
        DanhSachMonHoc ds = new DanhSachMonHoc(p.toString()); ds.docLai();
        String hong = "MONHOC|MH001|Đúng|3\nMONHOC|MH002|Cần sửa|abc\n";
        Files.writeString(p, hong, StandardCharsets.UTF_8);
        dung(ds.docLai() == -1 && ds.soLuong() == 1, "Đọc có dòng lỗi không thay trạng thái cũ");
        dung(!ds.them(new MonHoc("MH003", "Mới", 3)) && !ds.luu() && Files.readString(p).equals(hong), "Dòng lỗi không bị mất khi thêm/lưu");
        Files.writeString(p, "MONHOC|MH001|Đúng|3\nMONHOC|MH002|Đã sửa|2\n", StandardCharsets.UTF_8);
        dung(ds.docLai() == 2 && ds.them(new MonHoc("MH003", "Mới", 3)), "Đọc lại thành công mở lại khả năng ghi");
        Files.write(p, new byte[]{(byte) 0xC3, (byte) 0x28});
        dung(ds.docLai() == -1 && ds.soLuong() == 3, "UTF-8 hỏng không xóa bộ nhớ");
        Files.writeString(p, "MONHOC|bad code!||3\n");
        dung(ds.docLai() == -1, "Đọc file kiểm tra mã và tên như constructor");
        Path k = dir.resolve("kq.txt"); Files.writeString(k, "KETQUA|KQ001|TS001|DT001|NaN|0|1|01/01/2026\n");
        dung(new DanhSachKetQua(k.toString()).docLai() == -1, "NaN từ file bị từ chối");
        Path n = dir.resolve("ng.txt"); Files.writeString(n, "THISINH|TS001|An|01/01/2099|a@b.com|L\n");
        dung(new DanhSachNguoiDung(n.toString()).docLai() == -1, "Ngày sinh tương lai từ file bị từ chối");
    }
    private static void kiemTraLienKet() throws Exception {
        BoDuLieu b = new BoDuLieu();
        dung(!b.mon.xoa("MH001"), "Chặn xóa môn còn đề/câu hỏi");
        dung(!b.cau.xoa("CH001"), "Chặn xóa câu đang nằm trong đề");
        CauHoi doiMon = b.cau.timTheoMa("CH001"); doiMon.setMaMonHoc("MH002");
        dung(!b.cau.sua("CH001", doiMon) && b.cau.timTheoMa("CH001").getMaMonHoc().equals("MH001"), "Chặn đổi môn câu hỏi trong đề");
        dung(!b.cau.them(new CauHoiDungSai("CH099", "Sai môn", "MH999", 1, true)), "Chặn thêm câu tham chiếu môn thiếu");
        dung(!b.de.them(new DeThi("DT099", "Sai", "MH001", 1, List.of("CH999"))), "Chặn đề thiếu câu hỏi");
        b.cau.them(new CauHoiDungSai("CH004", "Môn khác", "MH002", 1, true));
        dung(!b.de.them(new DeThi("DT099", "Sai môn", "MH001", 1, List.of("CH004"))), "Chặn đề chứa câu khác môn");
        dung(b.kq.them(b.ketQua("KQ001", "TS001", 10, 3)), "Thêm kết quả có snapshot hợp lệ");
        dung(!b.nguoi.xoa("TS001") && !b.de.xoa("DT001"), "Chặn xóa thí sinh/đề có lịch sử");
        DeThi doiDe = b.de.timTheoMa("DT001"); doiDe.setMaMonHoc("MH002"); doiDe.setDanhSachMaCauHoi(List.of("CH004"));
        dung(!b.de.sua("DT001", doiDe), "Chặn đổi đề đã có kết quả");
        CauHoi doiNoiDung = b.cau.timTheoMa("CH001"); doiNoiDung.setNoiDung("Đã sửa");
        dung(!b.cau.sua("CH001", doiNoiDung), "Chặn thay câu hỏi thuộc đề có lịch sử");
        dung(!b.kq.them(b.ketQua("KQ002", "TS001", 0, 3)), "Từ chối điểm mâu thuẫn số câu đúng");
    }
    private static void kiemTraLichSu() throws Exception {
        BoDuLieu b = new BoDuLieu();
        List<ChiTietTraLoi> chiTiet = List.of(new ChiTietTraLoi(b.cau.timTheoMa("CH001"), "B", 10.0 / 3),
                new ChiTietTraLoi(b.cau.timTheoMa("CH002"), "A", 10.0 / 3), new ChiTietTraLoi(b.cau.timTheoMa("CH003"), "D", 10.0 / 3));
        KetQuaThi kq = new KetQuaThi("KQ010", "TS001", "DT001", 8.33, 2, 3, NGAY, "MH001", "Đề thử", "An", "LOP_CU", chiTiet);
        dung(b.kq.them(kq), "Lưu điểm từng phần kèm chi tiết");
        DanhSachKetQua lai = new DanhSachKetQua(b.kq.getDuongDanFile()); lai.docLai();
        KetQuaThi daDoc = lai.timTheoMa("KQ010");
        dung(daDoc.coChiTiet() && daDoc.getChiTiet().size() == 3 && daDoc.getChiTiet().get(1).getDiem() > 0, "Đọc lại giữ chi tiết và điểm từng phần");
        tuChoi(() -> daDoc.setDiem(10), "Không sửa điểm bài chấm tự động");
        ThiSinh ts = (ThiSinh) b.nguoi.timTheoMa("TS001"); ts.setLop("LOP_MOI"); b.nguoi.sua("TS001", ts);
        dung(b.kq.timTheoMa("KQ010").getLopLucThi().equals("LOP_CU"), "Đổi lớp hiện tại không đổi lớp lịch sử");
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        b.thongKe(new PrintStream(text, true, StandardCharsets.UTF_8)).inTheoLop();
        dung(text.toString(StandardCharsets.UTF_8).contains("LOP_CU"), "Thống kê sử dụng lớp lúc thi");
        CauHoi banSao = daDoc.getChiTiet().get(0).getCauHoi(); banSao.setNoiDung("Sửa ngoài");
        dung(!daDoc.getChiTiet().get(0).getCauHoi().getNoiDung().equals("Sửa ngoài"), "Snapshot câu hỏi không lộ đối tượng có thể sửa");
        tuChoi(() -> new KetQuaThi("KQ011", "TS001", "DT001", 10, 3, 3, NGAY, "MH001", "Đề", "An", "L", chiTiet), "Từ chối điểm không khớp chi tiết bài làm");
        // Dữ liệu cũ được bổ sung thông tin một lần và vẫn giữ điểm gốc.
        Path legacy = b.thuMuc.resolve("legacy.txt"); Files.writeString(legacy, "KETQUA|KQ020|TS001|DT001|10.0|3|3|01/01/2026\n");
        DanhSachKetQua cu = new DanhSachKetQua(legacy.toString()); cu.docLai();
        QuyTacDuLieu qt = new QuyTacDuLieu(b.mon, b.nguoi, b.cau, b.de, cu); qt.kiemTraToanBo();
        dung(qt.boSungLichSuCu() && cu.timTheoMa("KQ020").coLichSu() && !cu.timTheoMa("KQ020").coChiTiet() && cu.timTheoMa("KQ020").tuDuLieuCu(), "Nâng cấp dữ liệu cũ không bịa câu trả lời");
        String daNangCap = Files.readString(legacy); qt.boSungLichSuCu();
        dung(Files.readString(legacy).equals(daNangCap) && Files.exists(Path.of(legacy + ".bak")), "Nâng cấp lặp lại không thay file; có bản sao cũ");
        BuoiThi buoi = new BuoiThi(b.nguoi, b.de, b.cau, b.kq);
        KetQuaThi cho = b.ketQua("KQ021", "TS002", 10, 3); buoi.datKetQuaDangCho(cho);
        String old = b.kq.getDuongDanFile(); b.kq.setDuongDanFile(b.thuMuc.toString());
        dung(!buoi.luuKetQuaDangCho() && buoi.layKetQuaDangCho() != null, "Kết quả chưa ghi được vẫn giữ để thử lại");
        b.kq.setDuongDanFile(old); b.kq.docLai();
        dung(buoi.luuKetQuaDangCho() && buoi.layKetQuaDangCho() == null && b.kq.timTheoMa("KQ021") != null, "Thử lại lưu kết quả thành công");
    }
    private static void kiemTraXepHangBaoCao() throws Exception {
        BoDuLieu b = new BoDuLieu();
        b.kq.them(b.ketQua("KQ101", "TS001", 10, 3)); b.kq.them(b.ketQua("KQ102", "TS001", 0, 0));
        b.kq.them(b.ketQua("KQ103", "TS002", 5, 1));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(); PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        ThongKe tk = b.thongKe(out); tk.inXepHangThiSinh(2); tk.inChiTietThiSinh((ThiSinh) b.nguoi.timTheoMa("TS002"));
        String s = bytes.toString(StandardCharsets.UTF_8);
        dung(s.lines().anyMatch(x -> x.matches("2\\s+TS002.*")) && s.contains("bảng: 2/2"), "Bảng và chi tiết dùng cùng quy tắc xếp hạng");
        PrintStream console = System.out; Path report = b.thuMuc.resolve("bao-cao.txt");
        dung(tk.xuatBaoCao(report.toString()) && Files.size(report) > 500 && System.out == console, "Xuất báo cáo không thay System.out");
        dung(!tk.xuatBaoCao(b.thuMuc.toString()), "Đường dẫn báo cáo lỗi trả false");
        if (Files.exists(Path.of("/dev/full"))) { dung(!tk.xuatBaoCao("/dev/full"), "Thiết bị không ghi được không báo thành công"); }
    }
    private static void kiemTraDuLieuMau() throws Exception {
        Path data = Path.of("data"), dir = Files.createTempDirectory("oop-sample-");
        for (String ten : List.of("monhoc", "nguoidung", "cauhoi", "dethi", "ketqua")) {
            Files.copy(data.resolve(ten + ".txt"), dir.resolve(ten + ".txt"));
        }
        QuanLyThiTracNghiem ql = new QuanLyThiTracNghiem(dir.toString());
        DanhSachKetQua kq = new DanhSachKetQua(dir.resolve("ketqua.txt").toString());
        dung(kq.docLai() == 150 && kq.getTatCa().stream().allMatch(KetQuaThi::coLichSu), "Đọc và nâng cấp đủ 150 kết quả mẫu");
        String truoc = Files.readString(dir.resolve("monhoc.txt"));
        Files.writeString(dir.resolve("cauhoi.txt"), "DUNGSAI|CH001|Sai tham chiếu|MH999|1|D\n");
        ql.taiDuLieu(); ql.luuTatCa();
        dung(Files.readString(dir.resolve("monhoc.txt")).equals(truoc), "Lỗi liên kết khi đọc lại khóa ghi cả bộ dữ liệu");
    }
    private static void chayTienTrinhThi(Path dir) throws Exception {
        DanhSachNguoiDung ng = new DanhSachNguoiDung(dir.resolve("nguoidung.txt").toString()); ng.docLai();
        DanhSachDeThi de = new DanhSachDeThi(dir.resolve("dethi.txt").toString()); de.docLai();
        DanhSachCauHoi ch = new DanhSachCauHoi(dir.resolve("cauhoi.txt").toString()); ch.docLai();
        DanhSachKetQua kq = new DanhSachKetQua(dir.resolve("timer-results.txt").toString()); kq.docLai();
        BuoiThi buoi = new BuoiThi(ng, de, ch, kq) {
            @Override protected long thoiLuongNano(DeThi dt) { return TimeUnit.MILLISECONDS.toNanos(300); }
        };
        buoi.toChucThi();
        System.out.println("TIMER_SAVED=" + kq.soLuong());
        System.out.println("MENU_VALUE=" + NhapLieu.nhapSoNguyen("Menu sau hết giờ", 0, 8));
    }
    private static void kiemTraHetGio() throws Exception {
        BoDuLieu b = new BoDuLieu(); Path log = b.thuMuc.resolve("timer.log");
        Process p = new ProcessBuilder(java(), "-cp", System.getProperty("java.class.path"), KiemThuHoiQuy.class.getName(), "timer", b.thuMuc.toString())
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            OutputStream in = p.getOutputStream(); in.write("TS001\nDT001\ny\n".getBytes(StandardCharsets.UTF_8)); in.flush();
            long han = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
            while (!Files.readString(log).contains("TIMER_SAVED=1") && System.nanoTime() < han) { Thread.sleep(20); }
            dung(Files.readString(log).contains("TIMER_SAVED=1") && p.isAlive(), "Hết giờ tự lưu dù chưa có thêm dữ liệu nhập");
            in.write("7\n0\n".getBytes(StandardCharsets.UTF_8)); in.flush(); in.close();
            dung(p.waitFor(5, TimeUnit.SECONDS) && p.exitValue() == 0 && Files.readString(log).contains("MENU_VALUE=0"), "Đáp án muộn bị bỏ, không trở thành lệnh menu");
            DanhSachKetQua kq = new DanhSachKetQua(b.thuMuc.resolve("timer-results.txt").toString()); kq.docLai();
            dung(kq.soLuong() == 1 && kq.getTatCa().get(0).getDiem() == 0 && kq.getTatCa().get(0).getChiTiet().size() == 3, "Bài hết giờ có điểm và snapshot đầy đủ");
        } finally { p.destroyForcibly(); }
    }
}
