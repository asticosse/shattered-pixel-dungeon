# Contrôle local avant préparation des sources

Depuis la racine d’un clone complet sous Linux, avec Python 3 et Git prenant en charge `--no-lazy-fetch` (essais avec Python 3.12 et Git 2.56.1). Le test reprend six fichiers du projet courant et simule le reste dans un dépôt temporaire.

```sh
python3 -B docs/abyss/distribution/test_verifier.py -v
sha=$(git rev-parse --verify HEAD)
python3 -B docs/abyss/distribution/verifier.py "$sha"
```

Pour une livraison, sélectionner **le commit exact de compilation** à la place de HEAD. Conserver la sortie JSON dans un nouveau fichier privé uniquement en cas de succès (code 0). Le rapport indique le commit, l’arbre, les valeurs Gradle de base et, pour chaque fichier suivi, le mode, l’objet Git et le SHA-256. Les changements locaux sont ignorés. Relancer sur le même commit et comparer les rapports avec `cmp`.

La [révision de référence](https://github.com/asticosse/shattered-pixel-dungeon/tree/6cd81864d4c8e523d46a18691dbbd1e89f56c845) fournit l’empreinte de [LICENSE.txt](../../../LICENSE.txt), les mentions dans [AboutScene.java](../../../core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/AboutScene.java) et les déclarations du générateur [AbyssArt.java](../art/AbyssArt.java). Examiner toute divergence avant d’actualiser ces repères. Les liens symboliques, sous-modules, pointeurs LFS et certains noms sensibles interrompent le contrôle.

Ce rapport interne ne crée ni archive ni APK. La recherche littérale ne démontre ni l’affichage des crédits ni l’absence de secrets. Avant tout partage autorisé, examiner les données privées et les droits des ressources, vérifier les dépendances, les instructions et les sources éditables, puis reconstruire depuis le paquet candidat dans un environnement propre. Comparer les fichiers extraits à l’inventaire et justifier chaque écart. Rattacher séparément les paramètres de compilation, la version effective, le paquet Android, le canal, le certificat public et le SHA-256 du binaire selon le [suivi Encre](../CANAL_ENCRE.md). Ne jamais joindre les clés privées.
