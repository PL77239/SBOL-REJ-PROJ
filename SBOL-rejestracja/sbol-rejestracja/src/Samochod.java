
public abstract class Samochod implements Prezentowalny {

    private static int licznikSamochodow = 0;
    private static final int MAKS_TUNING = 5;

    private final String marka;
    private final String model;
    private final Naped naped;
    private final int mocBazowa;
    private final int cena;
    private int poziomTuningu;

    protected Samochod(String marka, String model, Naped naped, int mocBazowa, int cena) {
        licznikSamochodow++;
        this.marka = marka;
        this.model = model;
        this.naped = naped;
        this.mocBazowa = mocBazowa;
        this.cena = cena;
    }

    public static int getLicznikSamochodow() {
        return licznikSamochodow;
    }

    public String getMarka() {
        return marka;
    }

    public String getModel() {
        return model;
    }

    public Naped getNaped() {
        return naped;
    }

    public String getNazwa() {
        return marka + " " + model;
    }

    public int getMocBazowa() {
        return mocBazowa;
    }

    public int getCena() {
        return cena;
    }

    public int getPoziomTuningu() {
        return poziomTuningu;
    }

    public int kosztTuningu() {
        return (poziomTuningu + 1) * 4000;
    }

    /** przy grach od genki gracz zyskiwal tylko 60 proc wartości */
    public int wartoscOdsprzedazy() {
        return cena * 60 / 100 + poziomTuningu * 2000;
    }

    public void tuninguj() throws NiepoprawneDaneException {
        if (poziomTuningu >= MAKS_TUNING) {
            throw new NiepoprawneDaneException(getNazwa() + " ma już maksymalny poziom tuningu (" + MAKS_TUNING + ").");
        }
        poziomTuningu++;
    }


    public abstract int obliczMoc();

    public abstract String opisSilnika();

    public abstract Samochod kopia();

    @Override
    public String karta() {
        return String.format("%-24s %4d KM | %-3s | %-28s | cena: %6d kr",
                getNazwa(), obliczMoc(), naped, opisSilnika(), cena);
    }

    @Override
    public String toString() {
        return getNazwa() + " – " + obliczMoc() + " KM, " + opisSilnika() + ", " + naped.getOpis()
                + ", tuning " + poziomTuningu + "/" + MAKS_TUNING;
    }
}
