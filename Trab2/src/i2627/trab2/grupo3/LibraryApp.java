package i2627.trab2.grupo3;

import javax.swing.SwingUtilities;

/** Entry point for the Swing library application. */
public final class LibraryApp {
    private LibraryApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryFrame frame = new LibraryFrame();
            frame.setVisible(true);
        });
    }
}
