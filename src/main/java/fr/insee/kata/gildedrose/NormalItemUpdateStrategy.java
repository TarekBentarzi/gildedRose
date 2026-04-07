package fr.insee.kata.gildedrose;

/**
 * Stratégie pour les items "normaux".
 *
 * Couche DOMAINE (module 5) : logique métier des items standards.
 * Refactoring module 6 : clarification des conditions et commentaires pédagogiques.
 */
public class NormalItemUpdateStrategy implements UpdateStrategy {
    @Override
    public void update(Item item) {
        // Règle 1 : la qualité baisse de 1 si > 0
        if (item.quality > 0) {
            item.quality--;
        }
        // Règle 2 : décrément du nombre de jours restants
        item.sellIn--;
        // Règle 3 : après expiration, la qualité baisse encore (max 2 par jour, jamais < 0)
        if (item.sellIn < 0 && item.quality > 0) {
            item.quality--;
        }
    }
}
