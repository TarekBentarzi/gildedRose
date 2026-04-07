package fr.insee.kata.gildedrose;

/**
 * Interface de stratégie pour la mise à jour de la qualité d'un item.
 *
 * Couche DOMAINE (module 5) : abstraction métier pour la gestion des règles d'évolution des items.
 * Permet d'appliquer le principe Open/Closed (OCP) et le pattern Strategy.
 */
public interface UpdateStrategy {
    void update(Item item);
}
