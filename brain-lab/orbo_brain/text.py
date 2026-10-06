"""Normalize, tokenize and phrase matching (brain-algorithm.md §1–3). Pure functions, no I/O.

The Kotlin brain implements the same functions; golden fixtures hold the two to identical output.
"""
from __future__ import annotations

from dataclasses import dataclass

MAX_UNITS = 4000


def normalize(text: str, confusables: dict[str, str]) -> str:
    out = []
    for ch in text or "":
        ch = confusables.get(ch, ch)
        if "A" <= ch <= "Z":
            ch = chr(ord(ch) + 32)
        elif ord(ch) > 0xFFFF or 0xD800 <= ord(ch) <= 0xDFFF:
            ch = " "
        out.append(ch)
    return "".join(out)[:MAX_UNITS]


def tokenize(normalized: str) -> list[str]:
    tokens, run = [], []
    for ch in normalized:
        if "a" <= ch <= "z" or "0" <= ch <= "9":
            run.append(ch)
            continue
        if run:
            tokens.append("".join(run))
            run = []
        if ch in "$+":
            tokens.append(ch)
    if run:
        tokens.append("".join(run))
    return tokens


@dataclass(frozen=True)
class Atom:
    """One token pattern: exact word, prefix (`word*`) or any number (`<num>`)."""
    kind: str  # "word" | "prefix" | "num"
    value: str = ""

    def matches(self, token: str) -> bool:
        if self.kind == "num":
            return token.isascii() and token.isdigit()
        if self.kind == "prefix":
            return token.startswith(self.value)
        return token == self.value


@dataclass(frozen=True)
class Slot:
    alternatives: tuple[tuple[Atom, ...], ...]
    optional: bool


def compile_phrase(phrase: str, confusables: dict[str, str]) -> tuple[Slot, ...]:
    slots = []
    for raw in phrase.split(" "):
        if not raw:
            continue
        optional = raw.startswith("[") and raw.endswith("]")
        body = raw[1:-1] if optional else raw
        alts = []
        for alt in body.split("|"):
            if alt == "<num>":
                alts.append((Atom("num"),))
                continue
            star = alt.endswith("*")
            toks = tokenize(normalize(alt[:-1] if star else alt, confusables))
            if not toks:
                raise ValueError(f"empty alternative in phrase {phrase!r}")
            atoms = [Atom("word", t) for t in toks]
            if star:
                atoms[-1] = Atom("prefix", toks[-1])
            alts.append(tuple(atoms))
        slots.append(Slot(tuple(alts), optional))
    if not slots or all(s.optional for s in slots):
        raise ValueError(f"phrase {phrase!r} must have a required slot")
    return tuple(slots)


def _match_from(tokens: list[str], i: int, slots: tuple[Slot, ...], k: int) -> bool:
    if k == len(slots):
        return True
    slot = slots[k]
    for alt in slot.alternatives:
        end = i + len(alt)
        if end <= len(tokens) and all(a.matches(tokens[i + j]) for j, a in enumerate(alt)):
            if _match_from(tokens, end, slots, k + 1):
                return True
    return slot.optional and _match_from(tokens, i, slots, k + 1)


def phrase_fires(tokens: list[str], slots: tuple[Slot, ...]) -> bool:
    return any(_match_from(tokens, i, slots, 0) for i in range(len(tokens)))


def host_of(url: str | None, confusables: dict[str, str]) -> str | None:
    if not url:
        return None
    u = normalize(url.strip(), confusables)
    sep = u.find("://")
    if sep <= 0:
        return None
    rest = u[sep + 3:]
    for stop in "/?#:":
        cut = rest.find(stop)
        if cut >= 0:
            rest = rest[:cut]
    return rest or None


def host_matches(host: str | None, suffix: str) -> bool:
    if not host:
        return False
    bare = suffix[1:] if suffix.startswith(".") else suffix
    return host == bare or host.endswith("." + bare) or (suffix.startswith(".") and host.endswith(suffix))
