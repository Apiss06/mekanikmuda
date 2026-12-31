package bengkel;
import java.sql.*;
import java.util.*;

/** Singleton: satu pintu untuk koneksi database. */
public class DB {
    private static final DB INSTANCE = new DB();
    private DB() {}
    public static DB getInstance() { return INSTANCE; }

    public Connection open() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/bengkel", "root", "");
    }
    public List<Object[]> query(String sql, Object... p) throws SQLException {
        try (Connection c = open(); PreparedStatement s = prepare(c, sql, p); ResultSet r = s.executeQuery()) {
            List<Object[]> hasil = new ArrayList<>();
            int n = r.getMetaData().getColumnCount();
            while (r.next()) {
                Object[] baris = new Object[n];
                for (int i = 0; i < n; i++) baris[i] = r.getObject(i + 1);
                hasil.add(baris);
            }
            return hasil;
        }
    }
    public void update(String sql, Object... p) throws SQLException {
        try (Connection c = open(); PreparedStatement s = prepare(c, sql, p)) { s.executeUpdate(); }
    }
    static PreparedStatement prepare(Connection c, String sql, Object... p) throws SQLException {
        PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        for (int i = 0; i < p.length; i++) s.setObject(i + 1, p[i]);
        return s;
    }
}
