"""Flesch-Kincaid grade level for the A4 age-fit check (docs/ml/evaluation.md §3). Pure functions, no I/O.

FK grade = 0.39 * (words / sentences) + 11.8 * (syllables / words) - 15.59. The syllable count is a heuristic
(vowel groups with a silent-e and a few ending adjustments), which is what the rubric asks for.
"""
from __future__ import annotations

import re

_WORD = re.compile(r"[A-Za-z]+(?:'[A-Za-z]+)?")
_SENTENCE_END = re.compile(r"[.!?]+")
_VOWEL_GROUPS = re.compile(r"[aeiouy]+")


def words(text: str) -> list[str]:
    return _WORD.findall(text)


def sentence_count(text: str) -> int:
    return max(1, len([s for s in _SENTENCE_END.split(text) if s.strip()]))


def syllables(word: str) -> int:
    w = word.lower().strip("'")
    if not w:
        return 0
    count = len(_VOWEL_GROUPS.findall(w))
    if w.endswith("e") and not w.endswith(("le", "ee", "ye")) and count > 1:
        count -= 1
    if w.endswith(("ed",)) and not w.endswith(("ted", "ded")) and count > 1:
        count -= 1
    return max(1, count)


def flesch_kincaid_grade(text: str) -> float:
    ws = words(text)
    if not ws:
        return 0.0
    grade = 0.39 * (len(ws) / sentence_count(text)) + 11.8 * (sum(syllables(w) for w in ws) / len(ws)) - 15.59
    return round(max(0.0, grade), 2)
