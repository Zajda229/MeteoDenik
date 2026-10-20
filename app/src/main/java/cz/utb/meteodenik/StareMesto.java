package cz.utb.meteodenik;

public class StareMesto {
    private String nazev;
    private Double teplota;

    public StareMesto(String nazev, Double teplota) {
        this.nazev = nazev;
        this.teplota = teplota;
    }

    public String getNazev() { return nazev; }
    public void setNazev(String nazev) { this.nazev = nazev; }

    public Double getTeplota() { return teplota; }

    public String popis() {
        if (nazev != null && teplota != null) {
            return nazev + ": " + teplota;
        }
        return "neznámé";
    }
}
