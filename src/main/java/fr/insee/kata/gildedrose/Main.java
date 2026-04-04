package fr.insee.kata.gildedrose;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
        // Affiche le résultat de foo()
        Item[] items = new Item[] { new Item("foo", 0, 0) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        System.out.println(app.items[0]);
    }
}