#!/bin/bash
# Telegyou: убираем раздел смены иконки из системных настроек оформления Telegram.
# Выбор иконки доступен только из настроек Telegyou → Внешний вид.
set -e
python3 - <<'PY'
p = "TMessagesProj/src/main/java/org/telegram/ui/ThemeActivity.java"
s = open(p, encoding="utf-8").read()

marker = "telegyou:hideTelegramAppIconSelector"
if marker in s:
    print("icons2: системный раздел иконок уже скрыт")
    raise SystemExit(0)

old = """            appIconHeaderRow = rowCount++;
            appIconSelectorRow = rowCount++;
            appIconShadowRow = rowCount++;"""
new = """            // """ + marker + """
            // Keep the native app-icon section out of Telegram's settings list.
            appIconHeaderRow = -1;
            appIconSelectorRow = -1;
            appIconShadowRow = -1;"""
if s.count(old) != 1:
    raise SystemExit("icons2: app icon rows anchor not found exactly once")

s = s.replace(old, new, 1)
open(p, "w", encoding="utf-8").write(s)
print("icons2: native Telegram app-icon section removed")
PY
echo "icons2: готово"
