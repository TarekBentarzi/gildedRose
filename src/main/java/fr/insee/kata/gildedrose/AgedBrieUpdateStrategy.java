package fr.insee.kata.gildedrose;

/**
 * Stratégie pour les items "Aged Brie".
 */
public class AgedBrieUpdateStrategy implements UpdateStrategy {
    @Override
    public void update(Item item) {
        if (item.quality < 50) {
            item.quality++;
        }
        item.sellIn--;
        if (item.sellIn < 0 && item.quality < 50) {
            item.quality++;
        }
    }
}
