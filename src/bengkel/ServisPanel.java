package bengkel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ServisPanel extends JPanel {
    private final JTextField plat = new JTextField(10), km = new JTextField(7), keluhan = new JTextField(20),
            jasa = new JTextField(12), hargaJasa = new JTextField(8), jumlah = new JTextField("1", 3);
    private final JComboBox<String> part = new JComboBox<>();
    private final JLabel info = new JLabel("Cari plat dulu"), total = new JLabel("Total: Rp0");
    private final DefaultTableModel nota = UI.model("Item", "Harga", "Jumlah", "Subtotal");
    private final DefaultTableModel riwayat = UI.model("No", "Tanggal", "Km", "Keluhan", "Total");
    private final List<ItemServis> items = new ArrayList<>();
    private int kendaraanId;
    private String platAktif;

    ServisPanel() {
        super(new BorderLayout());
        JPanel atas = new JPanel(new GridLayout(0, 1));
        atas.add(UI.baris(new JLabel("Plat"), plat, UI.tombol("Cari", this::cari), info));
        atas.add(UI.baris(new JLabel("Km"), km, new JLabel("Keluhan"), keluhan));
        atas.add(UI.baris(new JLabel("Jasa"), jasa, new JLabel("Harga"), hargaJasa, UI.tombol("+ Jasa", () -> {
            tambah(new Jasa(jasa.getText().trim(), Integer.parseInt(hargaJasa.getText().trim())));
            jasa.setText(""); hargaJasa.setText("");
        })));
        atas.add(UI.baris(new JLabel("Sparepart"), part, new JLabel("Jumlah"), jumlah, UI.tombol("+ Part", this::tambahPart)));
        JTable tRiwayat = new JTable(riwayat);
        tRiwayat.getSelectionModel().addListSelectionListener(e -> {
            int r = tRiwayat.getSelectedRow();
            if (r >= 0 && !e.getValueIsAdjusting()) UI.coba(this, () -> detail(riwayat.getValueAt(r, 0)));
        });
        JTabbedPane tengah = new JTabbedPane();
        tengah.add("Nota baru", new JScrollPane(new JTable(nota)));
        tengah.add("Riwayat motor", new JScrollPane(tRiwayat));
        add(atas, BorderLayout.NORTH);
        add(tengah);
        add(UI.baris(total, UI.tombol("Simpan servis", this::simpan), UI.tombol("Kosongkan", this::reset)), BorderLayout.SOUTH);
    }
    void muat() throws Exception {
        part.removeAllItems();
        for (Object[] r : DB.getInstance().query("SELECT CONCAT(id,' - ',nama,' (stok ',stok,')') FROM sparepart"))
            part.addItem((String) r[0]);
    }
    private void cari() throws Exception {
        String p = plat.getText().replaceAll("\\s", "").toUpperCase();
        List<Object[]> r = DB.getInstance().query("SELECT k.id,p.nama,k.tipe FROM kendaraan k "
                + "JOIN pelanggan p ON p.id=k.pelanggan_id WHERE k.plat=?", p);
        riwayat.setRowCount(0);
        kendaraanId = 0;
        if (r.isEmpty()) { info.setText("Belum terdaftar. Daftarkan di tab Motor."); return; }
        kendaraanId = (Integer) r.get(0)[0];
        platAktif = p;
        info.setText(r.get(0)[1] + " | " + r.get(0)[2]);
        UI.isi(riwayat, DB.getInstance().query(
                "SELECT id,tanggal,km,keluhan,total FROM servis WHERE kendaraan_id=? ORDER BY id DESC", kendaraanId));
    }
    private void detail(Object servisId) throws Exception {
        StringBuilder s = new StringBuilder();
        for (Object[] r : DB.getInstance().query("SELECT nama,harga,jumlah FROM detail_servis WHERE servis_id=?", servisId))
            s.append(r[0]).append(" x").append(r[2]).append(" @Rp").append(r[1]).append('\n');
        UI.pesan(this, s.toString());
    }
    private void tambahPart() throws Exception {
        int id = UI.idDari(part.getSelectedItem());
        Object[] r = DB.getInstance().query("SELECT nama,harga,interval_hari FROM sparepart WHERE id=?", id).get(0);
        tambah(new Sparepart(id, (String) r[0], (Integer) r[1], Integer.parseInt(jumlah.getText().trim()), (Integer) r[2]));
    }
    private void tambah(ItemServis i) {
        items.add(i);
        nota.addRow(new Object[]{i.getNama(), i.getHarga(), i.getJumlah(), i.hitungSubtotal()});
        total.setText("Total: Rp" + jumlahTotal());
    }
    private int jumlahTotal() { return items.stream().mapToInt(ItemServis::hitungSubtotal).sum(); }

    private void simpan() throws Exception {
        if (kendaraanId == 0 || items.isEmpty()) throw new IllegalStateException("Cari motor dan isi nota dulu");
        int jarak = Integer.parseInt(km.getText().trim());
        if (jarak < 0) throw new IllegalArgumentException("Km tidak boleh negatif");
        new ServisDAO().simpan(kendaraanId, jarak, keluhan.getText().trim(), items);
        try {
            cetakStruk();
            UI.pesan(this, "Servis tersimpan, struk dibuat di folder proyek");
        } catch (IOException e) {
            UI.pesan(this, "Servis tersimpan, tapi struk gagal dibuat");
        }
        reset();
        muat();
    }
    private void cetakStruk() throws IOException {
        StringBuilder s = new StringBuilder("BENGKEL MEKANIK MUDA\nPlat: " + platAktif + "\n\n");
        for (ItemServis i : items) s.append(i.getNama()).append(" x").append(i.getJumlah())
                .append(" = Rp").append(i.hitungSubtotal()).append('\n');
        s.append("\nTOTAL: Rp").append(jumlahTotal()).append('\n');
        Files.writeString(Path.of("struk-" + System.currentTimeMillis() + ".txt"), s);
    }
    private void reset() {
        items.clear(); nota.setRowCount(0); riwayat.setRowCount(0); kendaraanId = 0;
        for (JTextField t : new JTextField[]{plat, km, keluhan, jasa, hargaJasa}) t.setText("");
        jumlah.setText("1");
        info.setText("Cari plat dulu"); total.setText("Total: Rp0");
    }
}
