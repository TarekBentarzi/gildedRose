package fr.insee.kata.gildedrose;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests d'invariants — verifie que les regles metier sont toujours respectees,
 * meme apres de nombreuses iterations.
 *
 * OBJECTIF:
 *   - Prouver que quality reste dans [0, 50] (sauf Sulfuras = 80)
 *   - Prouver que l'encapsulation empeche les violations d'invariants
 *   - Detecter les bugs d'accumulation (ex: arrondis, collisions)
 */
class ItemInvariantsTest {

    @ParameterizedTest(name = "{0} apres {3} jours: quality ne descend jamais sous 0")
    @CsvSource({
        "normal item, 10, 5, 100",      // degrade sur 100 jours
        "normal item, 0, 1, 50",        // expire avec quality=1
        "normal item, -10, 20, 100",    // deja expire depuis longtemps
        "Aged Brie, 10, 48, 100"        // augmente mais plafonne
    })
    void quality_never_goes_below_zero(String name, int sellIn, int quality, int days) {
        Item item = new Item(name, sellIn, quality);
        GildedRose app = new GildedRose(new Item[]{item});

        for (int i = 0; i < days; i++) {
            app.updateQuality();
            assertTrue(item.getQuality() >= 0, 
                "Quality ne doit pas etre negatif au jour " + i + " (was " + item.getQuality() + ")");
        }
    }

    @ParameterizedTest(name = "{0} apres {3} jours: quality ne depasse jamais 50")
    @CsvSource({
        "Aged Brie, 10, 10, 100",                                   // augmente mais plafonne
        "Backstage passes to a TAFKAL80ETC concert, 15, 10, 10",   // augmente rapidement
        "Aged Brie, 0, 0, 100",                                     // expire, augmente x2 mais plafonne
        "Backstage passes to a TAFKAL80ETC concert, 5, 10, 4"      // +3/jour mais plafonne
    })
    void quality_never_exceeds_50_for_normal_items(String name, int sellIn, int quality, int days) {
        Item item = new Item(name, sellIn, quality);
        GildedRose app = new GildedRose(new Item[]{item});

        for (int i = 0; i < days; i++) {
            app.updateQuality();
            assertTrue(item.getQuality() <= 50, 
                "Quality ne doit pas depasser 50 au jour " + i + " (was " + item.getQuality() + ")");
        }
    }

    @Test
    void sulfuras_quality_remains_80_forever() {
        Item sulfuras = new Item("Sulfuras, Hand of Ragnaros", 0, 80);
        GildedRose app = new GildedRose(new Item[]{sulfuras});

        for (int i = 0; i < 100; i++) {
            app.updateQuality();
            assertEquals(80, sulfuras.getQuality(), 
                "Sulfuras quality doit rester 80 au jour " + i);
        }
    }

    @Test
    void sulfuras_sellIn_never_changes() {
        Item sulfuras = new Item("Sulfuras, Hand of Ragnaros", 5, 80);
        GildedRose app = new GildedRose(new Item[]{sulfuras});

        for (int i = 0; i < 100; i++) {
            app.updateQuality();
            assertEquals(5, sulfuras.getSellIn(), 
                "Sulfuras sellIn ne doit jamais changer au jour " + i);
        }
    }

    @Test
    void aged_brie_quality_increases_but_caps_at_50() {
        Item brie = new Item("Aged Brie", 10, 45);
        GildedRose app = new GildedRose(new Item[]{brie});

        // Jour 0-5: augmente de +1/jour
        for (int i = 0; i < 5; i++) {
            app.updateQuality();
        }
        assertEquals(50, brie.getQuality(), "Quality devrait atteindre 50");

        // Jour 5-100: reste a 50 sans depasser
        for (int i = 0; i < 95; i++) {
            app.updateQuality();
            assertEquals(50, brie.getQuality(), 
                "Quality devrait rester plafonnee a 50 au jour " + (i + 5));
        }
    }

    @Test
    void backstage_quality_drops_to_zero_after_concert() {
        Item backstage = new Item("Backstage passes to a TAFKAL80ETC concert", 5, 20);
        GildedRose app = new GildedRose(new Item[]{backstage});

        // Avant concert: augmente
        for (int i = 0; i < 5; i++) {
            app.updateQuality();
            assertTrue(backstage.getQuality() > 0, 
                "Quality devrait augmenter avant concert");
        }

        // Jour du concert: sellIn passe a -1
        app.updateQuality();
        assertEquals(0, backstage.getQuality(), 
            "Quality devrait tomber a 0 apres concert");

        // Apres concert: reste a 0
        for (int i = 0; i < 10; i++) {
            app.updateQuality();
            assertEquals(0, backstage.getQuality(), 
                "Quality devrait rester a 0 apres concert");
        }
    }

    @ParameterizedTest(name = "{0}: quality bounds respectees sur longue duree")
    @CsvSource({
        "normal item, 50, 50, 200",
        "Aged Brie, -50, 0, 200",
        "Backstage passes to a TAFKAL80ETC concert, 20, 0, 100"
    })
    void quality_bounds_respected_over_extended_period(String name, int sellIn, int quality, int days) {
        Item item = new Item(name, sellIn, quality);
        GildedRose app = new GildedRose(new Item[]{item});

        for (int i = 0; i < days; i++) {
            app.updateQuality();
            int q = item.getQuality();
            assertTrue(q >= 0 && q <= 50, 
                "Quality doit rester dans [0, 50] au jour " + i + " (was " + q + ")");
        }
    }
}
