package fr.insee.kata.gildedrose;

/**
 * Représente un item du stock Gilded Rose.
 *
 * Couche DOMAINE (module 5) : entité métier.
 */
public class Item {

    public String name;
    public int sellIn;
    public int quality;

    public Item(String name, int sellIn, int quality) {
        this.name = name;
        this.sellIn = sellIn;
        this.quality = quality;
    }

    @Override
    public String toString() {
        return this.name + ", " + this.sellIn + ", " + this.quality;
    }

    public Integer getSellIn() {
        return this.sellIn;
    }

    public Integer getQuality() {
        return this.quality;
    }
}
