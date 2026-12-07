import java.util.Comparator;

public class KomparatorMocyGarazu implements Comparator<Gracz> {

    @Override
    public int compare(Gracz a, Gracz b) {
        int wynik = Integer.compare(b.lacznaMoc(), a.lacznaMoc());
        if (wynik == 0) {
            wynik = a.compareTo(b);
        }
        return wynik;
    }
}
