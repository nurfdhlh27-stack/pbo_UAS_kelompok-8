package com.toko.view;

import com.toko.controller.PelangganController;
import com.toko.model.Pelanggan;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** VIEW Pelanggan: form + tabel + tombol CRUD. */
public class PelangganPanel extends JPanel implements Refreshable {
    private final PelangganController controller = new PelangganController();

    private final JTextField tfNama = new JTextField(24);
    private final JTextField tfTelepon = new JTextField(16);
    private final JTextField tfAlamat = new JTextField(36);
    private final JTextField tfCari = new JTextField(20);

    private final DefaultTableModel model = Ui.readOnlyModel("Nama", "Telepon", "Alamat");
    private final JTable table = Ui.table(model);

    private List<Pelanggan> data = new ArrayList<>();
    private Integer selectedId = null;

    public PelangganPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = Ui.formPanel("Data Pelanggan");
        Ui.formRow(form, 0, "Nama", tfNama);
        Ui.formRow(form, 1, "Telepon", tfTelepon);
        Ui.formRow(form, 2, "Alamat", tfAlamat);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        buttons.add(btnTambah);
        buttons.add(btnUbah);
        buttons.add(btnHapus);
        buttons.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(buttons, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari:"));
        cari.add(tfCari);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(table), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> jalankan(() -> {
            controller.tambah(tfNama.getText(), tfTelepon.getText(), tfAlamat.getText());
            Ui.info(this, "Pelanggan berhasil ditambahkan.");
        }));
        btnUbah.addActionListener(e -> jalankan(() -> {
            controller.ubah(selectedId, tfNama.getText(), tfTelepon.getText(), tfAlamat.getText());
            Ui.info(this, "Pelanggan berhasil diperbarui.");
        }));
        btnHapus.addActionListener(e -> {
            if (selectedId != null && !Ui.confirm(this, "Hapus pelanggan ini?")) return;
            jalankan(() -> {
                controller.hapus(selectedId);
                Ui.info(this, "Pelanggan berhasil dihapus.");
            });
        });
        btnBersih.addActionListener(e -> bersihkan());
        Ui.onChange(tfCari, this::refresh);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0 || row >= data.size()) return;
            Pelanggan p = data.get(row);
            selectedId = p.getId();
            tfNama.setText(p.getNama());
            tfTelepon.setText(p.getTelepon() == null ? "" : p.getTelepon());
            tfAlamat.setText(p.getAlamat() == null ? "" : p.getAlamat());
        });

        refresh();
    }

    private void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (RuntimeException ex) {
            Ui.warn(this, ex.getMessage());
            return;
        }
        bersihkan();
        refresh();
    }

    private void bersihkan() {
        selectedId = null;
        tfNama.setText("");
        tfTelepon.setText("");
        tfAlamat.setText("");
        table.clearSelection();
    }

    @Override
    public void refresh() {
        try {
            data = controller.daftar(tfCari.getText());
        } catch (RuntimeException ex) {
            Ui.warn(this, ex.getMessage());
            return;
        }
        model.setRowCount(0);
        for (Pelanggan p : data) {
            model.addRow(new Object[]{p.getNama(), p.getTelepon(), p.getAlamat()});
        }
    }
}
