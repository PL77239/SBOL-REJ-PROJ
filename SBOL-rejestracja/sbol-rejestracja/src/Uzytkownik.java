
public abstract class Uzytkownik {

    // --------
    private static int licznikUzytkownikow = 0;
    private static final String[] ZAKAZANE_FRAGMENTY = {"admin", "moderator", "root", "system"};

    // --------
    private final int id;
    private final String login;
    private String haslo;
    private final String email;

    protected Uzytkownik(String login, String haslo, String email) {
        licznikUzytkownikow++;
        this.id = licznikUzytkownikow;
        this.login = login;
        this.haslo = haslo;
        this.email = email;
    }

    // --------

    public static int getLicznikUzytkownikow() {
        return licznikUzytkownikow;
    }

    public static void walidujLogin(String login) throws NiepoprawneDaneException {
        if (login.length() < 3 || login.length() > 16) {
            throw new NiepoprawneDaneException("Login musi mieć od 3 do 16 znaków.");
        }
        for (int i = 0; i < login.length(); i++) {
            char znak = login.charAt(i);
            if (!Character.isLetterOrDigit(znak) && znak != '_') {
                throw new NiepoprawneDaneException("Login może zawierać tylko litery, cyfry i znak '_'.");
            }
        }
        String maleLitery = login.toLowerCase();
        for (String fragment : ZAKAZANE_FRAGMENTY) {
            if (maleLitery.contains(fragment)) {
                throw new NiepoprawneDaneException("Login nie może zawierać słowa \"" + fragment + "\".");
            }
        }
    }

    public static void walidujHaslo(String haslo) throws NiepoprawneDaneException {
        if (haslo.length() < 6) {
            throw new NiepoprawneDaneException("Hasło musi mieć co najmniej 6 znaków.");
        }
        boolean maCyfre = false;
        int i = 0;
        while (i < haslo.length() && !maCyfre) {
            if (Character.isDigit(haslo.charAt(i))) {
                maCyfre = true;
            }
            i++;
        }
        if (!maCyfre) {
            throw new NiepoprawneDaneException("Hasło musi zawierać co najmniej jedną cyfrę.");
        }
    }

    public static void walidujEmail(String email) throws NiepoprawneDaneException {
        int malpa = email.indexOf('@');
        if (malpa < 1 || email.indexOf('.', malpa) < malpa + 2 || email.endsWith(".")) {
            throw new NiepoprawneDaneException("Niepoprawny adres e-mail (przykład: kierowca@sbol.jp).");
        }
    }

    // --------

    public String getLogin() {
        return login;
    }

    public boolean sprawdzHaslo(String podaneHaslo) {
        return haslo.equals(podaneHaslo);
    }

    public void zmienHaslo(String stareHaslo, String noweHaslo) throws NiepoprawneDaneException {
        if (!sprawdzHaslo(stareHaslo)) {
            throw new NiepoprawneDaneException("Stare hasło jest niepoprawne.");
        }
        if (stareHaslo.equals(noweHaslo)) {
            throw new NiepoprawneDaneException("Nowe hasło musi różnić się od starego.");
        }
        walidujHaslo(noweHaslo);
        haslo = noweHaslo;
    }

    // --------

    public abstract String opisRoli();

    public abstract String powitanie();

    // --------

    @Override
    public String toString() {
        return "#" + id + " " + login + " (" + opisRoli() + ", " + email + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || !(o instanceof Uzytkownik)) {
            return false;
        }
        Uzytkownik inny = (Uzytkownik) o;
        return login.equalsIgnoreCase(inny.login);
    }

    @Override
    public int hashCode() {
        return login.toLowerCase().hashCode();
    }
}
