
public class SamochodWolnossacy extends Samochod {

    private final int maksObroty;

    public SamochodWolnossacy(String marka, String model, Naped naped, int mocBazowa, int cena, int maksObroty) {
        super(marka, model, naped, mocBazowa, cena);
        this.maksObroty = maksObroty;
    }

    @Override
    public int obliczMoc() {
        return getMocBazowa() + (maksObroty - 7000) / 50 + getPoziomTuningu() * 20;
    }

    @Override
    public String opisSilnika() {
        return "wolnossący, do " + maksObroty + " obr/min";
    }

    @Override
    public Samochod kopia() {
        return new SamochodWolnossacy(getMarka(), getModel(), getNaped(), getMocBazowa(), getCena(), maksObroty);
    }

    @Override
    public String toString() {
        return super.toString() + " [N/A]";
    }
}
