# La Prison · M8

Depuis la racine du dépôt, exécuter `python3 prototypes/prison/pack.py Les_Abysses_M8.html`, puis ouvrir le fichier dans un navigateur. Aucun réseau requis pour jouer. Le portrait ouvre l’aide. Toucher le sol ou le geôlier, prendre sa clef et rejoindre la herse au sud. La main automatise l’action principale. Le coffre est facultatif.

## Vérification

- Python, Playwright et Chrome · `python3 prototypes/prison/test.py Les_Abysses_M8.html`
- Node et @napi-rs/canvas · `node prototypes/prison/render.cjs Les_Abysses_M8.html`. Avec l’argument video en plus, la sortie standard contient un flux MJPEG à encoder à 24 images/s. Le parcours de test couvre aussi la défaite après le premier redémarrage. La démonstration diffusée s’arrête à la première victoire.

## Limites et provenance

Les deux ressources graphiques originales ont été générées pour le projet à partir de la colonne Prison de la planche XIII fournie dans le dossier V4, puis encodées en WebP. prison.webp est le décor seul. figures.webp contient quatre poses par acteur, cinq commandes, un portrait, une clef et un coffre. Les jauges, les effets lumineux et les interactions sont calculés séparément. Les déplacements interpolent les positions entre les poses. Le sol, la géométrie des murs et les ombres du décor sont fixes. Les branches nord et est ne mènent pas encore à une autre salle. Prototypage autonome sans accès aux sauvegardes. Contrôler les droits de toutes les ressources avant publication.
