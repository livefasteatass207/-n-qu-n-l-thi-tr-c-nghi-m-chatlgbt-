package tracnghiem;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Điểm khởi động chương trình.
 */
public class Main {

    public static void main(String[] args) {
        // In tiếng Việt UTF-8 ra console (Windows cần chạy "chcp 65001" trước)
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        String thuMuc = args.length == 0 ? DanhSach.THU_MUC_MAC_DINH : args[0];
        try (KhoaDuLieu khoa = KhoaDuLieu.mo(Path.of(thuMuc))) {
            if (!khoa.conHieuLuc()) { throw new IOException("Không giữ được khóa dữ liệu"); }
            QuanLyThiTracNghiem chuongTrinh = new QuanLyThiTracNghiem(thuMuc);
            try { chuongTrinh.chay(); }
            catch (NhapLieu.KetThucNhap e) {
                System.out.println("Nguồn nhập đã đóng. Chương trình kết thúc.");
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Không thể sử dụng thư mục dữ liệu: " + e.getMessage());
        }
    }
}
