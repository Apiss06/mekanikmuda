package bengkel;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class ServisDAO {
    /** Simpan nota, detail, dan stok dalam satu transaksi. */
    public void simpan(int kendaraanId, int km, String keluhan, List<ItemServis> items)
            throws SQLException, StokHabisException {
        int total = 0, interval = 0;
        for (ItemServis i : items) {
            total += i.hitungSubtotal();   // polimorfisme
            if (i instanceof Sparepart s && s.getIntervalHari() > 0)
                interval = interval == 0 ? s.getIntervalHari() : Math.min(interval, s.getIntervalHari());
        }
        LocalDate hari = LocalDate.now();
        try (Connection c = DB.getInstance().open()) {
            c.setAutoCommit(false);
            try {
                int servisId;
                try (PreparedStatement p = DB.prepare(c,
                        "INSERT INTO servis(kendaraan_id,tanggal,km,keluhan,total,tgl_oli_berikutnya) VALUES(?,?,?,?,?,?)",
                        kendaraanId, hari.toString(), km, keluhan, total,
                        interval > 0 ? hari.plusDays(interval).toString() : null)) {
                    p.executeUpdate();
                    ResultSet k = p.getGeneratedKeys();
                    k.next();
                    servisId = k.getInt(1);
                }
                for (ItemServis i : items) {
                    if (i instanceof Sparepart s) {
                        if (jalankan(c, "UPDATE sparepart SET stok=stok-? WHERE id=? AND stok>=?",
                                s.getJumlah(), s.getId(), s.getJumlah()) == 0)
                            throw new StokHabisException(s.getNama());
                        jalankan(c, "INSERT INTO mutasi_stok(sparepart_id,tanggal,jumlah,keterangan) VALUES(?,NOW(),?,?)",
                                s.getId(), -s.getJumlah(), "Servis #" + servisId);
                    }
                    jalankan(c, "INSERT INTO detail_servis(servis_id,nama,harga,jumlah) VALUES(?,?,?,?)",
                            servisId, i.getNama(), i.getHarga(), i.getJumlah());
                }
                c.commit();
            } catch (SQLException | StokHabisException e) {
                c.rollback();
                throw e;
            }
        }
    }
    public void mutasi(int id, int jumlah, String alasan) throws SQLException, StokHabisException {
        try (Connection c = DB.getInstance().open()) {
            c.setAutoCommit(false);
            try {
                if (jalankan(c, "UPDATE sparepart SET stok=stok+? WHERE id=? AND stok+?>=0", jumlah, id, jumlah) == 0)
                    throw new StokHabisException("barang");
                jalankan(c, "INSERT INTO mutasi_stok(sparepart_id,tanggal,jumlah,keterangan) VALUES(?,NOW(),?,?)",
                        id, jumlah, alasan);
                c.commit();
            } catch (SQLException | StokHabisException e) {
                c.rollback();
                throw e;
            }
        }
    }
    private int jalankan(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement s = DB.prepare(c, sql, p)) { return s.executeUpdate(); }
    }
}
