# organisation-chambres

Emre YILDIZ, Warda TOUAT

La méthode main est dans la classe ui.Main (interface texte). L'interface graphique se lance avec ui.MainApp. Le fichier groupe.txt est un exemple de groupe (celui du sujet).

Programme pour organiser les chambres:

Supposons qu'on a N personnes qui veulent se partager N chambres.

Comment optimiser cette situation, pour que:

Chaque personnes obtiennent la chambre qu'elles veulent sans jalousie.



## Deroulement



Le programme aide a resoudre cette situation avec un algorithme, ensuite laisse à l'utilisateur d'echanger les chambres à la fin.

Elle est aussi optimisé pour la situation de jalousie: une personne B est jalouse si quelqu'un qu'elle n'aime pas a obtenu une chambre qu'elle préfère à la sienne. On considere dans ce cas que la personne B est jalouse.



# Utiliser le programme



## Prérequis



Avoir au minimum Java JDK 21,

Installer Maven

Si vous voulez utiliser avec Eclipse: Une version recente de Eclipse



## Utiliser avec l'invite de commande cmd

Decompresser le fichier zip

Ouvrir un invite de commande: cmd

Se positionner en changant de repertoire, en utilisant la commande cd, venir sur le fichier qui contient pom.xml

Apres avoir fait cela, taper dans l'ordre dans le cmd


mvn javafx:run


Le programme est lancé

Si vous preferrez la version texte dans l'invite de commande:

```
mvn compile
```

Partie 1 (sans fichier) :

```
java -cp target/classes ui.Main
```

Partie 2 (avec un fichier) :

```
java -cp target/classes ui.Main groupe.txt
```

## Utiliser avec eclipse

Decompresser le fichier zip

File > Import… > Maven > Existing Maven Projects > Next

Browse… : choisir le dossier du projet, celui qui contient pom.xml

vérifier que pom.xml soit coché, puis cliquer sur Finish.


Pour executer la methode main pour utiliser le programme:
Dans vos fichier ouvrir src/main/java/ui/Main.java et l'exectuer, les etapes a suivre s'affiche dans le console

Interface graphique sous Eclipse : clic droit sur le projet > Run As > Maven build..., écrire javafx:run dans Goals, puis Run.

Etapes a suivre:
- Saisie du nombre de personnes (1 à 26), qui vont etre nommées A, B, C...
- Menu 1 : ajout de relations "ne s'aiment pas" et des préférences (ex : A 1 2 3)
- Verification que chaque personne a des préférences complètes
- Affectation automatique avec l'algorithme naïf
- Menu 2 : échange des chambres de deux personnes et affichage du nombre de jaloux
- Affichage de l'affectation après chaque action (format conforme A:1)

## Partie 2 (avec un fichier)
Pour lancer le programme en mode texte avec un fichier de groupe :

Indiquez le chemin du fichier dans *Run Configurations > Arguments* sous Eclipse (par exemple `groupe.txt`).
Le menu propose quatre options : afficher l'affectation, résolution automatique, sauvegarder la solution et fin.
En cas d'erreur dans le fichier, le programme indique la ligne concernée, après qu'il ait détecté l'erreur, et s'arrête.

Format du fichier (voir l'exemple groupe.txt) : une ligne par élément, terminée par un point, dans cet ordre :

```
personne(A).                   une ligne par personne
chambre(c1).                   une ligne par chambre (autant que de personnes)
deteste(A,B).                  une ligne par relation "ne s'aiment pas"
preferences(A,c1,c2,c3,c4).    la personne puis ses chambres, de la préférée à la moins préférée
```



## Organisation du code
- model : les données (Personne, Groupe, Affectation)
- service : les calculs et les fichiers (CalculJalousie, AlgorithmeNaif, OptimiseurChambres, GestionFichier)
- ui : l'interface
  - Main : lance la partie 1 (MenuManuel) sans argument, ou la partie 2 (MenuFichier) avec un fichier
  - MainApp et MainController : l'interface graphique JavaFX

## Algorithme
L'algorithme expliqué dans la consigne est mplémenté (la méthode resoudreAleatoire de OptimiseurChambres): on prend la solution naïve, ensuite on effectue k échanges au hasard entre une personne et une autre personne  qu'elle déteste, et on garde l'échange uniquement s'il fait baisser le nombre de personnes jalouses, donc si: le nombre de personnes jalouses baisse: on garde l'échange, sinon on l'annule.
Notre algorithme amélioré (méthode optimiser, utilisée par l'option 2 du menu) est un recuit simulé. Comme l'algorithme du sujet, il part de la solution naïve et échange les chambres de deux personnes au hasard. Si l'échange ne fait pas augmenter le nombre de jaloux, on le garde. S'il le fait augmenter, on le garde quand même de temps en temps, de moins en moins souvent au fil du temps. Cela évite de rester bloqué sur une solution qu'un seul échange ne peut plus améliorer.

Pour aller plus vite, on ne recalcule pas la jalousie de tout le groupe après un échange : seules les deux personnes qui échangent et les personnes qui les détestent peuvent changer.

On relance le recuit plusieurs fois en repartant de la meilleure solution trouvée. On s'arrête après 5 essais de suite sans amélioration, ou après environ 3 secondes.

Comparaison sur des groupes générés au hasard (nombre moyen de jaloux sur 5 groupes) :

| Personnes | Solution naïve | Algorithme du sujet | Notre algorithme |
|---|---|---|---|
| 12 | 8,8 | 6,8 | 3,8 |
| 26 | 16,8 | 12,0 | 5,4 |
| 50 | 30,8 | 24,8 | 7,4 |
| 100 | 62,2 | 47,2 | 14,6 |

Sur 300 petits groupes (jusqu'à 8 personnes), on a comparé avec toutes les affectations possibles : notre algorithme trouve à chaque fois le minimum.
Le programme ComparaisonAlgorithmes (dans src/test/java/service) permet de refaire ce tableau (les résultats varient un peu d'un lancement à l'autre, car l'algorithme utilise le hasard).

## Fonctionnalités réalisées
- Partie 1 : saisie du groupe à la main, affectation naïve, échange de chambres et nombre de jaloux
- Gestion des erreurs : option inexistante, personne inconnue, chambres invalides, saisie non numérique
- Lecture du fichier avec vérification des erreurs (ordre, point final, doublons, noms inconnus, nombre de personnes = nombre de chambres)
- Sauvegarde de la solution avec les lignes affectation(...) à la fin
- Résolution automatique
- Interface graphique JavaFX (mvn javafx:run)
- Tests JUnit (mvn test)
## Fonctionnalités manquantes
Pour les grands groupes, on peut pas garantir que la solution trouvée soit la meilleure possible. C'est une contrepartie car sinon la complexité serait  exponentielle commencera a être très longue a partir de plus que 15 personnes.
Le fichier de sauvegarde ne peut pas etre relu par le programme
