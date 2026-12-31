package bengkel;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainApp::tampil);
    }
    private static void tampil() {
        CrudPanel pelanggan = new CrudPanel("pelanggan", "SELECT id,nama,no_wa FROM pelanggan",
                new String[]{"nama", "no_wa"}, new String[]{"Nama", "No. WA"}, null);
        CrudPanel motor = new CrudPanel("kendaraan", "SELECT k.id,k.plat,k.tipe,CONCAT(p.id,' - ',p.nama) "
                + "FROM kendaraan k JOIN pelanggan p ON p.id=k.pelanggan_id",
                new String[]{"plat", "tipe", "pelanggan_id"}, new String[]{"Plat", "Tipe motor", "Pemilik"},
                "SELECT CONCAT(id,' - ',nama) FROM pelanggan");
        CrudPanel stok = new CrudPanel("sparepart", "SELECT id,nama,harga,stok_minimum,interval_hari,stok FROM sparepart",
                new String[]{"nama", "harga", "stok_minimum", "interval_hari"},
                new String[]{"Nama", "Harga", "Stok minimum", "Interval oli (hari, 0 = bukan oli)"}, null);
        ((DefaultTableModel) stok.grid.getModel()).addColumn("Stok");
        stok.grid.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih,
                    boolean fokus, int r, int c) {
                super.getTableCellRendererComponent(t, v, pilih, fokus, r, c);
                boolean menipis = (Integer) t.getValueAt(r, 5) <= (Integer) t.getValueAt(r, 3);
                setForeground(menipis ? Color.RED : pilih ? t.getSelectionForeground() : t.getForeground());
                return this;
            }
        });
        stok.tombol.add(UI.tombol("Stok masuk / koreksi", () -> {
            int id = stok.idTerpilih();
            String n = JOptionPane.showInputDialog("Jumlah (pakai minus untuk mengurangi)");
            if (n == null) return;
            String alasan = JOptionPane.showInputDialog("Keterangan / pemasok");
            if (alasan == null || alasan.isBlank()) throw new IllegalArgumentException("Keterangan wajib diisi");
            new ServisDAO().mutasi(id, Integer.parseInt(n.trim()), alasan);
            stok.muat();
        }));

        ServisPanel servis = new ServisPanel();

        DefaultTableModel jatuhTempo = UI.model("Nama", "No. WA", "Plat", "Jadwal ganti oli");
        JTable grid = new JTable(jatuhTempo);
        UI.Aksi muatPengingat = () -> UI.isi(jatuhTempo, DB.getInstance().query(
                "SELECT p.nama,p.no_wa,k.plat,s.tgl_oli_berikutnya FROM servis s "
                + "JOIN kendaraan k ON k.id=s.kendaraan_id JOIN pelanggan p ON p.id=k.pelanggan_id "
                + "WHERE s.id IN (SELECT MAX(id) FROM servis WHERE tgl_oli_berikutnya IS NOT NULL GROUP BY kendaraan_id) "
                + "AND s.tgl_oli_berikutnya <= CURDATE() + INTERVAL 7 DAY ORDER BY s.tgl_oli_berikutnya"));
        JPanel pengingat = new JPanel(new BorderLayout());
        pengingat.add(new JScrollPane(grid));
        pengingat.add(UI.baris(UI.tombol("Buka WhatsApp", () -> {
            int r = grid.getSelectedRow();
            if (r < 0) throw new IllegalStateException("Pilih pelanggan dulu");
            Pengingat wa = new PengingatWhatsApp();
            wa.kirim((String) grid.getValueAt(r, 1), "Halo " + grid.getValueAt(r, 0) + ", motor "
                    + grid.getValueAt(r, 2) + " sudah waktunya ganti oli. - Bengkel Mekanik Muda");
        })), BorderLayout.SOUTH);

        JTabbedPane tab = new JTabbedPane();
        tab.add("Servis", servis);
        tab.add("Pelanggan", pelanggan);
        tab.add("Motor", motor);
        tab.add("Stok", stok);
        tab.add("Pengingat", pengingat);
        UI.Aksi[] muat = {servis::muat, pelanggan::muat, motor::muat, stok::muat, muatPengingat};
        tab.addChangeListener(e -> UI.coba(tab, muat[tab.getSelectedIndex()]));

        JFrame f = new JFrame("Mekanik Muda - Manajemen Bengkel");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.add(tab);
        f.setSize(900, 600);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
        UI.coba(f, muat[0]);
    }
}
