package bengkel;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Satu form CRUD yang dipakai untuk pelanggan, motor, dan sparepart. */
public class CrudPanel extends JPanel {
    private final String tabel, select;
    private final String[] kolom;
    private final JComponent[] input;
    private final DefaultTableModel model;
    final JTable grid;
    final JPanel tombol;
    private String pilihanSql;

    CrudPanel(String tabel, String select, String[] kolom, String[] label, String pilihanSql) {
        super(new BorderLayout());
        this.tabel = tabel; this.select = select; this.kolom = kolom; this.pilihanSql = pilihanSql;
        input = new JComponent[kolom.length];
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        String[] judul = new String[label.length + 1];
        judul[0] = "ID";
        for (int i = 0; i < kolom.length; i++) {
            input[i] = kolom[i].endsWith("_id") ? new JComboBox<String>() : new JTextField();
            form.add(new JLabel(label[i]));
            form.add(input[i]);
            judul[i + 1] = label[i];
        }
        model = UI.model(judul);
        grid = new JTable(model);
        tombol = UI.baris(UI.tombol("Tambah", () -> simpan(false)), UI.tombol("Ubah", () -> simpan(true)),
                UI.tombol("Hapus", this::hapus), UI.tombol("Reset", this::muat));
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form);
        atas.add(tombol, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(grid));
        grid.getSelectionModel().addListSelectionListener(e -> {
            int r = grid.getSelectedRow();
            if (r < 0) return;
            for (int i = 0; i < input.length; i++) {
                String v = String.valueOf(model.getValueAt(r, i + 1));
                if (input[i] instanceof JTextField t) t.setText(v);
                else ((JComboBox<?>) input[i]).setSelectedItem(v);
            }
        });
    }
    @SuppressWarnings("unchecked")
    void muat() throws Exception {
        for (JComponent c : input) {
            if (c instanceof JTextField t) t.setText("");
            else {
                JComboBox<String> box = (JComboBox<String>) c;
                box.removeAllItems();
                for (Object[] r : DB.getInstance().query(pilihanSql)) box.addItem((String) r[0]);
            }
        }
        UI.isi(model, DB.getInstance().query(select));
    }
    int idTerpilih() {
        int r = grid.getSelectedRow();
        if (r < 0) throw new IllegalStateException("Pilih baris dulu");
        return (Integer) model.getValueAt(grid.convertRowIndexToModel(r), 0);
    }
    private void simpan(boolean ubah) throws Exception {
        Object[] p = new Object[kolom.length + (ubah ? 1 : 0)];
        for (int i = 0; i < kolom.length; i++) {
            if (input[i] instanceof JTextField t) {
                String v = t.getText().trim();
                if (v.isEmpty()) throw new IllegalArgumentException("Semua kolom wajib diisi");
                if (kolom[i].equals("plat")) v = v.replaceAll("\\s", "").toUpperCase();
                p[i] = v;
            } else p[i] = UI.idDari(((JComboBox<?>) input[i]).getSelectedItem());
        }
        if (ubah) p[kolom.length] = idTerpilih();
        String sql = ubah
                ? "UPDATE " + tabel + " SET " + String.join("=?,", kolom) + "=? WHERE id=?"
                : "INSERT INTO " + tabel + "(" + String.join(",", kolom) + ") VALUES(?" + ",?".repeat(kolom.length - 1) + ")";
        DB.getInstance().update(sql, p);
        muat();
    }
    private void hapus() throws Exception {
        int id = idTerpilih();
        if (JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != 0) return;
        DB.getInstance().update("DELETE FROM " + tabel + " WHERE id=?", id);
        muat();
    }
}
