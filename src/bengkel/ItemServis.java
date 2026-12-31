package bengkel;

/** Abstraksi: induk semua baris pada nota servis. */
public abstract class ItemServis {
    private final String nama;
    private final int harga;
    protected ItemServis(String nama, int harga) {
        if (nama.isBlank() || harga < 0) throw new IllegalArgumentException("Nama wajib diisi, harga tidak boleh negatif");
        this.nama = nama;
        this.harga = harga;
    }
    public String getNama() { return nama; }
    public int getHarga() { return harga; }
    public int getJumlah() { return 1; }
    public abstract int hitungSubtotal();
}
