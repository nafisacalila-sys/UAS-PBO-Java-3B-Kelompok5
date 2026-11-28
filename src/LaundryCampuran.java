public class LaundryCampuran extends LayananLaundry {
    private final double berat;
    private final double tarifItem;
    private final int jumlah;
    private final String jenisItem;

    public LaundryCampuran(double tarifPerKg, double berat, double tarifItem,
            int jumlah, String jenisItem) {
        super(tarifPerKg);
        if (berat <= 0) throw new IllegalArgumentException("Berat harus lebih dari 0");
        if (tarifItem <= 0) throw new IllegalArgumentException("Tarif item harus lebih dari 0");
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        if (jenisItem == null || jenisItem.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis item harus diisi");
        }
        this.berat = berat;
        this.tarifItem = tarifItem;
        this.jumlah = jumlah;
        this.jenisItem = jenisItem;
    }

    public double getBerat() { return berat; }
    public double getTarifItem() { return tarifItem; }
    public int getJumlah() { return jumlah; }
    public String getJenisItem() { return jenisItem; }

    @Override
    public double hitungHarga() {
        return getTarif() * berat + tarifItem * jumlah;
    }

    @Override
    public int estimasiSelesaiJam() {
        return "Karpet".equalsIgnoreCase(jenisItem) ? 72 : 48;
    }
}
