import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Konsolowy interfejs systemu kont Shutoko Battle Online (SBOL). Mam również dotychczas używanego portalu
 * w przeglądarce; na potrzeby projektu przeniosłem to do konsoli, bez podpiętego mongodb i faktycznego serwera (GCP)
 */
public class Main {

    private static final Scanner SKANER = new Scanner(System.in);

    //indeks 0 = wyjście / powrót
    private static final String[] MENU_GLOWNE = {
            "Zakończ program",
            "Załóż konto",
            "Zaloguj się",
            "Lista graczy (alfabetycznie)",
            "Statystyki serwera",
            "Zmień serwer"
    };
    private static final String[] MENU_GRACZA = {
            "Wyloguj",
            "Mój profil",
            "Mój garaż",
            "Kup samochód w salonie",
            "Sprzedaj samochód",
            "Tuning samochodu",
            "Zmień hasło"
    };
    private static final String[] MENU_ADMINA = {
            "Wyloguj",
            "Lista wszystkich kont",
            "Zablokuj / odblokuj gracza"
    };

    private static final int OPCJA_ZMIEN_SERWER = 5;

    private final Serwer serwer;

    public Main(Serwer serwer) {
        this.serwer = serwer;
    }

    public static void main(String[] args) {
        System.out.println("*********************************************");
        System.out.println("*   SHUTOKO BATTLE ONLINE – user system     *");
        System.out.println("*********************************************");
        Serwer[] serwery = utworzDane();

        Main[] terminale = new Main[serwery.length];
        for (int i = 0; i < serwery.length; i++) {
            terminale[i] = new Main(serwery[i]);
            kontrolaZabezpieczen(serwery[i]);
        }

        boolean koniec = false;
        while (!koniec) {
            System.out.println("\nDostępne serwery:");
            for (int i = 0; i < terminale.length; i++) {
                System.out.println(" " + (i + 1) + ". " + terminale[i]);
            }
            int numer = wczytajLiczbe("Wybierz serwer:", 1, terminale.length);
            koniec = terminale[numer - 1].uruchom();
        }

        System.out.println("\nDo zobaczenia na C1! Utworzono kont: " + Uzytkownik.getLicznikUzytkownikow()
                + ", samochodów: " + Samochod.getLicznikSamochodow() + ".");
        SKANER.close();
    }

    // ================= dane startowe =================

    private static Serwer[] utworzDane() {
        Samochod[] salonTokio = {
                new SamochodTurbo("Nissan", "Skyline GT-R R32", Naped.AWD, 280, 45000, 1.0),
                new SamochodTurbo("Mazda", "RX-7 FD3S", Naped.FR, 255, 38000, 0.8),
                new SamochodTurbo("Nissan", "Silvia S13", Naped.FR, 205, 16000, 0.7),
                new SamochodWolnossacy("Honda", "NSX", Naped.MR, 280, 52000, 8000),
                new SamochodWolnossacy("Toyota", "AE86 Trueno", Naped.FR, 130, 9000, 7600)
        };
        Samochod[] salonOsaka = {
                new SamochodTurbo("Toyota", "Supra JZA80", Naped.FR, 280, 48000, 1.1),
                new SamochodTurbo("Mitsubishi", "Lancer Evo VI", Naped.AWD, 280, 41000, 1.2),
                new SamochodWolnossacy("Honda", "S2000", Naped.FR, 250, 30000, 9000),
                new SamochodWolnossacy("Honda", "Civic Type R EK9", Naped.FF, 185, 15000, 8400),
                new SamochodWolnossacy("Mazda", "MX-5 NA", Naped.FR, 115, 8000, 7200)
        };
        Serwer tokio = new Serwer("Tokio (Shutoko C1)", 50, salonTokio);
        Serwer osaka = new Serwer("Osaka (Hanshin)", 30, salonOsaka);

        try {
            Gracz nightWolf = utworzGracza(tokio, "NightWolf", salonTokio[0]);
            nightWolf.kupSamochod(salonTokio[3].kopia());
            utworzGracza(tokio, "BlueComet", salonTokio[1]);
            utworzGracza(tokio, "Kenji_S13", salonTokio[2]);
            utworzGracza(osaka, "Takeshi86", salonOsaka[4]);
            Gracz redSunrise = utworzGracza(osaka, "RedSunrise", salonOsaka[0]);
            redSunrise.kupSamochod(salonOsaka[3].kopia());
            utworzGracza(osaka, "Kansai_Evo", salonOsaka[1]);

            tokio.dodajUzytkownika(new Administrator("GM_Tokio", "tokio123", "gm.tokio@sbol.jp", 3));
            osaka.dodajUzytkownika(new Administrator("GM_Osaka", "osaka123", "gm.osaka@sbol.jp", 1));
        } catch (NiepoprawneDaneException e) {
            System.out.println("Błąd danych startowych: " + e.getMessage());
        }
        return new Serwer[]{tokio, osaka};
    }

    /** Tworzy gracza startowego z haslo123 + 1 auto default */
    private static Gracz utworzGracza(Serwer serwer, String login, Samochod model)
            throws NiepoprawneDaneException {
        Gracz gracz = new Gracz(login, "haslo123", login.toLowerCase() + "@sbol.jp", 120000);
        gracz.kupSamochod(model.kopia());
        serwer.dodajUzytkownika(gracz); // upcasting Gracz -> Uzytkownik
        return gracz;
    }

    private static void kontrolaZabezpieczen(Serwer serwer) {
        try {
            serwer.zarejestrujGracza("system_bot", "bot12345", "bot12345", "bot@sbol.jp");
            System.out.println("[kontrola] UWAGA: " + serwer.getNazwa() + " przyjął zarezerwowany login!");
        } catch (NiepoprawneDaneException e) {
            System.out.println("[kontrola] " + serwer.getNazwa() + " – zabezpieczenia działają: " + e.getMessage());
        }
    }

    private static String wczytajTekst(String komunikat) {
        String tekst;
        do {
            System.out.print(komunikat + " ");
            if (!SKANER.hasNextLine()) {
                System.out.println("\nKoniec danych wejściowych – zamykam program.");
                System.exit(0);
            }
            tekst = SKANER.nextLine().trim();
            if (tekst.isEmpty()) {
                System.out.println("To pole nie może być puste.");
            }
        } while (tekst.isEmpty());
        return tekst;
    }

    private static int wczytajLiczbe(String komunikat, int min, int max) {
        while (true) {
            String tekst = wczytajTekst(komunikat);
            try {
                int liczba = Integer.parseInt(tekst);
                if (liczba >= min && liczba <= max) {
                    return liczba;
                }
                System.out.println("Podaj liczbę z zakresu " + min + "–" + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("\"" + tekst + "\" to nie jest liczba. Spróbuj ponownie.");
            }
        }
    }

    private static void wyswietlMenu(String tytul, String[] opcje) {
        System.out.println("\n========== " + tytul + " ==========");
        for (int i = 1; i < opcje.length; i++) {
            System.out.println(" " + i + ". " + opcje[i]);
        }
        System.out.println(" 0. " + opcje[0]);
    }

    private static <T> void wypiszListe(String naglowek, List<T> lista) {
        System.out.println("\n--- " + naglowek + " (" + lista.size() + ") ---");
        if (lista.isEmpty()) {
            System.out.println("(brak)");
            return;
        }
        int numer = 1;
        for (T element : lista) {
            System.out.println(numer + ". " + element);
            numer++;
        }
    }

    private static void pokazKarte(Prezentowalny obiekt) {
        System.out.println(obiekt.karta());
    }

    private static int wybierzIndeksSamochodu(Gracz gracz, String pytanie) {
        List<Samochod> garaz = gracz.getGaraz();
        if (garaz.isEmpty()) {
            System.out.println("Twój garaż jest pusty – najpierw kup auto w salonie.");
            return -1;
        }
        wypiszListe("Twój garaż", garaz);
        return wczytajLiczbe(pytanie + " (0 – anuluj):", 0, garaz.size()) - 1;
    }


    public boolean uruchom() {
        System.out.println("Połączono z serwerem " + serwer.getNazwa() + ".");
        int opcja;
        do {
            wyswietlMenu("MENU GŁÓWNE – " + serwer.getNazwa(), MENU_GLOWNE);
            opcja = wczytajLiczbe("Wybierz opcję:", 0, MENU_GLOWNE.length - 1);
            switch (opcja) {
                case 1:
                    rejestracja();
                    break;
                case 2:
                    logowanie();
                    break;
                case 3:
                    pokazListeGraczy();
                    break;
                case 4:
                    statystyki();
                    break;
                default:
                    break;
            }
        } while (opcja != 0 && opcja != OPCJA_ZMIEN_SERWER);
        return opcja == 0;
    }

    private void rejestracja() {
        System.out.println("\n--- ZAKŁADANIE KONTA ---");
        System.out.println("Login: 3–16 znaków (litery, cyfry, _). Hasło: min. 6 znaków i cyfra.");
        String login = wczytajTekst("Login:");
        String haslo = wczytajTekst("Hasło:");
        String powtorzone = wczytajTekst("Powtórz hasło:");
        String email = wczytajTekst("E-mail:");
        try {
            Gracz nowy = serwer.zarejestrujGracza(login, haslo, powtorzone, email);
            System.out.println("Konto utworzone! " + nowy);
            System.out.println("Na start otrzymujesz " + nowy.getKredyty() + " kr – zajrzyj do salonu po pierwsze auto.");
        } catch (NiepoprawneDaneException e) {
            System.out.println("Nie udało się założyć konta: " + e.getMessage());
        }
    }

    private void logowanie() {
        String login = wczytajTekst("Login:");
        String haslo = wczytajTekst("Hasło:");
        try {
            Uzytkownik uzytkownik = serwer.zaloguj(login, haslo);
            System.out.println(uzytkownik.powitanie()); // polimorfizm
            if (uzytkownik instanceof Gracz) {
                Gracz gracz = (Gracz) uzytkownik; // downcasting
                menuGracza(gracz);
            } else if (uzytkownik instanceof Administrator) {
                Administrator admin = (Administrator) uzytkownik; // downcasting
                menuAdmina(admin);
            }
            serwer.wyloguj(uzytkownik);
            System.out.println("Wylogowano: " + uzytkownik.getLogin() + ".");
        } catch (NiepoprawneDaneException e) {
            System.out.println("Logowanie nieudane: " + e.getMessage());
        }
    }

    private void pokazListeGraczy() {
        List<Gracz> gracze = serwer.getGracze();
        Collections.sort(gracze); // sortowanie 1: Comparable (po loginie)
        wypiszListe("Gracze na serwerze – alfabetycznie", gracze);
    }

    private void statystyki() {
        System.out.println("\n--- STATYSTYKI: " + serwer + " ---");
        System.out.println("Kont na wszystkich serwerach:      " + Uzytkownik.getLicznikUzytkownikow());
        System.out.println("Samochodów (salony + garaże):      " + Samochod.getLicznikSamochodow());

        List<Gracz> ranking = serwer.getRankingGarazy(); // sortowanie 2: Comparator (po mocy garażu)
        System.out.println("\nRanking garaży (łączna moc):");
        for (int i = 0; i < ranking.size(); i++) {
            Gracz g = ranking.get(i);
            Samochod najlepszy = g.najlepszySamochod();
            System.out.println(String.format("%2d. %-14s %5d KM  | aut: %d | najmocniejsze: %s", i + 1,
                    g.getLogin(), g.lacznaMoc(), g.getGaraz().size(),
                    najlepszy == null ? "–" : najlepszy.getNazwa()));
        }
        wypiszListe("Wszystkie auta graczy od najmocniejszego", serwer.getAutaWgMocy());
    }


    private void menuGracza(Gracz gracz) {
        int opcja;
        do {
            wyswietlMenu("KONTO " + gracz.getLogin(), MENU_GRACZA);
            opcja = wczytajLiczbe("Wybierz opcję:", 0, MENU_GRACZA.length - 1);
            switch (opcja) {
                case 1:
                    pokazKarte(gracz);
                    break;
                case 2:
                    wypiszListe("Twój garaż", gracz.getGaraz());
                    break;
                case 3:
                    kupno(gracz);
                    break;
                case 4:
                    sprzedaz(gracz);
                    break;
                case 5:
                    tuning(gracz);
                    break;
                case 6:
                    zmianaHasla(gracz);
                    break;
                default:
                    break;
            }
        } while (opcja != 0);
    }

    private void kupno(Gracz gracz) {
        Samochod[] oferta = serwer.getSalon();
        System.out.println("\n--- SALON SAMOCHODÓW (Twoje kredyty: " + gracz.getKredyty() + " kr) ---");
        for (int i = 0; i < oferta.length; i++) {
            System.out.print((i + 1) + ". ");
            pokazKarte(oferta[i]);
        }
        int numer = wczytajLiczbe("Który samochód kupujesz? (0 – anuluj):", 0, oferta.length);
        if (numer == 0) {
            return;
        }
        try {
            Samochod nowy = oferta[numer - 1].kopia();
            gracz.kupSamochod(nowy);
            System.out.println("Gratulacje! " + nowy.getNazwa() + " stoi w Twoim garażu. Pozostało: "
                    + gracz.getKredyty() + " kr.");
        } catch (NiepoprawneDaneException e) {
            System.out.println("Zakup nieudany: " + e.getMessage());
        }
    }

    private void sprzedaz(Gracz gracz) {
        System.out.println("Przy sprzedaży odzyskujesz 60% ceny auta + 2000 kr za każdy poziom tuningu.");
        int indeks = wybierzIndeksSamochodu(gracz, "Które auto sprzedajesz?");
        if (indeks < 0) {
            return;
        }
        String nazwa = gracz.getGaraz().get(indeks).getNazwa();
        int kwota = gracz.sprzedajSamochod(indeks);
        System.out.println("Sprzedano " + nazwa + " za " + kwota + " kr. Stan konta: " + gracz.getKredyty() + " kr.");
    }

    private void tuning(Gracz gracz) {
        System.out.println("Koszt kolejnego poziomu tuningu = (obecny poziom + 1) × 4000 kr.");
        int indeks = wybierzIndeksSamochodu(gracz, "Które auto tuningujesz?");
        if (indeks < 0) {
            return;
        }
        try {
            Samochod auto = gracz.tuningujSamochod(indeks);
            System.out.println("Tuning udany! " + auto);
            System.out.println("Pozostałe kredyty: " + gracz.getKredyty() + " kr.");
        } catch (NiepoprawneDaneException e) {
            System.out.println("Tuning nieudany: " + e.getMessage());
        }
    }

    private static void zmianaHasla(Gracz gracz) {
        String stare = wczytajTekst("Obecne hasło:");
        String nowe = wczytajTekst("Nowe hasło:");
        try {
            gracz.zmienHaslo(stare, nowe);
            System.out.println("Hasło zostało zmienione.");
        } catch (NiepoprawneDaneException e) {
            System.out.println("Nie zmieniono hasła: " + e.getMessage());
        }
    }

    // ================= admin =================

    private void menuAdmina(Administrator admin) {
        int opcja;
        do {
            wyswietlMenu("PANEL GM – " + serwer.getNazwa(), MENU_ADMINA);
            opcja = wczytajLiczbe("Wybierz opcję:", 0, MENU_ADMINA.length - 1);
            if (opcja == 1) {
                wypiszListe("Wszystkie konta", serwer.getUzytkownicy());
            } else if (opcja == 2) {
                zmienBlokade(admin);
            }
        } while (opcja != 0);
    }

    private void zmienBlokade(Administrator admin) {
        String login = wczytajTekst("Login gracza:");
        Uzytkownik uzytkownik = serwer.znajdzUzytkownika(login);
        if (uzytkownik == null) {
            System.out.println("Nie znaleziono konta " + login + ".");
        } else if (!(uzytkownik instanceof Gracz)) {
            System.out.println("Nie można blokować kont administratorów.");
        } else {
            Gracz gracz = (Gracz) uzytkownik; // downcasting
            try {
                boolean zablokowany = admin.przelaczBlokade(gracz);
                System.out.println(zablokowany ? "Zablokowano gracza " + gracz.getLogin() + "."
                        : "Odblokowano gracza " + gracz.getLogin() + ".");
                System.out.println("Twoje konto: " + admin);
            } catch (NiepoprawneDaneException e) {
                System.out.println("Odmowa: " + e.getMessage());
            }
        }
    }

    @Override
    public String toString() {
        return "Terminal → " + serwer;
    }
}
