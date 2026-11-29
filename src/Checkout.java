public class Checkout {
    private final StrukPrinter printer;
    private final PenyimpanRiwayat riwayat;
    private final PengirimNotifikasi notifikasi;

    public Checkout(StrukPrinter printer, PenyimpanRiwayat riwayat, PengirimNotifikasi notifikasi) {
        this.printer = printer;
        this.riwayat = riwayat;
        this.notifikasi = notifikasi;
    }

    public void proses(String pelanggan, String alamatEmail, Keranjang keranjang, MetodeBayar metode) {
        int total = keranjang.hitungTotal();
        int bayar = metode.totalBayar(total);

        printer.cetak(pelanggan, keranjang, metode, total, bayar);
        riwayat.simpan(pelanggan + ";" + keranjang.jumlah() + " buku;" + Buku.formatRupiah(bayar));
        notifikasi.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + Buku.formatRupiah(bayar));
    }
}