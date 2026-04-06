package fr.insee.kata.gildedrose;

/**
 * Stratégie pour les items "Sulfuras" (ne change jamais).
 */
public class SulfurasUpdateStrategy implements UpdateStrategy {
    @Override
    public void update(Item item) {
        // Sulfuras ne change jamais de qualité ni de sellIn
    }
}
