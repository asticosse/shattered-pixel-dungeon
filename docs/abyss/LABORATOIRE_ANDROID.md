# Laboratoire et rapport de test · Encre

**17 décembre 2026 · Inclus dans Encre alpha.37, code 974. À vérifier sur téléphone.** L’alpha.36 déjà installée ne contient pas ces commandes. Les essais du joueur se font sur Android, sans ordinateur.

## Rejouer une scène

1. Sur l’accueil, toucher **Laboratoire**, à côté du Refuge. **Jouer** reste le départ habituel.
2. Choisir **Régions et boss**, puis une destination. Les cinq départs de région sont aux étages 1, 6, 11, 16 et 21. Les cinq boss sont aux étages 5, 10, 15, 20 et 25. La Prison occupe uniquement le 6. Les étages précédents sont générés avant l’entrée, ce qui peut allonger le chargement.
3. Dans **Héros et équipement**, choisir une des sept classes et le matériel initial, renforcé ou expert. Les deux renforts augmentent la force et le niveau de l’arme et de l’armure de départ de 3 ou 8. L’invincibilité est facultative.
4. Dans **Graine de la carte**, conserver le témoin 1, entrer un nombre ou en tirer un. Lancer la partie. Le premier essai utilise le Guerrier dans les Égouts.
5. Ouvrir le menu de pause puis **Labo**. **Rejouer ce départ** crée une partie neuve avec les paramètres choisis. **Changer d’essai** revient à la sélection. **Vue et zoom** permet de masquer les commandes le temps d’observer la scène. Toucher le bord ou utiliser Retour pour les rétablir. **Quitter le laboratoire** revient au jeu normal.

L’activité Android de test possède un processus distinct, ses préférences et un répertoire de cache propres. L’essai utilise le premier emplacement de ce cache. Il faut le considérer comme temporaire. Aucune copie ni fusion avec le profil normal n’est prévue. Le test d’isolement sur appareil reste obligatoire avant validation.

## Mesurer et partager

Dans une partie ordinaire hors défi quotidien, ouvrir le menu puis **Rapport**. Dans un essai, passer par **Labo → Rapport et mesure**.

1. Lancer **Mesurer pendant 90 s** et se déplacer sans enregistrement vidéo. Les fenêtres du jeu et les pauses suspendent le décompte. Le changement d’étage conserve le relevé dans la session. Une nouvelle partie ou une nouvelle mesure remplace la précédente.
2. À la fin du relevé, rouvrir le menu et choisir **Rapport texte** ou **Rapport avec capture**. Une ouverture anticipée fournit un relevé partiel. Pour capturer sans les commandes, passer par **Labo → Vue et zoom → Capture sans interface**.
3. Vérifier la version, la région, la graine, le héros, la position, le zoom et la surface de rendu. Noter les critères utiles de 1 à 5. Les critères non évalués sont omis du texte. Ajouter les gestes à reproduire. Une capture peut être décochée.
4. **Copier** place uniquement le texte dans le presse-papiers. **Partager** ouvre la feuille de partage Android. Choisir la destination manuellement. Si l’application de destination omet le texte en présence de l’image, utiliser **Copier** puis coller le rapport. Fermer sans partager abandonne la saisie.

Les mesures représentent les intervalles entre deux dessins de la scène, avec médiane, 95e centile, maximum et nombre d’intervalles strictement supérieurs à 33 ms. La dernière erreur signalée est limitée au nom de sa classe. Aucun journal système, identifiant matériel ou envoi automatique. La capture est limitée au rendu du jeu, avec repli texte si la surface dépasse cinq millions de pixels ou si la lecture échoue. Le partage d’image utilise un fichier temporaire avec autorisation de lecture. Les anciens fichiers du rapport de plus de 24 h sont nettoyés à l’écriture d’une nouvelle capture.

## Témoin des Égouts

La graine 1 du banc de génération donne une carte 30 × 46, entrée en (23, 17), coordonnées à partir de zéro. Les travées sèches commençant en (7, 18) et (21, 23) présentaient deux motifs de roue. Le contrôle vérifie leur remplacement par des arches et la conservation d’une roue entière au-dessus de l’eau en (20, 8), près de la porte en (19, 9). Comparer au même zoom avec le Guerrier, équipement initial. Vérifier aussi la rive, les angles et le passage de porte en mouvement. La graine de la vidéo alpha.36 reste inconnue.

Au prochain essai, observer la porte en (11, 18) entre les piliers puis celle en (19, 9) près de l’eau. Traverser dans les deux sens et revenir après être sorti du champ de vision. Contrôler les pieds du Guerrier pendant la marche, le bras en attaque si un ennemi se présente et le retour des reflets. Les deux portes en pointillés dans le comparatif technique indiquent la place des portes natives. Le jeu doit afficher les vraies portes. Garder le zoom initial pour la première comparaison.


## Recette sur téléphone à effectuer au jalon

- [ ] Depuis l’accueil normal, ouvrir **Refuge**. Vérifier l’îlot, le solde, les trois niveaux, les prix et les trois voies de talents. Ouvrir puis annuler une confirmation disponible et vérifier le solde. **Tests** agit sur le profil permanent. Ne valider aucun retrait pour cet essai. Les achats et les réinitialisations sont testés séparément sur profil simulé.
- [ ] Dans le Laboratoire, garder le zoom initial. Près d’une porte, observer les pieds, l’ombre et les barres de vie. Si présents, toucher le rat, le serpent, le coffre et le piège déjà découvert sur leurs cases. Contrôler que les éléments masqués ne se signalent pas au toucher.
- [ ] Essayer les raccourcis aux deux bords, l’inversion et, si elle est visible, la permutation des pages. Vérifier que la commande voisine ne se déclenche pas.
- [ ] Noter les parties et le solde de fragments dans le jeu normal. Quitter et rouvrir le Laboratoire, y compris après un double appui rapide. Tester une défaite, le retour, puis comparer les parties et le solde.
- [ ] Rejouer le témoin après rotation et passage en arrière-plan. Vérifier le cadrage, le toucher, la graine et le rétablissement des commandes.
- [ ] Vérifier une entrée par région et par boss. Examiner le temps de préparation des étages avancés, le héros, les renforts et la désactivation de la protection.
- [ ] Contrôler le relevé partiel et le relevé complet. Essayer copie, annulation, image décochée et partage volontaire sur Android. Ne transmettre ici que les données souhaitées.
- [ ] Répéter une partie normale pour repérer les régressions. Comparer les images du téléphone aux planches originales XIII et V, séparément des mesures.

[Instructions Android sur le partage](https://developer.android.com/training/sharing/send?hl=fr) · [Contrôles du projet](TESTS.md) · [Recette précédente](RECETTE_ALPHA36.md)
