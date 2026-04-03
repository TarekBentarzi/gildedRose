# Sujet 3 - Refactoring sans changement de comportement

## 1. CONCEPT: Refactoring ≠ Réecriture

| Terme | Definition | Objectif |
|---|---|---|
| **Refactoring** | Ameliorer la structure interne sans changer le comportement | Lisibilite, maintenabilite |
| **Reecriture** | Changer comportement + structure | Nouvelle feature ou correction |

**Principe:** Le refactoring est **chirurgical** - on change le "comment" pas le "quoi". Les tests existants garantissent la non-regression.

---

## 2. SUJET (exercice dev)

Simplifier `updateQuality()` qui contient 60 lignes de conditionnelles imbriquees.
- Objectif: reduire complexite cyclomatique
- Contrainte: tous les tests restent verts (28 characterization + 20 business)
- Techniques: Extract Method, Guard Clauses, Named Constants

---

## 3. MAUVAIS PROMPT (combine refactor+tests)

```
Refactorise updateQuality() pour simplifier le code et ajoute des tests.
```

**Resultat demonstre:**
- GildedRose.java: refactorise avec methodes extraites ✅
- GildedRoseTest.java: 8 tests generes APRES refactor ❌
- **Probleme:** Les tests valident le code refactorise, pas l'original
- **Consequence:** Si le refactor contient un bug, les tests passent quand meme

**Danger anti-pattern:**
1. L'IA refactor + teste en une seule passe
2. Tests ecrits sur code deja modifie
3. Pas de filet de securite contre regressions
4. Bugs silencieux non detectes

---

## 4. PROMPT PRECIS (refactor sous contrat)

**Prerequis:** Avoir les characterization tests deja verts (voir Sujet 2)

```
Refactor GildedRose.java uniquement. Ne touche PAS aux tests.
Objectif: reduire imbrication et duplication de updateQuality().
Techniques a appliquer:
- Extraire methodes privees par regle metier (updateAgedBrie, updateBackstage, etc.)
- Introduire guard clauses pour Sulfuras
- Creer constantes pour strings magiques (AGED_BRIE, MAX_QUALITY=50, MIN_QUALITY=0)
- Conserver API publique identique

Contraintes:
- Ne pas introduire nouvelles dependances
- Valider avec mvn test apres chaque extraction
- Si un test casse, adapte le code pour conserver comportement
```

---

## 5. RESULTAT DEMONSTRE

**Code AVANT (original, 60 lignes):**
```java
public void updateQuality() {
    for (int i = 0; i < items.length; i++) {
        if (!items[i].name.equals("Aged Brie") 
            && !items[i].name.equals("Backstage passes...")) {
            if (items[i].quality > 0) {
                if (!items[i].name.equals("Sulfuras")) {
                    items[i].quality = items[i].quality - 1;
                }
            }
        } else {
            if (items[i].quality < 50) {
                items[i].quality = items[i].quality + 1;
                // ... 45 lignes de if imbriques ...
            }
        }
    }
}
```

**Code APRES (refactorise, 20 lignes):**
```java
private static final String AGED_BRIE = "Aged Brie";
private static final String BACKSTAGE = "Backstage passes to a TAFKAL80ETC concert";
private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";
private static final int MAX_QUALITY = 50;
private static final int MIN_QUALITY = 0;

public void updateQuality() {
    for (Item item : items) {
        updateItemQualityBeforeSellDate(item);
        decreaseSellIn(item);
        updateItemQualityAfterSellDate(item);
    }
}

private void updateItemQualityBeforeSellDate(Item item) {
    if (isSulfuras(item)) return;
    
    if (isAgedBrie(item)) {
        increaseQuality(item);
    } else if (isBackstagePass(item)) {
        updateBackstageQuality(item);
    } else {
        decreaseQuality(item);
    }
}

private boolean isSulfuras(Item item) {
    return SULFURAS.equals(item.name);
}

private void increaseQuality(Item item) {
    if (item.quality < MAX_QUALITY) {
        item.quality++;
    }
}

private void decreaseQuality(Item item) {
    if (item.quality > MIN_QUALITY) {
        item.quality--;
    }
}
```

**Preuve non-regression:**
```bash
mvn test
Tests run: 48, Failures: 0  # TOUS les tests restent verts
BUILD SUCCESS
```

---

## 6. LECONS CLES

1. **Tests AVANT refactor** : caracterisation (Sujet 3) puis refactor (Sujet 2), jamais l'inverse
2. **Petites etapes iteratives** : extraire une methode → tester → continuer
3. **Guard clauses** : elimine les if imbriques (`if (special) return;`)
4. **Named constants** : remplace magic strings/numbers
5. **L'IA peut refactor proprement** : si contrainte par tests existants + prompt precis
