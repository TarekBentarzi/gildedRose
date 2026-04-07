package fr.insee.kata.gildedrose;

/**
 * Stratégie pour les items "Backstage passes".
 *
 * Refactoring module 6 :
 * - Extraction de méthodes pour clarifier chaque règle métier.
 * - Ajout de commentaires pédagogiques.
 */
public class BackstagePassUpdateStrategy implements UpdateStrategy {

    @Override
    public void update(Item item) {
        // Règle 1 : augmenter la qualité selon la date du concert
        increaseQuality(item);
        // Règle 2 : décrémenter le nombre de jours restants
        item.sellIn--;
        // Règle 3 : après le concert, la qualité tombe à 0
        if (isConcertPassed(item)) {
            item.quality = 0;
        }
    }

    /**
     * Augmente la qualité selon la proximité du concert.
     * - +1 si >10 jours
     * - +2 si 10 >= jours > 5
     * - +3 si 5 >= jours >= 0
     * La qualité ne dépasse jamais 50.
     */
    private void increaseQuality(Item item) {
        if (item.quality < 50) {
            item.quality++;
            if (item.sellIn < 11 && item.quality < 50) {
                item.quality++;
            }
            if (item.sellIn < 6 && item.quality < 50) {
                item.quality++;
            }
        }
    }

    /**
     * Retourne vrai si le concert est passé (sellIn < 0 après décrément).
     */
    private boolean isConcertPassed(Item item) {
        return item.sellIn < 0;
    }
}
