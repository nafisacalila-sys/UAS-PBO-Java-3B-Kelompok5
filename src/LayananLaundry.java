public abstract class LayananLaundry {
    private double tarif;                       // ENCAPSULATION

    public LayananLaundry(double tarif) {
        setTarif(tarif);
    }

    public double getTarif() { return tarif; }

    public void setTarif(double tarif) {
        if (tarif <= 0) throw new IllegalArgumentException("Tarif harus lebih dari 0");
        this.tarif = tarif;
    }

    public abstract double hitungHarga();       // ABSTRACTION
    public abstract int estimasiSelesaiJam();
}
