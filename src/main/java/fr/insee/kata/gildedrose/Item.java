package fr.insee.kata.gildedrose;

public class Item {

    public final String name;  // Immuable - ne change jamais
    private int sellIn;
    private int quality;

    public Item(String name, int sellIn, int quality) {
        this.name = name;
        this.sellIn = sellIn;
        this.quality = quality;
    }

    // Getters publics (lecture seule depuis l'exterieur)
    public int getSellIn() {
        return sellIn;
    }

    public int getQuality() {
        return quality;
    }

    // Methodes controlees pour GildedRose (package-private)
    void adjustQuality(int delta, int min, int max) {
        quality = Math.max(min, Math.min(max, quality + delta));
    }

    void setQualityToZero() {
        quality = 0;
    }

    void decreaseSellIn() {
        sellIn--;
    }

    @Override
    public String toString() {
        return this.name + ", " + this.sellIn + ", " + this.quality;
    }
}
