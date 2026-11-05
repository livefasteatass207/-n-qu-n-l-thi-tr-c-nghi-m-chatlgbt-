package tracnghiem;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Một phiên chương trình cho mỗi thư mục dữ liệu, tránh sửa chéo giữa nhiều tiến trình. */
public final class KhoaDuLieu implements AutoCloseable {
    private final FileChannel channel;
    private final FileLock khoa;

    private KhoaDuLieu(FileChannel channel, FileLock khoa) {
        this.channel = channel;
        this.khoa = khoa;
    }

    public static KhoaDuLieu mo(Path thuMuc) throws IOException {
        Files.createDirectories(thuMuc);
        Path p = thuMuc.resolve("ungdung.lock");
        if (Files.isSymbolicLink(p)) { throw new IOException("File khóa không được là liên kết"); }
        FileChannel channel = FileChannel.open(p, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            FileLock khoa = channel.tryLock();
            if (khoa == null) { throw new IOException("Thư mục dữ liệu đang được mở bởi một phiên khác"); }
            return new KhoaDuLieu(channel, khoa);
        } catch (IOException | RuntimeException e) {
            channel.close();
            throw e;
        }
    }

    public boolean conHieuLuc() { return khoa.isValid(); }

    @Override
    public void close() throws IOException {
        try { khoa.release(); } finally { channel.close(); }
    }
}
