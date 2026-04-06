package fr.insee.kata.gildedrose;

/**
 * Stratégie pour les items "normaux".
 */
public class NormalItemUpdateStrategy implements UpdateStrategy {
    @Override
    public void update(Item item) {
        if (item.quality > 0) {
            item.quality--;
        }
        item.sellIn--;
        if (item.sellIn < 0 && item.quality > 0) {
            item.quality--;
        }
    }
}
