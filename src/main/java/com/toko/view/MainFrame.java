package com.toko.view;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/** Jendela utama: 4 tab. Tab yang dibuka otomatis memuat ulang datanya. */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("Toko Kasir Sederhana");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Refreshable[] panels = {
            new KasirPanel(), new ProdukPanel(), new PelangganPanel(), new RiwayatPanel()
        };
        String[] judul = {"Kasir", "Produk", "Pelanggan", "Riwayat"};

        JTabbedPane tabs = new JTabbedPane();
        for (int i = 0; i < panels.length; i++) {
            tabs.addTab(judul[i], (java.awt.Component) panels[i]);
        }
        tabs.addChangeListener(e -> panels[tabs.getSelectedIndex()].refresh());

        add(tabs);
        setMinimumSize(new Dimension(760, 520));
        setSize(860, 600);
        setLocationRelativeTo(null);
    }
}
