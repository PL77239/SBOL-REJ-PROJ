
public class SamochodTurbo extends Samochod {

    private final double cisnienieDoladowania; // w barach

    public SamochodTurbo(String marka, String model, Naped naped, int mocBazowa, int cena,
                         double cisnienieDoladowania) {
        super(marka, model, naped, mocBazowa, cena);
        this.cisnienieDoladowania = cisnienieDoladowania;
    }

    @Override
    public int obliczMoc() {
        return (int) Math.round(getMocBazowa() * (1 + cisnienieDoladowania * 0.15) + getPoziomTuningu() * 25);
    }

    @Override
    public String opisSilnika() {
        return String.format("turbo, doładowanie %.1f bar", cisnienieDoladowania);
    }

    @Override
    public Samochod kopia() {
        return new SamochodTurbo(getMarka(), getModel(), getNaped(), getMocBazowa(), getCena(), cisnienieDoladowania);
    }

    @Override
    public String toString() {
        return super.toString() + " [TURBO]";
    }
}
