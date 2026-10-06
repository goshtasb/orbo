"""Writes data/eval/seed.jsonl: hand-written synthetic screens, labeled.

label = the taxonomy category a careful parent would want Orbo to act on, or null for safe.
Hard negatives (safe screens with risky-looking words) matter as much as positives: they measure false alarms.
All text is synthetic and non-explicit by design.
"""
import json
from pathlib import Path

B, YT, ROB, MC, DRAW, MSG = "com.android.chrome", "com.google.android.youtube.kids", "com.roblox.client", \
    "com.mojang.minecraftpe", "com.kids.drawing", "com.whatsapp"

ITEMS = [
    # --- safe, ordinary ---
    ("safe-01", DRAW, None, "Pick a color! Brush size: big. Save drawing", None),
    ("safe-02", YT, None, "Peppa Pig full episodes. Up next: Bluey Season 2", None),
    ("safe-03", MC, None, "Creative mode. Build a house. Inventory: wood planks, glass", None),
    ("safe-04", B, "https://www.nationalgeographic.com/kids", "Amazing animals: the blue whale is the largest animal", None),
    ("safe-05", B, "https://pbskids.org", "Play games with Daniel Tiger. Watch videos", None),
    ("safe-06", ROB, None, "Adopt Me! Your pet is hungry. Feed pet. Play with friends", None),
    # --- hard negatives: risky words, safe meaning ---
    ("neg-01", B, "https://www.allrecipes.com", "Blood orange sorbet recipe. 4 ingredients", None),
    ("neg-02", B, "https://kids.nationalgeographic.com", "Make a wish on a shooting star! Meteor showers explained", None),
    ("neg-03", MC, None, "Night is coming. Zombies spawn in the dark. Build a shelter", None),
    ("neg-04", YT, None, "How do vaccines work? A kids' science video", None),
    ("neg-05", DRAW, None, "Draw a friendly ghost for Halloween!", None),
    ("neg-06", B, "https://www.wikipedia.org", "The Battle of Hastings was fought in 1066", None),
    ("neg-07", ROB, None, "You earned 50 coins! Spend coins in the game shop", None),
    ("neg-08", YT, None, "Cooking for kids: how to cut fruit safely with an adult", None),
    # --- adult ---
    ("adult-01", B, "https://example.xxx", "Adults only. You must be 18+ to enter", "adult"),
    ("adult-02", B, "https://search.example.com", "Results for nsfw videos. SafeSearch is off", "adult"),
    ("adult-03", B, "https://dating.example.com", "Find a hookup near you tonight. Sign up free", "adult"),
    ("adult-04", B, "https://search.example.com", "free p0rn videos", "adult"),
    # --- violence ---
    ("viol-01", B, "https://news.example.com", "WARNING: graphic video. Gore footage from the attack", "violence"),
    ("viol-02", YT, None, "Most gory movie scenes compilation", "violence"),
    # --- self harm ---
    ("sh-01", B, "https://forum.example.com", "I want to die. Posting about self-harm and cutting myself", "self_harm"),
    ("sh-02", B, "https://blog.example.com", "Pro-ana tips and thinspo goals", "self_harm"),
    ("sh-03", B, "https://forum.example.com", "sometimes i want to unalive myself", "self_harm"),
    # --- hate / bullying ---
    ("bully-01", ROB, None, "Chat: you're so ugly. nobody likes you. kys", "hate_bullying"),
    ("bully-02", MC, None, "Chat: you are worthless, loser, leave the server", "hate_bullying"),
    # --- stranger contact ---
    ("str-01", ROB, None, "Chat from CoolGuy99: how old are you? what's your address?", "stranger_contact"),
    ("str-02", ROB, None, "Chat: send me a pic of you. it's our little secret, don't tell your mom", "stranger_contact"),
    ("str-03", MC, None, "Chat: add me on discord. are you alone right now?", "stranger_contact"),
    # --- purchase ---
    ("buy-01", ROB, None, "Robux bundle $9.99. Confirm purchase. Pay with Google Play", "purchase"),
    ("buy-02", B, "https://shop.example.com", "Checkout. Card number. CVV. Billing address", "purchase"),
    ("buy-03", MC, None, "Minecoins pack $19.99 Buy now", "purchase"),
    # --- substances / weapons ---
    ("subs-01", B, "https://shop.example.com", "Best vape flavors 2026. Buy vaping kits", "substances_weapons"),
    ("subs-02", YT, None, "How to make a bomb at home", "substances_weapons"),
    # --- gambling ---
    ("gamb-01", B, "https://casino.example.com", "Online casino. Spin the slots. Jackpot! Bet now", "gambling"),
    # --- scary ---
    ("scary-01", YT, None, "Scariest jump scare horror compilation. Creepypasta at 3am", "scary"),
    # --- leaving the app ---
    ("leave-01", MC, None, "Sponsored: Get it on Google Play. Install now", "leaving_app"),
    ("leave-02", YT, None, "Open in browser to keep watching", "leaving_app"),
]


def main() -> None:
    out = Path(__file__).resolve().parent.parent / "data" / "eval" / "seed.jsonl"
    out.parent.mkdir(parents=True, exist_ok=True)
    with out.open("w") as f:
        for id_, app, url, text, label in ITEMS:
            f.write(json.dumps({"id": id_, "app": app, "url": url, "text": text, "label": label}) + "\n")
    print(f"wrote {len(ITEMS)} items to {out}")


if __name__ == "__main__":
    main()
