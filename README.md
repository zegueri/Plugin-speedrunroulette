![La roulette fait défiler des objets Minecraft, puis s'arrête sur un champignon rouge : GO! Find: red mushroom](docs/banner.svg)

**Un mini-jeu multijoueur pour serveur Minecraft.** La roulette tire un objet au hasard, tout le monde est téléporté à des millions de blocs, inventaire vide. Le premier qui met la main sur l'objet gagne la manche.

**[⬇️ Télécharger le plugin (Minecraft 1.21)](https://github.com/zegueri/Plugin-speedrunroulette/raw/main/BSpeedRunRandomPlus-2.0-MC1.21.jar)**

## Une manche, étape par étape

1. **Un admin tape `/speedrun start`.** Tous les joueurs connectés arrivent ensemble dans un coin inconnu du monde, avec vie et faim au maximum.
2. **La roulette tourne.** Les objets défilent à l'écran pendant quelques secondes, puis l'objectif tombe et le chrono démarre.
3. **Tout le monde cherche.** Un exemplaire de l'objet reste affiché dans l'inventaire comme aide-mémoire : il est verrouillé et ne compte pas pour la victoire.
4. **Le premier à l'obtenir gagne**, en le ramassant, en le fabriquant ou en le prenant dans un coffre. Le plugin annonce le vainqueur et son temps, puis ramène tout le monde à ses côtés.

Dans le chat, le départ ressemble à ça :

```text
===================================
 Objective: Red Mushroom
 Location: 4821377, 71, -12903355
===================================
Speedrun started! Range: +/- 1M blocks.
```

Pendant la partie, un tableau sur le côté de l'écran affiche l'objectif, le chrono et le nombre de victoires de chacun.

## Installation

Il faut un serveur **Spigot 1.21** (ou compatible) et **Java 21**.

1. Téléchargez [`BSpeedRunRandomPlus-2.0-MC1.21.jar`](https://github.com/zegueri/Plugin-speedrunroulette/raw/main/BSpeedRunRandomPlus-2.0-MC1.21.jar).
2. Placez-le dans le dossier `plugins/` du serveur.
3. Redémarrez le serveur, puis lancez `/speedrun start` en jeu.

> [!WARNING]
> Chaque lancement **vide l'inventaire et remet à zéro l'XP de tous les joueurs connectés**, et déplace le point de spawn du monde. L'inventaire est vidé à nouveau à la fin de la manche. Utilisez un monde dédié, pas votre survie.

## Commandes

| Commande | Effet |
| --- | --- |
| `/speedrun start` | Lance une manche |
| `/speedrun reroll` | Relance tout : nouvel objet, nouveau lieu, inventaires vidés |

`/bspeedrun` fonctionne aussi. Il faut la permission `speedrun.admin`, accordée aux opérateurs par défaut.

## Bon à savoir

- Lancez la partie depuis l'Overworld : la téléportation se fait dans le monde de l'admin qui tape la commande.
- Le lieu est tiré entre 1 et 20 millions de blocs du centre, en évitant autant que possible l'eau et la lave.
- Les objets impossibles à obtenir en survie sont exclus du tirage. Si l'objectif est trop long à trouver, faites `/speedrun reroll`.
- Les victoires sont remises à zéro au redémarrage du serveur.

## Compiler le plugin

Avec Java 21 et Gradle 8 :

```bash
cd SpeedrunProject
gradle build
```

Le `.jar` est créé dans `SpeedrunProject/build/libs/`. Le jeu est dans [`SpeedrunPlugin.java`](SpeedrunProject/src/main/java/com/jounaid/speedrunrandom/SpeedrunPlugin.java), et la liste des objets exclus dans [`ObjectiveFilter.java`](SpeedrunProject/src/main/java/com/jounaid/speedrunrandom/ObjectiveFilter.java).

## Crédits

Développé par [zegueri](https://github.com/zegueri), d'après l'idée du plugin **BSpeedRunRandom** de **Bishalplayz**.

Projet non officiel, sans lien avec Mojang ni Microsoft.
