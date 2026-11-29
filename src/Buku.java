public abstract class Buku {
    private String judul;
    private String penulis;
    private int harga;

    public Buku(String judul, String penulis, int harga) {
        this.judul = judul;
        this.penulis = penulis;
        this.harga = harga;
    }

    public String getJudul() { return judul; }
    public String getPenulis() { return penulis; }
    public int getHarga() { return harga; }

    public abstract int hargaAkhir();
    public abstract String keterangan();

    // Tiap buku mendaftarkan dirinya ke daftar yang sesuai
    abstract void masukKe(Keranjang keranjang);

    protected String slug() {
        return judul.toLowerCase().replace(' ', '-');
    }

    // Helper: 120000 -> "Rp120.000"
    public static String formatRupiah(int nilai) {
        String angka = String.valueOf(nilai);
        StringBuilder sb = new StringBuilder();
        int hitung = 0;
        for (int i = angka.length() - 1; i >= 0; i--) {
            if (hitung > 0 && hitung % 3 == 0) {
                sb.append('.');
            }
            sb.append(angka.charAt(i));
            hitung++;
        }
        return "Rp" + sb.reverse().toString();
    }
}