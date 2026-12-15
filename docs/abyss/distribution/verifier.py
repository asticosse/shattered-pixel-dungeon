"""Inventaire local des sources suivies à une révision Git exacte."""
import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
from pathlib import PurePosixPath

GPL = "d0495053051967ebe76fb1facd287d79d1ed800da1be75cf501a556bc39a0472"
ABOUT = "core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/AboutScene.java"
CREDITS = ("_Evan Debenham_", "_Watabou_", "Aleksandar Komitov", "Lumine Haaristo",
           "PumpkinVolt", "Celesti", "Alastair Braun", "Cube Code", "libGDX",
           "Edu García", "Kevin MacMartin", "Transifex")
CHECKS = {
    ABOUT: ("Oleg Dolya", "GNU General Public License", "version 3", "any later version",
            "WITHOUT ANY WARRANTY", *CREDITS),
    "README.md": ("Shattered Pixel Dungeon", "Watabou"),
    "core/build.gradle": ("generateAbyssArt", "docs/abyss/art/AbyssArt.java"),
    "android/build.gradle": ("generateAbyssArt", "appVersionCode", "appVersionName"),
}
REQUIRED = {"LICENSE.txt", "build.gradle", "settings.gradle", "gradlew",
            "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties",
            "android/src/main/AndroidManifest.xml", "docs/abyss/art/AbyssArt.java",
            "SPD-classes/build.gradle", "services/build.gradle", *CHECKS}
GIT = ["git", "--no-lazy-fetch", "--no-replace-objects"]


def git(*args):
    return subprocess.check_output([*GIT, *args], stderr=subprocess.DEVNULL)


def audit(sha):
    if not re.fullmatch("[0-9a-f]{40}", sha) or git("cat-file", "-t", sha) != b"commit\n":
        raise ValueError("Commit SHA-1 complet requis")
    entries = {}
    for row in git("ls-tree", "-r", "-z", sha).split(b"\0")[:-1]:
        info, path = row.decode().split("\t", 1)
        mode, kind, oid = info.split()
        name = PurePosixPath(path.lower()).name
        if mode not in ("100644", "100755") or kind != "blob":
            raise ValueError("Lien ou sous-module à examiner")
        if (name.startswith(".env") or name in {"local.properties", "key.properties",
                "keystore.properties", "google-services.json", "id_rsa", "id_ed25519"}
                or name.endswith((".apk", ".aab", ".jks", ".keystore", ".p12", ".pfx", ".key", ".pem"))):
            raise ValueError("Nom potentiellement sensible ou binaire Android suivi")
        entries[path] = {"mode": mode, "blob": oid}
    missing = REQUIRED - entries.keys()
    if missing:
        raise ValueError("Fichiers absents : " + ", ".join(sorted(missing)))
    if not any(path.startswith("core/src/main/assets/") for path in entries):
        raise ValueError("Ressources du jeu absentes")
    # Une seule lecture Git en lot, sans matérialiser le contenu sur disque.
    with subprocess.Popen([*GIT, "cat-file", "--batch"], stdin=subprocess.PIPE,
                          stdout=subprocess.PIPE, stderr=subprocess.DEVNULL) as proc:
        try:
            for path, item in entries.items():
                oid = item["blob"]
                proc.stdin.write((oid + "\n").encode())
                proc.stdin.flush()
                head = proc.stdout.readline().decode().split()
                if len(head) != 3 or head[:2] != [oid, "blob"]:
                    raise ValueError("Objet Git indisponible")
                data = proc.stdout.read(int(head[2]))
                if len(data) != int(head[2]) or proc.stdout.read(1) != b"\n":
                    raise ValueError("Objet Git incomplet")
                if data.startswith(b"version https://git-lfs.github.com/spec/"):
                    raise ValueError("Objet LFS à récupérer et à contrôler séparément")
                item["sha256"] = hashlib.sha256(data).hexdigest()
                if path in REQUIRED and not data.strip():
                    raise ValueError("Fichier requis vide : " + path)
                if path == "LICENSE.txt" and item["sha256"] != GPL:
                    raise ValueError("Licence différente de la référence")
                for marker in CHECKS.get(path, ()):
                    if marker.encode() not in data:
                        raise ValueError("Mention manquante dans " + path + " : " + marker)
                if path == "build.gradle":
                    version = {}
                    for key, pattern in (("appVersionCode", r"[0-9]+"),
                                         ("appVersionName", r"'[a-zA-Z0-9.+_-]+'"),
                                         ("appPackageName", r"'[a-zA-Z0-9._]+'")):
                        values = re.findall(r"(?m)^[ \t]*" + key + r" *= *(" + pattern + r") *$", data.decode())
                        if len(values) != 1:
                            raise ValueError("Déclaration Gradle à examiner : " + key)
                        version[key] = values[0].strip("'")
        finally:
            proc.stdin.close()
        if proc.wait():
            raise ValueError("Lecture Git interrompue")
    return {"commit": sha, "tree": git("rev-parse", sha + "^{tree}").decode().strip(),
            "gradle_base": version, "files": entries, "count": len(entries)}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("commit")
    args = parser.parse_args()
    try:
        # Un clone partiel doit échouer sans tenter de contacter son serveur.
        os.environ["GIT_ALLOW_PROTOCOL"] = ""
        print(json.dumps(audit(args.commit), sort_keys=True, indent=2))
    except (OSError, subprocess.SubprocessError, ValueError) as error:
        sys.exit(str(error) if type(error) is ValueError else "Lecture locale impossible")
