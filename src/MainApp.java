import gui.PerpusFrame;
import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PerpusFrame().setVisible(true));
    }
}
