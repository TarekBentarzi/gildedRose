# Dojo IA + Craft — Guide de présentation

**Durée totale recommandée :** 3h30-4h  
**Format :** Alternance théorie (slides) + pratique (exercices GildedRose)  
**Public :** Développeurs avec bases craft (tests, refactoring)

---

## 📋 Vue d'ensemble du timing

| Module | Théorie | Pratique | Total |
|--------|---------|----------|-------|
| Module 1 — Fondamentaux IA | 15 min | - | 15 min |
| Module 2 — Prompting efficace | 10 min | **SUJET_2** (20 min) | 30 min |
| Module 3 — Context Engineering | 10 min | **SUJET_1 + SUJET_3** (35 min) | 45 min |
| Module 4 — Clean Code augmenté | 10 min | **SUJET_4** (25 min) | 35 min |
| Module 5 — Workflow dev augmenté | 10 min | **SUJET_5 + SUJET_6** (45 min) | 55 min |
| Module 6 — Cas pratiques | 10 min | Démo + discussion | 20 min |
| **TOTAL** | **65 min** | **125 min** | **190 min (3h10)** |

*+ 20 min buffer pour questions/débordements = **3h30-4h***

---

# MODULE 1 — Fondamentaux IA pour dev

**Durée :** 15 min (slides uniquement)  
**Objectif :** Comprendre ce qu'est un LLM et ses limites avant de l'utiliser

---

## SLIDE 1.1 — Titre + Contexte

```
🤖 IA Générative pour Développeurs
────────────────────────────────────

Objectif aujourd'hui :
✅ Comprendre comment fonctionne l'IA générative
✅ Maîtriser le prompting efficace
✅ Intégrer l'IA dans workflow craft (tests, refacto, TDD)

⚠️  Ce dojo NE traite PAS de :
❌ Copilot setup / outils spécifiques
❌ IA pour documentation / design
❌ Débat éthique sur remplacement dev
```

**Note animateur :** Préciser que focus = améliorer qualité code avec IA, pas productivité brute

---

## SLIDE 1.2 — Qu'est-ce qu'un LLM ?

```
Large Language Model (LLM)
──────────────────────────

Modèle statistique entraîné sur :
• Milliards de tokens (mots/caractères)
• Code open source (GitHub, Stack Overflow)
• Documentation technique

Fonctionnement :
1️⃣ Tokenisation : "Hello world" → [15496, 995]
2️⃣ Embedding : Tokens → vecteurs numériques
3️⃣ Attention : Contexte → prédiction token suivant
4️⃣ Génération : Suite de prédictions probabilistes

📊 Exemple : "def calcul_" → "_moyenne" (85%), "_somme" (10%)
```

**Note animateur :** Montrer que l'IA ne "comprend" pas, elle prédit. Analogie : autocomplétion++

---

## SLIDE 1.3 — Limites fondamentales

```
⚠️  Limites des LLM
──────────────────

🎲 Probabiliste, pas déterministe
   → Même prompt = réponses différentes

🧠 Pas de "compréhension" sémantique
   → Corrélations statistiques uniquement

📅 Connaissance figée (cutoff date)
   → Pas de connaissance temps réel

🔢 Faible en arithmétique/logique complexe
   → "Quelle est la 157e décimale de π ?" = hallucination

💾 Mémoire limitée (contexte = fenêtre glissante)
   → ~8k-200k tokens selon modèle
```

**Note animateur :** Préciser cutoff date de votre LLM (ex: Claude 3.5 = avril 2024)

---

## SLIDE 1.4 — Hallucinations

```
🌀 Hallucinations — Quand l'IA invente
────────────────────────────────────────

Définition : Génération plausible mais FAUSSE

Exemples fréquents :
❌ Fonctions inexistantes : `String.reverse()` (Java)
❌ Bibliothèques fictives : `import numpy.fast_sort`
❌ Documentation inventée : "Selon RFC 9999..."
❌ Tests qui passent... avec code bugué

Causes :
• Manque de données d'entraînement (API récente)
• Pattern fréquent mais incorrect (anti-pattern)
• Prompt ambigu → l'IA "devine"

🛡️ Défense : Tests, revue code, validation humaine
```

**Note animateur :** Montrer exemple concret d'hallucination (ex: API qui n'existe pas)

---

## SLIDE 1.5 — Questions fréquentes

```
❓ FAQ Rapides
────────────

Q: "L'IA va remplacer les devs ?"
A: Non. Elle augmente, pas remplace. Analogie : calculatrice ≠ remplace mathématicien

Q: "Faut-il tout valider manuellement ?"
A: Oui pour code critique. Non pour refacto avec filet tests.

Q: "Quelle IA choisir ?"
A: Dépend contexte. Copilot (VS Code), ChatGPT, Claude. Tous ont limites similaires.

Q: "C'est légal d'utiliser l'IA ?"
A: Oui si code généré est validé/compris. Attention licence open source.
```

**Note animateur :** Ouvrir 5 min pour questions spécifiques du groupe

---

**🔄 TRANSITION vers Module 2 :**  
> "Maintenant qu'on connaît les limites, apprenons à **prompt efficacement** pour éviter hallucinations et obtenir code de qualité."

---

---

# MODULE 2 — Prompting efficace

**Durée :** 30 min (10 min slides + 20 min pratique)  
**Exercice associé :** **SUJET_2 — Characterization tests**

---

## SLIDE 2.1 — Zero-shot vs Few-shot

```
Stratégies de Prompting
───────────────────────

Zero-shot (un seul prompt, pas d'exemple)
  Prompt : "Écris des tests pour updateQuality()"
  Résultat : Tests génériques, rate edge cases

One-shot (avec 1 exemple)
  Prompt : "Voici un test Aged Brie [exemple]. Fais pareil pour Backstage"
  Résultat : Meilleur, mais limité à pattern donné

Few-shot (avec N exemples)
  Prompt : "Voici 3 tests [exemples]. Génère suite cohérente"
  Résultat : Qualité++, mais verbeux

Chain-of-Thought (décomposition en étapes)
  Prompt : "Étape 1: liste cas limites. Étape 2: génère tests"
  Résultat : ✅ Meilleur pour logique complexe
```

**Note animateur :** Montrer que décomposer > tout demander d'un coup

---

## SLIDE 2.2 — Patterns avancés

```
🎯 Patterns de Prompting Efficaces
──────────────────────────────────

1️⃣ Specification-first
   "Voici les règles [spec]. Liste les cas limites AVANT de coder"

2️⃣ Contraintes explicites
   "Ne modifie PAS les tests existants. Ajoute seulement dans GildedRoseTest.java"

3️⃣ Format imposé
   "Utilise @ParameterizedTest avec @CsvSource. 1 ligne = 1 test"

4️⃣ Validation en boucle
   "Génère tests → Exécute → Si échec, corrige → Répète"

5️⃣ Anti-pattern detection
   "Identifie violations SOLID dans ce code [coller code]"
```

**Note animateur :** Ces patterns seront appliqués dans exercice suivant

---

## SLIDE 2.3 — Anatomie d'un bon prompt

```
📝 Structure d'un Prompt Efficace
─────────────────────────────────

[CONTEXTE]
"Voici GildedRose.java [coller code]. C'est du legacy sans tests."

[OBJECTIF]
"Objectif : écrire characterization tests qui capturent comportement actuel"

[CONTRAINTES]
"- Ne modifie AUCUN fichier production
 - Couvre frontieres : quality=0/1/48/49/50, sellIn=0/5/10
 - Format : @ParameterizedTest + @MethodSource"

[FORMAT SORTIE]
"Affiche d'abord tableau des cas, puis code Java"

[VALIDATION]
"Explique en 1 phrase pourquoi chaque test est nécessaire"
```

**Note animateur :** Montrer prompt réel qui a généré GildedRoseCharacterizationTest

---

## 🚀 EXERCICE PRATIQUE — SUJET_2

**Durée :** 20 min  
**Fichier :** [SUJET_2_CHARACTERIZATION_TESTS.md](SUJET_2_CHARACTERIZATION_TESTS.md)

```
📋 Instructions :
1. Ouvrir SUJET_2_CHARACTERIZATION_TESTS.md
2. Tester le MAUVAIS PROMPT (zero-shot) :
   → Prompt : "Refactorise updateQuality() et ajoute tests"
   → Observer : l'IA génère code + tests génériques
   
3. Tester le BON PROMPT (chain-of-thought) :
   → Étape 1 : "Liste TOUS les cas limites [voir prompt]"
   → Étape 2 : "Génère tests paramétrisés avec @MethodSource"
   → Étape 3 : "Valide que tests capturent comportement RÉEL"
   → Observer : 28 tests couvrant collisions de contraintes

4. Comparer les résultats :
   Zero-shot : 8 tests (rate quality=0, quality=49, sellIn=5/10)
   Chain-of-thought : 28 tests (couvre TOUS les edge cases)

⏱️ Timing :
• 5 min : lecture sujet + prompt mauvais
• 10 min : exécution prompts en binôme
• 5 min : comparaison résultats + débrief
```

**Note animateur :**  
- Faire en binômes (1 dev = prompt, 1 dev = valide résultat)
- Projeter les résultats de 2-3 binômes pour comparaison
- Insister sur : **l'IA rate les COLLISIONS de contraintes** (quality=1 + expire)

---

## SLIDE 2.4 — Débrief Exercice

```
🎓 Leçons Sujet 2
─────────────────

Observation clé :
"L'IA pense aux règles ISOLÉES, pas aux interactions"

Edge cases fréquemment ratés :
❌ quality=0, sellIn=0 (collision plancher + expiration)
❌ quality=48 + Aged Brie expire (+2 → doit plafonner 50, pas 51)
❌ sellIn=5/6/10/11 pour Backstage (frontières +1/+2/+3)

Solution :
✅ Chain-of-thought FORCE la couverture exhaustive
✅ Demander explicitement "où DEUX règles s'appliquent"
✅ Tableau de cas AVANT génération code

📊 Preuve :
Zero-shot = 8 tests, rate 28 edge cases
Chain-of-thought = 28 tests, couvre 100% cas limites
```

**Note animateur :** Demander au groupe : "Qui a eu les 28 tests du premier coup avec zero-shot ?" (réponse attendue : personne)

---

**🔄 TRANSITION vers Module 3 :**  
> "Les bons prompts c'est bien. Mais il faut aussi gérer le **contexte** : quoi donner à l'IA, quoi omettre ? C'est la **context engineering**."

---

---

# MODULE 3 — Context Engineering

**Durée :** 45 min (10 min slides + 35 min pratique)  
**Exercices associés :** **SUJET_1** (diagnostic, 10 min) + **SUJET_3** (refactoring, 25 min)

---

## SLIDE 3.1 — Qu'est-ce que le contexte ?

```
📦 Contexte = Fenêtre de tokens
──────────────────────────────

Contexte inclut :
1️⃣ Historique conversation (messages précédents)
2️⃣ Fichiers collés dans prompt
3️⃣ Documentation référencée
4️⃣ Réponses IA précédentes

Limite typique :
• GPT-4 : ~8k tokens (≈ 6000 mots)
• Claude 3.5 : ~200k tokens (≈ 150k mots)
• Copilot : contexte fichier actif + outline workspace

⚠️ Problème : trop de contexte = dilution
✅ Solution : sélection intelligente
```

**Note animateur :** Montrer que 1 token ≈ 0.75 mot

---

## SLIDE 3.2 — Sélection du contexte pertinent

```
🎯 Quoi inclure dans le prompt ?
────────────────────────────────

Inclure :
✅ Code à modifier (fichier cible)
✅ Interfaces/contrats utilisés
✅ Tests existants (contrat attendu)
✅ Règles métier (spec, README)

Ne PAS inclure :
❌ Code non lié (autres features)
❌ Logs complets (extraire erreur uniquement)
❌ Historique Git
❌ Dépendances externes (sauf signature)

Exemple GildedRose :
Prompt refacto → inclure GildedRose.java + Item.java + tests
                → exclure Main.java, TexttestFixture.java
```

**Note animateur :** Analogie : contexte = "documents à mettre sur le bureau du dev"

---

## SLIDE 3.3 — RAG simplifié (Retrieval Augmented Generation)

```
🔍 RAG — Quand le contexte est trop vaste
──────────────────────────────────────────

Problème : codebase 100+ fichiers, limite tokens

Solution RAG :
1️⃣ Indexation sémantique (embeddings)
2️⃣ Recherche similarité avec query
3️⃣ Top-K résultats injectés dans contexte

Outils pratiques dev :
• GitHub Copilot → RAG automatique (workspace outline)
• Cursor → Index codebase, @-mention fichiers
• Continue.dev → RAG local

DIY simple :
grep + semantic search → coller top 3 fichiers pertinents
```

**Note animateur :** Ne pas approfondir RAG technique, juste montrer concept

---

## SLIDE 3.4 — Stratégies de découpe

```
✂️ Découper les Gros Prompts
────────────────────────────

Stratégie 1 : Pipeline séquentiel
  Prompt 1 → "Identifie méthodes trop longues"
  Prompt 2 → "Refactor méthode X uniquement [coller X]"
  Prompt 3 → "Valide que tests passent"

Stratégie 2 : Parallélisation
  Prompt A → "Tests pour Aged Brie"
  Prompt B → "Tests pour Backstage" (concurrent)
  Fusion manuelle des résultats

Stratégie 3 : Itération incrémentale
  Loop : "Refactor 1 smell → Tests → Commit → Suivant"

⚠️ Anti-pattern :
❌ "Refactor TOUT le code" → hallucinations garanties
```

**Note animateur :** Montrer qu'il faut guider l'IA étape par étape

---

## 🚀 EXERCICE PRATIQUE — SUJET_1 + SUJET_3

**Durée :** 35 min (10 min Sujet 1 + 25 min Sujet 3)

### Partie A — SUJET_1 (Diagnostic)

```
📋 Sujet 1 — Nettoyer test placeholder
─────────────────────────────────────

Durée : 10 min

Contexte :
Le test foo() est un placeholder sans valeur métier.

Exercice :
1. Identifier le problème (test nomme "foo", assert "fixme")
2. Prompt : "Remplace ce test par 5 tests métier expressifs"
   → Contexte fourni : GildedRose.java uniquement (pas de sur-contexte)
3. Valider que tests générés ont sens métier

Objectif pédagogique :
Montrer qu'un contexte clair (1 fichier + spec) > tout coller
```

**Note animateur :** Exercice rapide, juste pour démontrer gestion contexte minimale

---

### Partie B — SUJET_3 (Refactoring)

```
📋 Sujet 3 — Refactoring sous contrat
─────────────────────────────────────

Durée : 25 min

⚠️  PREREQUIS : Avoir tests characterization (Sujet 2) VERTS

Exercice :
1. Vérifier `mvn test` → 28 tests characterization passent
   (Si non fait, utiliser tests fournis dans repo)

2. Mauvais prompt (contexte insuffisant) :
   "Refactor updateQuality() pour simplifier"
   → Observer : l'IA change comportement (teste cassent)

3. Bon prompt (contexte complet) :
   "Voici updateQuality() [coller].
    Voici les 28 tests [coller résumé].
    Refactor SANS changer comportement.
    Contrainte : tests doivent rester verts."
   → Observer : l'IA garde comportement identique

4. Valider : `mvn test` → 28 tests toujours verts

Timing :
• 5 min : mauvais prompt + observer échec
• 15 min : bon prompt + validation tests
• 5 min : débrief
```

**Note animateur :**  
- Forcer exécution du mauvais prompt pour VOIR la régression
- Projeter diff avant/après pour montrer que comportement préservé

---

## SLIDE 3.5 — Débrief Exercice

```
🎓 Leçons Sujet 1 + 3
─────────────────────

Sujet 1 (Diagnostic) :
✅ Contexte minimal = réponse focalisée
❌ Trop de contexte = l'IA se perd (ajoute code non demandé)

Sujet 3 (Refactoring) :
✅ Tests dans contexte = filet sécurité explicite
✅ Contrainte "tests verts" = guide l'IA
❌ Sans tests dans prompt = l'IA ne sait pas ce qui doit rester identique

Règle d'or :
"Contexte = ce dont l'IA a besoin pour NE PAS se tromper"

Exemple vécu :
Prompt sans tests → l'IA change sellIn=5 en sellIn<=5 (bug silencieux)
Prompt avec tests → l'IA garde sellIn<6 (comportement original)
```

**Note animateur :** Demander au groupe : "Qui a eu tests verts du premier coup sans coller les tests dans le prompt ?"

---

**🔄 TRANSITION vers Module 4 :**  
> "On sait prompt et gérer contexte. Mais comment écrire du code que l'IA **ET** les humains comprennent ? C'est le **Clean Code augmenté**."

---

---

# MODULE 4 — Clean Code augmenté

**Durée :** 35 min (10 min slides + 25 min pratique)  
**Exercice associé :** **SUJET_4 — Modélisation (String magiques → Enum)**

---

## SLIDE 4.1 — Code lisible par humain = lisible par IA

```
📖 Clean Code à l'ère de l'IA
─────────────────────────────

Principe : L'IA "lit" code comme un humain
→ Nommage clair = prompts plus efficaces

Exemple :
❌ Mauvais :
   if (i.n.equals("Aged Brie")) { i.q++; }

✅ Bon :
   if (isAgedBrie(item)) { increaseQuality(item); }

Impact IA :
Prompt : "Ajoute log quand quality augmente"
→ Code ❌ : l'IA ne détecte pas i.q++ caché
→ Code ✅ : l'IA trouve increaseQuality() directement
```

**Note animateur :** Montrer que Clean Code facilite aussi travail IA

---

## SLIDE 4.2 — Règles Clean Code adaptées IA

```
🎯 Règles Prioritaires pour IA
──────────────────────────────

1️⃣ Nommage explicite
   ✅ calculateMonthlyRevenue()
   ❌ calc() ou process()

2️⃣ Méthodes courtes (< 20 lignes)
   → IA comprend mieux périmètre d'action

3️⃣ Constantes nommées
   ✅ MAX_QUALITY = 50
   ❌ Magic numbers éparpillés

4️⃣ Commentaires d'intention (pas "comment")
   ✅ // REGLE METIER : Backstage +3 si sellIn <= 5
   ❌ // Ajoute 1 à quality

5️⃣ Tests comme documentation
   → Test nommé = spec lisible par IA
```

**Note animateur :** Préciser que l'IA utilise commentaires comme contexte

---

## SLIDE 4.3 — Anti-patterns détectables par IA

```
🚨 Anti-patterns que l'IA Détecte Bien
──────────────────────────────────────

Long Method
  Prompt : "Identifie méthodes > 30 lignes et propose découpe"

Magic Strings/Numbers
  Prompt : "Liste tous les magic numbers et propose constantes"

Duplicated Code
  Prompt : "Trouve duplication et extrait méthode commune"

God Class
  Prompt : "Identifie responsabilités multiples dans cette classe"

⚠️ Limites IA :
❌ Détection architecture complexe (couplage inter-modules)
❌ Violation principes métier (domain-driven design)
❌ Performance (l'IA optimise rarement sans demande explicite)
```

**Note animateur :** Montrer que l'IA = outil de détection, pas remplacement revue code

---

## SLIDE 4.4 — Documentation augmentée

```
📝 Documenter pour Humain + IA
──────────────────────────────

Fichiers stratégiques :
1️⃣ README.md avec règles métier
   → Copier-coller dans prompts
   
2️⃣ ARCHITECTURE.md avec contraintes
   → Ex: "Ne jamais modifier Item.java (contrainte kata)"
   
3️⃣ CONVENTIONS.md avec patterns projet
   → Ex: "Tests paramétrés avec @CsvSource obligatoire"

4️⃣ ADR (Architecture Decision Records)
   → Ex: "Pourquoi on n'utilise pas Strategy pattern ici"

Impact :
Avec doc → Prompt = "Respecte CONVENTIONS.md [coller lien]"
Sans doc → Prompt = 10 lignes contraintes répétées à chaque fois
```

**Note animateur :** Montrer exemple README GildedRose (règles métier = prompt direct)

---

## 🚀 EXERCICE PRATIQUE — SUJET_4

**Durée :** 25 min  
**Fichier :** [SUJET_4_MODELISATION.md](SUJET_4_MODELISATION.md)

```
📋 Sujet 4 — String magiques → Enum
───────────────────────────────────

Contexte :
Code actuel utilise :
if (AGED_BRIE.equals(item.name)) { ... }
if (BACKSTAGE.equals(item.name)) { ... }

Problème : string magiques fragiles aux typos

Exercice :
1. Mauvais prompt :
   "Remplace les strings par un enum"
   → Observer : l'IA crée enum MAIS casse tests (name devient type)

2. Bon prompt (avec contraintes) :
   "Crée enum ItemType avec méthode from(String name).
    Garde item.name public (contrainte kata).
    Ajoute mapping centralisé string → enum.
    Tests existants ne doivent PAS casser."
   → Observer : enum + mapping + tests passent

3. Valider tests + ajouter tests mapping :
   • testItemTypeMapping_agedBrie()
   • testItemTypeMapping_unknownItem()

Timing :
• 5 min : mauvais prompt + observer casse
• 15 min : bon prompt + implémentation
• 5 min : validation + débrief
```

**Note animateur :**  
- Montrer le diff pour voir l'ajout : enum + from() + isXXX() qui utilisent enum
- Insister : contrainte kata "ne pas changer Item" = doit rester dans prompt

---

## SLIDE 4.5 — Débrief Exercice

```
🎓 Leçons Sujet 4
─────────────────

Sans contrainte explicite :
❌ L'IA crée enum → change Item.name en Item.type → casse tout

Avec contrainte Clean Code :
✅ L'IA crée mapping string → enum sans toucher Item
✅ Code devient type-safe : ItemType.from(name) vs string compare
✅ Extensible : ajouter CONJURED = 1 ligne dans enum

Règle générale :
"Code propre = IA propose refactor pertinents"
"Code sale = IA aggrave dettes techniques"

Exemple :
Code avec constantes centralisées → IA crée enum propre
Code avec strings éparpillés → IA propose enum bancal
```

**Note animateur :** Demander : "Qui a eu l'enum parfait du premier coup sans contrainte explicite ?" (réponse attendue : personne)

---

**🔄 TRANSITION vers Module 5 :**  
> "On a vu comment bien prompt, gérer contexte, écrire Clean Code. Maintenant : **intégrer IA dans workflow dev quotidien** (génération, TDD, review)."

---

---

# MODULE 5 — Workflow dev augmenté

**Durée :** 55 min (10 min slides + 45 min pratique)  
**Exercices associés :** **SUJET_5** (Encapsulation, 20 min) + **SUJET_6** (TDD Conjured, 25 min)

---

## SLIDE 5.1 — Cycle dev augmenté IA

```
🔄 Workflow Génération → Test → Review → Refactor
──────────────────────────────────────────────────

Workflow classique :
1. Écrire code
2. Écrire tests
3. Review
4. Refactor

Workflow augmenté IA :
1. Prompt → Générer code IA
2. Prompt → Générer tests IA
3. Review humain (critique, pas rewrite)
4. Prompt → Refactor IA

⚠️ Inversion dangereuse :
❌ Générer code → Générer tests (tests biaisés)
✅ Générer tests → Générer code (TDD)
```

**Note animateur :** Montrer schéma cyclique avec points validation humaine

---

## SLIDE 5.2 — Tests-first avec IA (TDD augmenté)

```
🧪 TDD avec IA
──────────────

Cycle TDD classique :
🔴 Test rouge → 🟢 Code vert → 🔵 Refactor

Cycle TDD + IA :
🔴 Prompt tests → Valider compilation → Valider échec
🟢 Prompt code minimal → Valider tests verts
🔵 Prompt refactor → Valider tests restent verts

⚠️ Pièges fréquents :
❌ L'IA génère code + tests ensemble (pas de rouge)
❌ L'IA sur-ingénierie (Strategy pattern pour 1 cas)

✅ Solution :
3 prompts séparés (forcer cycle)
Insister "code MINIMAL" dans prompt vert
```

**Note animateur :** Montrer que séparer prompts = forcer discipline TDD

---

## SLIDE 5.3 — Review de code IA

```
👀 Review Code Généré par IA
────────────────────────────

Checklist systématique :
✅ Tests passent (obligatoire)
✅ Code compile sans warning
✅ Comportement = spec demandée
✅ Pas de régression (tests anciens verts)
✅ Lisibilité humaine (nommage clair)
✅ Pas de sur-ingénierie (YAGNI)
✅ Cohérence architecture projet

❌ Ne JAMAIS accepter aveuglement :
• "Tests verts" ≠ "code correct"
• L'IA peut générer tests biaisés
• Hallucinations possibles (API inexistante)

🎯 Règle d'or :
"Si tu ne comprends pas le code généré, ne le commit pas"
```

**Note animateur :** Montrer exemple de test biaisé (test qui valide comportement faux)

---

## SLIDE 5.4 — Refactoring incrémental

```
♻️  Refactor Sécurisé avec IA
─────────────────────────────

Stratégie petit pas :
1️⃣ Isoler 1 smell (ex: Long Method)
2️⃣ Prompt : "Extrait méthode pour bloc lignes 45-60"
3️⃣ Valider tests verts
4️⃣ Commit
5️⃣ Répéter pour smell suivant

⚠️ Anti-pattern :
❌ "Refactor toute la classe" → risque régression
❌ Refactor sans tests → aveuglement

✅ Pattern gagnant :
Tests characterization (Sujet 2)
  ↓
Refactor 1 méthode (Sujet 3)
  ↓
Tests restent verts (preuve non-régression)
  ↓
Commit atomique
  ↓
Suivant
```

**Note animateur :** Insister sur commits atomiques = facilite rollback si problème

---

## 🚀 EXERCICE PRATIQUE — SUJET_5 + SUJET_6

**Durée :** 45 min (20 min Sujet 5 + 25 min Sujet 6)

### Partie A — SUJET_5 (Encapsulation)

```
📋 Sujet 5 — Encapsulation et invariants
────────────────────────────────────────

Durée : 20 min

Contexte :
Item.java a des attributs publics → violation encapsulation

Exercice :
1. Identifier risque : item.quality = -100 compile ✅ mais bug métier ❌

2. Prompt (génération + review) :
   "Encapsule quality/sellIn avec getters.
    Ajoute méthode adjustQuality(delta, min, max) qui garantit bornes.
    Tests existants ne doivent PAS casser."

3. Review humain :
   • Vérifier getters présents
   • Vérifier adjustQuality() borne bien à [0, 50]
   • Valider `mvn test` → 63 tests verts

4. Test invariants longue durée :
   Prompt : "Teste que quality reste [0, 50] après 100 jours"
   → ItemInvariantsTest avec loop 100 itérations

Timing :
• 5 min : identification problème + prompt
• 10 min : implémentation + review
• 5 min : tests invariants + validation
```

**Note animateur :**  
- Montrer que review humain = vérifier logique métier (bornes 0-50)
- Tests longue durée = détectent bugs accumulation

---

### Partie B — SUJET_6 (TDD Conjured)

```
📋 Sujet 6 — Ajouter Conjured en TDD
────────────────────────────────────

Durée : 25 min

⚠️  Exercice TDD strict : 3 prompts séparés obligatoires

Contexte :
Feature Conjured pas implémentée (TODO dans code)
Règle : degrade quality 2x plus vite (avant: -2/jour, expire: -4/jour)

🔴 ÉTAPE 1 — Tests rouges (5 min) :
Prompt : "Écris UNIQUEMENT tests pour Conjured [spec].
          Ne modifie AUCUN code production."
→ Valider : tests compilent + ÉCHOUENT

🟢 ÉTAPE 2 — Code minimal vert (15 min) :
Prompt : "Voici tests rouges [coller].
          Implémente MINIMUM pour passer vert.
          Ne refactorise PAS encore."
→ Valider : 67 tests verts (63 anciens + 4 nouveaux)

🔵 ÉTAPE 3 — Refactor (5 min) :
Prompt : "Identifie duplications. Propose refactor si pertinent."
→ Valider : tests restent verts

Objectif pédagogique :
Montrer que 3 prompts séparés FORCE cycle TDD
(sans ça, l'IA saute direct au code)
```

**Note animateur :**  
- **BLOCKER** : interdire passage à étape 2 tant que tests pas rouges
- Projeter résultats `mvn test` à chaque étape pour prouver cycle
- Demander à 1-2 binômes de montrer leur code minimal (souvent = 2 appels decreaseQuality)

---

## SLIDE 5.5 — Débrief Exercice

```
🎓 Leçons Sujet 5 + 6
─────────────────────

Sujet 5 (Encapsulation) :
✅ Review humain détecte : l'IA a-t-elle bien borné quality ?
✅ Tests invariants longue durée = sécurité supplémentaire
❌ Sans review : l'IA peut oublier cas Sulfuras (quality=80 ≠ [0,50])

Sujet 6 (TDD Conjured) :
✅ 3 prompts séparés = discipline TDD respectée
✅ Code minimal = 2 appels decreaseQuality() (pas Strategy pattern)
❌ Sans séparation : l'IA génère code + tests → pas de preuve TDD

Règles workflow :
1. Tests AVANT code (Sujet 6)
2. Review critique APRÈS génération (Sujet 5)
3. Validation objective = tests verts (les 2 sujets)
4. Commit atomique (1 feature = 1 commit)
```

**Note animateur :** Demander au groupe : "Qui a eu envie de skip l'étape rouge et demander code direct ?" (honnêteté : beaucoup lèvent la main)

---

**🔄 TRANSITION vers Module 6 :**  
> "On a vu workflow théorique. Maintenant : **cas pratiques réels** que vous rencontrerez dans vos projets."

---

---

# MODULE 6 — Cas pratiques

**Durée :** 20 min (10 min slides + 10 min démo/discussion)  
**Format :** Pas d'exercice codé, discussion guidée + démo rapide

---

## SLIDE 6.1 — Refacto legacy (retour d'expérience)

```
🏚️ Cas 1 — Refactoring Legacy Code
───────────────────────────────────

Situation typique :
• 2000 lignes, 0 test, logique métier enfouie
• Deadline : 2 semaines pour ajouter feature

Workflow augmenté IA :
1️⃣ Characterization tests (IA + validation) → 2 jours
   Prompt : "Liste cas limites puis génère tests paramétrés"
   
2️⃣ Refactor incrémental (IA guidé) → 1 semaine
   Loop : "Extrait méthode X" → Tests verts → Commit → Suivant
   
3️⃣ Nouvelle feature en TDD (IA discipliné) → 2 jours
   Cycle : Test rouge → Code vert → Refactor

Gain mesuré :
Sans IA : 4-6 semaines (fear-driven development)
Avec IA : 2 semaines (tests = confiance)
```

**Note animateur :** Partager retour d'expérience projet réel si dispo

---

## SLIDE 6.2 — Génération feature from scratch

```
🆕 Cas 2 — Nouvelle Feature
───────────────────────────

Situation :
Développer module authentification OAuth2

Workflow :
1️⃣ Spec → Tests (TDD)
   Prompt : "Voici spec OAuth2 [RFC 6749 extraits].
             Génère tests pour:
             - Authorization code flow
             - Token refresh
             - Error handling"

2️⃣ Implémentation guidée
   Prompt : "Implémente pour passer ces tests [coller].
             Utilise library Spring Security OAuth2."

3️⃣ Sécurité review
   Prompt : "Analyse ce code OAuth2. Liste vulnérabilités potentielles."

⚠️ Limites IA :
❌ Sécurité complexe (timing attacks, crypto)
→ Review expert humain obligatoire
```

**Note animateur :** Montrer que domaines critiques (sécu, finance) = IA assist, pas auto

---

## SLIDE 6.3 — Debug assisté IA

```
🐛 Cas 3 — Debug avec IA
────────────────────────

Situation : Bug production, stacktrace cryptique

Workflow classique :
1. Lire stacktrace → 10 min
2. Chercher cause root → 2h
3. Fixer → 30 min

Workflow IA-assisté :
1️⃣ Prompt diagnostic :
   "Voici stacktrace [coller].
    Voici code concerné [coller 3 fichiers].
    Quelle est cause probable ?"
   → IA : "NullPointerException ligne 45, item.name non initialisé"

2️⃣ Prompt solution :
   "Propose 3 solutions avec trade-offs"
   → IA : "1) Null check, 2) Optional<>, 3) Validation constructeur"

3️⃣ Implémentation + test
   → TDD : test reproduit bug → fix → test vert

Gain : 2h → 30 min (diagnostic accéléré)
```

**Note animateur :** Montrer exemple de stacktrace → prompt → diagnostic correct

---

## SLIDE 6.4 — Anti-patterns à éviter

```
❌ Erreurs Fréquentes avec IA
─────────────────────────────

1️⃣ Copier-coller aveugle
   L'IA génère code → tu commit sans lire
   → Risque : hallucinations, sécurité

2️⃣ Prompt trop vague
   "Fais un truc pour les erreurs"
   → L'IA devine (mal)

3️⃣ Ignorer les tests
   "Génère la feature directement"
   → Pas de filet sécurité

4️⃣ Sur-utilisation
   Demander à l'IA de décider architecture
   → C'est TON rôle, pas celui de l'IA

5️⃣ Sous-utilisation
   "L'IA c'est de la triche"
   → C'est un outil, comme IDE ou debugger
```

**Note animateur :** Ouvrir débat : "Quelles erreurs vous avez faites avec IA ?"

---

## 🎤 DISCUSSION OUVERTE

**Durée :** 10 min

```
💬 Retours d'Expérience + Questions
───────────────────────────────────

Questions guidées :
1. "Quelle pratique vous allez appliquer dès demain ?"
2. "Quel est le plus gros risque selon vous ?"
3. "Comment convaincre équipe d'adopter ces pratiques ?"

Partage animateur :
• Retour projet réel (si applicable)
• Patterns qui marchent dans votre contexte
• Outils recommandés (Copilot, Cursor, Continue)

Action items :
✅ Tester 1 sujet sur votre codebase cette semaine
✅ Documenter règles craft dans README (prompt direct)
✅ Partager learnings en équipe (retro, lunch & learn)
```

**Note animateur :** Noter questions non répondues pour follow-up

---

---

# 📋 ANNEXES ANIMATEUR

## Checklist préparation dojo

**Avant le dojo :**
- [ ] Cloner repo GildedRose configuré (Maven, Java)
- [ ] Tester tous les sujets (vérifier mvn test passe)
- [ ] Préparer environnement IA (Copilot, ChatGPT, Claude)
- [ ] Imprimer cheat sheet prompts (1 par participant)

**Matériel requis :**
- [ ] Projecteur pour slides + live coding
- [ ] Accès Git repo pour participants
- [ ] IDE configuré (VS Code + Copilot ou IntelliJ)
- [ ] Backup : solutions pré-codées si problème technique

**Timing checkpoints :**
- [ ] 1h00 : fin Module 2 (Sujet 2 terminé)
- [ ] 1h45 : fin Module 3 (Sujet 1 + 3 terminés)
- [ ] 2h20 : fin Module 4 (Sujet 4 terminé)
- [ ] 3h15 : fin Module 5 (Sujet 5 + 6 terminés)
- [ ] 3h30 : conclusion + questions

## Adaptations selon niveau groupe

**Groupe junior (peu d'xp craft) :**
- Ajouter 15 min sur TDD/refactoring basics avant Module 5
- Simplifier Sujet 4 (skip enum, juste constantes)
- Pair programming obligatoire (1 senior + 1 junior)

**Groupe senior (xp craft solide) :**
- Réduire slides théorie (-20 min)
- Ajouter Sujet 7 (hygiene pom, CI/CD) → +15 min
- Discussion avancée : IA + architecture, property-based testing

**Format court (2h) :**
- Garder : Module 1, 2, 3
- Exercices : Sujet 2 (characterization) + Sujet 3 (refacto)
- Skip : Module 4, 5, 6
- Conclusion : liste ressources pour continuer

## Ressources complémentaires

**Documentation officielle :**
- [GildedRose Kata](https://github.com/emilybache/GildedRose-Refactoring-Kata)
- [JUnit 5 Parameterized Tests](https://junit.org/junit5/docs/current/user-guide/#writing-tests-parameterized-tests)

**Lectures recommandées :**
- "Working Effectively with Legacy Code" - Michael Feathers
- "Refactoring" - Martin Fowler
- "Test Driven Development" - Kent Beck

**Communautés :**
- Software Crafters Slack
- Reddit r/ExperiencedDevs
- Discord AI-assisted development

---

## Notes de fin

**Feedback participants :**
Utilisez formulaire pour recueillir :
- Clarté des concepts (1-5)
- Utilité des exercices (1-5)
- Rythme du dojo (trop lent / bon / trop rapide)
- Suggestions d'amélioration

**Métriques succès :**
- 80%+ participants appliquent 1 technique dans semaine suivante
- 0 abandon pendant dojo (engagement)
- Note moyenne satisfaction ≥ 4/5

**Améliorations continues :**
- Collecter exemples projets participants
- Mettre à jour avec nouvelles versions LLM
- Ajouter cas pratiques domaines spécifiques (mobile, embedded, etc.)

---

**FIN DE LA PRÉSENTATION**

🎯 Objectif atteint : Participants maîtrisent prompting, context engineering, et workflow dev augmenté IA avec pratique concrète GildedRose.
