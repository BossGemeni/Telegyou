#!/bin/bash
# Telegyou 3.5.0 bug fixes from the user's list: visible settings search,
# notification-matching entry icon, and dismiss the typing toast on chat entry.
set -e
python3 - <<'PY'
from pathlib import Path
import re

BASE = Path("TMessagesProj/src/main")

# Replace the empty/notification bell action with a prominent path to the searchable settings.
html_path = BASE / "assets/telegyou/index.html"
if html_path.is_file():
    html = html_path.read_text(encoding="utf-8")
    marker = "telegyou:v35-settings-search"
    if marker not in html:
        old = '''        <button class="bell-btn" onclick="openNotifications()">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>
          ${state.notifs.length ? '<span class="bell-dot"></span>' : ''}
        </button>'''
        new = '''        <button class="settings-search-btn" onclick="nativeOpen('more')" aria-label="Поиск по настройкам">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true"><circle cx="10.8" cy="10.8" r="6.7"/><path d="m16 16 5 5"/></svg>
          <span>${T('Поиск настроек')}</span>
        </button>'''
        if html.count(old) != 1:
            raise SystemExit("v35: settings bell markup not found exactly once")
        html = html.replace(old, new, 1)
        styles = '''
  /* telegyou:v35-settings-search */
  .settings-search-btn { min-width: 154px; min-height: 46px; display: flex; align-items: center; justify-content: center; gap: 8px; padding: 0 15px; border: 1px solid var(--card-border); border-radius: 999px; background: var(--dock-bg); color: var(--text); font-size: 14px; font-weight: 700; font-family: inherit; }
  .settings-search-btn svg { flex: none; }
'''
        head_end = html.find("</head>")
        style_end = html.find("</style>")
        if head_end < 0 or style_end < 0 or style_end > head_end:
            raise SystemExit("v35: head style block not found")
        html = html[:style_end] + styles + html[style_end:]
        # Mark the page for safe re-runs without touching unrelated bell buttons.
        html = html.replace("<div id=\"app\">", "<div id=\"app\">\n  <!-- " + marker + " -->", 1)
        html_path.write_text(html, encoding="utf-8")
        print("v35: prominent settings search installed")
    else:
        print("v35: settings search already installed")

    # A flex child with overflow:auto needs min-height:0 to shrink below its content;
    # otherwise #app's overflow:hidden can clip the long settings page instead of scrolling.
    scroll_marker = "telegyou:v35-settings-scroll"
    if scroll_marker not in html:
        matches = [
            match for match in re.finditer(r"\.scroll-area\s*\{([^}]*)\}", html)
            if re.search(r"(?<![\w-])flex:\s*1\s*;", match.group(1))
        ]
        if len(matches) != 1:
            raise SystemExit("v35: flexing settings scroll-area CSS not found exactly once")
        start, end = matches[0].start(), matches[0].end() - 1
        block = html[start:end]
        if "min-height:" not in block:
            if len(re.findall(r"(?<![\w-])flex:\s*1\s*;", block)) != 1:
                raise SystemExit("v35: scroll-area flex declaration not found exactly once")
            block = re.sub(
                r"(?<![\w-])flex:\s*1\s*;",
                "flex: 1;\n    min-height: 0; /* " + scroll_marker + " */",
                block,
                count=1,
            )
            html = html[:start] + block + html[end:]
            html_path.write_text(html, encoding="utf-8")
            print("v35: settings scroll sizing fix installed")

# Use the same monochrome asset as notification icons for the SettingsActivity entry.
settings_path = BASE / "java/org/telegram/ui/SettingsActivity.java"
if settings_path.is_file():
    settings = settings_path.read_text(encoding="utf-8")
    if "R.drawable.telegyou_notify" not in settings:
        if settings.count("R.drawable.settings_telegyou") != 1:
            raise SystemExit("v35: Telegyou settings icon anchor not found exactly once")
        settings = settings.replace("R.drawable.settings_telegyou", "R.drawable.telegyou_notify", 1)
        settings_path.write_text(settings, encoding="utf-8")
        print("v35: SettingsActivity uses the notification icon")
    else:
        print("v35: notification icon already used in SettingsActivity")

# Remove the matching typer from the floating toast as soon as that private chat opens.
typing_path = BASE / "java/org/telegram/ui/TelegyouTyping.java"
if typing_path.is_file():
    typing = typing_path.read_text(encoding="utf-8")
    marker = "telegyou:v35-dismiss-typing-on-chat-open"
    if marker not in typing:
        anchor = "    private static void remember(int account, long userId, String name, String kind, long time) throws Exception {"
        method = '''    /** Remove the active typing card for a private chat as soon as that chat is opened. */
    public static void onChatOpened(final int account, final long dialogId) { // telegyou:v35-dismiss-typing-on-chat-open
        if (dialogId <= 0) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            boolean removed = false;
            for (int i = ACTIVE.size() - 1; i >= 0; i--) {
                Typer typer = ACTIVE.get(i);
                if (typer.account == account && typer.userId == dialogId) {
                    ACTIVE.remove(i);
                    removed = true;
                }
            }
            if (!removed) {
                return;
            }
            prune();
            AndroidUtilities.cancelRunOnUIThread(HIDE_RUN);
            AndroidUtilities.cancelRunOnUIThread(CYCLE_RUN);
            if (ACTIVE.isEmpty()) {
                hideToast();
            } else {
                updateCardContent(false);
                AndroidUtilities.runOnUIThread(HIDE_RUN, HIDE_MS);
                if (ACTIVE.size() > 1) {
                    AndroidUtilities.runOnUIThread(CYCLE_RUN, CYCLE_MS);
                }
            }
        });
    }

'''
        if typing.count(anchor) != 1:
            raise SystemExit("v35: typing method insertion anchor not unique")
        typing = typing.replace(anchor, method + anchor, 1)
        typing_path.write_text(typing, encoding="utf-8")
        print("v35: typing toast dismisses when its chat opens")
    else:
        print("v35: typing chat-open dismissal already installed")

chat_path = BASE / "java/org/telegram/ui/ChatActivity.java"
if chat_path.is_file():
    chat = chat_path.read_text(encoding="utf-8")
    marker = "TelegyouTyping.onChatOpened(currentAccount, getDialogId()); // telegyou:v35-dismiss-typing-on-chat-open"
    if marker not in chat:
        anchor = "    public void onResume() {\n        super.onResume();\n"
        if chat.count(anchor) != 1:
            raise SystemExit("v35: ChatActivity.onResume anchor not unique")
        chat = chat.replace(anchor, anchor + "        org.telegram.ui.TelegyouTyping.onChatOpened(currentAccount, getDialogId()); // telegyou:v35-dismiss-typing-on-chat-open\n", 1)
        chat_path.write_text(chat, encoding="utf-8")
        print("v35: ChatActivity notifies the typing toast on chat entry")
    else:
        print("v35: ChatActivity typing callback already installed")
PY
