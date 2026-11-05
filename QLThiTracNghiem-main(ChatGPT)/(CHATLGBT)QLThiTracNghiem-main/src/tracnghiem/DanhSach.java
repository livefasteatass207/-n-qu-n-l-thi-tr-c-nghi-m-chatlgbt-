package tracnghiem;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Danh sách generic: chỉ công bố trạng thái mới sau khi lưu thành công. */
public abstract class DanhSach<T> implements IQuanLy<T>, IFileIO {
    public static final String THU_MUC_MAC_DINH = "data";
    private static final String DA_DUNG = "#MA_DA_DUNG|";
    protected ArrayList<T> danhSach = new ArrayList<>();
    protected String duongDanFile;
    private Set<String> maDaDung = new LinkedHashSet<>();
    private List<String> ghiChu = new ArrayList<>();
    private String vanTayFile;
    private boolean daNap;
    private boolean napHopLe = true;
    private boolean choPhepGhi = true;
    private String loiCuoi = "";
    private String loiNap = "", lyDoKhoa = "";
    private Consumer<T> kiemTraLienKet = x -> { };
    private Consumer<T> kiemTraXoa = x -> { };
    private BiConsumer<T, T> kiemTraSua = (cu, moi) -> { };

    public DanhSach() { this(""); }
    public DanhSach(String duongDanFile) { this.duongDanFile = duongDanFile; }
    protected abstract String layMa(T doiTuong);
    protected abstract T phanTichDong(String dong);
    protected abstract String chuyenThanhDong(T doiTuong);
    protected abstract void hienThiPhanTu(T doiTuong);
    protected abstract void inTieuDe();
    protected void capNhatBoDemTuMa(String ma) { }

    /** Cả menu và lời gọi trực tiếp đều đi qua các quy tắc này. */
    public void datQuyTac(Consumer<T> lienKet, Consumer<T> xoa, BiConsumer<T, T> sua) {
        kiemTraLienKet = Objects.requireNonNull(lienKet);
        kiemTraXoa = Objects.requireNonNull(xoa);
        kiemTraSua = Objects.requireNonNull(sua);
    }
    public void choPhepGhi(boolean choPhep, String lyDo) {
        choPhepGhi = choPhep;
        if (!choPhep) { loiCuoi = lyDo; lyDoKhoa = lyDo; }
    }
    public String getLoiCuoi() { return loiCuoi; }
    public boolean coTheGhi() { return choPhepGhi && napHopLe; }
    public boolean napThanhCong() { return daNap && napHopLe; }
    private int viTri(String ma) {
        if (ma != null) {
            for (int i = 0; i < danhSach.size(); i++) {
                if (layMa(danhSach.get(i)).equalsIgnoreCase(ma.trim())) { return i; }
            }
        }
        return -1;
    }
    protected final T banSao(T dt) {
        return phanTichDong(chuyenThanhDong(Objects.requireNonNull(dt, "Đối tượng không được null")));
    }
    public boolean maDaDuocDung(String ma) {
        return ma != null && maDaDung.contains(ma.trim().toUpperCase(Locale.ROOT));
    }
    @Override
    public boolean them(T dt) {
        if (!sanSangGhi()) { return false; }
        try {
            T moi = banSao(dt);
            String ma = layMa(moi);
            if (maDaDuocDung(ma)) { return loi("Mã " + ma + " đã từng được sử dụng; hãy chọn mã mới"); }
            kiemTraLienKet.accept(moi);
            ArrayList<T> ungVien = new ArrayList<>(danhSach);
            ungVien.add(moi);
            Set<String> maMoi = new LinkedHashSet<>(maDaDung);
            maMoi.add(ma);
            return luuUngVien(ungVien, maMoi);
        } catch (RuntimeException e) { return loi(e.getMessage()); }
    }
    @Override
    public boolean sua(String ma, T dt) {
        if (!sanSangGhi()) { return false; }
        try {
            int i = viTri(ma);
            T moi = banSao(dt);
            if (i < 0 || !layMa(moi).equalsIgnoreCase(ma.trim())) {
                return loi("Không tìm thấy mã hoặc đối tượng mới không giữ mã cũ");
            }
            kiemTraLienKet.accept(moi);
            kiemTraSua.accept(banSao(danhSach.get(i)), moi);
            ArrayList<T> ungVien = new ArrayList<>(danhSach);
            ungVien.set(i, moi);
            return luuUngVien(ungVien, maDaDung);
        } catch (RuntimeException e) { return loi(e.getMessage()); }
    }
    @Override
    public boolean xoa(String ma) {
        if (!sanSangGhi()) { return false; }
        try {
            int i = viTri(ma);
            if (i < 0) { return loi("Không tìm thấy mã cần xóa"); }
            kiemTraXoa.accept(banSao(danhSach.get(i)));
            ArrayList<T> ungVien = new ArrayList<>(danhSach);
            ungVien.remove(i);
            return luuUngVien(ungVien, maDaDung);
        } catch (RuntimeException e) { return loi(e.getMessage()); }
    }
    /** Cập nhật một nhóm đối tượng cùng lúc, ví dụ bổ sung lịch sử cho file cũ. */
    public boolean thayTheTatCa(List<T> ds) {
        if (!sanSangGhi()) { return false; }
        try {
            if (ds.size() != danhSach.size()) { return loi("Cập nhật nhóm phải giữ nguyên các mã"); }
            ArrayList<T> moi = new ArrayList<>();
            Set<String> daGap = new HashSet<>();
            for (T dt : ds) {
                T b = banSao(dt);
                int i = viTri(layMa(b));
                if (i < 0 || !daGap.add(layMa(b))) { return loi("Mã không khớp hoặc bị trùng"); }
                kiemTraLienKet.accept(b);
                kiemTraSua.accept(banSao(danhSach.get(i)), b);
                moi.add(b);
            }
            return luuUngVien(moi, maDaDung);
        } catch (RuntimeException e) { return loi(e.getMessage()); }
    }
    @Override
    public T timTheoMa(String ma) {
        int i = viTri(ma);
        return i < 0 ? null : banSao(danhSach.get(i));
    }
    public List<T> getTatCa() {
        List<T> ketQua = new ArrayList<>();
        for (T dt : danhSach) { ketQua.add(banSao(dt)); }
        return Collections.unmodifiableList(ketQua);
    }
    @Override
    public void hienThiTatCa() { hienThiDanhSach(getTatCa()); }
    public void hienThiDanhSach(List<T> ds) {
        if (ds.isEmpty()) { System.out.println("(Không có dữ liệu phù hợp)"); return; }
        inTieuDe();
        for (T dt : ds) { hienThiPhanTu(dt); }
        System.out.println("Tổng cộng: " + ds.size());
    }
    public int soLuong() { return danhSach.size(); }
    public String getDuongDanFile() { return duongDanFile; }
    public void setDuongDanFile(String duongDanFile) {
        this.duongDanFile = duongDanFile;
        // Chưa đọc đường dẫn mới: không được ghi đè file sẵn có ở đó.
        vanTayFile = null;
    }
    public boolean luu() {
        if (!sanSangGhi()) { return false; }
        return luuUngVien(new ArrayList<>(danhSach), maDaDung);
    }
    public int docLai() { return docFile(duongDanFile); }

    /** Đọc trọn file vào vùng tạm. Một dòng lỗi cũng không làm mất trạng thái cũ. */
    @Override
    public int docFile(String duongDan) {
        try {
            Path p = Path.of(KiemTra.chuoi(duongDan, "Đường dẫn"));
            if (!Files.exists(p)) { FileAnToan.ghi(p, "", null, true); }
            if (!Files.isRegularFile(p) || Files.isSymbolicLink(p)) { throw new IOException("Không phải file thông thường"); }
            byte[] bytes = Files.readAllBytes(p);
            String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
            if (text.startsWith("\uFEFF")) { text = text.substring(1); }
            ArrayList<T> moi = new ArrayList<>();
            Set<String> maMoi = new LinkedHashSet<>();
            Set<String> daGap = new HashSet<>();
            List<String> ghiChuMoi = new ArrayList<>();
            List<String> cacLoi = new ArrayList<>();
            String[] dong = text.split("\\R", -1);
            for (int i = 0; i < dong.length; i++) {
                String d = dong[i].trim();
                if (d.isEmpty()) { continue; }
                try {
                    if (d.startsWith(DA_DUNG)) {
                        String tail = d.substring(DA_DUNG.length());
                        if (!tail.isEmpty()) { for (String m : tail.split(",", -1)) { maMoi.add(KiemTra.ma(m)); } }
                    } else if (d.startsWith("#")) {
                        ghiChuMoi.add(dong[i]);
                    } else {
                        T dt = phanTichDong(d);
                        String ma = KiemTra.ma(layMa(dt));
                        if (!daGap.add(ma)) { throw new IllegalArgumentException("Trùng mã " + ma); }
                        moi.add(dt);
                        maMoi.add(ma);
                    }
                } catch (RuntimeException e) { cacLoi.add("Dòng " + (i + 1) + ": " + e.getMessage()); }
            }
            if (!cacLoi.isEmpty()) { throw new IOException(String.join("; ", cacLoi) + ". File gốc được giữ nguyên"); }
            duongDanFile = duongDan;
            danhSach = moi;
            maDaDung = maMoi;
            ghiChu = ghiChuMoi;
            for (String ma : maDaDung) { capNhatBoDemTuMa(ma); }
            vanTayFile = FileAnToan.vanTay(bytes);
            daNap = true;
            napHopLe = true;
            loiNap = "";
            loiCuoi = "";
            return danhSach.size();
        } catch (IOException | RuntimeException e) {
            napHopLe = false;
            loiNap = "Không đọc được " + duongDan + ": " + e.getMessage() + ". Sửa file và đọc lại trước khi ghi";
            loi(loiNap);
            return -1;
        }
    }
    @Override
    public boolean ghiFile(String duongDan) {
        try {
            if (Path.of(duongDan).toAbsolutePath().normalize().equals(Path.of(duongDanFile).toAbsolutePath().normalize())) { return luu(); }
            if (!sanSangGhi()) { return false; }
            FileAnToan.ghi(Path.of(duongDan), noiDung(danhSach, maDaDung), null, false);
            return true;
        } catch (IOException | RuntimeException e) { return loi("Ghi file thất bại: " + e.getMessage()); }
    }
    private boolean sanSangGhi() {
        if (!choPhepGhi) { return loi("Chưa được ghi dữ liệu: " + lyDoKhoa); }
        if (!napHopLe) { return loi("Chưa được ghi dữ liệu: " + loiNap); }
        if (!daNap && docLai() < 0) { return false; }
        return true;
    }
    private String noiDung(List<T> ds, Set<String> cacMa) {
        StringBuilder b = new StringBuilder(DA_DUNG).append(String.join(",", cacMa)).append('\n');
        for (String s : ghiChu) { b.append(s).append('\n'); }
        for (T dt : ds) { b.append(chuyenThanhDong(dt)).append('\n'); }
        return b.toString();
    }
    private boolean luuUngVien(ArrayList<T> ds, Set<String> cacMa) {
        try {
            String moi = FileAnToan.ghi(Path.of(duongDanFile), noiDung(ds, cacMa), vanTayFile, true);
            danhSach = ds;
            maDaDung = new LinkedHashSet<>(cacMa);
            vanTayFile = moi;
            loiCuoi = "";
            return true;
        } catch (IOException | RuntimeException e) { return loi("Không lưu được: " + e.getMessage()); }
    }
    private boolean loi(String thongBao) {
        loiCuoi = thongBao == null ? "Dữ liệu không hợp lệ" : thongBao;
        System.out.println("Lỗi: " + loiCuoi);
        return false;
    }
    protected static String[] tachTruong(String dong, int toiThieu) {
        String[] t = dong.split("\\|", -1);
        if (t.length < toiThieu) { throw new IllegalArgumentException("Thiếu trường dữ liệu"); }
        for (int i = 0; i < t.length; i++) { t[i] = t[i].trim(); }
        return t;
    }
    protected static void dungSoTruong(String[] t, int soLuong) {
        if (t.length != soLuong) { throw new IllegalArgumentException("Cần đúng " + soLuong + " trường dữ liệu"); }
    }
    protected static void kiemTraLoai(String thucTe, String mongDoi) {
        if (!thucTe.equalsIgnoreCase(mongDoi)) { throw new IllegalArgumentException("Ký hiệu loại phải là " + mongDoi); }
    }
}
