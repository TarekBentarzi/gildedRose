package fr.insee.kata.gildedrose;

class GildedRose {
    private static final String AGED_BRIE = "Aged Brie";
    private static final String BACKSTAGE = "Backstage passes to a TAFKAL80ETC concert";
    private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";
    private static final int MAX_QUALITY = 50;
    private static final int MIN_QUALITY = 0;

    Item[] items;

    public GildedRose(Item[] items) {
        this.items = items;
    }

    public void updateQuality() {
        for (Item item : items) {
            updateItemQualityBeforeSellDate(item);
            decreaseSellIn(item);
            updateItemQualityAfterSellDate(item);
        }
    }

    private void updateItemQualityBeforeSellDate(Item item) {
        if (isAgedBrie(item) || isBackstage(item)) {
            increaseQuality(item);
            
            if (isBackstage(item)) {
                if (item.getSellIn() < 11) {
                    increaseQuality(item);
                }
                if (item.getSellIn() < 6) {
                    increaseQuality(item);
                }
            }
        } else {
            decreaseQuality(item);
        }
    }

    private void decreaseSellIn(Item item) {
        if (!isSulfuras(item)) {
            item.decreaseSellIn();
        }
    }

    private void updateItemQualityAfterSellDate(Item item) {
        if (item.getSellIn() < 0) {
            if (isAgedBrie(item)) {
                increaseQuality(item);
            } else if (isBackstage(item)) {
                item.setQualityToZero();
            } else {
                decreaseQuality(item);
            }
        }
    }

    private void increaseQuality(Item item) {
        if (item.getQuality() < MAX_QUALITY) {
            item.adjustQuality(1, MIN_QUALITY, MAX_QUALITY);
        }
    }

    private void decreaseQuality(Item item) {
        if (item.getQuality() > MIN_QUALITY && !isSulfuras(item)) {
            item.adjustQuality(-1, MIN_QUALITY, MAX_QUALITY);
        }
    }

    private boolean isAgedBrie(Item item) {
        return AGED_BRIE.equals(item.name);
    }

    private boolean isBackstage(Item item) {
        return BACKSTAGE.equals(item.name);
    }

    private boolean isSulfuras(Item item) {
        return SULFURAS.equals(item.name);
    }
}