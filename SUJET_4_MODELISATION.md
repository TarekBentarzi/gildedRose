# Sujet 4 - Remplacer string magiques par modelisation

## 1. CONCEPT: String magiques vs Modelisation explicite

| Approche | Code | Problemes |
|---|---|---|
| **String magiques** | `if (item.name.equals("Aged Brie"))` | Fragile aux typos, pas de type-safety |
| **Constantes** | `if (AGED_BRIE.equals(item.name))` | Moins de duplication, mais toujours des strings |
| **Modelisation** | `if (type == ItemType.AGED_BRIE)` | Type-safe, compilateur detecte erreurs |

**Principe:** Les comparaisons de strings sont un **code smell**. Modeliser explicitement les types rend le code robuste et extensible.

---

## 2. SUJET (exercice dev)

Remplacer les comparaisons de strings par une enum `ItemType` avec mapping.
- Objectif: eliminer risque de typo, faciliter ajout de nouveaux types (Conjured)
- Contrainte: conserver noms d'items existants (backward compatibility)
- Technique: Enum + methode static `from(String name)`

**État actuel (après Sujet 3) :**
```java
// ✅ Constantes centralisées
private static final String AGED_BRIE = "Aged Brie";
private static final String BACKSTAGE = "Backstage passes to a TAFKAL80ETC concert";
private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";

// ❌ Mais toujours comparaisons de strings
private boolean isAgedBrie(Item item) {
    return AGED_BRIE.equals(item.name);
}
```

---

## 3. MAUVAIS PROMPT (trop vague)

```
Supprime les comparaisons String repetitives et introduis une representation du type d item.
```

**Risques:**
- L'IA peut changer les noms des items → casse la compatibilite
- Peut sur-ingenieriser (pattern Strategy complexe alors qu'un enum suffit)
- Peut oublier de tester le mapping string → enum
- Peut introduire des bugs dans la logique metier

---

## 4. PROMPT PRECIS (contraint et testable)

```
Introduis une enum ItemType dans GildedRose.java avec les valeurs:
NORMAL, AGED_BRIE, SULFURAS, BACKSTAGE

Ajoute une methode static ItemType.from(String name) qui mappe:
- "Aged Brie" → AGED_BRIE
- "Sulfuras, Hand of Ragnaros" → SULFURAS  
- nom commencant par "Backstage passes" → BACKSTAGE
- tout autre nom → NORMAL

Remplace toutes les methodes isAgedBrie(), isSulfuras(), isBackstage() 
par une seule methode getItemType(Item item) qui retourne ItemType.

Utilise ensuite switch/pattern matching sur ItemType au lieu de if/else.

Contraintes CRITIQUES:
1. NE CHANGE PAS les noms des items dans la classe Item
2. Tous les tests existants (48) doivent rester verts
3. Ajoute des tests unitaires pour ItemType.from():
   - from("Aged Brie") == AGED_BRIE
   - from("Sulfuras, Hand of Ragnaros") == SULFURAS
   - from("Backstage passes to a TAFKAL80ETC concert") == BACKSTAGE
   - from("Normal Item") == NORMAL
4. Execute mvn test et montre les resultats
```

---

## 5. RESULTAT ATTENDU

**Code AVANT (Sujet 3 - constantes) :**
```java
private static final String AGED_BRIE = "Aged Brie";
private static final String BACKSTAGE = "Backstage passes to a TAFKAL80ETC concert";
private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";

private void updateItemQualityBeforeSellDate(Item item) {
    if (isAgedBrie(item) || isBackstage(item)) {
        increaseQuality(item);
        // ...
    } else {
        decreaseQuality(item);
    }
}

private boolean isAgedBrie(Item item) {
    return AGED_BRIE.equals(item.name);
}

private boolean isBackstage(Item item) {
    return BACKSTAGE.equals(item.name);
}

private boolean isSulfuras(Item item) {
    return SULFURAS.equals(item.name);
}
```

**Code APRES (Sujet 4 - modelisation) :**
```java
enum ItemType {
    NORMAL, AGED_BRIE, SULFURAS, BACKSTAGE;
    
    static ItemType from(String name) {
        if ("Aged Brie".equals(name)) return AGED_BRIE;
        if ("Sulfuras, Hand of Ragnaros".equals(name)) return SULFURAS;
        if (name != null && name.startsWith("Backstage passes")) return BACKSTAGE;
        return NORMAL;
    }
}

private void updateItemQualityBeforeSellDate(Item item) {
    ItemType type = ItemType.from(item.name);
    
    switch (type) {
        case AGED_BRIE:
        case BACKSTAGE:
            increaseQuality(item);
            if (type == ItemType.BACKSTAGE) {
                if (item.sellIn < 11) increaseQuality(item);
                if (item.sellIn < 6) increaseQuality(item);
            }
            break;
        case SULFURAS:
            // Immutable, rien a faire
            break;
        case NORMAL:
            decreaseQuality(item);
            break;
    }
}
```

**Tests ajoutes :**
```java
@Test
void itemType_from_shouldMapAgedBrie() {
    assertEquals(ItemType.AGED_BRIE, ItemType.from("Aged Brie"));
}

@Test
void itemType_from_shouldMapSulfuras() {
    assertEquals(ItemType.SULFURAS, ItemType.from("Sulfuras, Hand of Ragnaros"));
}

@Test
void itemType_from_shouldMapBackstagePass() {
    assertEquals(ItemType.BACKSTAGE, ItemType.from("Backstage passes to a TAFKAL80ETC concert"));
}

@Test
void itemType_from_shouldMapNormalItem() {
    assertEquals(ItemType.NORMAL, ItemType.from("Normal Item"));
    assertEquals(ItemType.NORMAL, ItemType.from("Unknown"));
}
```

**Verification:**
```bash
mvn test
Tests run: 52, Failures: 0  # 48 existants + 4 nouveaux pour mapping
BUILD SUCCESS
```

---

## 6. LECONS CLES

1. **Type-safety > String comparison** : le compilateur detecte `ItemType.AGED_BRI` (erreur de frappe)
2. **Centralisation du mapping** : un seul endroit où string → type
3. **Extensibilite** : ajouter `CONJURED` = 1 ligne dans l'enum + 1 case dans switch
4. **Tests du mapping** : toujours tester la couche de traduction string → modele
5. **Backward compatibility** : les noms d'items ne changent JAMAIS (API publique)
6. **Switch exhaustif** : le compilateur peut forcer a traiter tous les cas (selon version Java)

---

## 7. VARIANTES AVANCEES (bonus pour dojo avance)

**Option A - Enum avec comportement :**
```java
enum ItemType {
    AGED_BRIE {
        void updateQuality(Item item) { /* augmente */ }
    },
    NORMAL {
        void updateQuality(Item item) { /* degrade */ }
    };
    
    abstract void updateQuality(Item item);
}
```

**Option B - Pattern Strategy :**
```java
interface UpdateStrategy {
    void update(Item item);
}

Map<ItemType, UpdateStrategy> strategies = Map.of(
    ItemType.AGED_BRIE, new AgedBrieStrategy(),
    ItemType.NORMAL, new NormalItemStrategy()
);
```

**Quand utiliser quoi :**
- Enum simple : suffisant pour GildedRose (recommande)
- Enum avec comportement : si logique metier complexe par type
- Strategy : si besoin d'injecter dependances ou tester strategies isolement
