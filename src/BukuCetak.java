public class BukuCetak extends Buku implements BisaDikirim {
    private int beratGram;

    public BukuCetak(String judul, String penulis, int harga, int beratGram) {
        super(judul, penulis, harga);
        this.beratGram = beratGram;
    }

    @Override
    public int beratGram() {
        return beratGram;
    }

    public int ongkir() {
        return ((beratGram + 499) / 500) * 5000;
    }

    @Override
    public int hargaAkhir() {
        return getHarga() + ongkir();
    }

    @Override
    public String keterangan() {
        return beratGram + " gram, ongkir " + formatRupiah(ongkir());
    }

    @Override
    void masukKe(Keranjang keranjang) {
        keranjang.catatDikirim(this);
    }
}
