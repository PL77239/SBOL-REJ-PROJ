import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class Serwer {

    private final String nazwa;
    private final int maksKont;
    private final List<Uzytkownik> uzytkownicy = new ArrayList<>();
    // HashSet korzysta z nadpisanych equals() i hashCode() klasy Uzytkownik
    private final Set<Uzytkownik> zalogowani = new HashSet<>();
    private final Samochod[] salon;
    private final KomparatorMocyGarazu komparatorGraczy = new KomparatorMocyGarazu();
    private final KomparatorMocy komparatorAut = new KomparatorMocy();

    public Serwer(String nazwa, int maksKont, Samochod[] salon) {
        this.nazwa = nazwa;
        this.maksKont = maksKont;
        this.salon = salon;
    }

    public String getNazwa() {
        return nazwa;
    }

    public void dodajUzytkownika(Uzytkownik uzytkownik) throws NiepoprawneDaneException {
        if (uzytkownicy.contains(uzytkownik)) { // contains() używa equals()
            throw new NiepoprawneDaneException("Login " + uzytkownik.getLogin() + " jest już zajęty.");
        }
        if (uzytkownicy.size() >= maksKont) {
            throw new NiepoprawneDaneException("Serwer " + nazwa + " jest pełny (" + maksKont + " kont).");
        }
        uzytkownicy.add(uzytkownik);
    }

    public Gracz zarejestrujGracza(String login, String haslo, String powtorzoneHaslo, String email)
            throws NiepoprawneDaneException {
        Uzytkownik.walidujLogin(login);
        if (znajdzUzytkownika(login) != null) {
            throw new NiepoprawneDaneException("Login " + login + " jest już zajęty na tym serwerze.");
        }
        Uzytkownik.walidujHaslo(haslo);
        if (!haslo.equals(powtorzoneHaslo)) {
            throw new NiepoprawneDaneException("Podane hasła nie są identyczne.");
        }
        Uzytkownik.walidujEmail(email);
        Gracz nowy = new Gracz(login, haslo, email);
        dodajUzytkownika(nowy);
        return nowy;
    }

    public Uzytkownik zaloguj(String login, String haslo) throws NiepoprawneDaneException {
        Uzytkownik uzytkownik = znajdzUzytkownika(login);
        if (uzytkownik == null || !uzytkownik.sprawdzHaslo(haslo)) {
            throw new NiepoprawneDaneException("Nieprawidłowy login lub hasło.");
        }
        if (uzytkownik instanceof Gracz) {
            Gracz gracz = (Gracz) uzytkownik; // downcasting
            if (gracz.isZbanowany()) {
                throw new NiepoprawneDaneException("Konto " + gracz.getLogin()
                        + " zostało zablokowane przez administratora.");
            }
        }
        if (!zalogowani.add(uzytkownik)) {
            throw new NiepoprawneDaneException("Konto " + uzytkownik.getLogin() + " jest już zalogowane.");
        }
        return uzytkownik;
    }

    public void wyloguj(Uzytkownik uzytkownik) {
        zalogowani.remove(uzytkownik);
    }

    public Uzytkownik znajdzUzytkownika(String login) {
        for (Uzytkownik u : uzytkownicy) {
            if (u.getLogin().equalsIgnoreCase(login)) {
                return u;
            }
        }
        return null;
    }

    public List<Uzytkownik> getUzytkownicy() {
        return new ArrayList<>(uzytkownicy);
    }

    public List<Gracz> getGracze() {
        List<Gracz> gracze = new ArrayList<>();
        for (Uzytkownik u : uzytkownicy) {
            if (u instanceof Gracz) {
                gracze.add((Gracz) u);
            }
        }
        return gracze;
    }

    public Samochod[] getSalon() {
        return salon.clone();
    }

    public List<Gracz> getRankingGarazy() {
        List<Gracz> gracze = getGracze();
        Collections.sort(gracze, komparatorGraczy);
        return gracze;
    }

    public List<Samochod> getAutaWgMocy() {
        List<Samochod> auta = new ArrayList<>();
        for (Gracz g : getGracze()) {
            auta.addAll(g.getGaraz());
        }
        Collections.sort(auta, komparatorAut);
        return auta;
    }

    @Override
    public String toString() {
        return nazwa + " [kont: " + uzytkownicy.size() + "/" + maksKont
                + ", graczy: " + getGracze().size() + ", zalogowanych: " + zalogowani.size() + "]";
    }
}
