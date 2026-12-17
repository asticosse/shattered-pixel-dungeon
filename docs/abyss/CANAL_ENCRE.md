# Mises à jour en jeu · canal de test Encre

## Jalon privé Encre alpha.37 · 17 décembre 2026

Encre 0.1.0-alpha.37, code 974, démarrage standard. [Sources d288d362](https://github.com/asticosse/shattered-pixel-dungeon/tree/d288d362f49c55b9dbae3db9982bacd7dbc83f65) · [Contrôles Java](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50134665978) · [APK signé](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/50134665865). SHA-256 de l’APK `f7e0a075c447de822f40f0bf4ef5bc7f2b1fba91e0a5db837e6cb347ef4c5e12`. Aucune diffusion publique ni OTA. Installation, fluidité et fidélité artistique à vérifier sur téléphone.

Paquet `fr.abyssguardians.game.indev.encre`. Certificat SHA-256 `d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b`. Ne pas désinstaller en cas de refus de mise à jour.


## Retour Alpha.36 — priorité à la fidélité visuelle (15 décembre 2026)

[Recette utilisateur et audit vidéo](RECETTE_ALPHA36.md) : installation et menu/sélection 5/5, environnements et profondeur 3/5, continuité/acteurs/interfaces 2/5, fluidité 4/5, fidélité 1/5. La validation technique ne vaut pas validation artistique. Cette décision de reprise remplace les anciennes priorités de simple multiplication des textures. P0 : retrouver les planches V4 originales, produire une scène témoin Égouts cohérente au niveau salle/couloir, traiter raccords portes/parois/eau et profondeur, harmoniser échelle des acteurs/objets et interfaces/refuge. Garder la grille logique, les règles de jeu, le menu et le canal signé. Étendre aux cinq régions seulement après preuve visuelle ; Prison un seul étage. Pas de nouvelle palette arbitraire, pas de refonte de gameplay, pas d'APK intermédiaire. Les références illustrées n'ont pas été retrouvées lors de cette recette : comparaison directe à effectuer avant de présenter un rendu comme fidèle. Aucun test appareil des régions tardives dans la vidéo échantillonnée. Objectifs de sortie proposés détaillés dans la recette.

---

## Correction du préflight Alpha.36

[Premier lancement 49554673751](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49554673751) : échec avant compilation, ForgedHeroArtTest ligne 17 comparait la pose brute avec l'atlas passé par V4MaterialFinish.volume. Le test doit vérifier la pose finie à son emplacement exact, ainsi que l'alpha, les contours et les limites de variation RGB. Même mise en cohérence préventive du contrat de couleur du bouton bronze (rectangle natif RED_BUTTON uniquement), couvert par V4MaterialFinishTest. Aucun changement de production, de version, de signature ou suppression de suite. Nouvelle compilation signée à qualifier.

---

## Jalon demandé alpha.36 / 973 — 15 décembre 2026

Candidat privé Encre, départ standard. Le code cumulatif a2b5857 est qualifié par [CI 49553166272](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49553166272) : compilation core, génération, tests d'intégration, 531463 assertions synthétiques du sanctuaire, 531460 sur ressources générées, 73729 rectangles, 98344 voûtes compactes, 606478 assertions des 100 poses et sept médaillons, relectures indépendantes identiques. La livraison demandée incrémente le code à 973 et la version à alpha.36 ; préflight APK renforcé sur 16 PNG emballés, dimensions des atlas critiques, intégrité ZIP, certificat et paquet inchangés. Validation de la compilation signée et du binaire en attente ; aucun APK ne doit être annoncé disponible avant vérification. Pas de release publique ni OTA sans autorisation. Recette : mise à jour alpha.35 sans désinstallation, menu/refuge, nouvelle partie, Égouts/Grottes, Cité/Salles, boss, lisibilité, fluidité et fidélité aux planches. La qualité picturale définitive n'est pas acquise.

---

## Jalon alpha.35 qualifié · 15 décembre

[CI 49497535069](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49497535069) réussie. APK Encre privé **0.1.0-alpha.35 / 972**, départ normal, [sources exactes 8b2c0895](https://github.com/asticosse/shattered-pixel-dungeon/tree/8b2c0895b95fa520c6410c3c4e23e933f6a7a2ab), artefact [16858666128](https://github.com/asticosse/shattered-pixel-dungeon/actions/runs/49497535069/artifacts/16858666128), 54 017 298 octets. SHA-256 APK `7ec7b5ffba14b68053899dc5730fb68cea6412e2e064c3f180159abbf1a2d02d`. Certificat permanent SHA-256 `d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b`, paquet fr.abyssguardians.game.indev.encre, Android API 36. ZIP récupéré et vérifié, APK et quatre ressources régionales présents, empreinte concordante. 1 688 cas topologiques, 18 759 assertions ponts, 203 contrôles moteur, 84 niveaux / 133 672 assertions / 11 cases de pont. Premier lancement signé échoué sur omission de Region.java, corrigé sans modifier la version. Aucun test sur téléphone ni publication OTA.

## Candidat alpha.35 / 972

Le prochain APK est demandé par le joueur et utilise le départ standard. Le code est incrémenté à 972. La version n'est livrée qu'après vérification du workflow signé et du certificat permanent. Distribution privée par téléchargement direct ; aucune publication ni disponibilité OTA nouvelle sans autorisation.

## Point de départ

Les anciens APK alpha.33 et Prison V4 ne sont pas des clients du nouveau canal. La démo Prison V4 utilisait un certificat temporaire. Une première installation distincte du futur paquet signé Encre est nécessaire. Le paquet initial signé est [M7.3](ETAT_PROJET.md), code 971. Son installation sur téléphone reste à vérifier. « Encre » désigne le canal de développement, pas une décision sur le titre commercial.

## Contrat de distribution

- Identifiant stable de test : fr.abyssguardians.game.indev.encre. Certificat permanent contrôlé par le workflow et le client. Version de test produite 0.1.0-alpha.34, code 971 désormais utilisé. Passer au minimum à 972 et à une version supérieure avant le prochain APK. Incrémenter le code et la version à chaque binaire de test distribué, y compris entre essais Prison et essais normaux. Ne pas incrémenter à chaque changement de source.
- Le bouton « Mises à jour » dans TitleScene ouvre le client Android existant. Recherche volontaire dans les 20 dernières publications GitHub. Seules les préversions non brouillon de forme encre-v0.1.0-alpha.34 et de code supérieur sont admissibles. Si aucun paquet Encre ne figure dans cette fenêtre, le client le signale. Aucune requête nécessaire pour jouer hors ligne.
- Le téléchargement exige LesAbysses-encre.apk, VERSION-CODE.txt et SHA256SUMS.txt. Contrôles de taille, empreinte, paquet, version et certificat. Le joueur choisit de télécharger puis d’installer, Android confirme. Le canal concerne les tests hors boutique. Revoir séparément la distribution boutique avant publication.
- Le workflow prison-preview.yml ne construit le paquet que sur la branche V4, si le message du commit commence explicitement par `[encre-test] ` ou `[encre-prison] `. Réserver ces commandes aux jalons d’essai ou à une demande d’APK. Le second active le sixième étage sur une nouvelle partie. Le premier conserve le départ normal. Le rendu Prison reste actif dans les deux modes. Ne pas ajouter de marqueur de compilation aux livraisons ordinaires.
- Le dossier dist reste un artefact de test. Aucune publication GitHub automatique. Pour rendre une version accessible dans le jeu, après autorisation de diffusion publique, vérifier l’artefact, le code croissant, l’absence du tag et la concordance du commit. Créer une préversion GitHub sur le SHA indiqué dans COMMIT.txt avec le tag exact de TAG.txt et les fichiers de dist, les mentions et l’accès aux sources correspondantes. Une simple pièce jointe privée ne suffit pas au bouton en jeu.

## Qualification prévue

Sur appareil, installer une première version permanente N puis ouvrir le menu hors connexion, sans version plus récente puis avec N+1. Essayer le refus puis la reprise de l’installation. Vérifier le numéro affiché, le démarrage d’une partie neuve et l’absence de proposition de retour à N. Tester le rejet d’un mauvais paquet ou d’un certificat différent dans un environnement isolé. Ne jamais publier de paquet défectueux pour ces tests. Aucun de ces essais n’est encore validé.
