# 2D Adventure — moteur de jeu 2D en Java, écrit de zéro

**Shooter top-down / action-RPG** en Java pur (Swing, AWT, Java Sound) : aucune bibliothèque de jeu, aucun moteur, aucun outil de build. Tout est fait à la main : boucle de jeu à pas fixe, caméra, collisions, IA de navigation sur graphe, butin, progression RPG et interfaces.

Tu incarnes un ferrailleur qui traverse cinq cartes reliées par des portes, poursuivi par une horde de monstres qui l'encerclent, jusqu'à la salle du boss final. L'approche est orientée **systèmes** : chaque mécanique (navigation, occupation des cases, progression, altérations, butin) est une brique isolée, testable et réglée par des formules explicites.

<p align="center">
  <img src="docs/captures/combat.gif" alt="Combat : la horde converge vers le joueur, araignée géante en approche" width="512">
</p>

| Menu principal | Inventaire | Carte de la zone |
|:---:|:---:|:---:|
| <img src="docs/captures/menu-principal.png" alt="Menu principal" width="280"> | <img src="docs/captures/inventaire.png" alt="Inventaire avec glisser-déposer" width="280"> | <img src="docs/captures/carte.png" alt="Carte de la zone courante" width="280"> |

**En chiffres** : ~9 900 lignes de Java · 0 dépendance à l'exécution · 92 tests JUnit 5 · 5 cartes de 50 × 50 tuiles · 60 mises à jour par seconde.

## Sommaire

- [Briques techniques](#briques-techniques)
- [Lancer le projet & les tests](#lancer-le-projet--les-tests)
- [Choix d'architecture & limites assumées](#choix-darchitecture--limites-assumées)
- [Guide du joueur](#guide-du-joueur) (commandes et mécaniques détaillées)
- [Structure du projet](#structure-du-projet)
- [Notes de conception : trois problèmes résolus](docs/problemes-resolus.md)

## Briques techniques

### 1. Navigation des ennemis : champs de distances plutôt qu'un A* par monstre

| Classe | Rôle |
|---|---|
| `algoparcour.ChampDeDistances` | Un **parcours en largeur (BFS)** depuis la case du joueur donne la distance de chaque case jusqu'à lui (*flow field*). Recalculé **seulement quand le joueur change de case**, en O(cases), avec une file préallouée réutilisée d'un calcul à l'autre. |
| `algoparcour.ChampDeDistancesBloc` | Variante pour une entité de **2 × 2 cases** (boss) : les positions sont des « ancres » valables seulement si tout le bloc tient. Le boss contourne donc d'office les couloirs trop étroits, sans cas particulier dans son IA. |
| `algoparcour.AStar` | A* (heuristique de Manhattan) sur le même graphe. C'était la première version de l'IA ; il est conservé comme référence mais n'est plus appelé par le jeu. |

Chaque monstre ne fait plus qu'une chose : parmi ses 4 voisins, choisir une case **plus proche** du joueur et **libre**. Le coût par monstre est constant, quel que soit leur nombre ; le BFS complet coûte environ 0,03 ms. Les égalités sont départagées au hasard par **échantillonnage par réservoir** (sans allouer de liste), ce qui étale la horde et produit un encerclement émergent au lieu d'une file indienne.

### 2. Graphe, occupation et collisions

| Classe | Rôle |
|---|---|
| `graphe.Graphe` / `Sommet` / `Coordonnees` | La carte devient un graphe de cases traversables connectées en 4 directions, indexé en `(ligne, colonne)`. |
| `world.GrilleOccupation` | **Réservation des cases** : une entité par case. Un monstre réserve sa case cible *avant* de s'y déplacer et libère l'ancienne en arrivant ; les monstres ne se superposent jamais. Le boss réserve ses 4 cases. |
| `world.CollisionChecker` | Collisions du joueur au pixel près : test des 4 coins de la hitbox à la **position projetée** avant de bouger, glissement le long des murs en diagonale. Hors carte = solide ; les coffres sont des obstacles ajoutés à la volée. |

Deux modèles de déplacement coexistent volontairement : le joueur bouge **librement au pixel** (sensation de contrôle), les ennemis bougent **case par case** (navigation déterministe, aucune superposition, aucun calcul de collision entre monstres).

### 3. Boucle de jeu, monde et découplage

| Classe | Rôle |
|---|---|
| `main.GamePanel` | Boucle à **pas fixe** (1/60 s) avec rattrapage borné (au plus 5 mises à jour avant un rendu) : la vitesse du jeu ne dépend pas de celle de l'affichage. Double tampon (`BufferStrategy`), mise à jour et rendu sur le même thread. Machine d'états simple : menu principal, jeu, pause, inventaire, carte, Game Over. |
| `world.World` | Orchestration d'une image : joueur → portes → champ de distances → ennemis et altérations → coffres et ramassage → tirs, balles, éclairs, explosions → retrait des morts. Caméra centrée sur le joueur, rendu limité à ce qui est visible. |
| `world.MediateurExperience` | **Médiateur** entre ennemis tués et joueur : quelle que soit la cause de la mort (balle, éclair, brûlure, acide…), tout passe par un seul point (`retirerSiMort`) qui calcule l'expérience. L'ennemi et le joueur ne se connaissent pas. |

### 4. Systèmes RPG

| Module | Rôle |
|---|---|
| `entity.Progression` | Niveaux 1 → 80 puis 10 niveaux de surpuissance (OP). Courbe d'expérience `60 × n^2,8 − 60`, statistiques `× 1,13^(niveau − 1)`, pénalité d'écart de niveau `0,88^écart` (plancher 5 %), inspirées de Borderlands 2. Classe sans dépendance graphique, entièrement testée. |
| `entity.Alterations` | Effets dans la durée (brûlure, acide qui ralentit) : relancer un effet réinitialise sa durée sans cumuler. |
| `weapon/` | `Weapon` abstraite (dégâts, cadence, portée, rareté, niveau) et une sous-classe par arme qui décide seulement **comment partent les balles**. `Balle` expose des points d'extension (`guider`, `traverseMurs`, `peutToucher`, `apresImpact`) que la `BalleDoree` du boss redéfinit (guidage, perforation). |
| `inventaire/` | 3 armes, 1 bouclier, sac de 10 cases. L'inventaire est la **source unique de vérité** de l'arme en cours : HUD, molette et fenêtre sont notifiés par écouteurs et ne peuvent pas diverger. |
| `world.GenerateurButin`, `GenerateurCoffres`, `GenerateurMonstres` | Génération procédurale contrainte : coffres jamais dans un passage, monstres sur des cases reliées au joueur et à au moins 12 pas de lui, butin posé sur les cases libres les plus proches. |

## Lancer le projet & les tests

**Prérequis** : JDK 25 ou plus récent (testé avec OpenJDK 27) et un environnement graphique. Aucun outil de build.

```bash
# Compiler le jeu (les ressources doivent être copiées : elles sont chargées depuis le classpath)
mkdir -p out && javac -d out $(find src -name "*.java") && cp -r src/res out/

# Lancer
java -cp out main.Main
```

Sous Windows (PowerShell) :

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName; Copy-Item -Recurse -Force src/res out/
java -cp out main.Main
```

Depuis un IDE (IntelliJ, VS Code…), marque `src` comme dossier source et exécute `main.Main`. La musique de fond est facultative : dépose ton propre fichier dans `src/res/music/musique.wav`, sinon le jeu se lance en silence.

### Tests

Les tests vivent dans `test/`, hors de `src/`. **JUnit 5** est la seule bibliothèque externe du projet, réservée aux tests ; le lanceur autonome est fourni dans `lib/`. Après avoir compilé le jeu :

```bash
mkdir -p out-test && javac -d out-test -cp out:lib/junit-platform-console-standalone-1.14.4.jar $(find test -name "*.java")
java -Djava.awt.headless=true -jar lib/junit-platform-console-standalone-1.14.4.jar execute -cp out:out-test --scan-classpath out-test
```

| Classe de test | Ce qui est vérifié |
|---|---|
| `entity.ProgressionTest` | Paliers d'expérience, montée 1 → 80, multi-niveaux d'un coup, blocage au niveau 80, déblocage et bornes des OP, croissance des stats, pénalités d'écart (dont le cas OP 10 contre un ennemi niveau 90 = 27,85 %). |
| `world.MediateurExperienceTest` | L'expérience va au joueur, se cumule, est pénalisée contre un ennemi plus faible ; le joueur ne se rapporte rien à lui-même. |
| `world.BossFinalTest` | Caractéristiques et expérience du boss final, apparition au centre de l'arène et loin du joueur, poursuite effective du joueur. |
| `world.CarteAreneTest` | Carte de la salle finale : 50 × 50, point d'apparition sur du sol, toutes les cases de sol accessibles, porte nord trouvée au milieu du bord. |
| `world.CheminCartesTest` | Chemin linéaire entre les cartes : pas de porte avant `depart`, salle finale en cul-de-sac, toutes les cartes traversées avant elle, aucun raccourci. |
| `world.CoffresPrestigeTest` | Coffres de prestige : 3 coffres rouges, butin garanti (tiré 50 fois), posé sur des cases libres distinctes. |
| `inventaire.BouclierAuSolTest` | Ramassage d'un bouclier : porté si la case est vide (et le joueur prévenu), sinon dans le sac, sinon laissé au sol ; rareté respectée. |

`-Djava.awt.headless=true` permet de lancer la suite sans écran (CI, SSH). Le lanceur affiche l'arbre des tests puis un résumé, et renvoie un code d'erreur si un test échoue.

## Choix d'architecture & limites assumées

Ce dépôt est un **prototype jouable**, construit pour apprendre en profondeur ce que masquent habituellement les moteurs. Certains choix sont faits pour avancer vite et rester lisible ; ils ont des limites connues.

**Choix assumés**

- **Zéro dépendance.** Écrire soi-même la boucle, les collisions et la navigation est l'objectif pédagogique. Le prix : pas d'accélération matérielle avancée ni d'outillage de build (compilation par `javac` direct).
- **Découpage par domaines métier** (`algoparcour`, `graphe`, `entity`, `weapon`, `inventaire`, `world`, `ui`) plutôt que par couches techniques : on trouve une mécanique là où on la cherche, et les concepts gardent leur nom métier en français.
- **Données en enums, comportement en classes.** Espèces de monstres (`TypeMonstre`), boss (`TypeBoss`), raretés, coffres : ajouter un ennemi revient à ajouter une constante et un dossier de sprites, pas une classe.
- **Tests ciblés sur la logique critique** : progression, expérience, génération de la salle finale, butin garanti, chemin entre les cartes. Ce sont les règles dont une régression casserait l'équilibrage ou bloquerait une partie, et elles sont testables sans fenêtre. Le rendu et les sensations de jeu sont vérifiés en jouant.
- **Un seul champ de distances partagé** au lieu de N recherches A* : choix guidé par la mesure, il rend le coût de l'IA indépendant du nombre de monstres.

**Limites identifiées et prochains refactorings**

- **`World` concentre trop de responsabilités** (~690 lignes) : chargement de carte, portes, coffres, ramassage, balles, effets d'armes, explosions et rendu. Découpage envisagé : un `GestionnaireCombat` (balles, impacts, éclairs, explosions), un `ChargeurCarte` (peuplement et portes) et un `GestionnaireObjets` (coffres et ramassage), `World` ne gardant que l'ordre de mise à jour.
- **`FenetreInventaire` mêle modèle d'interaction et dessin** (~390 lignes) : glisser-déposer, survol, infobulle et mise en page dans une même classe. Séparer la disposition (rectangles des cases) du rendu permettrait de tester le glisser-déposer sans écran et de réutiliser les composants (case, infobulle) dans d'autres fenêtres.
- **Effets d'armes traités par `switch` dans `World`** : un nouvel effet impose de toucher au monde. Une interface d'effet appliquée par la balle ferait de l'ajout un changement local.
- **Peu de tests sur la navigation et les collisions** : `ChampDeDistances`, `ChampDeDistancesBloc` et `GrilleOccupation` sont purs et faciles à tester sur de petites grilles écrites à la main ; c'est le prochain chantier de tests.
- **`AStar` n'est plus utilisé** par le jeu : à garder comme référence (comparaison de performances) ou à retirer.
- **Rendu logiciel Java2D** : suffisant pour 60 images/s à cette échelle, mais un grand nombre de balles (arme du boss) reste le point chaud ; un regroupement des balles par sprite ou un *object pool* seraient les premières optimisations.
- **Quelques noms hérités** ne suivent pas le `camelCase` (`GetSommet`, `CheckCollision`, `PlayMusic`) et sont gardés tant qu'un renommage global n'est pas fait d'un seul tenant.

Le raisonnement détaillé derrière trois de ces systèmes (navigation, progression, coordination monde / entités / interface) est dans [docs/problemes-resolus.md](docs/problemes-resolus.md).

## Guide du joueur

### Commandes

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
| `E` (2 s)     | Ouvrir / fermer un coffre |
| `I`           | Ouvrir / fermer l'inventaire |
| `M`           | Ouvrir / fermer le menu de pause |
| `C`           | Ouvrir / fermer la carte |
| `Échap`       | Fermer l'inventaire, la carte ou le menu |

Les diagonales fonctionnent en combinant deux touches (ex. `Z` + `D`). Maintenir le clic gauche tire en continu, au rythme de l'arme.
Pour quitter, ferme la fenêtre, choisis « Quitter » dans le menu principal, choisis « Quitter le jeu » dans le menu de pause (`M`), ou « Quitter » dans la fenêtre de Game Over.

> Si rien ne bouge, clique dans la fenêtre du jeu pour qu'elle reçoive le clavier.

### Mécaniques

- **Fenêtre** : 1024 × 768 px (16 × 12 tuiles de 64 px), non redimensionnable, 60 images/s.
- **Caméra** : elle suit le joueur sur la carte. Seules les tuiles, entités et balles visibles à l'écran sont dessinées.
- **Carte** : `C` ouvre la carte de la zone courante en réduit (jeu en pause). Chaque case prend la couleur moyenne de sa tuile (murs, eau et slag assombris) ; le joueur clignote en rouge, la porte suivante est verte, la précédente bleue, les coffres fermés jaunes et les ouverts gris.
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
- **Boss — l'araignée géante** : sur chaque carte sauf la salle finale, une araignée de 2 × 2 cases (sprites `araignee/`) apparaît à au moins 15 pas du joueur. Lente (2 px/image) mais coriace (60 PV), elle mord pour 3 PV par seconde avec ses longues pattes, qui portent une demi-case plus loin que les monstres. Elle réserve ses quatre cases dans `GrilleOccupation` et suit son propre champ de distances (`ChampDeDistancesBloc`), calculé sur les positions où son bloc entier tient : elle contourne donc les couloirs d'une case trop étroits pour elle.
- **Boss final** (sprites `boss/`) : seul ennemi de la salle finale (`arene`), il apparaît au centre de l'arène. Il a exactement le comportement de l'araignée géante (2 × 2 cases, poursuite case par case, réservation de son bloc, attaque une demi-case autour de lui), mais il est plus rapide (2,5 px/image), bien plus résistant (150 PV) et frappe pour 5 PV par seconde. Il rapporte 15 fois l'expérience de base. Les deux boss sont la même classe, `entity.BossGeant`, et leurs caractéristiques sont dans l'enum `entity.TypeBoss` : ajouter un boss revient à ajouter une constante et un dossier de sprites.
- **Coffres** : quinze coffres (bois, métal, or ou rouge, ce dernier large de deux cases) sont posés au hasard, uniquement sur des cases entourées de cases libres pour ne jamais boucher un passage. Ils bloquent le joueur, les monstres et les balles. À côté d'un coffre, un `E` s'affiche au-dessus : maintenir `E` pendant 2 secondes remplit une jauge puis l'ouvre (ou le referme). Relâcher la touche ou s'éloigner remet la jauge à zéro.
- **Contenu des coffres** : à sa première ouverture, un coffre fait tomber de 1 à 6 objets sur les cases libres les plus proches. Chaque objet a 35 % de chances d'être une arme (jamais deux fois la même dans un coffre) et sinon c'est un objet de soin (plusieurs soins identiques possibles). On trouve toutes les armes sauf le *Reckless Hubert*, que tu as dès le départ ; d'un coffre à l'autre, une arme peut ressortir. Marcher sur une arme la range dans la première case d'arme portée libre et te la met en main (à défaut, dans le sac) ; si tu as déjà ce modèle, elle ne le remplace que si elle est plus rare, sinon elle reste au sol, tout comme lorsque l'inventaire est plein.
- **Boucliers au sol** : un bouclier sorti d'un coffre (pour l'instant seulement dans les coffres de prestige de la salle finale) se ramasse en marchant dessus, entouré du même halo de rareté que les armes. Il est porté si la case de bouclier est vide, sinon il va dans le sac ; si le sac est plein, il reste au sol.
- **Objets de soin** : dix objets sont éparpillés au hasard sur la carte, en plus de ceux qui sortent des coffres. Il suffit de marcher dessus pour le ramasser, mais seulement si tu as perdu des PV : sinon il reste au sol.
- **Portes bleutées** : chaque carte a une ou deux portes de 2 cases encastrées dans un muret (mur désertique, mur de station ou brique). Elles sont solides comme le mur et s'ouvrent devant 2 cases de sol accessibles, qu'aucun coffre ne peut boucher. Les cartes sont reliées en un chemin linéaire (`depart` ↔ `desert` ↔ `station` ↔ `ruines` ↔ `arene`) : la carte de départ n'a qu'une porte vers la suite, et la salle du boss final, au bout du chemin, n'a que la porte qui ramène à `ruines`. Il faut donc traverser toutes les cartes, et y gagner de l'expérience et de l'équipement, avant d'affronter le boss : toucher une porte charge la carte associée, et tu arrives devant la porte qui ramène à la carte que tu viens de quitter. Il faut s'en éloigner un peu avant qu'elle puisse se déclencher à nouveau. Tu gardes tes PV, ton bouclier et tes armes ; les monstres, coffres et objets de soin sont tirés à nouveau. Une porte est toujours au même endroit pour une carte donnée : sur le côté choisi dans `CARTES` (`World`), le muret le plus proche du bord puis du milieu de ce bord.
- **Menu principal** : au lancement, le jeu ne démarre pas tout de suite. Le titre « 2D ADVENTURE » s'affiche sur le monde assombri et figé, avec deux options : « Jouer » lance la partie, « Quitter » ferme la fenêtre. On choisit avec `Z` / `S` puis `Entrée`, ou à la souris (survol puis clic, validé au relâchement pour que le clic ne parte pas en tir). `M` et `I` sont ignorées tant que la partie n'a pas commencé.
- **Menu de pause** (`M`) : un menu au centre de l'écran fige le jeu et propose trois options : « Reprendre », « Afficher FPS » (oui / non, comme `F3`) et « Quitter le jeu ». On choisit avec `Z` / `S` puis `Entrée`, ou à la souris (survol puis clic). `M` ou `Échap` le referment. Ouvrir le menu ferme l'inventaire, et `I` est ignorée tant que le menu est ouvert.
- **Inventaire** (`I`) : une fenêtre au centre de l'écran met le jeu en pause et montre 3 cases d'armes portées, 1 case de bouclier et un sac de 10 cases (armes ou boucliers). Les objets se déplacent à la souris par glisser-déposer : lâcher un objet sur une case occupée échange les deux objets. Une case d'arme n'accepte qu'une arme et la case de bouclier qu'un bouclier : le contour de la case visée devient doré si le dépôt est possible, rouge sinon. Chaque case prend la couleur de la rareté de son objet, et le survol d'un objet affiche son nom, sa rareté, son effet et ses caractéristiques (dégâts, cadence et portée, ou capacité du bouclier). À droite, l'encadré « ARME EN COURS » montre en grand l'arme principale avec ses caractéristiques, et un repère doré la signale dans sa case. Un clic sur une arme portée en fait l'arme en cours. Une arme qui passe du sac à l'équipement (déposée sur une case d'arme, ou échangée avec une arme portée) devient l'arme en cours. Si l'arme en cours est rangée dans le sac, la première arme encore portée prend sa place. L'arme en cours est celle que le joueur tient en jeu : la choisir dans la fenêtre, la molette (qui passe d'une arme portée à l'autre) et le panneau d'arme du HUD restent toujours d'accord. Sans arme portée, le joueur ne peut plus tirer et le HUD affiche « AUCUNE ARME ». Le bouclier porté (case de bouclier) donne sa capacité aux points de bouclier du joueur ; sans bouclier, la capacité tombe à 0 et les dégâts vont directement aux PV. Changer de bouclier garde les points actuels (plafonnés à la nouvelle capacité) : il faut ensuite attendre la recharge, on ne peut donc pas remplir son bouclier en l'échangeant. Le joueur commence avec le seul *Reckless Hubert* et sans bouclier : tout le reste se trouve dans les coffres. Trois boucliers existent : Rusty Bernard, Grumpy Odette et Lazy Marcel, dont la capacité est multipliée par la rareté comme les dégâts des armes.

  | Objet     | Sprite              | Effet                                   | Rareté |
  |-----------|---------------------|-----------------------------------------|--------|
  | Pansement | `soin/pansement.png`| +2 PV immédiatement                     | 50 %   |
  | Bière     | `soin/biere.png`    | +4 PV, un toutes les 0,75 s (3 s en tout) | 30 %   |
  | Seringue  | `soin/seringue.png` | +6 PV immédiatement                     | 20 %   |
- **Musique** : une piste de fond tourne en boucle.

- **Points de vie** : le joueur a 10 PV, affichés en haut à gauche de l'écran (barre + compteur `PV x/y`). Les PV de chaque monstre s'affichent dans une petite barre rouge au-dessus de sa tête.

- **Niveau, expérience et surpuissance (OP)** (`entity.Progression`, reprise des formules de Borderlands 2) : le joueur va du niveau 1 au niveau 80. L'expérience est cumulée : atteindre le niveau n demande `60 × n^2,8 − 60` points, et un gros gain peut faire passer plusieurs niveaux d'un coup. Au niveau 80, plus aucune expérience n'est gagnée. Seulement à ce niveau, on débloque un à un 10 niveaux de surpuissance (OP), puis on choisit l'un des niveaux débloqués (de 0 au plus haut). Les statistiques suivent le **niveau effectif** (niveau + OP) : `PV max = 10 × 1,13^(niveau effectif − 1)`, de même pour les dégâts de corps à corps. Une montée de niveau remet les PV au maximum ; changer d'OP les plafonne seulement. Les points de compétence valent `niveau − 5` et s'arrêtent à 75 au niveau 80, OP compris. Contre un ennemi de plus haut niveau, les dégâts infligés sont multipliés par `0,88^écart` (au moins 5 %), l'écart se mesurant sur le niveau réel : en OP 10 contre un ennemi niveau 90, le joueur ne fait que 27,85 % de ses dégâts. Trois modes de partie existent (Normal, Tonton du Barbecue, Roi du Camping Ultime). En bas de l'écran, une barre dorée (`ui.BarreExperience`) se remplit avec l'expérience gagnée dans le niveau actuel, sous le texte « LEVEL : x » ; elle reste pleine au niveau 80. À chaque niveau gagné, une célébration (`ui.AnimationNiveau`) éclate au centre de l'écran (flash blanc, rayons arc-en-ciel tournants, ondes de choc colorées et gerbe de confettis) tandis que « NEXT LEVEL » apparaît en grand en haut de l'écran pendant 2 secondes, en lettres multicolores qui rebondissent puis ondulent. Les ennemis ont eux aussi un niveau (voir ci-dessous).
- **Niveau des ennemis** : chaque monstre (et l'araignée géante) prend le niveau effectif du joueur au moment où il apparaît et le garde ensuite. Ses PV et ses dégâts valent `valeur de l'espèce × 1,13^(niveau − 1)`, arrondis (`Progression.statistiqueAuNiveau`).
- **Expérience des ennemis tués** (`world.MediateurExperience`) : `XP = xpBase × multiplicateur d'archétype × niveau^1,8 × pénalité d'écart de niveau`, avec `xpBase = 60` et un archétype par espèce (Glouton × 1, Pillard × 1,3, Crocard × 0,75, Araignée géante × 6, Boss final × 15). La pénalité vaut 1 si l'ennemi est au moins du niveau effectif du joueur, sinon `0,88^écart` (au moins 5 %) : tuer des ennemis trop faibles rapporte peu. Quand le monde retire un ennemi mort, quelle que soit la cause (balle, éclair, brûlure, acide…), le médiateur lit l'expérience brute et le niveau de l'ennemi, applique la pénalité et donne le résultat au joueur (`Player.gagnerExperience`). L'ennemi et le joueur ne se connaissent pas : seul le médiateur fait le lien. Il faut environ six monstres pour passer le niveau 2.

- **Bouclier** : comme dans Borderlands 2, le joueur porte un bouclier dont la capacité vient du bouclier équipé dans l'inventaire (aucun au départ), affiché par une barre bleue sous la barre de vie (toujours plus courte qu'elle, quel que soit son maximum). Les dégâts vident d'abord le bouclier, puis le surplus passe aux PV. Après 3 secondes sans être touché, le bouclier se recharge à raison de 5 points par seconde.

- **Dégâts** : quand un monstre te touche, il retire des points à ton bouclier puis à tes PV selon son espèce (voir le tableau). La portion de PV perdue reste affichée en clair dans la barre puis se vide progressivement.

- **Armes** : il existe six armes. Le joueur ne commence qu'avec le pistolet (*Reckless Hubert*) et trouve les autres dans les coffres. La molette passe de l'une à l'autre, et le nom de l'arme tenue s'affiche sous la barre de vie. L'arme se tourne du côté du curseur ; les balles s'arrêtent sur les murs, sur le premier monstre touché ou à la fin de leur portée. Un monstre tué disparaît.

  | Arme | Type | Tir | Dégâts | Cadence | Portée |
  |------|------|-----|--------|---------|--------|
  | *Reckless Hubert* | Pistolet lourd | 3 balles en éventail | 2 par balle | 1 salve / 0,75 s | 10 cases |
  | *Greasy Gustave* | Fusil à pompe | 7 plombs sur 40°, légèrement aléatoires | 1 par plomb | 1 coup / 1,2 s | 5 cases |
  | *Filthy Norbert* | Fusil d'assaut | 1 balle, dispersion de ±4° | 1 | ~8,5 balles / s | 14 cases |
  | *Sweaty Gerard* | Fusil de précision | 1 balle parfaitement droite | 6 | 1 tir / 1,5 s | 20 cases |
  | *Drunken Raymond* | Pistolet-mitrailleur (chargeur canette) | 1 balle, dispersion de ±14° | 1 | 15 balles / s | 7 cases |
  | *Clumsy Roger* | Tromblon | 8 plombs dans toutes les directions | 2 par plomb | 1 coup / 1 s | 4 cases |

- **Smug Leopold, l'arme du boss final** (`weapon.SmugLeopold`, sprite `weapon/smug_leopold.png`) : un revolver plaqué or à noyau cyan, unique, que le boss final lâche en mourant. On ne le trouve dans aucun coffre. Il est volontairement déséquilibré et rend la suite du jeu facile :
  - toujours **mythique**, quelle que soit la rareté demandée, et **5 niveaux d'avance** sur le joueur ; ses dégâts de base sont de 12 (× 2,5 pour la rareté), soit 166 par balle au niveau 10 du joueur, contre 6 pour le *Reckless Hubert* ;
  - **20 tirs par seconde**, chacun en éventail de 3 balles écartées de 10°. Tous les 8 tirs, il ajoute une **couronne de 24 balles** tout autour du joueur, soit plus de 100 balles par seconde ;
  - **balles dorées** (`weapon.BalleDoree`) : plus rapides (16 px/image), elles portent sur 25 cases. Elles **virent vers le monstre le plus proche** (jusqu'à 9° par image, dans un rayon de 8 cases), **traversent les murs** et **perforent** : chaque monstre de leur trajectoire est touché une fois, puis la balle continue ;
  - **tous les effets à la fois** à chaque impact (feu, acide, arc électrique, soin quand le monstre meurt), et la régénération de Guérison tant qu'il est en main. Le HUD affiche « TOUS LES EFFETS ».

  Pour les balles spéciales, `Balle` propose des points d'extension que le monde appelle sur toutes les balles (`guider`, `traverseMurs`, `peutToucher`, `apresImpact`, `getEffets`), et `Weapon.creerBalle` choisit la classe de balle d'une arme.

- **Rareté des armes** : chaque arme sortie d'un coffre a une rareté, visible au sol par un halo coloré qui pulse, et dans le HUD par la couleur de son nom (avec la rareté et l'effet écrits en dessous). Le *Reckless Hubert* de départ est commun.

  | Rareté | Couleur | Chance | Dégâts | Effet en plus |
  |--------|---------|--------|--------|---------------|
  | Commune  | aucun halo | 50 % | × 1   | — |
  | Rare     | vert       | 30 % | × 1,5 (arrondi au-dessus) | — |
  | Épique   | violet     | 15 % | × 1   | un effet tiré au hasard |
  | Mythique | orange, avec un rayon de lumière | 5 % | × 2,5 (arrondi au-dessus) | un effet tiré au hasard |

  Les balles d'une arme à effet en prennent la couleur :

  | Effet | Ce qu'il fait |
  |-------|---------------|
  | Guérison   | Tant que l'arme est en main, le joueur récupère 1 PV toutes les 2 s |
  | Soin       | Chaque monstre tué par une balle rend 1 PV au joueur, avec des croix vertes qui montent au-dessus de lui |
  | Feu        | Le monstre touché brûle : 4 PV perdus en 2 s, avec des flammes |
  | Électrique | Un arc saute du monstre touché au monstre le plus proche (3 cases max), qui subit les mêmes dégâts |
  | Acide      | Le monstre touché est ralenti de moitié et perd 3 PV en 3 s, avec des gouttes d'acide |

  Le joueur ne ramasse une arme qu'il possède déjà que si elle est plus rare : elle remplace alors l'ancienne.
- **Niveau des armes** : une arme prend le niveau effectif du joueur au moment où elle apparaît (sortie d'un coffre) et le garde ensuite : monter de niveau n'améliore pas les armes déjà trouvées, seulement les suivantes. Ses dégâts par balle valent `dégâts de la rareté × 1,13^(niveau − 1)`, arrondis (au moins 1). Par exemple, un *Reckless Hubert* commun fait 2 dégâts au niveau 1, 3 au niveau 5, 6 au niveau 10 et 20 au niveau 20. Les armes de départ sont niveau 1. Le niveau s'affiche dans la description de l'arme (inventaire).
- **Game Over** : à 0 PV, le jeu se fige et une fenêtre « GAME OVER » propose deux options : « Recommencer » relance une partie neuve (première carte, joueur de niveau 1, inventaire de départ), « Quitter » ferme le jeu. On choisit avec `Z` / `S` puis `Entrée`, ou à la souris (survol puis clic, validé au relâchement). Un clic ou une touche déjà tenus au moment de la mort sont ignorés.

## Structure du projet

```
src/
├── main/         Point d'entrée (Main), fenêtre et boucle de jeu (GamePanel)
├── world/        Monde, caméra, apparition des monstres, occupation des cases, collisions et médiateur d'expérience (MediateurExperience)
├── entity/       Entity, Player, Progression (niveau, XP, OP), Monstre, BossGeant et TypeBoss (araignée géante, boss final), espèces de monstres et animation de marche
├── tile/         Tuiles et lecture de la carte
├── graphe/       Graphe des cases praticables de la carte
├── algoparcour/  Champs de distances (BFS) suivis par les monstres et par le boss, et A* (plus utilisé par le jeu)
├── weapon/       Armes : classe abstraite Weapon, les six armes, le Smug Leopold du boss final, les balles et les balles dorées
├── objet/        Objets au sol : classe abstraite ObjetAuSol, ArmeAuSol et BouclierAuSol (sortis d'un coffre)
├── soin/         Objets de soin : classe abstraite ObjetSoin, pansement, bière et seringue
├── inventaire/   Inventaire (3 armes, 1 bouclier, sac de 10), interface Equipement et boucliers
├── ui/           Interface : HUD du joueur, panneau de l'arme tenue (AffichageArme), barre d'expérience (BarreExperience), célébration de montée de niveau (AnimationNiveau), barres de vie, fenêtre d'inventaire, carte de la zone (FenetreCarte), police pixel
├── input/        Gestion du clavier et de la souris
├── music/        Lecture de la musique
├── asset/        Chargement des images
├── math/         Vecteurs 2D
└── res/          Sprites (personnages, armes, boucliers, coffres, soins, portes), tuiles, cartes (.txt) et musique
test/             Tests JUnit 5, hors de src/
lib/              Lanceur JUnit autonome (tests uniquement)
docs/             Captures d'écran et notes de conception
```

Les cartes sont des fichiers texte dans `src/res/map/` : chaque nombre correspond à l'indice d'une tuile.

| N° | Tuile | Solide |
|----|-------|--------|
| 0 | Sol désertique (`deserticGround`) | non |
| 1 | Mur désertique (`deserticWall`) | oui |
| 2 | Scories (`slag`) | oui |
| 3 | Mur de station (`stationWall`) | oui |
| 4 | Sol de station (`stationGround`) | non |
| 5 | Brique (`brick`) | oui |
| 6 | Eau (`water`) | oui |

Cartes disponibles (50 × 50 tuiles, toutes les cases de sol accessibles depuis le point d'apparition) :
- `depart.txt` : carte de départ.
- `desert.txt` : désert ouvert avec une oasis centrale, des mares de scories et un abri en bois.
- `station.txt` : station orbitale faite de salles reliées par des couloirs, avec un réacteur entouré de scories et un bassin de refroidissement.
- `ruines.txt` : citadelle en briques entourée de douves (deux ponts), une rivière à gué et des ruines éparses.
- `arene.txt` : salle du boss final. Une antichambre à piliers, éclairée de braseros, s'ouvre par un portail de 6 cases sur une grande arène circulaire en briques : anneau de piliers et de bassins de scories, autel central entouré d'eau. C'est un cul-de-sac au bout du chemin : on y entre par la porte nord (depuis `ruines`), qui est aussi la seule sortie. Les passages font au moins 4 cases de large pour qu'un boss de 2 × 2 cases puisse circuler partout. Ni monstre, ni araignée, ni objet de soin : seulement le boss final, au centre de l'arène, et 3 coffres rouges de prestige, chacun donnant à coup sûr 1 bouclier et 3 armes différentes, tous épiques (65 %) ou mythiques (35 %).

L'ordre des cartes et le côté de chacune de leurs portes sont définis par la liste `CARTES` de `World`. Une nouvelle carte doit avoir une case de sol en (ligne 10, colonne 10), le point d'apparition au lancement, et, de chaque côté choisi (`null` = pas de porte), deux cases de muret côte à côte avec du sol accessible devant.

## Licence

Code distribué sous licence [MIT](LICENSE).
