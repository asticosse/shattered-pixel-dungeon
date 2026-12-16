"""Contracts across Android, the engine and the non-exported Encre test activity."""
from pathlib import Path
import xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[3]
core = root / 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
android = root / 'android/src/main'
src = android / 'java/com/shatteredpixel/shatteredpixeldungeon/android'
def read(p):
    return p.read_text(encoding="utf-8")
assert '"Laboratoire"' in read(core / "scenes/TitleScene.java")
assert 'Rapport' in read(core / 'windows/WndGame.java')
ns = '{http://schemas.android.com/apk/res/android}'
manifest = ET.parse(android.parent / "debug/AndroidManifest.xml")
activity = manifest.find('application/activity')
assert activity.get(ns+'exported') == 'false' and activity.get(ns+'process') == ':laboratoire'
assert 'LaboratoryLauncher' not in read(android/'AndroidManifest.xml')
launcher = read(src/'AndroidLauncher.java')
assert 'getCacheDir()' in launcher and 'EncreLaboratoire' in launcher
assert '"ShatteredPixelDungeon"' in launcher
assert 'Laboratory.protectedHero()' in read(core/'actors/hero/Hero.java')
assert 'Laboratory.active()' in read(core/'scenes/InterlevelScene.java')
report = read(src/'EncreReport.java')
for term in ['Intent.ACTION_SEND','Intent.createChooser','EXTRA_TEXT','EXTRA_STREAM','FLAG_GRANT_READ_URI_PERMISSION','FileProvider.getUriForFile']:
    assert term in report, term
assert 'FLAG_GRANT_WRITE_URI_PERMISSION' not in report
assert not any(t in report for t in ['http://','https://','getDeviceId','getAccounts','getStackTrace'])
game = read(core / "scenes/GameScene.java")
restart = game.split('public static void gameOver()', 1)[1].split('GamesInProgress.selectedClass', 1)[0]
assert 'Laboratory.active()' in restart and 'TitleScene.class' in restart, "lab death must not open normal hero selection"
assert 'Laboratory.report =' not in game, "rotation or descent discards the report"
assert 'Laboratory.report.suspend()' in game.rsplit('public void destroy()', 1)[1].split('super.destroy()', 1)[0]
assert 'Laboratory.newRun()' in read(core / 'scenes/InterlevelScene.java')
assert 'cellSelector.zoom(' in game and 'RuntimeException | OutOfMemoryError' in game
assert activity.get(ns+'launchMode') == 'singleTop', "duplicate test activity"
assert 'Laboratory.active() ? TitleScene.class : StartScene.class' in read(core/'scenes/InterlevelScene.java')
assert 'Masquer les commandes' in read(core/'abyss/Laboratory.java')
assert 'new Window()' in game and 'cleanView' in game, "test view needs an input blocker"
print('OK Encre isolation, rapport volontaire et capture en lecture seule')
