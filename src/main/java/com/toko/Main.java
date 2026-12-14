package com.toko;

import com.toko.config.Database;
import com.toko.view.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik masuk aplikasi Toko Kasir Sederhana (MVC, Java Swing + MySQL). */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai tampilan default
        }
        try {
            Database.init();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Gagal terhubung ke MySQL:\n" + e.getMessage()
                    + "\n\nPastikan MySQL di XAMPP sudah Start dan user/password di\n"
                    + "com.toko.config.Database sudah benar.",
                    "Kesalahan Koneksi", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
