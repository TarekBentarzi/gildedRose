package fr.insee.kata.gildedrose;

/**
 * Stratégie pour les items "Aged Brie".
 *
 * Couche DOMAINE (module 5) : logique métier spécifique à "Aged Brie".
 * Refactoring module 6 : clarification des conditions et commentaires pédagogiques.
 */
public class AgedBrieUpdateStrategy implements UpdateStrategy {
    @Override
    public void update(Item item) {
        // Règle 1 : la qualité augmente si < 50
        if (item.quality < 50) {
            item.quality++;
        }
        // Règle 2 : décrément du nombre de jours restants
        item.sellIn--;
        // Règle 3 : après expiration, la qualité augmente encore (max 50)
        if (item.sellIn < 0 && item.quality < 50) {
            item.quality++;
        }
    }
}
