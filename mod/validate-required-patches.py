#!/usr/bin/env python3
"""Fail the build if the fixes for known user-visible regressions were not applied."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def require(path: str, *needles: str) -> None:
    file_path = ROOT / path
    if not file_path.is_file():
        raise SystemExit(f"required patch validation failed: missing {path}")
    content = file_path.read_text(encoding="utf-8")
    missing = [needle for needle in needles if needle not in content]
    if missing:
        raise SystemExit(
            f"required patch validation failed: {path} missing {missing!r}"
        )


require(
    "TMessagesProj/src/main/assets/telegyou/index.html",
    'data-tgy-route="tab:deleted"',
    'data-tgy-route="more"',
    "Дополнительные настройки Telegyou",
)
require(
    "TMessagesProj/src/main/java/org/telegram/ui/TelegyouWebFragment.java",
    '"deleted".equals(page)',
    '"more".equals(page)',
    "new TelegyouSecurityFragment()",
    "new TelegyouSettingsFragment()",
)
require(
    "TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java",
    "telegyou:profile-date-line",
    "setTelegyouDateLine(\"Начало переписки\"",
    "setTelegyouDateLine(isGroup ? \"Зашёл\" : \"Подписался\"",
)
require(
    "TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java",
    "getTelegyouOldestMessageDate",
)
print("required patch validation passed: settings navigation and profile dates")
