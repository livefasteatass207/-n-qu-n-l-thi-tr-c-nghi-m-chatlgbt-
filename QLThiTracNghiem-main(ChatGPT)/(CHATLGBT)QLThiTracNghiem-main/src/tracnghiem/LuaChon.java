package tracnghiem;

import java.util.List;

/** Lựa chọn bất biến: có thể chia sẻ an toàn giữa các bản sao của câu hỏi. */
public final class LuaChon {
    private final char kyHieu;
    private final String noiDung;
    public LuaChon() { this('A', "Chưa nhập"); }
    public LuaChon(char kyHieu, String noiDung) {
        char k = Character.toUpperCase(kyHieu);
        if (k < 'A' || k > 'F') { throw new IllegalArgumentException("Ký hiệu lựa chọn phải từ A đến F"); }
        this.kyHieu = k;
        this.noiDung = KiemTra.chuoi(noiDung, "Nội dung lựa chọn");
    }
    public char getKyHieu() { return kyHieu; }
    public String getNoiDung() { return noiDung; }
    public void hienThi() { System.out.println("      " + kyHieu + ". " + noiDung); }
    public static boolean coKyHieu(List<LuaChon> ds, char kyHieu) {
        if (ds == null) { return false; }
        char k = Character.toUpperCase(kyHieu);
        for (LuaChon lc : ds) { if (lc != null && lc.getKyHieu() == k) { return true; } }
        return false;
    }
}
