package com.toko.view;

import com.toko.controller.ProdukController;
import com.toko.model.Produk;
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

/** VIEW Produk: form + tabel + tombol CRUD. */
public class ProdukPanel extends JPanel implements Refreshable {
    private final ProdukController controller = new ProdukController();

    private final JTextField tfKode = new JTextField(14);
    private final JTextField tfNama = new JTextField(24);
    private final JTextField tfHarga = new JTextField(12);
    private final JTextField tfStok = new JTextField(8);
    private final JTextField tfCari = new JTextField(20);

    private final DefaultTableModel model = Ui.readOnlyModel("Kode", "Nama", "Harga", "Stok");
    private final JTable table = Ui.table(model, 2, 3);

    private List<Produk> data = new ArrayList<>();
    private Integer selectedId = null;

    public ProdukPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = Ui.formPanel("Data Produk");
        Ui.formRow(form, 0, "Kode", tfKode);
        Ui.formRow(form, 1, "Nama", tfNama);
        Ui.formRow(form, 2, "Harga (Rp)", tfHarga);
        Ui.formRow(form, 3, "Stok", tfStok);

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
            controller.tambah(tfKode.getText(), tfNama.getText(), tfHarga.getText(), tfStok.getText());
            Ui.info(this, "Produk berhasil ditambahkan.");
        }));
        btnUbah.addActionListener(e -> jalankan(() -> {
            controller.ubah(selectedId, tfKode.getText(), tfNama.getText(), tfHarga.getText(), tfStok.getText());
            Ui.info(this, "Produk berhasil diperbarui.");
        }));
        btnHapus.addActionListener(e -> {
            if (selectedId != null && !Ui.confirm(this, "Hapus produk ini?")) return;
            jalankan(() -> {
                controller.hapus(selectedId);
                Ui.info(this, "Produk berhasil dihapus.");
            });
        });
        btnBersih.addActionListener(e -> bersihkan());
        Ui.onChange(tfCari, this::refresh);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0 || row >= data.size()) return;
            Produk p = data.get(row);
            selectedId = p.getId();
            tfKode.setText(p.getKode());
            tfNama.setText(p.getNama());
            tfHarga.setText(String.valueOf(p.getHarga()));
            tfStok.setText(String.valueOf(p.getStok()));
        });

        refresh();
    }

    /** Jalankan aksi CRUD; tampilkan pesan bila validasi/DB gagal. */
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
        tfKode.setText("");
        tfNama.setText("");
        tfHarga.setText("");
        tfStok.setText("");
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
        for (Produk p : data) {
            model.addRow(new Object[]{p.getKode(), p.getNama(), Ui.rupiah(p.getHarga()), p.getStok()});
        }
    }
}
