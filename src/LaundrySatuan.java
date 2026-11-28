public class LaundrySatuan extends LayananLaundry {
    private int jumlah;
    private String jenisItem;

    public LaundrySatuan(double tarif, int jumlah, String jenisItem) {
        super(tarif);
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.jumlah = jumlah;
        this.jenisItem = jenisItem;
    }

    public int getJumlah() { return jumlah; }
    public String getJenisItem() { return jenisItem; }

    @Override
    public double hitungHarga() { return getTarif() * jumlah; }

    @Override
    public int estimasiSelesaiJam() {
        return "Karpet".equalsIgnoreCase(jenisItem) ? 72 : 24;
    }
}
