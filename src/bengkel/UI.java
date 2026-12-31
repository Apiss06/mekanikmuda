package bengkel;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Bantuan tampilan yang dipakai berulang. */
public class UI {
    interface Aksi { void jalan() throws Exception; }

    static JButton tombol(String teks, Aksi aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> coba(b, aksi));
        return b;
    }
    static void coba(Component induk, Aksi aksi) {
        try { aksi.jalan(); }
        catch (NumberFormatException e) { pesan(induk, "Angka tidak valid"); }
        catch (Exception e) { pesan(induk, e.getMessage()); }
    }
    static void pesan(Component induk, String teks) { JOptionPane.showMessageDialog(induk, teks); }

    static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
    static void isi(DefaultTableModel m, List<Object[]> data) {
        m.setRowCount(0);
        data.forEach(m::addRow);
    }
    static JPanel baris(Component... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Component c : isi) p.add(c);
        return p;
    }
    static int idDari(Object pilihan) {
        if (pilihan == null) throw new IllegalStateException("Data pilihan masih kosong");
        return Integer.parseInt(pilihan.toString().split(" - ")[0]);
    }
}
