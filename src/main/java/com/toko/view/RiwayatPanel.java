package com.toko.view;

import com.toko.controller.TransaksiController;
import com.toko.model.DetailTransaksi;
import com.toko.model.Transaksi;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** VIEW Riwayat: daftar transaksi, detail item, hapus transaksi. */
public class RiwayatPanel extends JPanel implements Refreshable {
    private final TransaksiController controller = new TransaksiController();

    private final DefaultTableModel modelTrx = Ui.readOnlyModel("ID", "Tanggal", "Pelanggan", "Total");
    private final JTable tableTrx = Ui.table(modelTrx, 3);
    private final DefaultTableModel modelDetail = Ui.readOnlyModel("Produk", "Harga", "Qty", "Subtotal");
    private final JTable tableDetail = Ui.table(modelDetail, 1, 2, 3);

    private List<Transaksi> data = new ArrayList<>();

    public RiwayatPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createTitledBorder("Riwayat Transaksi"));
        atas.add(new JScrollPane(tableTrx), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createTitledBorder("Detail Transaksi Terpilih"));
        bawah.add(new JScrollPane(tableDetail), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new GridLayout(2, 1, 8, 8));
        tengah.add(atas);
        tengah.add(bawah);

        JButton btnHapus = new JButton("Hapus Transaksi (stok dikembalikan)");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombol.add(btnHapus);

        add(tengah, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        tableTrx.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            tampilDetail();
        });

        btnHapus.addActionListener(e -> {
            int row = tableTrx.getSelectedRow();
            Integer id = (row >= 0 && row < data.size()) ? data.get(row).getId() : null;
            try {
                if (id != null && !Ui.confirm(this, "Hapus transaksi #" + id + "?")) return;
                controller.hapus(id);
            } catch (RuntimeException ex) {
                Ui.warn(this, ex.getMessage());
                return;
            }
            refresh();
        });

        refresh();
    }

    private void tampilDetail() {
        modelDetail.setRowCount(0);
        int row = tableTrx.getSelectedRow();
        if (row < 0 || row >= data.size()) return;
        try {
            for (DetailTransaksi d : controller.detail(data.get(row).getId())) {
                modelDetail.addRow(new Object[]{d.getNamaProduk(), Ui.rupiah(d.getHarga()),
                    d.getQty(), Ui.rupiah(d.getSubtotal())});
            }
        } catch (RuntimeException ex) {
            Ui.warn(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        try {
            data = controller.riwayat();
        } catch (RuntimeException ex) {
            Ui.warn(this, ex.getMessage());
            return;
        }
        modelTrx.setRowCount(0);
        modelDetail.setRowCount(0);
        for (Transaksi t : data) {
            modelTrx.addRow(new Object[]{t.getId(), t.getTanggal(), t.getPelangganNama(), Ui.rupiah(t.getTotal())});
        }
    }
}
