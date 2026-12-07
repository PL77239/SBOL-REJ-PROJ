import java.util.ArrayList;
import java.util.List;

/**
 * Konto gracza SBOL
 */
public class Gracz extends Uzytkownik implements Comparable<Gracz>, Prezentowalny {

    private static final int STARTOWE_KREDYTY = 20000;
    private static final int LIMIT_GARAZU = 4;

    private int kredyty;
    private boolean zbanowany;
    private final List<Samochod> garaz = new ArrayList<>();

    public Gracz(String login, String haslo, String email) {
        this(login, haslo, email, STARTOWE_KREDYTY);
    }

    public Gracz(String login, String haslo, String email, int kredyty) {
        super(login, haslo, email);
        this.kredyty = kredyty;
    }

    public int getKredyty() {
        return kredyty;
    }

    public boolean isZbanowany() {
        return zbanowany;
    }

    public void setZbanowany(boolean zbanowany) {
        this.zbanowany = zbanowany;
    }

    public List<Samochod> getGaraz() {
        return new ArrayList<>(garaz);
    }

    public void kupSamochod(Samochod samochod) throws NiepoprawneDaneException {
        if (garaz.size() >= LIMIT_GARAZU) {
            throw new NiepoprawneDaneException("Garaż jest pełny (limit: " + LIMIT_GARAZU + " auta). Sprzedaj któreś auto.");
        }
        if (kredyty < samochod.getCena()) {
            throw new NiepoprawneDaneException("Brakuje Ci " + (samochod.getCena() - kredyty) + " kr na ten samochód.");
        }
        kredyty -= samochod.getCena();
        garaz.add(samochod);
    }

    public int sprzedajSamochod(int indeks) {
        Samochod sprzedany = garaz.remove(indeks);
        int kwota = sprzedany.wartoscOdsprzedazy();
        kredyty += kwota;
        return kwota;
    }

    public Samochod tuningujSamochod(int indeks) throws NiepoprawneDaneException {
        Samochod samochod = garaz.get(indeks);
        int koszt = samochod.kosztTuningu();
        if (kredyty < koszt) {
            throw new NiepoprawneDaneException("Tuning kosztuje " + koszt + " kr, a masz tylko " + kredyty + " kr.");
        }
        samochod.tuninguj();
        kredyty -= koszt;
        return samochod;
    }

    public Samochod najlepszySamochod() {
        Samochod najlepszy = null;
        for (Samochod s : garaz) {
            if (najlepszy == null || s.obliczMoc() > najlepszy.obliczMoc()) {
                najlepszy = s;
            }
        }
        return najlepszy;
    }

    public int lacznaMoc() {
        int suma = 0;
        for (Samochod s : garaz) {
            suma += s.obliczMoc();
        }
        return suma;
    }

    @Override
    public String opisRoli() {
        return "gracz";
    }

    @Override
    public String powitanie() {
        return "Witaj na serwerze, " + getLogin() + "! Masz " + garaz.size() + " aut(a) w garażu i "
                + kredyty + " kr na koncie.";
    }

    @Override
    public int compareTo(Gracz inny) {
        return getLogin().compareToIgnoreCase(inny.getLogin());
    }

    @Override
    public String karta() {
        Samochod najlepszy = najlepszySamochod();
        return "=========== PROFIL GRACZA ===========\n"
                + "Login:            " + getLogin() + "\n"
                + "Kredyty:          " + kredyty + " kr\n"
                + "Garaż:            " + garaz.size() + "/" + LIMIT_GARAZU + " aut\n"
                + "Łączna moc:       " + lacznaMoc() + " KM\n"
                + "Najmocniejsze:    " + (najlepszy == null ? "brak" : najlepszy.getNazwa()) + "\n"
                + "=====================================";
    }

    @Override
    public String toString() {
        String blokada = zbanowany ? " | ZABLOKOWANY" : "";
        return super.toString() + " | aut: " + garaz.size() + ", moc garażu: " + lacznaMoc() + " KM" + blokada;
    }
}
