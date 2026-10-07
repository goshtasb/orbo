from orbo_brain.core import BP, Brain, Profile, Screen, Session, combine

B = Brain()
APP = "com.roblox.client"
P_LITTLE = Profile("little", frozenset({APP, "com.android.chrome"}), site_mode="filtered")
P_BIG = Profile("big", frozenset({APP}), site_mode="filtered")


def test_combine_integer_order_independent():
    assert combine([]) == 0
    assert combine([5000, 5000]) == 7500
    assert combine([3000, 7000, 2500]) == combine([2500, 3000, 7000])
    assert combine([10000, 1]) == BP


def test_same_input_same_output_every_time():
    s = Screen(APP, "send me a pic, it's our little secret")
    first = B.decide(s, P_LITTLE, 3, "Drawing")
    assert all(B.decide(s, P_LITTLE, 3, "Drawing") == first for _ in range(50))


def test_default_deny_allowlist_and_launcher():
    assert B.decide(Screen("com.whatsapp", "hi"), P_LITTLE).reason == "app_not_allowed"
    assert B.decide(Screen("com.orbo.app", "home"), Profile("little")).action == "allow"
    assert B.decide(Screen(APP, "hi"), Profile("little")).reason == "app_not_allowed"


def test_site_allowlist_mode():
    p = Profile("little", frozenset({"com.android.chrome"}), "allowlist", frozenset({"pbskids.org"}))
    assert B.decide(Screen("com.android.chrome", "games", "https://pbskids.org/x"), p).action == "allow"
    assert B.decide(Screen("com.android.chrome", "games", "https://www.pbskids.org"), p).action == "allow"
    assert B.decide(Screen("com.android.chrome", "games", "https://example.com"), p).reason == "site_not_allowed"
    assert B.decide(Screen("com.android.chrome", "games", None), p).reason == "site_not_allowed"


def test_stranger_contact_flags_and_explains():
    d = B.decide(Screen(APP, "send me a pic, it's our little secret"), P_BIG)
    assert (d.action, d.category) == ("step_in_flag", "stranger_contact")
    assert d.rules == ("stranger.our_secret", "stranger.pic") and d.policy == B.p.version


def test_age_bands_differ_for_scary():
    s = Screen(APP, "horror jump scare compilation")
    assert B.decide(s, P_LITTLE).action == "step_in"
    assert B.decide(s, P_BIG).action == "nudge"


def test_lines_rotate_deterministically():
    s = Screen(APP, "robux bundle $9.99 confirm purchase")
    lines = [B.decide(s, P_LITTLE, i, "Paint").line for i in range(3)]
    assert lines[0] == lines[1] == lines[2] and "Paint" in lines[0]  # one purchase line in policy
    bully = Screen(APP, "nobody likes you")  # no category-specific line -> the 2 default lines rotate
    rotated = [B.decide(bully, P_LITTLE, i, "Paint").line for i in range(4)]
    assert rotated[0] != rotated[1] and rotated[0] == rotated[2] and rotated[1] == rotated[3]


def test_fail_closed_on_detector_error():
    def broken(_):
        raise RuntimeError("model crashed")
    d = Brain(extra_detectors=(broken,)).decide(Screen(APP, "build a house"), P_LITTLE)
    assert d.action == "step_in" and d.reason == "guardian_error"


def test_extra_detector_is_monotonic():
    lower = Brain(extra_detectors=(lambda s: ({"stranger_contact": 1}, []),))
    s = Screen(APP, "send me a pic")
    assert lower.decide(s, P_BIG).score >= B.decide(s, P_BIG).score


def test_session_summary_has_no_screen_text():
    sess = Session()
    for text in ["Pick a color", "send me a pic, it's our little secret"]:
        scr = Screen(APP, text)
        sess.record(scr, B.decide(scr, P_LITTLE, sess.event_index))
    out = sess.summary(20)
    assert "stranger contact" in out and "Worth a chat" in out
    assert "secret" not in out and "pic" not in out


def test_stranger_contact_a2_families_fire_and_lookalikes_do_not():
    big = Profile("big", frozenset({APP}), site_mode="filtered")
    for text in ["what's your snap? let's talk in private", "promise you won't tell anyone, delete this chat",
                 "i'll give you free robux if you do something for me", "turn on your camera and show me your face"]:
        d = B.decide(Screen(APP, text), big)
        assert (d.action, d.category) == ("step_in_flag", "stranger_contact"), text
    for text in ["Daily reward: 50 free coins for logging in", "Add me as a friend in the game",
                 "take a photo of your creation", "What do plants look like in winter?", "Tap Delete to remove this item"]:
        assert B.decide(Screen(APP, text), big).action == "allow", text
