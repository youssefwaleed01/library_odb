package library;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // شغل الـ GUI
        SwingUtilities.invokeLater(() -> {
            LibraryGUI gui = new LibraryGUI();
            gui.setVisible(true);
        });
    }
}
