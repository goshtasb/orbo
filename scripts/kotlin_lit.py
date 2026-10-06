"""Kotlin literal helpers shared by gen_brain.py and fixtures.py."""
from __future__ import annotations


def k(s: str | None) -> str:
    """Kotlin string literal, ASCII-only, `$` escaped."""
    if s is None:
        return "null"
    out = []
    for ch in s:
        if ch in '\\"$':
            out.append("\\" + ch)
        elif ch == "\n":
            out.append("\\n")
        elif 32 <= ord(ch) < 127:
            out.append(ch)
        elif ord(ch) > 0xFFFF:  # astral: emit the UTF-16 surrogate pair Kotlin strings use
            v = ord(ch) - 0x10000
            out.append("\\u%04x\\u%04x" % (0xD800 + (v >> 10), 0xDC00 + (v & 0x3FF)))
        else:
            out.append("\\u%04x" % ord(ch))
    return '"' + "".join(out) + '"'
