#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
"""Strict equality of independent fresh-profile replays of seed 1, floor 1."""
import difflib
import sys
from pathlib import Path


def main(root):
    root = Path(root)
    failed = False
    for name in ('phases.txt', 'map-1-1.txt'):
        a, b = (root / f'replay-{label}' / name for label in ('A', 'B'))
        left, right = a.read_text(encoding='utf-8'), b.read_text(encoding='utf-8')
        if not left.strip() or not right.strip():
            raise AssertionError(f'empty replay: {name}')
        if name == 'phases.txt':
            for phase in ('doors', 'water', 'grass', 'traps', 'decorate'):
                for trace in (left, right):
                    if f'ABYSS_GENERATION phase={phase} ' not in trace:
                        raise AssertionError(f'missing generation phase: {phase}')
        else:
            for trace in (left, right):
                seed, depth, width, height, *cells = map(int, trace.split())
                if (seed, depth) != (1, 1) or len(cells) != width * height:
                    raise AssertionError('unexpected replay map')
        if left != right:
            failed = True
            print(f'FAIL {name}: independent replays differ', file=sys.stderr)
            if name == 'phases.txt':
                print('\n'.join(difflib.unified_diff(left.splitlines(), right.splitlines(), fromfile=str(a), tofile=str(b))), file=sys.stderr)
            else:
                print(f'map dimensions and content must match: {a} / {b}', file=sys.stderr)
        else:
            print(f'OK {name}: independent replays identical')
    return int(failed)


if __name__ == '__main__':
    sys.exit(main(sys.argv[1]))
