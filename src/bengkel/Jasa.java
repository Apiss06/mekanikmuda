package bengkel;

public class Jasa extends ItemServis {
    public Jasa(String nama, int harga) { super(nama, harga); }
    @Override public int hitungSubtotal() { return getHarga(); }
}
