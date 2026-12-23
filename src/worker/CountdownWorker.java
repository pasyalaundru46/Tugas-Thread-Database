package worker;

import java.util.function.IntConsumer;
import javax.swing.SwingUtilities;

/** Hitung mundur di background thread; GUI diperbarui lewat invokeLater. */
public class CountdownWorker implements Runnable {
    private final int detik;
    private final IntConsumer tiapDetik;
    private final Runnable habis;
    private volatile boolean batal;

    public CountdownWorker(int detik, IntConsumer tiapDetik, Runnable habis) {
        this.detik = detik;
        this.tiapDetik = tiapDetik;
        this.habis = habis;
    }

    public void batalkan() {
        batal = true;
    }

    @Override
    public void run() {
        try {
            for (int s = detik; s > 0 && !batal; s--) {
                int sisa = s;
                SwingUtilities.invokeLater(() -> { if (!batal) tiapDetik.accept(sisa); });
                Thread.sleep(1000);
            }
            SwingUtilities.invokeLater(() -> { if (!batal) habis.run(); });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
