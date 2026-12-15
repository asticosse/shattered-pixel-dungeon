# Prison · progression graphique native

## Cinq régions · 15 décembre 2026

Document historique. La Prison occupe un seul étage. Les planches XIII, V, VI, VII, VIII, XI, XII et IX constituent la cible finale. La [direction artistique](DIRECTION_ARTISTIQUE.md) remplace le scénario ci-dessous. Les quatre familles de travées se combinent désormais sur un seul étage. Le contrôle Java produit une comparaison de régions.

---

## Historique des lots antérieurs

Le jeu garde les mêmes étages et les mêmes règles. Les variantes sont sélectionnées dans PrisonWash et PrisonLayout sur la carte générée du donjon. Les index de cellule, la largeur et la profondeur suffisent. Aucun tirage aléatoire du jeu et aucune donnée de sauvegarde supplémentaire.

| Étage | Motif dominant | Motif secondaire | Part cible de veines sur les sols intérieurs admissibles |
|---|---|---|---|
| 6 | Pierre froide et barreaux | Visages sculptés | 0 |
| 7 | Visages et feux ambrés | Ossatures | 2/32 |
| 8 | Os et prisonniers enchaînés | Yeux | 4/32 |
| 9 | Yeux, côtes et matière rouge | Ossatures | 6/32 |

Deux travées sur trois suivent le motif dominant dans une série complète. La phase initiale dépend du départ du mur. Une travée couvre une à trois cases. Une courte portion de mur peut donc montrer seulement le motif secondaire. Les proportions au sol sont des seuils de sélection sur une empreinte calculée par cellule. La couverture observée varie selon la carte. Les seuils, l’eau et les moulures conservent la priorité. Un piège caché imite le sol, une porte secrète imite le mur. L’éclairage des arches reste peint et fixe.

[Comparaison à géométrie constante](qa/Prison-profondeurs.jpg) produite par [PrisonDepthProof](qa/PrisonDepthProof.java). Il s’agit d’un assemblage Java2D des textures et des index calculés par le code natif. Il n’inclut ni brouillard, ni acteurs, ni caméra Android.

## Registre et coût

- [depth.jpg](art/depth.jpg) est une illustration originale générée à partir des arcades du lot précédent, encodée en 768 × 768 dans les sources de fabrication. Elle reste hors des ressources chargées par le jeu.
- [PrisonInk.java](art/PrisonInk.java) extrait les travées et compose les veines. Le nouvel atlas relief.png de 1 024 × 2 048 remplace celui de 1 024 × 1 792. Aucune couche de terrain supplémentaire.
- [PrisonActions.java](art/PrisonActions.java) dessine le cadre, la besace, le sablier et la loupe en Java2D. Le fichier actions.png mesure 512 × 128.
- En RGBA 8 bits par canal sans niveaux de détail, 1 024 × 256 × 4 octets supplémentaires pour le relief et 512 × 128 × 4 pour les commandes, soit 1 310 720 octets (1,25 Mio). Ce budget théorique ne constitue pas une mesure de la mémoire GPU sur Redmi.
- Les droits de diffusion de l’ensemble des illustrations restent à examiner avant publication.

## Reproduction depuis la racine

```sh
mkdir -p /tmp/abyss-qa
java -Djava.awt.headless=true docs/abyss/art/PrisonInk.java core/src/main/assets /tmp/abyss-qa
java -Djava.awt.headless=true docs/abyss/art/PrisonActions.java /tmp/abyss-qa/actions.png
python3 docs/abyss/qa/check-toolbar.py
python3 docs/abyss/qa/check-overhead.py
```

Le [workflow de contrôle](../../.github/workflows/encre-core.yml) donne les commandes de compilation de la planche et des tests de terrain. Pour la qualification sur téléphone, regarder la hauteur de la barre au premier coup et pendant la marche, les nombres flottants, deux ennemis adjacents, les commandes inversées et le retour dans une salle visitée. Comparer les étages 6 à 9 sur une nouvelle partie. Aucune nouvelle version à installer pour ce lot.
