# Notes de conception : trois problèmes résolus

Trois problèmes concrets rencontrés en construisant ce jeu, racontés de bout en bout : le contexte, ce qui ne marchait pas, la solution retenue, son coût et ce qu'il resterait à faire.

---

## 1. Faire converger vingt monstres vers le joueur sans faire tomber les FPS

### Le problème

Les monstres doivent rejoindre le joueur sur une carte de 50 × 50 cases pleine de murs, d'eau et de coffres. La première version donnait à chaque monstre son propre **A\*** (`algoparcour.AStar`, heuristique de Manhattan) vers le joueur.

Deux défauts sont apparus :

1. **Le coût croît avec le nombre de monstres.** Le joueur bouge presque à chaque image, donc chaque chemin devient vite faux. Recalculer N chemins A\* revient à faire N recherches pour une seule et même cible.
2. **Les monstres se superposent.** Partis de directions proches, ils prennent le même plus court chemin et finissent empilés sur la même case, en file indienne.

### La solution

**Inverser le problème.** Au lieu de « chaque monstre cherche le joueur », c'est le joueur qui « rayonne » : un seul **parcours en largeur** (`ChampDeDistances`) part de sa case et note, pour chaque case de la carte, le nombre de pas qui la séparent de lui. C'est un champ de distances (*flow field*).

- Il n'est recalculé **que lorsque le joueur change de case**, pas à chaque image (`calculer` ne fait rien si la source n'a pas changé).
- Le BFS est en O(nombre de cases) et réutilise une file préallouée : pas d'allocation pendant le jeu. Il coûte environ 0,03 ms.
- Chaque monstre n'a plus qu'à regarder ses 4 voisins et à descendre vers une case de distance plus faible : **O(1) par monstre**, quel que soit leur nombre.

**Empêcher la superposition** avec `GrilleOccupation`, une matrice `[ligne][colonne]` qui garde l'entité propriétaire de chaque case :

- un monstre ne choisit sa prochaine case qu'une fois **arrivé** sur la précédente (`cible == null`), ce qui le garde aligné sur la grille ;
- il **réserve la case cible avant de bouger**, et ne libère l'ancienne qu'en arrivant : pendant le trajet, il tient deux cases, donc aucun autre monstre ne peut s'y glisser ;
- `liberer` ne libère une case que si elle appartient bien à l'entité qui la quitte, ce qui évite qu'un monstre efface la réservation d'un autre.

**Encercler plutôt que faire la queue.** Quand plusieurs voisins sont aussi proches du joueur et libres, le monstre en tire un **uniformément au hasard**, par échantillonnage par réservoir (le k-ième candidat remplace le choix avec une probabilité 1/k), sans créer de liste. Comme les cases occupées sont exclues, les monstres se répartissent naturellement autour du joueur : l'encerclement est un comportement émergent, pas un algorithme dédié.

**Le cas du boss 2 × 2.** Un bloc de 2 × 2 cases ne passe pas dans un couloir d'une case : le champ du joueur l'y enverrait et il resterait coincé. `ChampDeDistancesBloc` fait le BFS non pas sur les cases mais sur les **ancres** (coin haut-gauche du bloc), et une ancre n'est valable que si les 4 cases du bloc sont traversables. Les sources sont les ancres dont le bloc touche le joueur par un côté. Le boss contourne donc les passages trop étroits sans aucune règle spéciale dans son IA.

### Bilan et suite

- Coût de l'IA indépendant du nombre d'ennemis ; aucune superposition ; encerclement gratuit.
- Limite : tous les monstres visent la même cible. Pour plusieurs cibles (alliés, leurres), il faudrait un champ par cible ou un BFS multi-sources.
- Prochain chantier : des tests unitaires de `ChampDeDistances` et `GrilleOccupation` sur de petites grilles écrites à la main.

---

## 2. Une progression qui reste équilibrée du niveau 1 au niveau 80

### Le problème

Le joueur gagne des niveaux, trouve des armes et affronte des ennemis de plus en plus forts. Sans règles claires, deux dérives guettent : le joueur devient intouchable en tuant des ennemis faibles en boucle, ou au contraire les ennemis le dépassent. Il fallait aussi que **toutes** les morts rapportent de l'expérience (balle, éclair, brûlure, acide…), sans que chaque arme ou chaque effet doive connaître le joueur.

### La solution

**Des formules explicites et centralisées** dans `entity.Progression`, inspirées de Borderlands 2 :

| Règle | Formule |
|---|---|
| Expérience cumulée pour atteindre le niveau n | `60 × n^2,8 − 60` |
| PV, dégâts (joueur, ennemis, armes) | `base × 1,13^(niveau − 1)` |
| Expérience d'un ennemi | `60 × archétype × niveau^1,8` |
| Pénalité d'écart de niveau (dégâts et expérience) | `0,88^écart`, plancher à 5 % |

Les exposants sont choisis pour que la courbe d'expérience (2,8) croisse plus vite que le gain par ennemi (1,8) : à niveau égal, il faut tuer de plus en plus d'ennemis pour passer un niveau. Environ six monstres suffisent pour le niveau 2.

**Ancrer les niveaux au moment de l'apparition.** Un monstre prend le niveau effectif du joueur quand il apparaît, une arme quand elle sort d'un coffre, puis ils le gardent. Le monde suit donc la progression du joueur, mais une arme trouvée tôt vieillit : c'est ce qui pousse à explorer les coffres.

**Punir le farm.** Tuer un ennemi plus faible rapporte `0,88^écart` de son expérience : à 10 niveaux d'écart, il ne reste qu'environ 28 %.

**Un seul point de passage pour l'expérience.** Le monde retire les morts à un endroit unique (`World.retirerSiMort`), qui appelle `MediateurExperience.recompenser`. Le médiateur lit l'expérience brute de l'ennemi (`getExperienceDonnee`), son niveau, applique la pénalité du joueur et lui donne le résultat. Un nouvel effet d'arme qui tue n'a rien à faire pour que l'expérience soit comptée.

### Vérification

`Progression` ne dépend d'aucune classe graphique, ce qui la rend entièrement testable : `ProgressionTest` vérifie les paliers, la montée de 1 à 80, le passage de plusieurs niveaux d'un coup, le blocage au niveau 80, les niveaux OP et leurs bornes, et des cas chiffrés (OP 10 contre un ennemi niveau 90 → 27,85 % des dégâts). `MediateurExperienceTest` vérifie le cumul, la pénalité et que le joueur ne se rapporte rien.

### Bilan et suite

- L'équilibrage se règle en changeant des constantes nommées, pas du code dispersé.
- Limite : l'équilibrage est validé par les formules et par le jeu, pas par une simulation. Une suite qui simule une partie (temps pour atteindre chaque niveau) donnerait une vraie courbe de difficulté.

---

## 3. Coordonner monde, entités et interface sans qu'ils se contredisent

### Le problème

Le jeu enchaîne plusieurs états (menu principal, jeu, pause, inventaire, carte, Game Over) qui partagent le clavier et la souris. Plusieurs écrans affichent la même information : l'arme en cours apparaît dans le HUD, dans la fenêtre d'inventaire et change à la molette. Bugs typiques rencontrés : le clic qui valide un menu part aussi en tir, une touche tenue rouvre une fenêtre à chaque image, le HUD affiche une arme qui n'est plus portée.

### La solution

**Une boucle à pas fixe** (`GamePanel.run`) : la logique avance toujours de 1/60 s. Après un ralentissement, jusqu'à 5 mises à jour manquées sont rattrapées avant un seul rendu, puis le retard restant est abandonné : le jeu ne s'accélère jamais pour « rattraper » et la physique reste identique d'une machine à l'autre. Le thread dort quand il est en avance au lieu de monopoliser un cœur.

**Une machine d'états lisible dans `GamePanel.update`** : menu principal, puis pause (menu, inventaire ou carte ouverts gèlent le monde et rendent la souris à l'interface, avec changement de curseur), puis le monde, puis la détection de la mort. Un seul endroit décide qui reçoit les entrées.

**Des entrées par fronts, pas par niveaux.** `KeyHandler` mémorise si `M`, `I`, `C`, `F3` sont déjà enfoncées : une pression bascule une fois, quelle que soit sa durée. Les menus valident le clic **au relâchement**, et les entrées déjà tenues au moment de la mort sont ignorées par l'écran de Game Over.

**Une source unique de vérité.** L'inventaire possède l'arme en cours ; HUD et joueur s'y abonnent par écouteurs (`setEcouteurArme`, `setEcouteurBouclier`). Choisir une arme dans la fenêtre, tourner la molette ou ranger l'arme dans le sac passent tous par l'inventaire, qui prévient les autres : ils ne peuvent pas diverger.

**Un ordre de mise à jour explicite dans `World.update`** : le joueur bouge d'abord, puis le champ de distances est recalculé depuis sa nouvelle case, puis les ennemis bougent. Les balles sont traitées après les déplacements, et les morts retirées en dernier, en une seule passe. La souris, en coordonnées écran, est convertie en coordonnées monde par la caméra avant de viser.

### Bilan et suite

- Plus de tir parasite, de fenêtre qui clignote ou d'arme fantôme dans le HUD.
- Limite : `World` orchestre tout et a grossi (~690 lignes). Le prochain refactoring est de le découper en gestionnaires (combat, chargement de carte, objets), `World` ne gardant que l'ordre des étapes. De même, `FenetreInventaire` gagnerait à séparer sa disposition de son rendu pour tester le glisser-déposer sans écran.
