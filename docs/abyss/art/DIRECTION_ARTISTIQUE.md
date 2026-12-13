# Direction artistique — HD néo-rétro, dark fantasy sobre et adulte
Décision utilisateur : conserver le style 3 (pixel art HD modernisé), éviter le cartoon et les pictogrammes collés sur des sprites existants. Chaque futur remplacement visuel doit être un véritable asset intégré au moteur, avec silhouette et animation adaptées, alpha et ancrage corrects. Ne pas remplacer un sprite par une surcouche décorative. Les marqueurs tactiques restent des informations distinctes. Palette fer, pierre froide, bois vieilli, bronze désaturé ; accents givre cyan, électricité lilas, menaces ambre. Effets courts et lisibles, sans modifier la logique tour par tour. Atlas initial 336×48, 7 cellules de 48×48 : 2 rangs de baliste, 2 de rune, 2 de bobine, anneau FX. Monde 16 unités par case, sprite 3× la résolution native. Générateur reproductible generate-towers.cjs. Développement : les parties sont recommencées à chaque version, ne pas bloquer les refontes sur les sauvegardes des runs ; conserver le camp et la signature tant que possible. Priorité suivante : sprite du pylône, sprites des assaillants, atlas des héros, tuiles des égouts et UI, puis autres régions et objets. Ne pas déclarer la refonte générale terminée à partir d'une seule salle.


## Alpha.21 — acteurs
Atlas abyss_actors.png, sprites 48×48, 7 silhouettes d'assaillants et 3 états du cristal ; poses distinctes, palette sobre. Générateur generate-actors.cjs. Les sprites sont les MobSprite du moteur ; aucun ancien sprite n'est affiché dessous.


## Alpha.22 — traitement global
Les textures de jeu non spécifiques sont dérivées au build : x2 lorsque les dimensions le permettent, lissage local, palette fer froide avec nuances végétales dans les égouts, bronze dans la cité et violet dans les halls. Aucune superposition. Les atlas dédiés Abyss restent la référence, ainsi que les polices et masques techniques. Le traitement conserve les silhouettes d'origine et ne constitue pas un redessin manuel de tous les éléments. Générateur Java et contrôles reproductibles ; Android/desktop utilisent le dérivé au rendu, original au calcul.


## Alpha.23 — véritables redessins
Canevas vierge, géométrie originale, contours antialiasés, dégradés métalliques et tissus, palette dark fantasy commune. Six classes aux silhouettes et armes distinctes ; quatorze atlas de créatures (rat, gnoll, crabe, serpent, slime, essaim, Goo, squelette, voleur, chauve-souris, araignée, garde, sapeur, géomancien). 3x. Pas de rééchantillonnage source ; seules taille et présence des frames sont lues. Les autres fichiers restent dérivés provisoires ; inventaire TSV. Conserver le style des tours et pylône, mesurer la qualité en jeu.


## Révision après alpha.23
Le style alpha.23 est rejeté : héros trop petits, textures trop lisses et génériques. La cible redevient pixel art haute résolution, bords adoucis, matière dessin/peinture, silhouettes lisibles, dark fantasy original. Quatre options à comparer (gothique gravé, huile pixellisée, enluminure sombre, néo-rétro réaliste), choix utilisateur avant généralisation. Voir ../OPTIONAL_DEFENSE_ART_BRIEF.md.


## Direction approuvée — A + D (12/12/2026)
Gothique gravé : hachures, silhouettes adultes, matériaux dessinés et contrastes nets ; couleurs D : acier froid, pierre bleutée, cuir brun, bordeaux, reflets ambre et accents froids. Pilotage : guerrier 48x60 par pose, 12 dessins originaux en planche raster et palette 24 couleurs avec alpha, remappés aux slots existants ; +12% de taille logique visible. Autres sprites alpha.23 retirés du rendu. Ambiances : halos pulsés, poussière/motes, nuances propres aux cinq régions ; pas de modification de la FOV ni de la logique. Reste à dessiner chaque armure et tous les autres assets.


## Alpha.25
Retour utilisateur : héros trop petit, ambiances imperceptibles. Échelle monde uniforme 1,65 et effets plus visibles, halos additifs avant brouillard, 8 sources principales + 4 sols et 5 motes/source. Le style A+D reste inchangé. Aucun nouveau redessin livré dans ce correctif.


## Alpha.27 — mage et voleur A+D
Deux nouveaux atlas raster originaux (24 poses au total), robe bleu ardoise et bâton cristallin pour mage, cuir sombre et dagues pour voleur. Extraction manuelle par cellules, suppression fond chroma, palette 32 couleurs, transparence, 48×60 par pose, ancrage bas. Sources 256×128 vérifiées; atlas runtime 1024×512, huit rangs de tier et 21 slots, échelle 165% conservée. Mort des deux nouveaux héros: agenouillement puis chute, pas de retour à la pose debout. RED local sur copie du générateur alpha.26 : mage native 4x atlas; GREEN : 30 768 contrôles. Les variantes d'armures restent des changements de palette, certaines poses sont répétées (voleur manipule une clé dans le slot de lecture). 3 atlas gravés sur 145 remplacés; 142 dérivés provisoires, hors tours/assaillants/pylône spécifiques. Alpha.26 CI 49080034100 terminée avec succès, pas de validation sur téléphone. Aucun nouveau gameplay. Pas de sous-agent de revue; CI alpha.27 et validation visuelle à confirmer.
