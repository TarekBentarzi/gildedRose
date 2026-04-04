package fr.insee.kata.gildedrose;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GildedRoseTest {

    @Test
    void normalItem_degradeQualityAndSellIn() {
        Item[] items = new Item[] { new Item("normal item", 10, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        assertEquals(9, app.items[0].getSellIn());
        assertEquals(19, app.items[0].getQuality());
    }

    @Test
    void qualityNeverNegative() {
        Item[] items = new Item[] { new Item("normal item", 5, 0) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        assertEquals(0, app.items[0].getQuality());
    }

    @Test
    void agedBrie_increasesQuality() {
        Item[] items = new Item[] { new Item("Aged Brie", 2, 0) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        assertEquals(1, app.items[0].getQuality());
    }

    @Test
    void qualityNeverMoreThan50() {
        Item[] items = new Item[] { new Item("Aged Brie", 2, 50) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        assertEquals(50, app.items[0].getQuality());
    }

    @Test
    void sulfuras_neverChanges() {
        Item[] items = new Item[] { new Item("Sulfuras, Hand of Ragnaros", 0, 80) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        assertEquals(0, app.items[0].getSellIn());
        assertEquals(80, app.items[0].getQuality());
    }

    @Test
    void backstagePasses_increaseQuality() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 15, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        assertEquals(21, app.items[0].getQuality());
    }

    @Test
    void backstagePasses_qualityDropsToZeroAfterConcert() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 0, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        assertEquals(0, app.items[0].getQuality());
    }

    // --- EDGE CASES inspirés du characterization test ---

    // /**
    //  * Normal item : dégradation double après expiration (sellIn <= 0)
    //  */
    // @Test
    // void normalItem_degradeDoubleAfterExpiration() {
    //     Item[] items = new Item[] { new Item("normal item", 0, 5) };
    //     GildedRose app = new GildedRose(items);
    //     app.updateQuality();
    //     assertEquals(-1, app.items[0].getSellIn());
    //     assertEquals(3, app.items[0].getQuality());
    // }

    // /**
    //  * Normal item : quality ne descend jamais sous 0 même après expiration
    //  */
    // @Test
    // void normalItem_qualityNeverBelowZeroAfterExpiration() {
    //     Item[] items = new Item[] { new Item("normal item", 0, 0) };
    //     GildedRose app = new GildedRose(items);
    //     app.updateQuality();
    //     assertEquals(-1, app.items[0].getSellIn());
    //     assertEquals(0, app.items[0].getQuality());
    // }

    // /**
    //  * Aged Brie : augmentation double après expiration (sellIn <= 0)
    //  */
    // @Test
    // void agedBrie_increasesDoubleAfterExpiration() {
    //     Item[] items = new Item[] { new Item("Aged Brie", 0, 10) };
    //     GildedRose app = new GildedRose(items);
    //     app.updateQuality();
    //     assertEquals(-1, app.items[0].getSellIn());
    //     assertEquals(12, app.items[0].getQuality());
    // }

    // /**
    //  * Aged Brie : quality plafonnée à 50 même après augmentation double
    //  */
    // @Test
    // void agedBrie_qualityNeverAboveFiftyAfterExpiration() {
    //     Item[] items = new Item[] { new Item("Aged Brie", 0, 49) };
    //     GildedRose app = new GildedRose(items);
    //     app.updateQuality();
    //     assertEquals(-1, app.items[0].getSellIn());
    //     assertEquals(50, app.items[0].getQuality());
    // }

    // /**
    //  * Sulfuras : sellIn négatif, quality et sellIn inaltérables
    //  */
    // @Test
    // void sulfuras_withNegativeSellIn_neverChanges() {
    //     Item[] items = new Item[] { new Item("Sulfuras, Hand of Ragnaros", -1, 80) };
    //     GildedRose app = new GildedRose(items);
    //     app.updateQuality();
    //     assertEquals(-1, app.items[0].getSellIn());
    //     assertEquals(80, app.items[0].getQuality());
    // }

    // /**
    //  * Backstage passes : quality +2 quand il reste 10 jours ou moins
    //  */
    // @Test
    // void backstagePasses_increaseBy2When10DaysOrLess() {
    //     Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 10, 20) };
    //     GildedRose app = new GildedRose(items);
    //     app.updateQuality();
    //     assertEquals(22, app.items[0].getQuality());
    // }

    // /**
    //  * Backstage passes : quality +3 quand il reste 5 jours ou moins
    //  */
    // @Test
    // void backstagePasses_increaseBy3When5DaysOrLess() {
    //     Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 5, 20) };
    //     GildedRose app = new GildedRose(items);
    //     app.updateQuality();
    //     assertEquals(23, app.items[0].getQuality());
    // }

    // /**
    //  * Backstage passes : quality plafonnée à 50 même avec bonus
    //  */
    // @Test
    // void backstagePasses_qualityNeverAboveFifty() {
    //     Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 5, 49) };
    //     GildedRose app = new GildedRose(items);
    //     app.updateQuality();
    //     assertEquals(50, app.items[0].getQuality());
    // }

}
