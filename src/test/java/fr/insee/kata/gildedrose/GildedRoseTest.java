package fr.insee.kata.gildedrose;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GildedRoseTest {

    @Test
    void normalItem_shouldDegradeQualityByOne_whenBeforeSellDate() {
        Item[] items = new Item[] { new Item("Normal Item", 10, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(9, app.items[0].getSellIn());
        assertEquals(19, app.items[0].getQuality());
    }

    @Test
    void normalItem_shouldDegradeTwiceAsFast_whenAfterSellDate() {
        Item[] items = new Item[] { new Item("Normal Item", 0, 10) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(-1, app.items[0].getSellIn());
        assertEquals(8, app.items[0].getQuality());
    }

    @Test
    void agedBrie_shouldIncreaseQuality_asItAges() {
        Item[] items = new Item[] { new Item("Aged Brie", 5, 10) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(4, app.items[0].getSellIn());
        assertEquals(11, app.items[0].getQuality());
    }

    @Test
    void sulfuras_shouldNeverChange() {
        Item[] items = new Item[] { new Item("Sulfuras, Hand of Ragnaros", 0, 80) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(0, app.items[0].getSellIn());
        assertEquals(80, app.items[0].getQuality());
    }

    @Test
    void backstagePass_shouldIncreaseByThree_whenFiveDaysOrLess() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 5, 10) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(4, app.items[0].getSellIn());
        assertEquals(13, app.items[0].getQuality());
    }

    @Test
    void backstagePass_shouldDropToZero_afterConcert() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 0, 50) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(-1, app.items[0].getSellIn());
        assertEquals(0, app.items[0].getQuality());
    }

    @Test
    void quality_shouldNeverExceedFifty() {
        Item[] items = new Item[] { new Item("Aged Brie", 5, 50) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(4, app.items[0].getSellIn());
        assertEquals(50, app.items[0].getQuality());
    }

    @Test
    void quality_shouldNeverBeNegative() {
        Item[] items = new Item[] { new Item("Normal Item", 5, 0) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(4, app.items[0].getSellIn());
        assertEquals(0, app.items[0].getQuality());
    }

    // EDGE CASES - Frontières critiques

    @Test
    void normalItem_expiredWithQuality1_shouldDropToZeroNotNegative() {
        Item[] items = new Item[] { new Item("Normal Item", 0, 1) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(-1, app.items[0].getSellIn());
        assertEquals(0, app.items[0].getQuality());
    }

    @Test
    void normalItem_expiredWithQuality0_shouldStayAtZero() {
        Item[] items = new Item[] { new Item("Normal Item", 0, 0) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(-1, app.items[0].getSellIn());
        assertEquals(0, app.items[0].getQuality());
    }

    @Test
    void agedBrie_expiredWithQuality48_shouldReachExactly50() {
        Item[] items = new Item[] { new Item("Aged Brie", 0, 48) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(-1, app.items[0].getSellIn());
        assertEquals(50, app.items[0].getQuality());
    }

    @Test
    void agedBrie_expiredWithQuality49_shouldCapAt50Not51() {
        Item[] items = new Item[] { new Item("Aged Brie", 0, 49) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(-1, app.items[0].getSellIn());
        assertEquals(50, app.items[0].getQuality());
    }

    @Test
    void backstagePass_elevenDaysLeft_shouldIncreaseByOne() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 11, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(10, app.items[0].getSellIn());
        assertEquals(21, app.items[0].getQuality());
    }

    @Test
    void backstagePass_tenDaysLeft_shouldIncreaseByTwo() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 10, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(9, app.items[0].getSellIn());
        assertEquals(22, app.items[0].getQuality());
    }

    @Test
    void backstagePass_sixDaysLeft_shouldIncreaseByTwo() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 6, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(5, app.items[0].getSellIn());
        assertEquals(22, app.items[0].getQuality());
    }

    @Test
    void backstagePass_fiveDaysWithQuality49_shouldCapAt50() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 5, 49) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(4, app.items[0].getSellIn());
        assertEquals(50, app.items[0].getQuality());
    }

    @Test
    void backstagePass_fiveDaysWithQuality48_shouldCapAt50Not51() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 5, 48) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(4, app.items[0].getSellIn());
        assertEquals(50, app.items[0].getQuality());
    }

    @Test
    void backstagePass_oneDayLeftWithQuality20_shouldReach23() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", 1, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(0, app.items[0].getSellIn());
        assertEquals(23, app.items[0].getQuality());
    }

    @Test
    void backstagePass_alreadyExpiredNegative_shouldStayAtZero() {
        Item[] items = new Item[] { new Item("Backstage passes to a TAFKAL80ETC concert", -1, 20) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(-2, app.items[0].getSellIn());
        assertEquals(0, app.items[0].getQuality());
    }

    @Test
    void sulfuras_negativeSellin_shouldRemainUnchanged() {
        Item[] items = new Item[] { new Item("Sulfuras, Hand of Ragnaros", -1, 80) };
        GildedRose app = new GildedRose(items);
        app.updateQuality();
        
        assertEquals(-1, app.items[0].getSellIn());
        assertEquals(80, app.items[0].getQuality());
    }

}

