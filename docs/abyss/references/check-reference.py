#!/usr/bin/env python3
"""Verify the immutable V4 reference archive; no extraction or network access."""
import argparse
import hashlib
import json
from pathlib import Path
import sys
import zipfile


def digest(stream):
    h = hashlib.sha256()
    for block in iter(lambda: stream.read(1024 * 1024), b''):
        h.update(block)
    return h.hexdigest()


def verify(archive, manifest):
    if archive.stat().st_size != manifest['size_bytes']:
        raise ValueError('archive size differs from original')
    with archive.open('rb') as f:
        if digest(f) != manifest['sha256']:
            raise ValueError('archive SHA-256 differs from original')
    with zipfile.ZipFile(archive) as z:
        names = z.namelist()
        for name, expected in manifest['members'].items():
            if names.count(name) != 1:
                raise ValueError(f'missing or duplicate reference: {name}')
            with z.open(name) as f:
                if digest(f) != expected:
                    raise ValueError(f'reference SHA-256 differs: {name}')
        if z.testzip() is not None:
            raise ValueError('archive CRC failure')
    return len(manifest['members'])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('archive', type=Path)
    parser.add_argument('--manifest', type=Path, default=Path(__file__).with_name('manifest.json'))
    args = parser.parse_args()
    try:
        manifest = json.loads(args.manifest.read_text(encoding='utf-8'))
        count = verify(args.archive, manifest)
    except (OSError, ValueError, KeyError, zipfile.BadZipFile) as exc:
        print(f'V4 reference unavailable or invalid: {exc}', file=sys.stderr)
        return 1
    print(f'OK: {args.archive.name}, archive SHA-256 and {count} reference members verified')
    return 0


if __name__ == '__main__':
    sys.exit(main())
