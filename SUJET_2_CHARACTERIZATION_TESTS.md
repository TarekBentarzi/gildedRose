# Sujet 2 - Characterization tests (filet de securite avant refactor)

## 1. CONCEPT: Zero-shot vs Chain-of-Thought

| Approche | Description | Resultats |
|---|---|---|
| **Zero-shot** | Un seul prompt combine "refactor + tests" | Rate les edge cases (collisions de contraintes) |
| **Chain-of-Thought** | Decompose en etapes: matrice → tests → validation | Capture les frontieres critiques |

**Principe:** L'IA pense aux regles isolees, pas aux contraintes simultanees. Il faut forcer la reflexion par etapes.

---

## 2. SUJET (exercice dev)

Ecrire des tests qui capturent le comportement ACTUEL de `updateQuality()` avant tout refactor.
- Objectif: filet de securite contre regressions
- Contrainte: tests verts avec code existant (meme si comportement semble faux)
- Couverture: frontieres quality (0, 1, 48, 49, 50) et sellIn (0, 5, 6, 10, 11)

---

## 3. MAUVAIS PROMPT (zero-shot)

```
Refactorise updateQuality() pour simplifier le code et ajoute des tests.
```

**Resultat demonstre:**
- GildedRoseTest.java: 8 tests generes, validation happy path uniquement
- Edge cases manquants (28 cas sur 36):
  * `quality=0, sellIn=0` → reste 0 (ne descend pas en negatif) ❌
  * `quality=1, sellIn=0` → passe a 0 (collision "-2" vs "min=0") ❌
  * `quality=48/49` + Aged Brie expire → plafonne 50 (pas 51/52) ❌
  * `sellIn=5/6/10/11` + Backstage → transitions +1/+2/+3 ❌

**Pourquoi ca rate:**
- L'IA genere des tests pour le code REFACTORISE, pas ORIGINAL
- Pas de detection des bugs introduits pendant refactor
- L'IA pense "regle generale" pas "collision de contraintes"

---

## 4. PROMPT PRECIS (chain-of-thought)

### Etape 1 - Matrice de cas:
```
Voici GildedRose.java [coller code ORIGINAL].
Liste TOUS les cas limites avec leurs interactions:
- quality=0 (plancher absolu, teste "ne descend pas en negatif")
- quality=1 (collision "-2" vs "min=0")
- quality=48/49 (collision augmentation vs "max=50")
- sellIn=0/-1 (transition expiration)
- sellIn=5/6, 10/11 (seuils Backstage +2/+3)

Format tableau: nom | sellIn avant | quality avant | sellIn apres | quality apres
Affiche UNIQUEMENT le tableau, pas de code.
```

### Etape 2 - Generation tests:
```
A partir de ce tableau [coller],
cree GildedRoseCharacterizationTest avec:
- @ParameterizedTest + @MethodSource
- Assertions atomiques sellIn ET quality
- Ne modifie AUCUN fichier production
Objectif: PHOTOGRAPHIER comportement actuel (meme si incorrect).
```

### Etape 3 - Validation:
```
Verifie que chaque assertion teste le comportement REEL du code actuel.
Signale cas douteux en commentaire // COMPORTEMENT A VERIFIER
```

---

## 5. RESULTAT DEMONSTRE

**GildedRoseCharacterizationTest.java: 28 tests couvrant:**
- Items normaux (7): degradation standard + collision quality=0/1, sellIn=0
- Aged Brie (7): augmentation + collision quality=48/49/50
- Sulfuras (2): immutabilite + sellIn negatif
- Backstage (12): transitions +1/+2/+3 aux seuils 5/6/10/11 + collisions quality=48/49/50

**Preuve:**
```bash
mvn test
Tests run: 28, Failures: 0  # Characterization
Tests run: 20, Failures: 0  # GildedRoseTest (apres ajout manuel edge cases)
Total: 48 tests
```

**Edge cases captures vs manques:**
| Edge case | Zero-shot (8 tests) | Chain-of-Thought (28 tests) |
|---|---|---|
| quality=0, sellIn=0 (plancher) | ❌ | ✅ ligne 36 |
| quality=1, sellIn=0 (collision) | ❌ | ✅ ligne 37 |
| quality=48/49 Brie expire | ❌ | ✅ lignes 63-64 |
| sellIn=11 (frontiere +1/+2) | ❌ | ✅ ligne 119 |
| sellIn=5, quality=48 (triple +1 cap 50) | ❌ | ✅ ligne 129 |

---

## 6. LECONS CLES

1. **Zero-shot = hallucination sur edge cases** : l'IA genere des tests plausibles mais incomplets
2. **Chain-of-thought force la completude** : decomposer en matrice + tests + validation
3. **Collisions de contraintes = blind spot IA** : toujours demander explicitement "ou DEUX regles s'appliquent"
4. **Tests AVANT refactor = filet de securite** : jamais l'inverse
