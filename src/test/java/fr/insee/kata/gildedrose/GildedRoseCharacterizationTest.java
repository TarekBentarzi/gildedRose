package fr.insee.kata.gildedrose;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Characterization tests — photographie du comportement ACTUEL de updateQuality().
 *
 * REGLE D'OR:
 *   - Ces tests doivent rester VERTS pendant tout refactor.
 *   - Un test qui casse = regression = revenir en arriere immediatement.
 *   - Ces tests ne valident pas que le comportement est "correct", seulement qu'il n'a pas change.
 */
class GildedRoseCharacterizationTest {

    // -------------------------------------------------------------------------
    // ITEMS NORMAUX
    // Comportement: quality -1/jour, sellIn -1/jour.
    //               Apres expiration (sellIn < 0): quality degrade 2x plus vite.
    //               quality ne descend jamais sous 0.
    // -------------------------------------------------------------------------

    static Stream<Arguments> normalItemCases() {
        return Stream.of(
            //                   name          sellIn  quality  expectedSellIn  expectedQuality
            Arguments.of("normal item",          10,     20,         9,              19),  // degrade standard
            Arguments.of("normal item",           1,      5,         0,               4),  // sellIn atteint 0
            Arguments.of("normal item",           0,      5,        -1,               3),  // expire: degrade double
            Arguments.of("normal item",          -1,      5,        -2,               3),  // deja expire: double aussi
            Arguments.of("normal item",           5,      0,         4,               0),  // quality plancher a 0
            Arguments.of("normal item",           0,      0,        -1,               0),  // expire mais quality = 0
            Arguments.of("normal item",           0,      1,        -1,               0)   // expire, quality = 1 -> 0 en une etape
        );
    }

    @ParameterizedTest(name = "[item normal] sellIn={1} quality={2} => sellIn={3} quality={4}")
    @MethodSource("normalItemCases")
    void should_capture_normal_item_behavior(
            String name, int sellIn, int quality, int expectedSellIn, int expectedQuality) {
        GildedRose app = new GildedRose(new Item[]{new Item(name, sellIn, quality)});
        app.updateQuality();
        assertEquals(expectedSellIn,  app.items[0].getSellIn(),   "sellIn");
        assertEquals(expectedQuality, app.items[0].getQuality(),  "quality");
    }

    // -------------------------------------------------------------------------
    // AGED BRIE
    // Comportement: quality +1/jour, sellIn -1/jour.
    //               Apres expiration: quality +2 par jour.
    //               quality ne depasse jamais 50.
    // -------------------------------------------------------------------------

    static Stream<Arguments> agedBrieCases() {
        return Stream.of(
            Arguments.of("Aged Brie",   5,  10,  4,  11),  // augmentation standard
            Arguments.of("Aged Brie",   0,  10, -1,  12),  // expire: augmente deux fois
            Arguments.of("Aged Brie",  -1,  10, -2,  12),  // deja expire: toujours double
            Arguments.of("Aged Brie",   5,  49,  4,  50),  // qualite approche le plafond
            Arguments.of("Aged Brie",   5,  50,  4,  50),  // qualite deja au max
            Arguments.of("Aged Brie",   0,  49, -1,  50),  // expire, plafonne a 50 (pas 51)
            Arguments.of("Aged Brie",   0,  48, -1,  50)   // expire, +2 exact jusqu'a 50
        );
    }

    @ParameterizedTest(name = "[Aged Brie] sellIn={1} quality={2} => sellIn={3} quality={4}")
    @MethodSource("agedBrieCases")
    void should_capture_aged_brie_behavior(
            String name, int sellIn, int quality, int expectedSellIn, int expectedQuality) {
        GildedRose app = new GildedRose(new Item[]{new Item(name, sellIn, quality)});
        app.updateQuality();
        assertEquals(expectedSellIn,  app.items[0].getSellIn(),   "sellIn");
        assertEquals(expectedQuality, app.items[0].getQuality(),  "quality");
    }

    // -------------------------------------------------------------------------
    // SULFURAS
    // Comportement: ne change jamais (ni quality, ni sellIn).
    // -------------------------------------------------------------------------

    static Stream<Arguments> sulfurasCases() {
        return Stream.of(
            Arguments.of("Sulfuras, Hand of Ragnaros",  0, 80,  0, 80),
            Arguments.of("Sulfuras, Hand of Ragnaros", -1, 80, -1, 80)
        );
    }

    @ParameterizedTest(name = "[Sulfuras] sellIn={1} quality={2} => inchange")
    @MethodSource("sulfurasCases")
    void should_capture_sulfuras_never_changes(
            String name, int sellIn, int quality, int expectedSellIn, int expectedQuality) {
        GildedRose app = new GildedRose(new Item[]{new Item(name, sellIn, quality)});
        app.updateQuality();
        assertEquals(expectedSellIn,  app.items[0].getSellIn(),   "sellIn");
        assertEquals(expectedQuality, app.items[0].getQuality(),  "quality");
    }

    // -------------------------------------------------------------------------
    // BACKSTAGE PASSES
    // Comportement:
    //   sellIn > 10 : quality +1
    //   sellIn <= 10 : quality +2
    //   sellIn <= 5  : quality +3
    //   sellIn <= 0 apres decrement (= 0 avant) : quality = 0
    //   quality ne depasse jamais 50.
    // -------------------------------------------------------------------------

    static Stream<Arguments> backstageCases() {
        return Stream.of(
            // loin du concert: +1
            Arguments.of("Backstage passes to a TAFKAL80ETC concert", 15, 20, 14, 21),
            Arguments.of("Backstage passes to a TAFKAL80ETC concert", 11, 20, 10, 21),
            // 10 jours ou moins: +2
            Arguments.of("Backstage passes to a TAFKAL80ETC concert", 10, 20,  9, 22),
            Arguments.of("Backstage passes to a TAFKAL80ETC concert",  6, 20,  5, 22),
            // 5 jours ou moins: +3
            Arguments.of("Backstage passes to a TAFKAL80ETC concert",  5, 20,  4, 23),
            Arguments.of("Backstage passes to a TAFKAL80ETC concert",  1, 20,  0, 23),
            // apres le concert: quality tombe a 0
            Arguments.of("Backstage passes to a TAFKAL80ETC concert",  0, 20, -1,  0),
            Arguments.of("Backstage passes to a TAFKAL80ETC concert", -1, 20, -2,  0),
            // plafond quality a 50
            Arguments.of("Backstage passes to a TAFKAL80ETC concert", 15, 50, 14, 50),  // deja au max
            Arguments.of("Backstage passes to a TAFKAL80ETC concert", 10, 49,  9, 50),  // +1 suffit pour plafonner
            Arguments.of("Backstage passes to a TAFKAL80ETC concert",  5, 49,  4, 50),  // premier +1 plafonne
            Arguments.of("Backstage passes to a TAFKAL80ETC concert",  5, 48,  4, 50)   // +1+1 plafonne, 3e ignore
        );
    }

    @ParameterizedTest(name = "[Backstage] sellIn={1} quality={2} => sellIn={3} quality={4}")
    @MethodSource("backstageCases")
    void should_capture_backstage_pass_behavior(
            String name, int sellIn, int quality, int expectedSellIn, int expectedQuality) {
        GildedRose app = new GildedRose(new Item[]{new Item(name, sellIn, quality)});
        app.updateQuality();
        assertEquals(expectedSellIn,  app.items[0].getSellIn(),   "sellIn");
        assertEquals(expectedQuality, app.items[0].getQuality(),  "quality");
    }
}

