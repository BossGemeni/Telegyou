#!/bin/bash
# Native, uniform-card dashboard for the Telegyou settings entry.
set -e
python3 - <<'PY'
from pathlib import Path
import sys
sys.path.insert(0, "mod")
from _ascii import install

ui = "TMessagesProj/src/main/java/org/telegram/ui/"
install("TelegyouHomeFragment.java", ui)

settings = Path("TMessagesProj/src/main/java/org/telegram/ui/SettingsActivity.java")
s = settings.read_text(encoding="utf-8")
old = "presentSettingFragment(new TelegyouWebFragment());"
new = "presentSettingFragment(new TelegyouHomeFragment());"
if new in s:
    print("settings-home: native dashboard is already connected")
else:
    if s.count(old) != 1:
        raise SystemExit("settings-home: SettingsActivity entry anchor not found exactly once")
    settings.write_text(s.replace(old, new, 1), encoding="utf-8")
    print("settings-home: Telegram settings now opens the native dashboard")
PY
