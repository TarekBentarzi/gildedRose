package fr.insee.kata.gildedrose;

/**
 * Stratégie pour les items "Sulfuras" (ne change jamais).
 *
 * Couche DOMAINE (module 5) : logique métier spécifique à Sulfuras.
 * Refactoring module 6 : commentaire pédagogique.
 */
public class SulfurasUpdateStrategy implements UpdateStrategy {
    @Override
    public void update(Item item) {
        // Sulfuras ne change jamais de qualité ni de sellIn (règle métier immuable)
    }
}
