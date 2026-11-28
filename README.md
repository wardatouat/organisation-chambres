# organisation-chambres

Emre YILDIZ, Warda TOUAT

Programme pour organiser les chambres:

Supposons qu'on a N personnes qui veulent se partager N chambres.

Comment optimiser cette situation, pour que:

Chaque personnes obtiennent la chambre qu'elles veulent sans jalousie.



## Deroulement



Le programme aide a resoudre cette situation avec un algorithme, ensuite laisse à l'utilisateur d'echanger les chambres à la fin.

Elle est aussi optimisé pour la situation de jalousie: une personne A obtient une chambre que la personne B voulait mais qu'elle n'a pas pu obtenir car elle ne l'aime pas. On considere dans ce cas que la personne B est jalouse.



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
Menu texte : mvn compile puis java -cp target/classes Main

## Utiliser avec eclipse

Decompresser le fichier zip

File > Import… > Maven > Existing Maven Projects > Next

Browse… : choisir le dossier du projet, celui qui contient pom.xml

vérifier que pom.xml est coché, puis cliquer sur Finish.



Dans vos fichier ouvrir src/main/java et l'exectuer, les etapes a suivre s'affiche dans le console

##
Etapes a suivre:
- Vous pouvez utiliser TestMain pour tester le programme.
- Saisie du nombre de personnes (1 à 26), qui vont etre nommées A, B, C...
- Menu 1 : ajout de relations "ne s'aiment pas" et des préférences (ex : A 1 2 3)
- Verification que chaque personne a des préférences complètes
- Affectation automatique avec l'algorithme naïf
- Menu 2 : échange des chambres de deux personnes et affichage du nombre de jaloux
- Affichage de l'affectation après chaque action (format conforme A:1)


## Fonctionnalités réalisés:
Gestion des erreurs : option inexistante, personne inconnue, chambres invalides, saisie non numérique adaptée au cas
interface graphique JavaFX (mvn javafx:run)


## Fonctionnalités manquantes
- Algorithme mieux que l'algorithme naïf (partie 2)
- Lecture du groupe et puis sauvegarde de la solution (partie 2)





