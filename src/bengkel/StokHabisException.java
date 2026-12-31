package bengkel;

public class StokHabisException extends Exception {
    public StokHabisException(String nama) { super("Stok " + nama + " tidak cukup!"); }
}
