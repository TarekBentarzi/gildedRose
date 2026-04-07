package fr.insee.kata.gildedrose;


import java.util.HashMap;
import java.util.Map;

/**
 * Couche APPLICATION : point d'entrée métier de l'application Gilded Rose.
 * 
 * Refactoring SOLID & Design Patterns :
 * - SRP : chaque stratégie gère un type d'item
 * - OCP : ajout facile de nouveaux types
 * - Strategy : délégation de la logique de mise à jour
 *
 * Séparation des responsabilités (module 5) :
 * - Domaine : UpdateStrategy, Item, stratégies concrètes
 * - Application : GildedRose (orchestration métier)
 * - Infrastructure : Main, tests, I/O
 */
public class GildedRose {

    Item[] items;
    private final Map<String, UpdateStrategy> strategies = new HashMap<>();
    private final UpdateStrategy defaultStrategy = new NormalItemUpdateStrategy();

    public GildedRose(Item[] items) {
        this.items = items;
        // Enregistrement des stratégies pour chaque type d'item
        strategies.put("Aged Brie", new AgedBrieUpdateStrategy());
        strategies.put("Backstage passes to a TAFKAL80ETC concert", new BackstagePassUpdateStrategy());
        strategies.put("Sulfuras, Hand of Ragnaros", new SulfurasUpdateStrategy());
    }

    /**
     * Pour chaque item, on délègue la mise à jour à la stratégie appropriée.
     * Cela applique le pattern Strategy et le principe OCP.
     *
     * (module 6) : refactoring possible ici pour améliorer la lisibilité ou la robustesse.
     */
    public void updateQuality() {
        for (Item item : items) {
            getStrategy(item).update(item);
        }
    }

    /**
     * Sélectionne la stratégie selon le nom de l'item.
     * Si aucune stratégie spécifique, utilise la stratégie par défaut.
     */
    private UpdateStrategy getStrategy(Item item) {
        return strategies.getOrDefault(item.name, defaultStrategy);
    }
}