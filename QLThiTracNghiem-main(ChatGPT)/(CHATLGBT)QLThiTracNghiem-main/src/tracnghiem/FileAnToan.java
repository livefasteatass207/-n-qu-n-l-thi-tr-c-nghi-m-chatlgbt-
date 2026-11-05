package tracnghiem;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/** Ghi file tạm, sao lưu, rồi thay thế nguyên tử. */
public final class FileAnToan {
    private FileAnToan() { }
    public static String vanTay(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException("Java thiếu SHA-256", e); }
    }
    public static String ghi(Path duongDan, String noiDung, String vanTayCu, boolean kiemTraPhienBan) throws IOException {
        Path dich = duongDan.toAbsolutePath().normalize();
        kiemTraFile(dich);
        Files.createDirectories(dich.getParent());
        Path fileKhoa = dich.resolveSibling(dich.getFileName() + ".lock");
        kiemTraFile(fileKhoa);
        FileChannel channel = FileChannel.open(fileKhoa, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        FileLock khoa = null;
        try {
            khoa = channel.lock();
            kiemTraFile(dich);
            byte[] cu = Files.exists(dich) ? Files.readAllBytes(dich) : null;
            if (kiemTraPhienBan && !Objects.equals(vanTayCu, cu == null ? null : vanTay(cu))) {
                throw new IOException("File đã thay đổi bên ngoài. Hãy đọc lại dữ liệu trước khi lưu");
            }
            byte[] moi = noiDung.getBytes(StandardCharsets.UTF_8);
            String vanTayMoi = vanTay(moi);
            if (java.util.Arrays.equals(cu, moi)) { return vanTayMoi; }
            if (cu != null) {
                Path saoLuu = dich.resolveSibling(dich.getFileName() + ".bak");
                kiemTraFile(saoLuu);
                thayThe(saoLuu, cu);
            }
            thayThe(dich, moi);
            return vanTayMoi;
        } finally {
            // Khóa không chứa dữ liệu; lỗi nhả khóa không đảo ngược một commit đã thành công.
            if (khoa != null) { try { khoa.release(); } catch (IOException ignored) { } }
            try { channel.close(); } catch (IOException ignored) { }
        }
    }
    private static void kiemTraFile(Path p) throws IOException {
        if (Files.isSymbolicLink(p) || (Files.exists(p, LinkOption.NOFOLLOW_LINKS) && !Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS))) {
            throw new IOException("Đường dẫn không phải file thông thường: " + p);
        }
    }
    private static void thayThe(Path dich, byte[] bytes) throws IOException {
        Path tam = Files.createTempFile(dich.getParent(), ".qlthi-", ".tmp");
        try {
            try (FileChannel out = FileChannel.open(tam, StandardOpenOption.WRITE)) {
                ByteBuffer b = ByteBuffer.wrap(bytes);
                while (b.hasRemaining()) { out.write(b); }
                out.force(true);
            }
            // Không âm thầm ghi đè nếu hệ thống file không hỗ trợ thay thế nguyên tử.
            Files.move(tam, dich, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            try { Files.deleteIfExists(tam); } catch (IOException ignored) { /* file đích đã an toàn */ }
        }
    }
}
