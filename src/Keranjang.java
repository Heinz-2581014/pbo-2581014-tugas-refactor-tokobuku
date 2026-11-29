import java.util.ArrayList;

public class Keranjang {
    private ArrayList<Buku> isi = new ArrayList<>();
    private ArrayList<BisaDikirim> dikirim = new ArrayList<>();
    private ArrayList<BisaDiunduh> diunduh = new ArrayList<>();

    public void tambah(Buku buku) {
        isi.add(buku);
        buku.masukKe(this);
    }

    void catatDikirim(BisaDikirim d) { dikirim.add(d); }
    void catatDiunduh(BisaDiunduh d) { diunduh.add(d); }

    public ArrayList<Buku> getIsi() {
        return isi;
    }

    public ArrayList<BisaDiunduh> getDiunduh() {
        return diunduh;
    }

    public int jumlah() {
        return isi.size();
    }

    public int hitungTotal() {
        int total = 0;
        for (Buku b : isi) {
            total += b.hargaAkhir();
        }
        return total;
    }

    public int totalBerat() {
        int total = 0;
        for (BisaDikirim d : dikirim) {
            total += d.beratGram();
        }
        return total;
    }
}