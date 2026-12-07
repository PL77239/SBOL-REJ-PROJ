import java.util.Comparator;

public class KomparatorMocy implements Comparator<Samochod> {

    @Override
    public int compare(Samochod a, Samochod b) {
        int wynik = Integer.compare(b.obliczMoc(), a.obliczMoc());
        if (wynik == 0) {
            wynik = a.getNazwa().compareTo(b.getNazwa());
        }
        return wynik;
    }
}
