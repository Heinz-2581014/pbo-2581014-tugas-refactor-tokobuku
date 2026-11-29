Laporan Refactor TokoBukuKotor

Laporan ini menjelaskan bagaimana `TokoBukuKotor.java` di-refactor sehingga memenuhi prinsip SOLID dengan keluaran program yang tetap sama persis. 
Setiap prinsip diterapkan pada satu commit terpisah, dan setelah tiap commit program dijalankan lalu keluarannya dibandingkan dengan keluaran awal.

Urutan commit: kode awal, O (Open/Closed), L + I (hierarki buku dan interface kecil), S (pisahkan cetak struk), D (constructor injection), lalu laporan ini.

S: Single Responsibility Principle

(a) Kode awal yang melanggar

```
class Toko {
    ArrayList<Buku> keranjang = new ArrayList<>();
    EmailSender email = new EmailSender();
    FileRiwayat riwayat = new FileRiwayat();

    int hitungOngkir(Buku b) { ... }
    int hargaAkhir(Buku b) { ... }
    String keterangan(Buku b) { ... }
    String namaMetode(String metode) { ... }
    int totalBayar(String metode, int totalBelanja) { ... }

    void checkout(String pelanggan, String alamatEmail, String metode) {
        System.out.println("================ STRUK =================");
        System.out.println("Pelanggan : " + pelanggan);
        ...
        riwayat.simpan(pelanggan + ";" + keranjang.size() + " buku;" + formatRupiah(bayar));
        email.kirim(alamatEmail, "Terima kasih " + pelanggan + ", total bayar " + formatRupiah(bayar));
    }

    String formatRupiah(int angka) { ... }
}
```

(b) Masalah

Class `Toko` mengerjakan terlalu banyak hal sekaligus seperti menyimpan isi keranjang, menghitung ongkir dan harga akhir, menyusun keterangan tiap buku, 
menentukan nama dan total metode bayar, mencetak struk, menyimpan riwayat, mengirim email, bahkan memformat rupiah. 
Akibatnya `Toko` punya banyak alasan untuk berubah. Kalau format struk diganti, `Toko` harus diedit. Kalau aturan diskon berubah, `Toko` diedit lagi. 
Semua perubahan itu menumpuk di satu tempat, sehingga mengubah satu bagian bisa tidak sengaja 
merusak bagian lain, dan class ini sulit dipahami maupun diuji per bagian.

(c) Perbaikan

Tanggung jawab dipecah ke class dan interface yang masing-masing mengurus satu hal:

- `StrukPrinter` (interface) dan `StrukPrinterKonsol`: mencetak struk.
- `Keranjang`: menyimpan buku dan menghitung total belanja, total berat, serta daftar yang bisa diunduh.
- `PenyimpanRiwayat` (interface) dan `FileRiwayat`: menyimpan riwayat.
- `PengirimNotifikasi` (interface) dan `EmailSender`: mengirim notifikasi.
- `Checkout`: hanya mengatur alur (hitung total, cetak struk, simpan riwayat, kirim notifikasi).

O: Open/Closed Principle

(a) Kode awal yang melanggar

```
int hargaAkhir(Buku b) {
    switch (b.jenis) {
        case "CETAK":
            return b.getHarga() + hitungOngkir(b);
        case "DIGITAL":
            return b.getHarga() * 80 / 100;
        case "AUDIO":
            return b.getHarga() * 90 / 100;
        default:
            return b.getHarga();
    }
}

String namaMetode(String metode) {
    if (metode.equals("TUNAI")) {
        return "Tunai";
    } else if (metode.equals("TRANSFER")) {
        return "Transfer (+Rp2.500)";
    } else if (metode.equals("EWALLET")) {
        return "E-Wallet (diskon 2%)";
    }
    return "?";
}

int totalBayar(String metode, int totalBelanja) {
    if (metode.equals("TUNAI")) {
        return totalBelanja;
    } else if (metode.equals("TRANSFER")) {
        return totalBelanja + 2500;
    } else if (metode.equals("EWALLET")) {
        return totalBelanja * 98 / 100;
    }
    return totalBelanja;
}
```

(b) Masalah

Setiap kali ada jenis buku baru, misalnya buku bekas, saya harus membuka `Toko` dan menambah `case` baru di `hargaAkhir` dan di `keterangan`. 
Setiap kali ada metode bayar baru, saya harus menambah cabang `else if` di `namaMetode` dan `totalBayar`. 
Artinya kode lama yang sudah berjalan harus dibongkar setiap ada fitur baru, seharusnya cukup menambah kode baru tanpa mengubah yang lama. 
Logika sejenis juga tersebar di beberapa method, sehingga mudah ada yang terlewat (misalnya lupa mengubah `namaMetode` padahal `totalBayar` sudah diubah).
Karena memakai string, salah ketik seperti `"EWALET"` juga tidak ketahuan saat kompilasi dan diam-diam jatuh ke nilai bawaan.

(c) Perbaikan

- Metode bayar menjadi interface `MetodeBayar` (method `nama()` dan `totalBayar()`) dengan implementasi `Tunai`, `Transfer`, dan `EWallet`.
  Metode baru cukup berupa class baru.
- Harga akhir dan keterangan dihitung oleh masing-masing class buku: `BukuCetak`, `BukuDigital`, dan `BukuAudio` lewat method `hargaAkhir()` dan `keterangan()`.
  Jenis buku baru cukup berupa class baru yang meng-extend `Buku`.

L: Liskov Substitution Principle

(a) Kode awal yang melanggar

```
interface Produk {
    ...
    int getBeratGram();      // hanya masuk akal untuk buku cetak
    ...
}

class Buku implements Produk {
    String jenis;            // "CETAK", "DIGITAL", atau "AUDIO"
    ...
    public int getBeratGram() {
        if (!jenis.equals("CETAK")) {
            throw new UnsupportedOperationException(judul + " tidak punya berat");
        }
        return beratGram;
    }
}
```

(b) Masalah

`Buku` berjanji lewat `Produk` bahwa semua buku punya `getBeratGram()`, tetapi untuk buku digital dan audio janji itu dilanggar karena method-nya 
melempar `UnsupportedOperationException`. Jadi objek `Buku` tidak bisa dipakai sembarangan: sebelum memanggil `getBeratGram()` kita harus mengecek `jenis` dulu, 
seperti yang terpaksa dilakukan di `checkout` (`if (b.jenis.equals("CETAK"))`). Kalau lupa cek, program bisas berhenti dengan exception saat dijalankan. 
Artinya objek digital tidak bisa menggantikan objek cetak dengan aman, dan inilah yang dilarang Liskov Substitution Principle.

(c) Perbaikan

`Buku` dijadikan abstract class berisi hal yang benar-benar dimiliki semua buku (judul, penulis, harga, `hargaAkhir()`, `keterangan()`), 
dengan turunan `BukuCetak`, `BukuDigital`, dan `BukuAudio`. Berat hanya ada di `BukuCetak`, sehingga tidak ada lagi method yang berjanji sesuatu yang
tidak bisa dipenuhi, dan field `jenis` serta semua `UnsupportedOperationException` hilang. Semua turunan `Buku` bisa dipakai di tempat `Buku` tanpa kejutan.

I: Interface Segregation Principle

(a) Kode awal yang melanggar

```
interface Produk {
    String getJudul();
    String getPenulis();
    int getHarga();
    int getBeratGram();      // hanya masuk akal untuk buku cetak
    String linkUnduh();      // hanya masuk akal untuk buku digital & audio
    int getDurasiMenit();    // hanya masuk akal untuk buku audio
}
```

(b) Masalah

Interface `Produk` terlalu berat. Semua class yang mengimplementasikannya dipaksa punya keenam method, sebagian tidak masuk akal: 
buku digital dipaksa punya `getBeratGram()` dan `getDurasiMenit()`, sedangkan buku cetak dipaksa punya `linkUnduh()`. 
Method yang tidak relevan akhirnya diisi dengan melempar exception. Selain itu, kode yang hanya butuh berat harus ikut bergantung pada interface yang 
memuat link unduh dan durasi, sehingga perubahan pada salah satu method bisa berdampak ke semua pemakainya.

(c) Perbaikan

Interface dipecah menjadi dua yang kecil dan spesifik:

- `BisaDikirim` dengan `beratGram()`, hanya diimplementasikan `BukuCetak`.
- `BisaDiunduh` dengan `linkUnduh()`, hanya diimplementasikan `BukuDigital` dan `BukuAudio`.

Durasi menit sekarang hanya menjadi atribut internal `BukuAudio` (dipakai untuk keterangan), karena tidak ada kode lain yang membutuhkannya.
`Keranjang` menyimpan daftar `BisaDikirim` dan `BisaDiunduh` secara terpisah, sehingga total berat dan daftar link unduh bisa dihitung tanpa `instanceof` 
atau pengecekan jenis.

D: Dependency Inversion Principle

(a) Kode awal yang melanggar

```
class Toko {
    ArrayList<Buku> keranjang = new ArrayList<>();
    EmailSender email = new EmailSender();
    FileRiwayat riwayat = new FileRiwayat();
    ...
}
```

(b) Masalah

`Toko` (yang menjalankan alur checkout) membuat sendiri `EmailSender` dan `FileRiwayat` dengan `new`, jadi ia bergantung langsung pada class konkret. 
Kalau notifikasi ingin diganti dari email menjadi SMS, atau riwayat dari file menjadi database, `Toko` harus diedit. 
Class ini juga sulit diuji karena kita tidak bisa mengganti pengirim email dengan tiruan. Seharusnya alur checkout yang penting tidak bergantung 
pada detail cara menyimpan atau mengirim.

(c) Perbaikan

- Dibuat interface `StrukPrinter`, `PenyimpanRiwayat`, dan `PengirimNotifikasi`. Implementasinya adalah `StrukPrinterKonsol`, `FileRiwayat`, dan `EmailSender`.
- `Checkout` menerima ketiga interface itu lewat constructor (constructor injection), jadi hanya mengenal interface, bukan class konkretnya.
- Hanya `Main` yang memanggil `new` untuk menyusun objek-objek tersebut:

```
Checkout checkout = new Checkout(new StrukPrinterKonsol(), new FileRiwayat(), new EmailSender());
```
Bagian yang tidak perlu diabstraksikan (YAGNI/KISS)

Tidak semua bagian perlu diberi abstraksi. Method formatRupiah dibiarkan sebagai method static di class Buku karena hanya ada satu cara memformat rupiah, 
jadi membuat interface atau class formatter tersendiri hanya menambah file tanpa manfaat. Begitu juga Keranjang dan Checkout: 
keduanya hanya punya satu implementasi dan tidak ada rencana menggantinya, jadi tidak memerlukan interface. Interface hanya dibuat di bagian yang 
memang bervariasi, yaitu jenis buku, metode bayar, cara mencetak struk, menyimpan riwayat, dan mengirim notifikasi. Dengan begitu kode tetap sederhana (KISS) 
dan tidak berisi abstraksi yang belum tentu dibutuhkan (YAGNI).

