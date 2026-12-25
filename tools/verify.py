#!/usr/bin/env python3
"""Automated pre-release verification gate for Lumen.

Checks:
  1. Token single-source drift (runs generate.py and compares outputs)
  2. WCAG AA contrast (dark/light neutral_soft, plus ambient_glow overlays when present)
  3. Privacy / PII denylist scan across catalog/ and Kotlin/CSS comments
  4. Web bundle manifest & fine-pointer compact density scoping
  5. Version & changelog parity across gradle.properties, tokens, README, CHANGELOG
  6. Living Motion 2.4 parity & lumen-motion.js size budget (< 5 KB minified) when present
"""
import json
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
ERRORS = []


def fail(msg):
    ERRORS.append(msg)
    print(f"FAIL: {msg}", file=sys.stderr)


def ok(msg):
    print(f"OK:   {msg}")


def parse_hex(h):
    h = h.lstrip("#")
    if len(h) == 6:
        return int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 1.0
    if len(h) == 8:
        return int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), int(h[6:8], 16) / 255.0
    raise ValueError(f"Unexpected hex colour: {h}")


def composite(fg_rgba, bg_rgb):
    fr, fg, fb, fa = fg_rgba
    br, bg, bb = bg_rgb[:3]
    return (
        fr * fa + br * (1.0 - fa),
        fg * fa + bg * (1.0 - fa),
        fb * fa + bb * (1.0 - fa),
    )


def luminance(rgb):
    def chan(c):
        c = c / 255.0
        return c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4
    r, g, b = rgb[:3]
    return 0.2126 * chan(r) + 0.7152 * chan(g) + 0.0722 * chan(b)


def contrast_ratio(rgb1, rgb2):
    l1, l2 = luminance(rgb1), luminance(rgb2)
    hi, lo = max(l1, l2), min(l1, l2)
    return (hi + 0.05) / (lo + 0.05)


def check_tokens_and_drift():
    tracked = [
        ROOT / "lumen-tokens/src/main/res/values/lumen_colors.xml",
        ROOT / "lumen-tokens/src/main/res/values-night/lumen_colors.xml",
        ROOT / "lumen-tokens/src/main/res/values/lumen_motion.xml",
        ROOT / "lumen-theme-compose/src/main/java/com/lumen/theme/Color.kt",
        ROOT / "lumen-web/lumen.css",
        ROOT / "lumen-web/lumen-tailwind.css",
        ROOT / "lumen-web/lumen.tokens.flat.json",
    ]
    motion_kt = ROOT / "lumen-theme-compose/src/main/java/com/lumen/theme/motion/LumenMotionTokens.kt"
    if motion_kt.exists():
        tracked.append(motion_kt)

    before = {p: p.read_text() if p.exists() else None for p in tracked}
    subprocess.run([sys.executable, str(ROOT / "tools/generate.py")], check=True, cwd=ROOT)
    after = {p: p.read_text() if p.exists() else None for p in tracked}

    drifted = [str(p.relative_to(ROOT)) for p in tracked if before[p] != after[p]]
    if drifted:
        fail(f"Generated token files were out of sync (re-run generate.py): {', '.join(drifted)}")
    else:
        ok("Token single-source drift check passed")


def check_contrast():
    t = json.loads((ROOT / "tokens/lumen.tokens.json").read_text())
    by = {c["name"]: c for c in t["color"]}

    def resolve(name, theme):
        v = by[name][theme]
        m = re.fullmatch(r"\{(\w+)\}", v)
        return resolve(m.group(1), theme) if m else v

    for theme in ("light", "dark"):
        fg = parse_hex(resolve("on_neutral_soft", theme))
        bg = parse_hex(resolve("neutral_soft", theme))
        ratio = contrast_ratio(fg, bg)
        if ratio < 4.5:
            fail(f"{theme} on_neutral_soft on neutral_soft contrast is {ratio:.2f}:1 (< 4.5:1)")
        else:
            ok(f"{theme} neutral_soft contrast = {ratio:.2f}:1")

        # If 2.4 ambient glow tokens exist, verify ink and ink_muted stay >= 4.5:1 over peak glow
        for glow_name in ("ambient_glow_primary", "ambient_glow_accent"):
            if glow_name not in by:
                continue
            glow = parse_hex(resolve(glow_name, theme))
            for surf_name in ("surface", "surface_raised"):
                surf = parse_hex(resolve(surf_name, theme))
                blended = composite(glow, surf)
                for text_name in ("ink", "ink_muted"):
                    txt = parse_hex(resolve(text_name, theme))
                    r = contrast_ratio(txt, blended)
                    if r < 4.5:
                        fail(f"{theme} {text_name} over {glow_name}+{surf_name} contrast is {r:.2f}:1 (< 4.5:1)")
            ok(f"{theme} {glow_name} WCAG AA contrast >= 4.5:1 on surface & surface_raised")


def check_pii():
    denylist = [
        "bhogesh",
        "jeelan",
        "kangres",
        "krupa coconut",
        "family value mart",
        "asha tiffins",
        "ramesh g.",
        "licious",
        "swiggy",
    ]
    scan_dirs = [ROOT / "catalog", ROOT / "lumen-theme-compose", ROOT / "lumen-money", ROOT / "lumen-web"]
    hits = []
    for base in scan_dirs:
        if not base.exists():
            continue
        for p in base.rglob("*"):
            if not p.is_file() or p.suffix not in (".kt", ".java", ".xml", ".html", ".css", ".js", ".json", ".md"):
                continue
            content = p.read_text(errors="ignore").lower()
            for term in denylist:
                if term in content:
                    hits.append(f"{p.relative_to(ROOT)} matched '{term}'")
    if hits:
        fail("PII denylist hits: " + "; ".join(hits))
    else:
        ok("Privacy / PII denylist scan passed (0 hits)")


def check_web_bundle():
    web = ROOT / "lumen-web"
    required = [
        "lumen.css",
        "lumen-tailwind.css",
        "lumen-components.css",
        "lumen.tokens.flat.json",
        "demo.html",
        "fonts/DM-Sans-OFL.txt",
        "fonts/Inter-LICENSE.txt",
        "fonts/dm_sans_bold.woff",
        "fonts/dm_sans_semibold.woff",
        "fonts/inter_regular.woff",
        "fonts/inter_medium.woff",
        "fonts/inter_semibold.woff",
        "fonts/inter_bold.woff",
    ]
    missing = [f for f in required if not (web / f).exists()]
    if missing:
        fail(f"Missing lumen-web files: {', '.join(missing)}")
    else:
        ok("Web bundle files and WOFF fonts/licenses present")

    css = (web / "lumen.css").read_text()
    if "@media (pointer: fine)" not in css or '[data-density="compact"]' not in css:
        fail("lumen.css missing @media (pointer: fine) scoping for compact density")
    elif "--lumen-focus-ring:" not in css:
        fail("lumen.css missing --lumen-focus-ring token")
    else:
        ok("Web compact density fine-pointer scoping & focus-ring token verified")

    motion_js = web / "lumen-motion.js"
    if motion_js.exists():
        res = subprocess.run(["node", "--check", str(motion_js)], capture_output=True, text=True)
        if res.returncode != 0:
            fail(f"lumen-motion.js syntax error: {res.stderr.strip()}")
        else:
            raw = motion_js.read_text()
            # Simple conservative minification estimate (strip comments + collapse whitespace)
            stripped = re.sub(r"/\*[\s\S]*?\*/", "", raw)
            stripped = re.sub(r"(?m)^\s*//.*$", "", stripped)
            stripped = re.sub(r"\s+", " ", stripped).strip()
            stripped = re.sub(r"\s*([{}()\[\];,:=<>+\-*/!&|?])\s*", r"\1", stripped)
            size_bytes = len(stripped.encode("utf-8"))
            if size_bytes > 5120:
                fail(f"lumen-motion.js estimated minified size {size_bytes} B exceeds 5120 B cap")
            else:
                ok(f"lumen-motion.js syntax valid, estimated minified size = {size_bytes} B (< 5120 B)")
        if (web / "package.json").exists():
            fail("lumen-web must remain zero-dependency (unexpected package.json)")


def check_version_parity():
    props = (ROOT / "gradle.properties").read_text()
    m = re.search(r"^LUMEN_VERSION=(\S+)", props, re.M)
    if not m:
        fail("Missing LUMEN_VERSION in gradle.properties")
        return
    ver = m.group(1)
    tokens_ver = json.loads((ROOT / "tokens/lumen.tokens.json").read_text())["version"]
    flat_ver = json.loads((ROOT / "lumen-web/lumen.tokens.flat.json").read_text())["version"]
    changelog = (ROOT / "CHANGELOG.md").read_text()
    readme = (ROOT / "README.md").read_text()

    if tokens_ver != ver or flat_ver != ver:
        fail(f"Version mismatch: gradle.properties={ver}, tokens={tokens_ver}, flat={flat_ver}")
    top_ch = re.search(r"^##\s+(\S+)", changelog, re.M)
    if not top_ch or top_ch.group(1) != ver:
        fail(f"Top CHANGELOG.md heading ({top_ch.group(1) if top_ch else 'none'}) != {ver}")
    if "**App changes required:**" not in changelog.split("\n## ")[1]:
        fail("Top CHANGELOG.md entry missing '**App changes required:**' line")
    if f"com.lumen:lumen-theme-compose:{ver}" not in readme:
        fail(f"README.md Maven coordinate does not match {ver}")
    if not ERRORS:
        ok(f"Version & changelog parity verified ({ver})")


def check_24_physics_parity():
    t = json.loads((ROOT / "tokens/lumen.tokens.json").read_text())
    if "motion" not in t:
        return
    css = (ROOT / "lumen-web/lumen.css").read_text()
    tw = (ROOT / "lumen-web/lumen-tailwind.css").read_text()
    motion_kt = (ROOT / "lumen-theme-compose/src/main/java/com/lumen/theme/motion/LumenMotionTokens.kt").read_text()
    flat = json.loads((ROOT / "lumen-web/lumen.tokens.flat.json").read_text())

    for spring_name, spec in t["motion"]["springs"].items():
        if f"--lumen-spring-{spring_name}:" not in css:
            fail(f"lumen.css missing --lumen-spring-{spring_name}")
        if f"--ease-spring-{spring_name}:" not in tw:
            fail(f"lumen-tailwind.css missing --ease-spring-{spring_name}")
        if f"{spec['stiffness']}f" not in motion_kt or f"{spec['dampingRatio']}f" not in motion_kt:
            fail(f"LumenMotionTokens.kt missing spring params for {spring_name}")
        if spring_name not in flat.get("motion", {}).get("springs", {}):
            fail(f"lumen.tokens.flat.json missing motion.springs.{spring_name}")

    for glow in ("ambient-glow-primary", "ambient-glow-accent"):
        if glow not in flat["light"] or glow not in flat["dark"]:
            fail(f"lumen.tokens.flat.json missing {glow}")
    ok("Cross-platform 2.4 physics & ambient token parity verified")


if __name__ == "__main__":
    check_tokens_and_drift()
    check_contrast()
    check_pii()
    check_web_bundle()
    check_version_parity()
    check_24_physics_parity()
    if ERRORS:
        sys.exit(1)
    print("All Lumen verification checks passed.")
