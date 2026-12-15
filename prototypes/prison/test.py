# SPDX-License-Identifier: GPL-3.0-or-later
from playwright.sync_api import sync_playwright
from pathlib import Path
import sys,shutil
with sync_playwright() as pw:
    browser=pw.chromium.launch(executable_path=shutil.which('google-chrome') or '/usr/bin/chromium',args=['--no-sandbox'])
    p=browser.new_page(viewport={'width':360,'height':800},device_scale_factor=3,has_touch=True)
    errors=[]
    p.on('pageerror',lambda e: errors.append(str(e)))
    p.goto(Path(sys.argv[1]).resolve().as_uri())
    p.wait_for_function('window.ready===true',timeout=4000)
    p.screenshot(path='Prison_M8.png')
    def tap(x,y):
        rect=p.locator('canvas').bounding_box()
        p.touchscreen.tap(rect['x']+x*rect['width']/852,rect['y']+y*rect['height']/1846)
        p.wait_for_function('!busy')
    def check(s):
        assert p.evaluate(s),s
    tap(110,1740)
    check("modal==='bag'")
    p.screenshot(path='Sac_M8.png')
    tap(400,1400)
    tap(426,1740)
    check('traps===0')
    tap(262,1740)
    check('potions===0 && hero.hp===42')
    tap(585,1740)
    tap(745,1740)
    for i in range(5):
        if p.evaluate('foe.hp>0'):tap(*p.evaluate('[foe.x,foe.y-60]'))
    check('foe.hp<=0 && hero.hp>0')
    tap(*p.evaluate('[foe.x,foe.y-35]'))
    check('key')
    tap(266,810)
    check('opened')
    tap(426,1510)
    check("modal==='won'")
    tap(425,1110)
    check("!key && !opened && foe.hp>0")
    for _ in range(10):
        if p.evaluate('modal'): break
        tap(585,1740)
    check("modal==='lost'")
    tap(425,1110)
    tap(92,102)
    check("modal==='help'")
    assert not errors,errors
    print('OK mobile, inventory, trap, potion, wait, interaction, combat, key, chest, exit, reset')
    browser.close()
