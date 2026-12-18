#!/bin/bash
# Repair the release-note CSS insertion performed inside the inline hint style.
# Without this closing tag, the rest of the page (including scripts) is parsed
# as style text and Telegyou settings remains a blank native background.
set -e
python3 - <<'PY'
from pathlib import Path

p = Path("TMessagesProj/src/main/assets/telegyou/index.html")
if not p.is_file():
    raise SystemExit("settings-style-close: generated settings page is missing")
s = p.read_text(encoding="utf-8")
MARK = "telegyou:settings-style-close"
if MARK in s:
    print("settings-style-close: already applied")
    raise SystemExit(0)

style_start = s.find("<style>@keyframes tgyHintOut")
if style_start < 0:
    # No hint style means there is nothing to repair in this build.
    print("settings-style-close: inline hint style not present")
    raise SystemExit(0)

hint = s.find('<div class="drag-hint"', style_start)
if hint < 0:
    raise SystemExit("settings-style-close: hint markup not found after inline style")
close = s.find("</style>", style_start)
if close >= 0 and close < hint:
    print("settings-style-close: style block already closed")
    raise SystemExit(0)

# Module 100 inserts its release-note CSS immediately before the closing tag
# of this inline style, but currently drops that tag. Restore it before markup.
s = s[:hint] + "</style><!-- " + MARK + " -->\n" + s[hint:]
p.write_text(s, encoding="utf-8")
print("settings-style-close: closed inline style; page markup and scripts are active")
PY
