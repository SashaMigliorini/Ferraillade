# 2D game

Jeu 2D en Java écrit de zéro, sans bibliothèque externe (uniquement Swing/AWT et Java Sound).

Tu incarnes un ferrailleur qui explore une carte vue de dessus, poursuivi par un monstre qui calcule son chemin vers toi avec l'algorithme A*.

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

| Touche | Action          |
|--------|-----------------|
| `Z`    | Monter          |
| `Q`    | Aller à gauche  |
| `S`    | Descendre       |
| `D`    | Aller à droite  |

Les diagonales fonctionnent en combinant deux touches (ex. `Z` + `D`).
Pour quitter, ferme la fenêtre.

> Si rien ne bouge, clique dans la fenêtre du jeu pour qu'elle reçoive le clavier.

## Le jeu

- **Fenêtre** : 1024 × 768 px (16 × 12 tuiles de 64 px), non redimensionnable, 60 images/s.
- **Caméra** : elle suit le joueur sur la carte.
- **Collisions** : les murs et le slag bloquent le déplacement. En diagonale contre un obstacle, le joueur glisse le long de celui-ci.
- **Monstre** : il te poursuit case par case en recalculant le plus court chemin (A*) vers ta position.
- **Musique** : une piste de fond tourne en boucle.

- **Points de vie** : le joueur a 10 PV, affichés en haut à gauche de l'écran (barre + compteur `PV x/y`). Le monstre a 5 PV, affichés dans une petite barre rouge au-dessus de sa tête.

- **Dégâts** : quand le monstre te touche, il te retire 1 PV, au plus une fois par seconde. La portion de PV perdue reste affichée en clair dans la barre puis se vide progressivement.

- **Game Over** : à 0 PV, le jeu se fige, un écran « GAME OVER » s'affiche avec un compte à rebours, puis le jeu se ferme au bout de 3 secondes.

## Structure du projet

```
src/
├── main/         Point d'entrée (Main), fenêtre et boucle de jeu (GamePanel)
├── world/        Monde, caméra et détection des collisions
├── entity/       Entity, Player et Monstre
├── tile/         Tuiles et lecture de la carte
├── graphe/       Graphe des cases praticables de la carte
├── algoparcour/  Algorithme de recherche de chemin A*
├── ui/           Interface : HUD du joueur, barres de vie, police pixel
├── input/        Gestion du clavier
├── music/        Lecture de la musique
├── asset/        Chargement des images
├── math/         Vecteurs 2D
└── res/          Sprites, tuiles, cartes (.txt) et musique
```

Les cartes sont des fichiers texte dans `src/res/map/` : chaque nombre correspond à l'indice d'une tuile.
