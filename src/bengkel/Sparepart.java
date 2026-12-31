package bengkel;

public class Sparepart extends ItemServis {
    private final int id, jumlah, intervalHari;
    public Sparepart(int id, String nama, int harga, int jumlah, int intervalHari) {
        super(nama, harga);
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.id = id;
        this.jumlah = jumlah;
        this.intervalHari = intervalHari;
    }
    public int getId() { return id; }
    public int getIntervalHari() { return intervalHari; }
    @Override public int getJumlah() { return jumlah; }
    @Override public int hitungSubtotal() { return getHarga() * jumlah; }
}
