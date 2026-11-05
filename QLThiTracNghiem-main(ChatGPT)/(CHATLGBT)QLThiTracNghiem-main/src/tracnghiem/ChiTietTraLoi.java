package tracnghiem;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Snapshot bất biến của câu hỏi và câu trả lời trong một lượt thi. */
public final class ChiTietTraLoi {
    private final String cauHoiLucThi;
    private final String traLoi;
    private final double diemToiDa;
    public ChiTietTraLoi(CauHoi ch, String traLoi, double diemToiDa) {
        this.cauHoiLucThi = ch.toFileString();
        CauHoi banSao = getCauHoi(); // Kiểm tra toàn bộ snapshot qua cùng bộ phân tích câu hỏi.
        this.traLoi = traLoi == null ? "" : traLoi.trim();
        if (!this.traLoi.isEmpty() && !banSao.laTraLoiHopLe(this.traLoi)) {
            throw new IllegalArgumentException("Câu trả lời trong lịch sử không hợp lệ");
        }
        this.diemToiDa = KiemTra.diem(diemToiDa);
        if (diemToiDa == 0) { throw new IllegalArgumentException("Điểm tối đa phải lớn hơn 0"); }
    }
    public CauHoi getCauHoi() { return new DanhSachCauHoi().phanTichDong(cauHoiLucThi); }
    public String getTraLoi() { return traLoi; }
    public double getDiemToiDa() { return diemToiDa; }
    public boolean dungHoanToan() { return !traLoi.isEmpty() && getCauHoi().kiemTraDapAn(traLoi); }
    public double getDiem() { return traLoi.isEmpty() ? 0 : getCauHoi().chamDiem(traLoi, diemToiDa); }
    public String toFileString() { return maHoa(cauHoiLucThi) + "," + maHoa(traLoi) + "," + diemToiDa; }
    public static ChiTietTraLoi doc(String s) {
        String[] t = s.split(",", -1);
        if (t.length != 3) { throw new IllegalArgumentException("Chi tiết bài làm sai định dạng"); }
        CauHoi ch = new DanhSachCauHoi().phanTichDong(giaiMa(t[0]));
        return new ChiTietTraLoi(ch, giaiMa(t[1]), Double.parseDouble(t[2]));
    }
    private static String maHoa(String s) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }
    private static String giaiMa(String s) {
        return new String(Base64.getUrlDecoder().decode(s), StandardCharsets.UTF_8);
    }
}
