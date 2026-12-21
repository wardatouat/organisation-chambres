# organisation-chambres

**Auteurs :** Emre YILDIZ, Warda TOUAT  
**Cours :** Programmation Avancée et Algorithmes (L3 Informatique)

---

## 1. Présentation du projet

Ce programme permet d'organiser l'attribution de **N chambres** à un groupe de **N personnes** en minimisant le nombre de **personnes jalouses**.

Une personne *A* est considérée comme **jalouse** lorsqu'une personne *B* qu'elle déteste obtient une chambre qu'elle préfère à la sienne. Le **coût** d'une affectation correspond au nombre total de personnes jalouses dans le groupe (une personne jalouse de plusieurs voisins ne compte que pour `1`).

Le projet couvre :
* **Partie 1 :** saisie manuelle du groupe et recherche manuelle d'une meilleure affectation par échanges de chambres.
* **Partie 2 :** importation/exportation du groupe via fichier texte avec validation complète et résolution automatique optimisée.
* **Bonus :** interface graphique **JavaFX** complète (`mvn javafx:run`).

---

## 2. Prérequis

* **Java JDK 23** minimum
* **Maven**
* *(Optionnel)* **Eclipse** (version récente) ou **VS Code**

---

## 3. Points d'entrée du programme

* **Console (point d'entrée principal — Parties 1 et 2) :** `Main` (`src/main/java/Main.java`)
  * Sans argument : lance le mode manuel (**Partie 1**).
  * Avec un chemin de fichier en argument : charge le groupe et lance le menu à 4 options (**Partie 2**).
* **Interface graphique JavaFX (bonus) :** `ui.MainApp` (`src/main/java/ui/MainApp.java`)

---

## 4. Compilation et exécution

Ouvrez un terminal dans le dossier contenant `pom.xml`, puis compilez le projet :

```bash
mvn clean compile
```

### A. Mode console — Partie 1 (saisie manuelle)

```bash
java -cp target/classes Main
```

**Étapes à suivre :**
* Saisir le nombre de personnes (de `1` à `26`), nommées automatiquement `A`, `B`, `C`, ...
* **Menu 1 (configuration) :** ajouter les relations « ne s'aiment pas » et les préférences de chaque personne (ex. `A 1 2 3`).
* Vérifier que chaque personne possède une liste complète de préférences.
* L'affectation initiale est générée automatiquement avec l'algorithme naïf.
* **Menu 2 (affectation) :** échanger manuellement les chambres de deux personnes et afficher le nombre de personnes jalouses.
* Consulter l'affectation mise à jour après chaque action (au format conforme `A:1`).

### B. Mode console — Partie 2 (avec fichier texte)

```bash
java -cp target/classes Main chemin/vers/fichier.txt
```

**Étapes à suivre :**
* Passer obligatoirement le chemin du fichier texte en argument de la ligne de commande.
* En cas d'erreur dans le fichier, corriger la ligne indiquée par le message d'erreur.
* **Option `1` :** afficher l'affectation actuelle (`Personne:Chambre`) et son coût (nombre de personnes jalouses).
* **Option `2` :** lancer la résolution automatique (`OptimiseurChambres.optimiser(groupe, 30)`) et consulter le nouveau coût.
* **Option `3` :** sauvegarder la solution actuelle dans un nouveau fichier texte différent du fichier d'entrée.
* **Option `4` :** quitter proprement le programme.

### C. Interface graphique JavaFX (bonus)

```bash
mvn javafx:run
```

**Étapes à suivre :**
* **Configuration :** créer un groupe manuellement (1 à 26 personnes) ou charger un fichier texte existant via le bouton **Charger**.
* **Relations :** sélectionner deux personnes et ajouter les relations « ne s'aiment pas ».
* **Préférences :** sélectionner une personne et saisir son ordre de préférence des chambres (ex. `2, 1, 3, 4`).
* **Affectation :** cliquer sur **Générer l'affectation** pour lancer l'optimisation automatique.
* **Résultat :** consulter la répartition (les personnes jalouses et le coût total) et effectuer si besoin des échanges manuels via les menus déroulants.
* Revenir sur **Configuration** pour enregistrer le résultat avec le bouton **Sauvegarder**.

### D. Utilisation avec Eclipse

**Étapes à suivre :**
* Décompresser l'archive `.zip`.
* Aller dans `File > Import... > Maven > Existing Maven Projects > Next`.
* Cliquer sur `Browse...` et sélectionner le dossier du projet contenant `pom.xml`.
* Vérifier que `pom.xml` est coché, puis cliquer sur `Finish`.
* Exécuter `Main.java` (sans argument pour la Partie 1, ou en ajoutant le chemin du fichier dans `Run Configurations > Arguments` pour la Partie 2), ou `ui.MainApp` pour lancer l'interface graphique.

---

## 5. Format des fichiers texte (Partie 2)

Le fichier d'entrée doit respecter l'ordre strict des 4 sections suivantes, chaque ligne se terminant par un point final `.` et n'utilisant que des noms alphanumériques (`a-z`, `A-Z`, `0-9`) sans doublons :

```text
personne(A).
personne(B).
personne(C).
chambre(c1).
chambre(c2).
chambre(c3).
deteste(A,B).
preferences(A,c1,c2,c3).
preferences(B,c1,c3,c2).
preferences(C,c3,c2,c1).
```

Lors de la sauvegarde (option `3` ou bouton **Sauvegarder**), le fichier généré reprend le même format suivi des lignes d'affectation à la fin :

```text
affectation(A,c1).
affectation(B,c3).
affectation(C,c2).
```

---

## 6. Algorithmes implémentés

### 1. Affectation initiale — `service.AlgorithmeNaif`
Attribue les chambres de façon gloutonne : chaque personne, dans l'ordre du groupe, reçoit sa chambre préférée encore libre (sans tenir compte des relations).

### 2. Algorithme aléatoire du sujet — `service.OptimiseurChambres.resoudreAleatoire(groupe, k)`
Part de la solution naïve et effectue `k` tentatives d'échange entre une personne `p` tirée au hasard et un voisin `q` qu'elle déteste. L'échange n'est conservé que s'il réduit strictement le nombre de personnes jalouses.

### 3. Algorithme amélioré utilisé en résolution automatique — `service.OptimiseurChambres.optimiser(groupe, 30)`
Implémente une **descente locale complète avec redémarrages aléatoires** (*multi-start local search*) :
1. Part de l'affectation naïve, puis teste **systématiquement toutes les paires de personnes `(p, q)`** possibles.
2. À chaque itération, applique le meilleur échange qui réduit strictement le coût jusqu'à atteindre un minimum local.
3. Pour éviter de rester bloqué sur un minimum local, répète cette descente locale à partir de **30 affectations aléatoires**.
4. S'arrête immédiatement dès qu'une solution de coût `0` est trouvée, sinon retourne la meilleure affectation découverte sur l'ensemble des essais.

**Pourquoi il est meilleur que l'algorithme naïf :** il explore de manière exhaustive tout le voisinage par échanges de paires (au lieu de tirages aléatoires isolés) et diversifie les points de départ grâce aux redémarrages multiples.

---

## 7. Architecture du projet

```text
src/main/
├── java/
│   ├── Main.java                      # Point d'entrée console (Parties 1 et 2)
│   ├── model/
│   │   ├── Personne.java              # Nom, préférences strictes et relations
│   │   ├── Groupe.java                # Personnes, chambres et graphe des incompatibilités
│   │   └── Affectation.java           # Bijection personne -> chambre et échanges
│   ├── service/
│   │   ├── AlgorithmeNaif.java        # Construction gloutonne initiale
│   │   ├── CalculJalousie.java        # Détection de jalousie et calcul du coût
│   │   ├── GestionFichier.java        # Lecture/validation et sauvegarde texte
│   │   └── OptimiseurChambres.java    # Algorithme aléatoire + optimisation améliorée
│   └── ui/
│       ├── Menu.java                  # Interface console (Parties 1 et 2)
│       ├── MainApp.java               # Lancement de l'application JavaFX
│       └── MainController.java        # Contrôleur de l'interface graphique
└── resources/
    ├── css/style.css                  # Thème sombre de l'interface JavaFX
    └── fxml/interface.fxml            # Structure des écrans JavaFX
```

---

## 8. Fonctionnalités réalisées

* Saisie manuelle complète du groupe et recherche manuelle.
* Lecture et validation stricte des fichiers texte (syntaxe, point final, ordre des mots-clés, noms alphanumériques, absence de doublons y compris sur les relations symétriques, égalité du nombre de personnes et de chambres, complétude des préférences) avec messages d'erreur numérotés par ligne.
* Sauvegarde de la solution courante dans un fichier distinct du fichier d'entrée.
* Résolution automatique optimisée (`OptimiseurChambres.optimiser`).
* Gestion robuste des erreurs et exceptions (`IOException`, `FileNotFoundException`, `InputMismatchException`, `NumberFormatException`, `IllegalArgumentException`, choix de menu invalides).
* Documentation Javadoc complète.
* Interface graphique JavaFX fonctionnelle.

