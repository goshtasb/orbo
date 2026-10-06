from orbo_brain.policy import load
from orbo_brain.text import compile_phrase, host_matches, host_of, normalize, phrase_fires, tokenize

C = load().confusables


def toks(s):
    return tokenize(normalize(s, C))


def test_normalize_ascii_fold_only():
    assert normalize("HeLLo ÉCOLE", C) == "hello École".replace("É", "É")  # only A-Z folded
    assert normalize("A😀B", C) == "a b"


def test_normalize_confusables_and_truncation():
    assert normalize("pоrn", C) == "porn"          # Cyrillic о
    assert normalize("ΝSFW", C) == "vsfw"          # Greek capital Nu folds to v by table
    assert len(normalize("a" * 5000, C)) == 4000


def test_tokenize_spec_example():
    assert toks("What's 18+ $9.99?") == ["what", "s", "18", "+", "$", "9", "99"]


def test_phrase_slots_optional_prefix_num():
    p = compile_phrase("send [me] [a] pic|photo", C)
    assert phrase_fires(toks("pls send a photo"), p)
    assert phrase_fires(toks("send pic"), p)
    assert not phrase_fires(toks("photo send"), p)
    assert phrase_fires(toks("PORNHUB"), compile_phrase("porn*", C))
    assert phrase_fires(toks("only $19.99"), compile_phrase("$ <num>", C))
    assert phrase_fires(toks("what's your real name"), compile_phrase("what s|is your real_name", C))


def test_phrase_backtracks_over_optional():
    p = compile_phrase("our [little] secret", C)
    assert phrase_fires(toks("it's our secret"), p)
    assert phrase_fires(toks("our little secret"), p)


def test_host_parsing_and_matching():
    assert host_of("HTTPS://Www.Example.XXX:443/a?b", C) == "www.example.xxx"
    assert host_matches("www.example.xxx", ".xxx")
    assert host_matches("onlyfans.com", "onlyfans.com")
    assert host_matches("www.onlyfans.com", "onlyfans.com")
    assert not host_matches("notonlyfans.com", "onlyfans.com")
    assert host_of("not a url", C) is None
