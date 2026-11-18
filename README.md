# 2D game

Jeu 2D en Java écrit de zéro, sans bibliothèque externe (uniquement Swing/AWT et Java Sound).

Tu incarnes un ferrailleur qui explore une carte vue de dessus, poursuivi par vingt monstres qui convergent vers toi grâce à un champ de distances (parcours en largeur sur le graphe de la carte).

## Prérequis

- **JDK 25 ou plus récent** (testé avec OpenJDK 27.0.1.1)
- Un environnement graphique (le jeu ouvre une fenêtre Swing)
- Des haut-parleurs ou un casque si tu veux la musique de fond

Vérifie ta version :

```bash
java -version
```

## Lancer le jeu

Depuis la racine du projet :

```bash
mkdir -p out && javac -d out $(find src -name "*.java") && cp -r src/res out/
java -cp out main.Main
```

> La copie de `src/res` dans `out/` est indispensable : les images, la carte et la musique sont chargées depuis le classpath (`/res/...`).

Sous Windows (PowerShell) :

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName; Copy-Item -Recurse -Force src/res out/
java -cp out main.Main
```

Depuis un IDE (IntelliJ, VS Code…), marque `src` comme dossier source et exécute la classe `main.Main`.

## Commandes

Les touches sont prévues pour un clavier **AZERTY** :

| Touche        | Action                |
|---------------|-----------------------|
| `Z`           | Monter                |
| `Q`           | Aller à gauche        |
| `S`           | Descendre             |
| `D`           | Aller à droite        |
| Clic gauche   | Tirer vers le curseur |
| Molette       | Changer d'arme        |
| `F3`          | Afficher les FPS      |

Les diagonales fonctionnent en combinant deux touches (ex. `Z` + `D`). Maintenir le clic gauche tire en continu, au rythme de l'arme.
Pour quitter, ferme la fenêtre.

> Si rien ne bouge, clique dans la fenêtre du jeu pour qu'elle reçoive le clavier.

## Le jeu

- **Fenêtre** : 1024 × 768 px (16 × 12 tuiles de 64 px), non redimensionnable, 60 images/s.
- **Caméra** : elle suit le joueur sur la carte. Seules les tuiles, entités et balles visibles à l'écran sont dessinées.
- **Rendu** : la mise à jour et le dessin tournent sur le même thread, dans un double tampon (`BufferStrategy`). Les sprites et tuiles sont mis à l'échelle une seule fois au chargement. `F3` affiche le nombre d'images par seconde en haut à droite.
- **IA des monstres** : au lieu d'un A* par monstre, un seul parcours en largeur (`ChampDeDistances`) calcule la distance de chaque case jusqu'au joueur, et seulement quand il change de case (≈ 0,03 ms). Chaque monstre descend ensuite vers une case voisine plus proche : le coût par monstre est constant, quel que soit leur nombre.
- **Collisions** : les murs et le slag bloquent le déplacement. En diagonale contre un obstacle, le joueur glisse le long de celui-ci.
- **Monstres** : vingt monstres, d'espèces tirées au hasard, apparaissent sur des cases libres choisies au hasard, à au moins 12 cases de marche du joueur et reliées à sa position. Ils te poursuivent case par case. Chaque monstre réserve sa case (`GrilleOccupation`) : ils ne se superposent jamais et, entre plusieurs cases aussi proches, en choisissent une au hasard, ce qui les pousse à t'encercler. Un monstre frappe dès qu'il est sur une case voisine de la tienne.

  | Espèce  | Sprites     | Vitesse | PV | Dégâts | Attaque toutes les |
  |---------|-------------|---------|----|--------|--------------------|
  | Glouton | `monstre/`  | lente   | 5  | 1      | 1 s                |
  | Pillard | `pillard/`  | moyenne | 6  | 2      | 1,25 s             |
  | Crocard | `crocard/`  | rapide  | 3  | 1      | 0,67 s             |

  Les espèces sont décrites dans l'enum `entity.TypeMonstre` : en ajouter une revient à ajouter une constante et un dossier de sprites.
- **Musique** : une piste de fond tourne en boucle.

- **Points de vie** : le joueur a 10 PV, affichés en haut à gauche de l'écran (barre + compteur `PV x/y`). Les PV de chaque monstre s'affichent dans une petite barre rouge au-dessus de sa tête.

- **Dégâts** : quand un monstre te touche, il te retire des PV selon son espèce (voir le tableau). La portion de PV perdue reste affichée en clair dans la barre puis se vide progressivement.

- **Armes** : le joueur porte trois armes et commence avec le pistolet. La molette passe de l'une à l'autre, et le nom de l'arme tenue s'affiche sous la barre de vie. L'arme se tourne du côté du curseur ; les balles s'arrêtent sur les murs, sur le premier monstre touché ou à la fin de leur portée. Un monstre tué disparaît.

  | Arme | Type | Tir | Dégâts | Cadence | Portée |
  |------|------|-----|--------|---------|--------|
  | *Reckless Hubert* | Pistolet lourd | 3 balles en éventail | 2 par balle | 1 salve / 0,75 s | 10 cases |
  | *Greasy Gustave* | Fusil à pompe | 7 plombs sur 40°, légèrement aléatoires | 1 par plomb | 1 coup / 1,2 s | 5 cases |
  | *Filthy Norbert* | Fusil d'assaut | 1 balle, dispersion de ±4° | 1 | ~8,5 balles / s | 14 cases |
- **Game Over** : à 0 PV, le jeu se fige, un écran « GAME OVER » s'affiche avec un compte à rebours, puis le jeu se ferme au bout de 3 secondes.

## Structure du projet

```
src/
├── main/         Point d'entrée (Main), fenêtre et boucle de jeu (GamePanel)
├── world/        Monde, caméra, apparition des monstres, occupation des cases et collisions
├── entity/       Entity, Player, Monstre, espèces de monstres et animation de marche
├── tile/         Tuiles et lecture de la carte
├── graphe/       Graphe des cases praticables de la carte
├── algoparcour/  Champ de distances (BFS) suivi par les monstres, et A* (plus utilisé par le jeu)
├── weapon/       Armes : classe abstraite Weapon, les trois armes et les balles
├── ui/           Interface : HUD du joueur, barres de vie, police pixel
├── input/        Gestion du clavier et de la souris
├── music/        Lecture de la musique
├── asset/        Chargement des images
├── math/         Vecteurs 2D
└── res/          Sprites (personnages, armes), tuiles, cartes (.txt) et musique
```

Les cartes sont des fichiers texte dans `src/res/map/` : chaque nombre correspond à l'indice d'une tuile.
