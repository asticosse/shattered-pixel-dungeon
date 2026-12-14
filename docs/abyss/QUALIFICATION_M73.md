# Les Abysses · essai de la Prison sur Redmi Note 12

Objectif du jalon du 14 décembre 2026 · décider si le rendu en mouvement peut servir de référence aux autres régions. Les sept captures M7.1 et la planche XIII du [dossier V4](https://chatgpt.com/library?file_id=libfile_fde3_f-f5d1116bbc008191bf6720339b09604a_535ddfdb96d48191989a6e555858a0b3&account_id=personal) servent de comparaison.

## Essai court

1. Installer le paquet de test validé, ouvrir **Les Abysses · Encre**, lancer une nouvelle partie avec le Guerrier. Garder les anciennes applications. Le jeu prépare les cinq premiers étages avant le sixième. Le héros part sans bonus, sa survie ne sert pas à régler la difficulté.
2. Prendre une capture au zoom habituel avec une rive ou un seuil. Chercher des interruptions dans les arches, des lignes trop régulières ou un piège masqué. Vérifier la lisibilité des PV près de l’encoche et les messages en bas.
3. Approcher un squelette si possible, zoomer et filmer quelques secondes de déplacement puis de contact. Vérifier la taille comparative, les pieds, la main du squelette et le sens des attaques. Une défaite n’invalide pas cet essai.
4. Si un objet apparaît, comparer sa famille et sa couleur au contenu du sac. Les apparences détaillées concernent le sol. Le sac reste à reprendre.

Un retour court suffit avec la capture d’exploration, une capture de combat ou une courte vidéo, et la priorité de correction. En cas de blocage au lancement, donner le dernier écran visible. Ne pas chercher à reproduire tous les cas.

## Couverture et provenance

| Élément | Source du rendu | Limite actuelle |
|---|---|---|
| Rives et seuils | [PrisonInk.java](art/PrisonInk.java), relief.png, source bars.png M7.1 | Géométrie des salles inchangée. Les cadres laissent les portes natives visibles. |
| Personnages | actors.png M7.2, ancrages de CharSprite | Vol et chute du Guerrier réemploient la foulée et la génuflexion. Le squelette spécial Vault est exclu. |
| Objets | [PrisonRelics.java](art/PrisonRelics.java), relics.png | Douze potions, douze parchemins et quatre clés. Variantes exotiques et inventaire inchangés. |
| Bandeau | [PrisonHud.cjs](art/PrisonHud.cjs), hud.png, médaillon M7.2 | Barre inférieure, typographie et plusieurs icônes restent à harmoniser. |

Les nouveaux générateurs sont fournis avec leurs sources GPL-3.0-or-later. Conserver les crédits du socle. Avant une éventuelle publication, auditer les droits des ressources reprises, les illustrations produites, le nom et les obligations de distribution du code.

[Planche technique](qa/PrisonProof.jpg) · composition statique Java2D avec eau uniforme, ombres simulées et objets placés pour contrôle. Elle ne démontre ni les animations ni la fluidité Android.
