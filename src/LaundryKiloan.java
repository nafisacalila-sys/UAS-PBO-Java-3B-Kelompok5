public class LaundryKiloan extends LayananLaundry {   // INHERITANCE
    private double berat;

    public LaundryKiloan(double tarif, double berat) {
        super(tarif);
        if (berat <= 0) throw new IllegalArgumentException("Berat harus lebih dari 0");
        this.berat = berat;
    }

    public double getBerat() { return berat; }

    @Override
    public double hitungHarga() { return getTarif() * berat; }

    @Override
    public int estimasiSelesaiJam() { return 48; }
}
