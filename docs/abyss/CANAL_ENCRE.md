# Mises à jour en jeu · canal de test Encre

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
