package com.toko.view;

import com.toko.controller.KasirController;
import com.toko.model.DetailTransaksi;
import com.toko.model.Pelanggan;
import com.toko.model.Produk;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** VIEW Kasir: pilih produk, keranjang, bayar. */
public class KasirPanel extends JPanel implements Refreshable {

    /** Pembungkus agar JComboBox menampilkan teks yang rapi. */
    private static class Item<T> {
        final T value;
        final String label;
        Item(T value, String label) { this.value = value; this.label = label; }
        @Override public String toString() { return label; }
    }

    private final KasirController controller = new KasirController();

    private final JComboBox<Item<Pelanggan>> cbPelanggan = new JComboBox<>();
    private final JComboBox<Item<Produk>> cbProduk = new JComboBox<>();
    private final JTextField tfQty = new JTextField("1", 5);
    private final JTextField tfUang = new JTextField(12);
    private final JLabel lblTotal = new JLabel("Total: Rp 0", SwingConstants.RIGHT);

    private final DefaultTableModel model = Ui.readOnlyModel("Produk", "Harga", "Qty", "Subtotal");
    private final JTable table = Ui.table(model, 1, 2, 3);

    public KasirPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = Ui.formPanel("Transaksi Baru");
        Ui.formRow(form, 0, "Pelanggan", cbPelanggan);
        Ui.formRow(form, 1, "Produk", cbProduk);
        JPanel qtyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        qtyRow.add(tfQty);
        qtyRow.add(new JLabel("   "));
        JButton btnTambah = new JButton("Tambah ke Keranjang");
        qtyRow.add(btnTambah);
        Ui.formRow(form, 2, "Qty", qtyRow);

        JButton btnHapusItem = new JButton("Hapus Item");
        JButton btnKosong = new JButton("Kosongkan");
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        kiri.add(btnHapusItem);
        kiri.add(btnKosong);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));
        JPanel barisTotal = new JPanel(new BorderLayout());
        barisTotal.add(kiri, BorderLayout.WEST);
        barisTotal.add(lblTotal, BorderLayout.CENTER);

        JPanel bayar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bayar.add(new JLabel("Uang bayar (Rp):"));
        bayar.add(tfUang);
        JButton btnBayar = new JButton("BAYAR");
        bayar.add(btnBayar);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(barisTotal, BorderLayout.NORTH);
        bawah.add(bayar, BorderLayout.SOUTH);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> {
            Item<Produk> sel = cbProduk.getItemAt(cbProduk.getSelectedIndex());
            try {
                controller.tambahItem(sel == null ? null : sel.value, tfQty.getText());
            } catch (RuntimeException ex) {
                Ui.warn(this, ex.getMessage());
                return;
            }
            tfQty.setText("1");
            tampilKeranjang();
        });

        btnHapusItem.addActionListener(e -> {
            try {
                controller.hapusItem(table.getSelectedRow());
            } catch (RuntimeException ex) {
                Ui.warn(this, ex.getMessage());
            }
            tampilKeranjang();
        });

        btnKosong.addActionListener(e -> {
            controller.kosongkan();
            tampilKeranjang();
        });

        btnBayar.addActionListener(e -> {
            Item<Pelanggan> pel = cbPelanggan.getItemAt(cbPelanggan.getSelectedIndex());
            Integer pelId = (pel == null || pel.value == null) ? null : pel.value.getId();
            try {
                int[] hasil = controller.bayar(pelId, tfUang.getText());
                Ui.info(this, "Transaksi #" + hasil[0] + " tersimpan.\nKembalian: " + Ui.rupiah(hasil[1]));
            } catch (RuntimeException ex) {
                Ui.warn(this, ex.getMessage());
                return;
            }
            tfUang.setText("");
            refresh();
        });

        refresh();
    }

    @Override
    public void refresh() {
        try {
            cbProduk.removeAllItems();
            for (Produk p : controller.produkTersedia()) {
                cbProduk.addItem(new Item<>(p, p.getKode() + " - " + p.getNama()
                        + " (" + Ui.rupiah(p.getHarga()) + ", stok " + p.getStok() + ")"));
            }
            cbPelanggan.removeAllItems();
            cbPelanggan.addItem(new Item<Pelanggan>(null, "Umum"));
            for (Pelanggan p : controller.daftarPelanggan()) {
                cbPelanggan.addItem(new Item<>(p, p.getNama()));
            }
        } catch (RuntimeException ex) {
            Ui.warn(this, ex.getMessage());
        }
        tampilKeranjang();
    }

    private void tampilKeranjang() {
        model.setRowCount(0);
        for (DetailTransaksi d : controller.getKeranjang()) {
            model.addRow(new Object[]{d.getNamaProduk(), Ui.rupiah(d.getHarga()), d.getQty(),
                Ui.rupiah(d.getSubtotal())});
        }
        lblTotal.setText("Total: " + Ui.rupiah(controller.total()));
    }
}
