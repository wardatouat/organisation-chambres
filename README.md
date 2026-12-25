# organisation-chambres

Emre YILDIZ, Warda TOUAT

Programme pour organiser les chambres:

Supposons qu'on a N personnes qui veulent se partager N chambres.

Comment optimiser cette situation, pour que:

Chaque personnes obtiennent la chambre qu'elles veulent sans jalousie.



## Deroulement



Le programme aide a resoudre cette situation avec un algorithme, ensuite laisse à l'utilisateur d'echanger les chambres à la fin.

Elle est aussi optimisé pour la situation de jalousie: une personne B est jalouse si quelqu'un qu'elle n'aime pas a obtenu une chambre qu'elle préfère à la sienne. On considere dans ce cas que la personne B est jalouse.



# Utiliser le programme



## Prérequis



Avoir au minimum Java JDK 23,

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
Menu texte : mvn compile
puis
java -cp target/classes Main              (partie 1, sans fichier) ou alors 
java -cp target/classes Main groupe.txt   (partie 2, avec un fichier)

## Utiliser avec eclipse

Decompresser le fichier zip

File > Import… > Maven > Existing Maven Projects > Next

Browse… : choisir le dossier du projet, celui qui contient pom.xml

vérifier que pom.xml soit coché, puis cliquer sur Finish.


Pour executer la methode main pour utiliser le programme:
	Dans vos fichier ouvrir src/main/java/Main.java et l'exectuer, les etapes a suivre s'affiche dans le console

##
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



## Algorithme
L'algorithme du sujet est implémenté : on effectue k échanges au hasard entre une personne et quelqu'un qu'elle déteste, et on garde seulement l'échange s'il fait baisser le coût.

Notre algorithme amélioré part de la solution naïve, essaie tous les échanges possibles entre deux personnes et applique le meilleur.

Il recommence jusqu'à ce qu'il ne peut plus améliorer, puis il refait tout ça 30 fois en partant d'affectations aléatoires, et garde la meilleure.

C'est mieux que l'algorithme du sujet, qui n'essaie des échanges qu'au hasard.

## Fonctionnalités réalisées
- Partie 1 : saisie du groupe à la main, affectation naïve, échange de chambres et nombre de jaloux
- Gestion des erreurs : option inexistante, personne inconnue, chambres invalides, saisie non numérique
- Lecture du fichier avec vérification des erreurs (ordre, point final, doublons, noms inconnus, nombre de personnes = nombre de chambres)
- Sauvegarde de la solution avec les lignes affectation(...) à la fin
- Résolution automatique
- Interface graphique JavaFX (mvn javafx:run)
- Tests JUnit (mvn test)
## Fonctionnalités manquantes
Le programme peut ralentir avec un nombre de personnes tres haute. Pas recommendé pour > que 100 personnes.
Le fichier de sauvegarde ne peut pas être relu par le programme
