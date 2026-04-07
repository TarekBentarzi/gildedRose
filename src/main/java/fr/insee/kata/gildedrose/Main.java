package fr.insee.kata.gildedrose;

/**
 * Couche INFRASTRUCTURE (module 5) : point d'entrée technique, I/O, UI.
 * Ne contient aucune logique métier, seulement l'orchestration de l'application.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
        // Exemple d'utilisation de l'application
        Item[] items = new Item[] { new Item("foo", 0, 0) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        System.out.println(app.items[0]);
    }
}