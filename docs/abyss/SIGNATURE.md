# Signature permanente — propriétaire du fork
Conserver le même applicationId debug fr.abyssguardians.game.indev et une clé privée unique. Ne jamais déposer la clé dans Git, le chat ou une archive publique. Générer localement avec le JDK : 
```powershell
keytool -genkeypair -keystore "$HOME\abyss-signing.p12" -storetype PKCS12 -alias abyss -keyalg RSA -keysize 3072 -validity 10000
```
Conserver une sauvegarde chiffrée hors du dépôt. Dans Settings > Secrets and variables > Actions, créer 4 repository secrets: ABYSS_KEYSTORE_B64 (contenu de [Convert]::ToBase64String([IO.File]::ReadAllBytes("$HOME\abyss-signing.p12")) exécuté localement), ABYSS_STORE_PASSWORD, ABYSS_KEY_ALIAS (abyss), ABYSS_KEY_PASSWORD (même mot de passe PKCS12). Ne transmettre aucun secret au chat. Relancer le workflow. Sans secrets, APK de test debug temporaire comme avant. La première transition vers la nouvelle signature ne peut remplacer un APK signé avec une autre clé. Faire une sauvegarde avant toute désinstallation. Le bouton Mises à jour ouvre Actions, pas encore un installeur intégré. Publication stable et contrôle du certificat avant installation restent à réaliser.


## Signature et distribution alpha.7.1
L'utilisateur indique avoir créé les quatre secrets depuis Termux. La CI exige désormais les quatre valeurs (plus de repli debug éphémère). Elle compare le certificat public extrait du PKCS12 à celui de l'APK avec apksigner ; le fichier de clé n'est pas publié. Publication GitHub Releases en préversion par un job séparé sans secrets de signature ; aucun écrasement de version existante. APK directement téléchargeable, lien du jeu vers Releases. Installation intégrée et test de mise à jour réelle encore à réaliser. Conserver une copie chiffrée hors Termux et hors dépôt.
