/**
 * Blokować graczy może tylko admin z poziomem uprawnień 2 wzwyż.
 */
public class Administrator extends Uzytkownik {

    private final int poziomUprawnien;
    private int liczbaBlokad;

    public Administrator(String login, String haslo, String email, int poziomUprawnien) {
        super(login, haslo, email);
        this.poziomUprawnien = poziomUprawnien;
    }

    public boolean przelaczBlokade(Gracz gracz) throws NiepoprawneDaneException {
        if (poziomUprawnien < 2) {
            throw new NiepoprawneDaneException("Administrator " + getLogin() + " ma poziom uprawnień "
                    + poziomUprawnien + " – blokowanie wymaga poziomu 2 lub wyższego.");
        }
        gracz.setZbanowany(!gracz.isZbanowany());
        if (gracz.isZbanowany()) {
            liczbaBlokad++;
        }
        return gracz.isZbanowany();
    }

    @Override
    public String opisRoli() {
        return "administrator, poziom " + poziomUprawnien;
    }

    @Override
    public String powitanie() {
        return "Zalogowano do panelu GM jako " + getLogin() + " (poziom uprawnień: " + poziomUprawnien + ").";
    }

    @Override
    public String toString() {
        return super.toString() + " | nałożone blokady: " + liczbaBlokad;
    }
}
