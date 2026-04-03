# Sujet 5 - Encapsulation et invariants metier

## 1. CONCEPT: Attributs publics vs Encapsulation

| Approche | Description | Risques |
|---|---|---|
| **Attributs publics** | Ecriture directe `item.quality = -100` autorisee | Invariants non garantis, bugs silencieux |
| **Encapsulation** | Acces controles via methodes | Contraintes metier respectees partout |

**Principe:** Les invariants metier (quality entre 0-50) doivent etre garantis par le modele, pas seulement par le code appelant.

---

## 2. SUJET (exercice dev)

Refactorer `Item` et/ou logique associee pour:
- Interdire les ecritures directes dangereuses sur `quality` et `sellIn`
- Centraliser les invariants (quality 0-50, sauf Sulfuras=80)
- Preserver le contrat public necessaire au kata
- Prouver via tests que les invariants sont respectes meme apres plusieurs jours

---

## 3. MAUVAIS PROMPT (sans contraintes)

```
Ajoute des getters/setters a Item.
```

**Resultat attendu:**
```java
public class Item {
    private String name;
    private int sellIn;
    private int quality;

    public int getQuality() { return quality; }
    public void setQuality(int quality) { this.quality = quality; } // ❌ DANGER
}
```

**Pourquoi ca rate:**
- `setQuality(-100)` ou `setQuality(999)` sont possibles
- Aucune validation des bornes 0-50
- Fausse encapsulation (attributs prives mais comportement public non controle)

---

## 4. PROMPT PRECIS (avec invariants)

### Etape 1 - Specification des invariants:
```
Voici Item.java [coller code ACTUEL avec attributs publics].
Liste les invariants metier qui doivent TOUJOURS etre vrais:
1. quality >= 0 (sauf Sulfuras qui reste a 80)
2. quality <= 50 (sauf Sulfuras)
3. sellIn peut etre negatif (items expires)
4. name ne change jamais

Affiche ces invariants en tableau avec "Regle | Exception | Verification necessaire".
```

### Etape 2 - Refactor avec controles:
```
A partir de ces invariants, refactorise:

Option A (methodes controlees sur Item):
- Remplace acces directs par `item.adjustQuality(delta)` qui respecte bornes
- Ajoute `item.decreaseSellIn()` au lieu de `item.sellIn--`
- Garde attributs publics UNIQUEMENT en lecture (ou getters)

Option B (wrapper QualityBounds):
- Cree une classe QualityBounds qui encapsule quality avec setBounded(value, min, max)
- Item garde attributs publics mais utilise QualityBounds en interne

Choisis l'option qui preserve le contrat public du kata (les tests existants doivent passer).
Ne modifie PAS les tests de caracterisation.
```

### Etape 3 - Tests d'invariants:
```
Ajoute ItemInvariantsTest avec:
- Test 1: quality ne descend jamais sous 0 meme apres 100 jours
- Test 2: quality ne depasse jamais 50 pour Aged Brie meme apres 100 jours
- Test 3: Sulfuras reste a quality=80 apres N jours
- Test 4: tentative manuelle de violer invariant echoue (si setters existent)

Format: @ParameterizedTest avec plusieurs types d'items + plusieurs durees.
```

---

## 5. CODE AVANT / APRES

### AVANT (etat actuel):
```java
// Item.java - attributs publics
public class Item {
    public String name;
    public int sellIn;
    public int quality;
}

// GildedRose.java - ecritures directes
private void decreaseQuality(Item item) {
    if (item.quality > MIN_QUALITY && !isSulfuras(item)) {
        item.quality = item.quality - 1; // ❌ acces direct
    }
}

// Code externe (DANGER theorique):
item.quality = -50; // ✅ compile mais viole invariant
```

### APRES (Option A - methodes controlees):
```java
// Item.java - methodes avec controles
public class Item {
    public final String name; // immuable
    private int sellIn;
    private int quality;

    // Getters publics (lecture seule)
    public int getSellIn() { return sellIn; }
    public int getQuality() { return quality; }

    // Methodes controlees (usage interne GildedRose)
    void adjustQuality(int delta, int min, int max) {
        quality = Math.max(min, Math.min(max, quality + delta));
    }

    void decreaseSellIn() {
        sellIn--;
    }
}

// GildedRose.java - appels controles
private void decreaseQuality(Item item) {
    if (!isSulfuras(item)) {
        item.adjustQuality(-1, MIN_QUALITY, MAX_QUALITY);
    }
}

// Code externe (protection):
item.quality = -50; // ❌ ne compile plus (attribut prive)
item.adjustQuality(-999, 0, 50); // ✅ borne a 0
```

### APRES (Option B - wrapper QualityBounds):
```java
// QualityBounds.java - encapsulation de la contrainte
class QualityBounds {
    private int value;
    private final int min;
    private final int max;

    QualityBounds(int initial, int min, int max) {
        this.min = min;
        this.max = max;
        setBounded(initial);
    }

    void adjust(int delta) {
        setBounded(value + delta);
    }

    private void setBounded(int newValue) {
        this.value = Math.max(min, Math.min(max, newValue));
    }

    int get() { return value; }
}

// Item.java - utilise le wrapper
public class Item {
    public final String name;
    private int sellIn;
    private QualityBounds quality;

    public Item(String name, int sellIn, int quality) {
        this.name = name;
        this.sellIn = sellIn;
        this.quality = new QualityBounds(quality, 0, 50);
    }

    public int getQuality() { return quality.get(); }
    void adjustQuality(int delta) { quality.adjust(delta); }
}
```

---

## 6. TESTS D'INVARIANTS

```java
// ItemInvariantsTest.java
class ItemInvariantsTest {

    @ParameterizedTest
    @CsvSource({
        "normal item, 10, 5, 100",    // degrade sur 100 jours
        "normal item, 0, 1, 50",      // expire avec quality=1
        "Aged Brie, 10, 48, 100"      // augmente mais plafonne
    })
    void quality_never_goes_below_zero(String name, int sellIn, int quality, int days) {
        Item item = new Item(name, sellIn, quality);
        GildedRose app = new GildedRose(new Item[]{item});

        for (int i = 0; i < days; i++) {
            app.updateQuality();
            assertTrue(item.getQuality() >= 0, 
                "Quality ne doit pas etre negatif (jour " + i + ")");
        }
    }

    @ParameterizedTest
    @CsvSource({
        "Aged Brie, 10, 10, 100",
        "Backstage passes to a TAFKAL80ETC concert, 15, 10, 10"
    })
    void quality_never_exceeds_50_for_normal_items(String name, int sellIn, int quality, int days) {
        Item item = new Item(name, sellIn, quality);
        GildedRose app = new GildedRose(new Item[]{item});

        for (int i = 0; i < days; i++) {
            app.updateQuality();
            assertTrue(item.getQuality() <= 50, 
                "Quality ne doit pas depasser 50 (jour " + i + ")");
        }
    }

    @Test
    void sulfuras_quality_remains_80_forever() {
        Item sulfuras = new Item("Sulfuras, Hand of Ragnaros", 0, 80);
        GildedRose app = new GildedRose(new Item[]{sulfuras});

        for (int i = 0; i < 100; i++) {
            app.updateQuality();
            assertEquals(80, sulfuras.getQuality(), "Sulfuras quality doit rester 80");
        }
    }
}
```

---

## 7. LECONS CLES

1. **Getters/setters != encapsulation** : setter sans validation = fausse protection
2. **Invariants dans le modele** : les regles metier doivent etre garanties par Item, pas seulement par GildedRose
3. **Contrainte du kata** : Item doit rester utilisable par tests existants (ne pas casser contrat public)
4. **Tests d'invariants sur duree** : tester 100 jours revele bugs caches (accumulation d'arrondis, collisions)
5. **Trade-off design** : Option A (methodes sur Item) vs Option B (wrapper) depend du contexte (extensibilite future, contrainte immutabilite)

---

## 8. VARIANTES AVANCEES

### Variante 1 - Immutabilite complete (Value Object)
```java
public final class Item {
    public final String name;
    public final int sellIn;
    public final int quality;

    // Methodes retournent NOUVEAU Item
    public Item withQuality(int newQuality) {
        return new Item(name, sellIn, boundQuality(newQuality));
    }

    private int boundQuality(int value) {
        return Math.max(0, Math.min(50, value));
    }
}
```
**Avantage:** Thread-safe, historique simple
**Inconvenient:** Performance (allocations), GildedRose doit reassigner items[]

### Variante 2 - Factory pattern pour types speciaux
```java
class ItemFactory {
    static Item createSulfuras(String name, int sellIn) {
        return new Item(name, sellIn, 80) {
            @Override
            void adjustQuality(int delta) {
                // Ne fait rien - quality reste 80
            }
        };
    }
}
```
**Avantage:** Comportement specifique encapsule
**Inconvenient:** Complexite, heritage peut violer contrainte kata
