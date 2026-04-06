package fr.insee.kata.gildedrose;

/**
 * Stratégie pour les items "Backstage passes".
 */
public class BackstagePassUpdateStrategy implements UpdateStrategy {
    @Override
    public void update(Item item) {
        if (item.quality < 50) {
            item.quality++;
            if (item.sellIn < 11 && item.quality < 50) {
                item.quality++;
            }
            if (item.sellIn < 6 && item.quality < 50) {
                item.quality++;
            }
        }
        item.sellIn--;
        if (item.sellIn < 0) {
            item.quality = 0;
        }
    }
}
