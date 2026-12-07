
public enum Naped {
    FR("silnik z przodu, napęd na tył"),
    FF("silnik z przodu, napęd na przód"),
    MR("silnik centralny, napęd na tył"),
    AWD("napęd na cztery koła");

    private final String opis;

    Naped(String opis) {
        this.opis = opis;
    }

    public String getOpis() {
        return opis;
    }
}
