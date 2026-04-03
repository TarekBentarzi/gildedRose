# Sujet 6 - Ajouter Conjured en TDD

## 1. CONCEPT: Implementation directe vs TDD

| Approche | Description | Risques |
|---|---|---|
| **Implementation directe** | Ecrire le code puis ajouter tests | Code sur-ingenierie, tests biaises |
| **TDD (Test-Driven Development)** | Test rouge → Code vert → Refactor | Design emerge, couverture garantie |

**Comparaison concrete:**

| Sans TDD                            | Avec TDD |
|----------                           |----------|
| Prompt : "implémente Conjured"      | 3 prompts séparés |
| L'IA écrit code + tests ensemble    | 1️⃣ Tests rouges UNIQUEMENT |
| Tests biaisés (valident code écrit) | 2️⃣ Code minimal pour passer vert |
| Sur-ingénierie possible             | 3️⃣ Refactor sous filet sécurité |

**Principe:** En TDD, les tests definissent le comportement AVANT l'implementation. L'IA a tendance a sur-ingenieriser si on demande "implemente Conjured" directement.

---

## 2. SUJET (exercice dev)

Implementer la nouvelle regle metier **Conjured** en suivant cycle TDD strict:
- **Regle:** Items "Conjured" degradent 2x plus vite qu'items normaux
  * Avant expiration (sellIn > 0): quality -2/jour
  * Apres expiration (sellIn <= 0): quality -4/jour
  * Respecte bornes: quality >= 0
- **Contrainte:** Tests AVANT code (cycle rouge/vert/refactor)

---

## 3. MAUVAIS PROMPT (implementation-first)

```
Ajoute le support pour les items Conjured qui degradent 2x plus vite.
```

**Resultat attendu:**
```java
// L'IA ajoute directement le code dans updateQuality()
if (item.name.startsWith("Conjured")) {
    item.adjustQuality(-2, MIN_QUALITY, MAX_QUALITY);
    if (item.getSellIn() < 0) {
        item.adjustQuality(-2, MIN_QUALITY, MAX_QUALITY);
    }
}
```

**Pourquoi ca rate:**
- Code ecrit AVANT tests = pas de specification claire
- Sur-ingenierie possible (pattern Strategy inutile pour 1 cas)
- Tests ajoutes apres = biaises, ne testent que le code ecrit
- Pas de preuve que le comportement est correct (test rouge/vert manquant)

---

## 4. PROMPT PRECIS (TDD structure)

### Etape 1 - Tests rouges UNIQUEMENT:
```
Voici la specification Conjured:
- Items dont le nom commence par "Conjured"
- Degrade quality -2/jour (au lieu de -1)
- Apres expiration (sellIn < 0): degrade -4/jour (au lieu de -2)
- Respecte quality >= 0

Ecris UNIQUEMENT les tests pour cette feature dans GildedRoseTest.java:
- Test 1: Conjured degrade -2 avant expiration
- Test 2: Conjured degrade -4 apres expiration
- Test 3: Conjured quality ne descend pas sous 0
- Test 4: Conjured avec quality=1 expire → passe a 0 (pas -3)

Utilise @ParameterizedTest si pertinent.
Ne modifie AUCUN code production.
Verifie que tests compilent mais ECHOUENT (rouge).
```

### Etape 2 - Code minimal vert:
```
Voici les tests rouges [coller tests].
Implemente le MINIMUM de code dans GildedRose.java pour passer au vert.

Contraintes:
- Ajoute uniquement la detection "Conjured" dans logique existante
- Reutilise decreaseQuality() si possible
- Ne refactorise PAS encore (garde structure actuelle)
- Verifie que TOUS les tests passent (48 anciens + N nouveaux)
```

### Etape 3 - Refactor (si necessaire):
```
Maintenant que tests sont verts, identifie duplications ou complexite ajoutee.
Propose un refactor qui:
- Elimine repetitions entre "normal" et "Conjured"
- Preserve lisibilite
- Garde TOUS les tests verts

Si le code est deja lisible, reponds "Pas de refactor necessaire".
```

---

## 5. CODE AVANT / APRES

### AVANT (etat apres Sujet 5):
```java
// GildedRose.java - pas de support Conjured
private void decreaseQuality(Item item) {
    if (item.getQuality() > MIN_QUALITY && !isSulfuras(item)) {
        item.adjustQuality(-1, MIN_QUALITY, MAX_QUALITY);
    }
}

// Conjured Mana Cake degrade comme item normal (-1/jour)
```

### ETAPE 1 - Tests rouges:
```java
// GildedRoseTest.java - nouveaux tests
@ParameterizedTest(name = "Conjured: sellIn={0}, quality={1} après 1 jour => quality={2}")
@CsvSource({
    "10, 20, 18",  // avant expiration: -2
    "0, 10, 6",    // expire: -4
    "5, 1, 0",     // quality=1 -> 0 (plancher)
    "0, 2, 0"      // quality=2, expire -> 0 (pas -2)
})
void conjured_items_degrade_twice_as_fast(int sellIn, int quality, int expectedQuality) {
    Item item = new Item("Conjured Mana Cake", sellIn, quality);
    GildedRose app = new GildedRose(new Item[]{item});
    app.updateQuality();
    assertEquals(expectedQuality, item.getQuality());
}

@Test
void conjured_quality_never_goes_negative() {
    Item item = new Item("Conjured Mana Cake", 0, 3);
    GildedRose app = new GildedRose(new Item[]{item});
    app.updateQuality(); // devrait passer de 3 a 0 (pas -1)
    assertEquals(0, item.getQuality());
}
```

**Execution:** `mvn test` → **FAILURES** (comportement pas encore implemente)

### ETAPE 2 - Code minimal vert:
```java
// GildedRose.java - ajout detection Conjured
private void updateItemQualityBeforeSellDate(Item item) {
    if (isAgedBrie(item) || isBackstage(item)) {
        increaseQuality(item);
        
        if (isBackstage(item)) {
            if (item.getSellIn() < 11) {
                increaseQuality(item);
            }
            if (item.getSellIn() < 6) {
                increaseQuality(item);
            }
        }
    } else {
        decreaseQuality(item);
        if (isConjured(item)) {
            decreaseQuality(item); // degrade 2x (appel supplementaire)
        }
    }
}

private void updateItemQualityAfterSellDate(Item item) {
    if (item.getSellIn() < 0) {
        if (isAgedBrie(item)) {
            increaseQuality(item);
        } else if (isBackstage(item)) {
            item.setQualityToZero();
        } else {
            decreaseQuality(item);
            if (isConjured(item)) {
                decreaseQuality(item); // degrade 2x apres expiration
            }
        }
    }
}

private boolean isConjured(Item item) {
    return item.name.startsWith("Conjured");
}
```

**Execution:** `mvn test` → **SUCCESS** (67 tests verts)

### ETAPE 3 - Refactor (optionnel):
```java
// Option A: Extraire multiplicateur de degradation
private void decreaseQualityWithMultiplier(Item item, int multiplier) {
    for (int i = 0; i < multiplier; i++) {
        decreaseQuality(item);
    }
}

private void updateItemQualityBeforeSellDate(Item item) {
    if (isAgedBrie(item) || isBackstage(item)) {
        // ... inchange
    } else {
        int degradationRate = isConjured(item) ? 2 : 1;
        decreaseQualityWithMultiplier(item, degradationRate);
    }
}

// Option B: Garder code simple (duplication acceptable pour 2 appels)
// Pas de refactor necessaire si lisibilite OK
```

---

## 6. TESTS FINAUX

```bash
mvn test

Tests run: 67, Failures: 0
├─ GildedRoseCharacterizationTest: 28 tests ✅
├─ GildedRoseTest: 24 tests ✅ (20 existants + 4 Conjured)
└─ ItemInvariantsTest: 15 tests ✅

BUILD SUCCESS
```

**Preuve TDD:**
1. Commit 1: Tests rouges (compilation OK, execution FAIL)
2. Commit 2: Code minimal vert (TOUS tests passent)
3. Commit 3: Refactor (tests restent verts)

---

## 7. LECONS CLES

1. **TDD force specification precise** : ecrire tests d'abord oblige a clarifier "que fait Conjured exactement ?"
2. **Code minimal vs sur-ingenierie** : TDD pousse vers solution simple (2 appels decreaseQuality) au lieu de pattern complexe
3. **Tests non biaises** : tests ecrits AVANT = definissent comportement attendu, pas "validez ce que j'ai fait"
4. **Cycle rouge/vert prouve correctness** : voir tests echouer puis passer = preuve qu'ils testent vraiment quelque chose
5. **IA suit instructions TDD** : decomposer en 3 prompts separes force l'IA a respecter cycle (sinon elle saute direct au code)
6. **Refactor sous filet securite** : 67 tests verts = confiance pour simplifier sans casser

---

## 8. VARIANTES AVANCEES

### Variante 1 - Table-driven implementation
```java
enum ItemType {
    NORMAL(1, 2),
    CONJURED(2, 4),
    AGED_BRIE(-1, -2),
    SULFURAS(0, 0),
    BACKSTAGE(-1, 0); // special case
    
    final int degradationBeforeSell;
    final int degradationAfterSell;
}

private void applyDegradation(Item item, int rate) {
    item.adjustQuality(-rate, MIN_QUALITY, MAX_QUALITY);
}
```

### Variante 2 - Property-based testing
```java
@Property
void conjured_always_degrades_at_least_twice_normal(@ForAll("items") Item normal, Item conjured) {
    // Hypothesis: Conjured degrade >= 2x normal pour meme sellIn
    // Genere 100 cas aleatoires et verifie propriete
}
```

### Variante 3 - Mutation testing
```bash
# Verifier que tests detectent mutations du code
mvn org.pitest:pitest-maven:mutationCoverage

# Si on enleve "if (isConjured)" -> au moins 1 test doit casser
# Prouve que tests Conjured sont necessaires
```

---

## 9. PIEGES FREQUENTS IA

| Piege | Description | Solution |
|---|---|---|
| **Saute etape test** | IA genere code + tests ensemble | Forcer 3 prompts separes |
| **Tests trop generiques** | `assertEquals(expected, actual)` sans valeurs concretes | Demander CsvSource avec cas limites |
| **Sur-ingenierie** | Strategy pattern pour 1 cas | Insister "code MINIMAL" |
| **Oublie tests negatifs** | Teste happy path uniquement | Expliciter "quality=1, =2, =0" |
| **Refactor premature** | Extrait pattern avant tests verts | Bloquer etape 3 jusqu'a vert |

---

## 10. CHECKLIST TDD

Avant de passer a l'etape suivante:

**Etape 1 (Rouge):**
- [ ] Tests compilent sans erreur
- [ ] `mvn test` montre FAILURES (pas ERRORS)
- [ ] Messages d'erreur clairs (expected 18 but was 19)
- [ ] Pas de code production modifie

**Etape 2 (Vert):**
- [ ] Tous les 67 tests passent (anciens + nouveaux)
- [ ] Code ajoute = minimum (pas de pattern complexe)
- [ ] Pas de refactor encore (meme si code repete)

**Etape 3 (Refactor):**
- [ ] Tests restent verts pendant refactor
- [ ] Lisibilite amelioree (ou "pas de refactor necessaire")
- [ ] Comportement identique (pas de nouvelle feature)
