package fr.insee.kata.gildedrose;

/**
 * Interface de stratégie pour la mise à jour de la qualité d'un item.
 * Permet d'appliquer le principe Open/Closed (OCP) et le pattern Strategy.
 */
public interface UpdateStrategy {
    void update(Item item);
}
