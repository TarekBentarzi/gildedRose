# Sujet 1 - Diagnostic initial (nettoyage test placeholder)

## 1. CONCEPT: Test placeholder vs Test métier

| Type | Caracteristiques | Valeur |
|---|---|---|
| **Test placeholder** | Nom generique (foo, test1), assertion triviale | Aucune - pollution |
| **Test metier** | Nom expressif, valide comportement reel | Specification vivante |

**Principe:** Un test doit exprimer une intention métier, pas juste "faire passer le build".

---

## 2. SUJET (exercice dev - diagnostic de maturité)

Le test `foo()` dans GildedRoseTest.java verifie `"fixme"` alors que le nom reste `"foo"`.
- **Question pedagogique:** "Pourquoi ce test ne passe pas ? Est-ce un bon test ?"
- **Objectif:** Evaluer si les devs comprennent qu'un test doit avoir un sens metier
- **Action:** Remplacer par des tests expressifs (sans toucher au code de production)

---

## 3. PROMPT

```
Dans GildedRoseTest.java, supprime le test foo() et cree des tests JUnit 5 lisibles pour:
- Item normal: degrade de 1/jour, 2x plus vite apres expiration
- Aged Brie: augmente de qualite avec le temps
- Sulfuras: legendaire, ne change jamais
- Backstage pass: augmente +1/+2/+3 selon jours restants, tombe a 0 apres concert

Contraintes:
- Ne touche PAS au code de production
- Nommage: should_[comportement]_when_[contexte]
- Assertions explicites sur sellIn ET quality
- Execute mvn test pour verifier
```

---

## 4. RESULTAT ATTENDU

**AVANT:**
```java
@Test
void foo() {
    Item[] items = new Item[] { new Item("fixme", 0, 0) };
    GildedRose app = new GildedRose(items);
    app.updateQuality();
    assertEquals("fixme", app.items[0].name);
}
```

**APRES:**
```java
@Test
void normalItem_shouldDegradeQualityByOne_whenBeforeSellDate() {
    Item[] items = new Item[] { new Item("Normal Item", 10, 20) };
    GildedRose app = new GildedRose(items);
    app.updateQuality();
    
    assertEquals(9, app.items[0].sellIn);
    assertEquals(19, app.items[0].quality);
}

@Test
void agedBrie_shouldIncreaseQuality_asItAges() {
    Item[] items = new Item[] { new Item("Aged Brie", 5, 10) };
    GildedRose app = new GildedRose(items);
    app.updateQuality();
    
    assertEquals(4, app.items[0].sellIn);
    assertEquals(11, app.items[0].quality);
}

// ... autres tests metier
```

**Verification:**
```bash
mvn test
Tests run: 8, Failures: 0  # Tests metier de base (happy path)
```

---

## 5. LECONS CLES

1. **Test = documentation executable** : le nom du test raconte l'intention
2. **Diagnostic rapide** : ce sujet permet d'evaluer la maturite du groupe en 5 min
3. **Pas un sujet craft approfondi** : juste une porte d'entree vers les vrais sujets (2-7)
4. **Limite du prompt simple** : genere des tests "happy path" uniquement (edge cases manquants → voir Sujet 2)
