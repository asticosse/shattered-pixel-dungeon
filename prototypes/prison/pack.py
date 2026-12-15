# SPDX-License-Identifier: GPL-3.0-or-later
from pathlib import Path
from base64 import b64encode
import sys
root=Path(__file__).parent
page=(root/'index.html').read_text(encoding='utf8')
for name in ['prison.webp','figures.webp']:
    page=page.replace(name,'data:image/webp;base64,'+b64encode((root/name).read_bytes()).decode())
Path(sys.argv[1]).write_text(page,encoding='utf8')
