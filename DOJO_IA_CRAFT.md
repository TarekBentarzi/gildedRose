# Dojo IA + Craft sur GildedRose

## 1) Diagnostic initial du code (a montrer en debut de dojo)

### Probleme A - Test de base volontairement faux (DIAGNOSTIC DE NIVEAU, PAS UN SUJET CRAFT)
- Fichier: src/test/java/fr/insee/kata/gildedrose/GildedRoseTest.java
- Observation: le test `foo()` verifie `fixme` alors que le nom reste `foo`.
- **Role pedagogique**: diagnostic initial. Questions pour les eleves:
  * "Pourquoi ce test ne passe pas ?"
  * "Est-ce un bon test ? Pourquoi ?"
  * "Que faudrait-il faire ?"
- Utilite: evaluer rapidement si les eleves comprennent que **tout code qui compile n'est pas du bon code**; qu'un test doit exprimer une intention metier.
- **Pas un sujet craft a approfondir**; juste une porte d entree pour verifier la maturite du groupe.

### Probleme B - Methode trop complexe (Long Method + Nested Conditionals)
- Fichier: src/main/java/fr/insee/kata/gildedrose/GildedRose.java
- Observation: `updateQuality()` concentre toute la logique avec des imbrications profondes.
- Impact: lecture difficile, risque de regression, evolution couteuse.
- Sujet craft: decomposition, extraction de fonctions, reduction de la complexite cyclomatique.

### Probleme C - Logique basee sur des String magiques
- Fichier: src/main/java/fr/insee/kata/gildedrose/GildedRose.java
- Observation: comparaisons repetitives sur les noms d item.
- Impact: fragile aux fautes de frappe, pas de point central de regles.
- Sujet craft: modelisation, enum/strategie/polymorphisme.

### Probleme D - Encapsulation faible du modele
- Fichier: src/main/java/fr/insee/kata/gildedrose/Item.java
- Observation: attributs publics (`name`, `sellIn`, `quality`).
- Impact: invariants difficilement garantis (ex: quality < 0 ou > 50).
- Sujet craft: encapsulation, invariants metier, design orientee domaine.

### Probleme E - Peu de tests metier robustes
- Fichier: src/test/java/fr/insee/kata/gildedrose
- Observation: pas de suite de tests de caracterisation couvrant les regles.
- Impact: refactoring dangereux car peu de filet de securite.
- Sujet craft: characterization tests, parametrized tests, table-driven tests.

### Probleme F - Cas Conjured non implemente
- Fichier: src/test/java/fr/insee/kata/gildedrose/TexttestFixture.java
- Observation: commentaire indiquant que Conjured ne fonctionne pas encore.
- Impact: opportunite d extension metier guidee par tests.
- Sujet craft: TDD d une nouvelle regle metier.

### Probleme G - Outillage test ancien
- Fichier: pom.xml
- Observation: version Surefire ancienne (3.0.0-M4), compile plugin ancien.
- Impact: bruit/outillage moins stable, warning avec JDK recents.
- Sujet craft: hygiene outillage et fiabilite CI.

---

## 2) Liste pedagogique des sujets a couvrir (presentation multi-sujets)

Ordre recommande pour un dojo de 2h a 4h.

1. Stabiliser le point de depart
- Remplacer/supprimer le test `foo` non pertinent.
- Obtenir un build vert avec des tests qui expriment les regles.

2. Ecrire des characterization tests AVANT tout refactor

  Il existe 3 categories de tests a bien distinguer:

  | Categorie | Quand l'ecrire | Etat initial attendu | Si ca casse |
  |---|---|---|---|
  | **Characterization** | AVANT le refactor | Vert (capture l'existant) | STOP - regression |
  | **Enrichissement** | AVANT d'ajouter une feature | Rouge (TDD) | Normal - a implementer |
  | **Correction de bug** | Quand on prouve un bug | Rouge intentionnel | Normal - a corriger |

  Regle d'or:
  - Un characterization test qui casse pendant un refactor = regression = revenir en arriere
  - Un nouveau test rouge = enrichissement voulu = continuer a implementer
  - Ces deux situations ne se confondent pas

  Actions concretes:
  - Ecrire `GildedRoseCharacterizationTest` AVANT tout refactor (Sujet 2)
  - Utiliser tests parametres pour couvrir les frontieres (sellIn 0, 5, 10, qualite 0, 49, 50)
  - Garder ces tests verts pendant TOUT le refactor

3. Refactor interne APRES avoir le filet de securite (Sujet 3)
- Extraire des methodes nommees par regle metier.
- Eliminer les if imbriques par clauses de garde.
- S'appuyer sur les 28 tests de caracterisation qui restent verts.

4. Introduire un design evolutif
- Option 1: table de regles + fonctions pures.
- Option 2: strategie par type d item.
- Option 3: polymorphisme (si autorise par contraintes du kata).

5. Renforcer le modele metier
- Encadrer les invariants de qualite.
- Centraliser les regles de bornes.

6. Ajouter la feature Conjured en TDD
- Ecrire le test metier d abord.
- Implementer le minimum puis refactor.

7. Durcir la qualite technique
- Nettoyer pom/plugin versions.
- Ajouter checks de regression rapides en CI locale.

---

## Sujet 1 - Nettoyer test placeholder (diagnostic)

**Concept:** Test placeholder vs Test métier
**Probleme:** Le test foo() n'exprime aucune intention métier
**Solution:** Remplacer par tests expressifs (happy path uniquement pour commencer)

**Resultat:** 8 tests métier de base, build vert

👉 **[Voir SUJET_1_DIAGNOSTIC.md](SUJET_1_DIAGNOSTIC.md)** pour le détail complet avec prompt et exemples.

---

## Sujet 2 - Characterization tests (filet de securite AVANT refactor)

**Concept:** Zero-shot vs Chain-of-Thought
**Probleme:** L'IA rate les edge cases (collisions de contraintes) avec un prompt simple
**Solution:** Decomposer en 3 etapes: matrice cas limites → tests parametres → validation

**Resultat:** 28 tests capturent toutes les frontieres (quality 0/1/48/49/50, sellIn 0/5/6/10/11)
**⚠️ PREREQUIS pour Sujet 3** : ces tests doivent etre verts AVANT tout refactoring

👉 **[Voir SUJET_2_CHARACTERIZATION_TESTS.md](SUJET_2_CHARACTERIZATION_TESTS.md)** pour le detail complet avec prompts et demonstration.

---

## Sujet 3 - Refactoring sans changement de comportement

**Concept:** Refactoring ≠ Réécriture
**Probleme:** L'IA peut introduire des bugs silencieux si on combine "refactor + tests" en un seul prompt
**Solution:** Refactorer APRES avoir les characterization tests verts (Sujet 2 = prerequis)

**Resultat:** Code passe de 60 lignes imbriquees a 20 lignes avec methodes nommees, 48 tests restent verts

👉 **[Voir SUJET_3_REFACTORING.md](SUJET_3_REFACTORING.md)** pour le detail complet avec code avant/apres.

---

## Sujet 4 - Remplacer string magiques par modelisation

**Concept:** String magiques vs Modelisation explicite (enum)
**Probleme:** Comparaisons de strings fragiles aux typos, pas de type-safety
**Solution:** Enum ItemType avec mapping centralisé string → type

**Resultat:** Code type-safe, compilateur detecte erreurs, facilite ajout CONJURED

👉 **[Voir SUJET_4_MODELISATION.md](SUJET_4_MODELISATION.md)** pour le detail complet avec enum et tests de mapping.

---

## Sujet 5 - Encapsulation et invariants metier

**Concept:** Attributs publics vs Encapsulation avec controles
**Probleme:** Item.quality public permet violations d'invariants (quality < 0 ou > 50)
**Solution:** Methodes controlees (adjustQuality avec bornes) ou wrapper QualityBounds

**Resultat:** Invariants garantis par le modele, tests prouvent respect sur 100 jours

👉 **[Voir SUJET_5_ENCAPSULATION.md](SUJET_5_ENCAPSULATION.md)** pour le detail complet avec 2 options de refactor.

---

## Sujet 6 - Ajouter Conjured en TDD

**Concept:** Implementation directe vs TDD (Test-Driven Development)
**Probleme:** L'IA sur-ingenierie si on demande "implemente Conjured" sans tests d'abord
**Solution:** Cycle TDD strict en 3 prompts: test rouge → code minimal vert → refactor

**Resultat:** Feature Conjured (degrade 2x plus vite) implementee avec 4 nouveaux tests, 67 tests verts

👉 **[Voir SUJET_6_TDD_CONJURED.md](SUJET_6_TDD_CONJURED.md)** pour le detail complet avec cycle rouge/vert/refactor.

---

### Sujet 7 - Hygiene du pom

Prompt court:
"Modernise la configuration Maven test/plugins pour JDK recents."

Prompt precise:
"Mets a jour `pom.xml` vers des versions stables recentes de maven-compiler-plugin, maven-surefire-plugin et JUnit Jupiter (sans migration lourde). Conserve Java cible du projet. Verifie `mvn test` et explique en 5 lignes les changements et risques."

---

## 4) Prompts IA pour faire les tests efficacement

## A. Strategie de test complete en un prompt

"Propose une strategie de tests pour GildedRose en 3 couches: 
1) tests unitaires de regles par type d item,
2) tests parametres de frontieres,
3) tests d integration legers sur plusieurs jours.
Ensuite implemente les tests couche 1 et 2 en JUnit 5, avec nommage explicite et sans duplication."

## B. Generation de cas limites automatiquement

"A partir des regles GildedRose, liste toutes les frontieres pertinentes (sellIn, quality, type d item), puis genere des tests parametres JUnit 5 couvrant ces frontieres. Affiche d abord la matrice de cas, puis le code des tests."

**Conseil critique**: insiste explicitement sur les **interactions entre contraintes** dans ton prompt:
```
Liste TOUTES les frontieres critiques ET leurs interactions:
- quality=0 (ne peut pas descendre en negatif)
- quality=1 (teste la collision "degrade -2" vs "min=0")  
- quality=48/49/50 (teste les caps lors d'augmentations multiples)
- sellIn=0/-1 (transition expiration)
- sellIn=5/6, 10/11 pour Backstage (seuils +2/+3)
Pour chaque frontiere, teste le cas OU DEUX REGLES S'APPLIQUENT EN MEME TEMPS.
```
Sans cette precision, l'IA genere des tests "happy path" qui ratent systematiquement les collisions de contraintes.

## C. Anti-regression lors du refactor

"Avant refactor, ajoute des characterization tests qui verrouillent le comportement actuel de updateQuality sur 10 jours pour un jeu d items representatif. Pas de golden master texte global; preferer assertions explicites par item et par jour critique."

## D. Qualite des tests (review IA)

"Relis les tests existants et signale: assertions faibles, duplication, faux positifs, manque de couverture de frontieres, couplage inutile a l implementation. Propose un patch concret test-only."

## E. Boucle rapide TDD avec IA

"Travaille en cycle TDD strict: 
- Etape 1: propose un seul test rouge.
- Etape 2: propose le code minimal vert.
- Etape 3: propose un refactor sur code + test.
Arrete-toi apres chaque etape et attends validation humaine."

---

## 5) Script d animation dojo (pratique)

1. Ouvrir le projet avec code original.
2. Montrer que `mvn test` est rouge a cause du test placeholder.
3. Lancer les prompts du Sujet 1 (nettoyage placeholder).
4. Lancer les prompts du Sujet 2 (characterization tests = filet de securite).
5. Refactor progressif avec Sujet 3 (les tests restent verts = pas de regression).
6. Introduire design evolutif (Sujet 4) selon le niveau du groupe.
7. Ajouter Conjured en TDD (Sujet 6).
8. Finir par revue des tests avec prompts section 4-D.

Timebox conseillee:
- 20 min: baseline + characterization tests (Sujets 1-2)
- 35 min: refactor interne (Sujet 3)
- 25 min: design evolutif
- 25 min: Conjured en TDD
- 15 min: retrospective craft + usage IA

---

## 6) Regles d usage IA a donner aux eleves

- Toujours demander "ne pas changer le comportement" pendant le refactor.
- Exiger des tests avant les gros changements.
- Forcer l IA a expliquer les compromis (lisibilite, extensibilite, risque).
- Verifier manuellement les deltas critiques meme si les tests passent.
- Preferer petits prompts iteratifs a un mega prompt unique.
- **Toujours demander explicitement les edge cases et interactions de contraintes** : l'IA genere spontanement des tests "happy path" qui ratent les cas limites (quality=0/1/48/49/50, transitions sellIn). Forcer avec "couvre les collisions de regles".
- **Ne jamais combiner refactor + tests dans un seul prompt** : les tests ecrits apres refactor ne detectent pas les regressions.

---

## 7) Check-list Definition of Done (atelier)

- Build vert (`mvn test`).
- Tests metier lisibles et utiles.
- `updateQuality` simplifiee (moins de duplication et imbrication).
- Cas Conjured couvert par tests et implemente correctement.
- Explication claire des choix de design (et alternatives).
