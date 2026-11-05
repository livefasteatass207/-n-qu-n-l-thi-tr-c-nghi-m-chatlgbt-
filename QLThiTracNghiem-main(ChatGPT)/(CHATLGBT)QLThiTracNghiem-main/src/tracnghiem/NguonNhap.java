package tracnghiem;

import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Một luồng daemon đọc nguồn nhập; luồng thi có thể chờ với hạn thời gian. */
final class NguonNhap {
    private record Dong(String noiDung, long lucNhap, boolean ketThuc) { }
    private final Scanner scanner;
    private final BlockingQueue<Dong> hangDoi = new LinkedBlockingQueue<>(256);
    private boolean daBatDau, boDongDangDo;
    private volatile boolean hetDuLieu;
    NguonNhap(Scanner scanner) { this.scanner = scanner; }
    private synchronized void batDau() {
        if (daBatDau) { return; }
        daBatDau = true;
        Thread doc = new Thread(() -> {
            try {
                while (scanner.hasNextLine()) {
                    String s = scanner.nextLine();
                    hangDoi.put(new Dong(s, System.nanoTime(), false));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                hetDuLieu = true;
                try { hangDoi.put(new Dong("", System.nanoTime(), true)); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }, "doc-ban-phim");
        doc.setDaemon(true);
        doc.start();
    }
    String doc(long hanNano) {
        batDau();
        try {
            if (boDongDangDo) {
                System.out.println("Dòng nhập đang dở khi hết giờ sẽ được bỏ qua. Nhấn Enter, rồi nhập lại lựa chọn.");
                Dong bo = cho(Long.MAX_VALUE);
                boDongDangDo = false;
                if (bo == null || bo.ketThuc()) { throw new NhapLieu.KetThucNhap(); }
            }
            Dong d = cho(hanNano);
            if (d == null) { boDongDangDo = true; return null; }
            if (d.ketThuc()) { throw new NhapLieu.KetThucNhap(); }
            // Dòng đến sau hạn bị loại; không rơi vào menu tiếp theo.
            if (hanNano != Long.MAX_VALUE && d.lucNhap() > hanNano) { return null; }
            return d.noiDung().trim();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NhapLieu.KetThucNhap();
        }
    }
    private Dong cho(long han) throws InterruptedException {
        if (hetDuLieu && hangDoi.isEmpty()) { throw new NhapLieu.KetThucNhap(); }
        if (han == Long.MAX_VALUE) { return hangDoi.take(); }
        long con = han - System.nanoTime();
        return con <= 0 ? null : hangDoi.poll(con, TimeUnit.NANOSECONDS);
    }
}
