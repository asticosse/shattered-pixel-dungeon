# Référentiel artistique V4 — obligatoire pour chaque lot graphique

L'archive originale Abysses_V4.zip (42 598 538 octets), datée du 14 décembre 2026, a été récupérée depuis la bibliothèque personnelle du joueur le 15 décembre. Contrôle CRC complet réussi, SHA-256 de l'archive et 12 membres vérifiés. Ne pas utiliser une reconstruction, un ancien aperçu, une description textuelle ou un atlas dérivé comme substitut des planches.

**Stockage** : originaux dans la bibliothèque personnelle du joueur (nom exact Abysses_V4.zip). Ce dépôt est public : les originaux et l'identifiant privé de bibliothèque n'y sont pas publiés. Le manifeste versionné fixe les empreintes des neuf PNG et des trois documents. Pour réouvrir le fichier dans une nouvelle conversation du projet APK, chercher le nom exact et, si nécessaire, retrouver le lien de bibliothèque dans la conversation « Continue. Dis moi si tu ne retrouves pas les planches principales » du 15 décembre 2026. Si les octets sont indisponibles, signaler le blocage et ne pas inventer une référence. Les droits de diffusion des planches ne sont pas certifiés.

## Contrôle de reprise (sur chaque lot visuel)

1. Matérialiser l'archive privée, puis exécuter `python3 docs/abyss/references/check-reference.py /chemin/Abysses_V4.zip`. Le script refuse un fichier absent ou modifié. Contrôles locaux du 15 décembre : archive originale OK, fichier absent rejeté, archive altérée d'un octet rejetée.
2. Lire V4/Cahier_des_charges_V4.md et les dernières décisions du joueur. Ouvrir réellement les images concernées. Les décisions ultérieures de la branche et le retour Alpha.36 priment sur l'ancien ordre des tâches et les anciens chemins.
3. Comparer les images avec une capture réelle du moteur au même format portrait. Consigner planche, révision, graine/étage si connus, élément observé et écart restant. Un atlas compilé n'est pas une capture de jeu. Aucun écran de jeu aplati en fond fixe.
4. Livrer le manifeste et ce contrôle avec les sources à chaque version ; garder les images de conception séparées des assets d'exécution de l'APK. Ne pas faire échouer le build public pour absence de l'archive privée. En revanche, interdire de déclarer un lot artistique fidèle sans comparaison effectivement réalisée.

| Source originale | Dimensions | Utilisation |
|---|---|---|
| XIII_Dedale.png | 1983×793 | Exploration, proportions, HUD et cinq commandes illustrées ; référence prioritaire du jeu en mouvement |
| V_Regions.png | 1774×887 | Matières, architectures, corruption et identité des cinq régions |
| VI_X_Menu.png | 1536×1024 | Menu, sélection, silhouette, équipement, inventaire parchemin/or |
| VII_VIII_Bestiaire.png | 1536×1024 | Anatomies assimilées et boss intégrés aux murs |
| IX_XI_XII_Refuge.png | 1536×1024 | Refuge suspendu, progression visuelle, reliques et pièges |
| I_Suintements.png, II_Membranes.png, III_Royaume.png, IV_Dechus.png | 1536×1024 chacune | Variantes et détails complémentaires |

## Premier constat de la comparaison directe XIII / Alpha.36

XIII : sol minéral continu bordé de parois modelées dont le relief descend dans le vide, silhouettes courbes, jonctions entre colonnes et arches, reflets discrets, héros nettement subordonné aux volumes des salles. HUD fin et cinq commandes rondes. V confirme les architectures et matières différenciées. VI–X : panneaux illustrés parchemin et or, non fenêtres bleu-gris. La capture Alpha.36 à 01:05 montre un héros guerrier occupant une hauteur proche de deux cases et des portes rectilignes rompant les arches ; les bords inférieurs de sol forment une lèvre sans profondeur suffisante. À 00:05 et 00:15, le refuge et les fenêtres restent très éloignés de IX et VI–X.

Décision : première correction limitée de l'échelle de la pose spéciale du Guerrier : coefficient de dessin 1,50 → 1,10, réduction théorique de 26,7 % à échelle monde et texture égales. Conserver l'ancrage au sol, les UV, le miroir et le calcul des barres ; ne changer ni collision ni caméra ni autres classes/ennemis. Choix de 1,10 provisoire à qualifier visuellement, pas une mesure de conformité. Les couloirs et parois restent prioritaires. Le prochain lot doit construire un relief architectural continu à l'échelle de la salle témoin, à partir de XIII et V (et I–III pour les raccords). Le nouveau rendu de l'inventaire et du refuge doit prendre VI–X et IX pour références, pas seulement appliquer une palette. Pas de nouvel APK dans ce lot.
