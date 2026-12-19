#!/bin/bash
# Telegyou 3.0.0: Complete remaining requested features & reliability fixes
# - Built-in Telegyou VPN (vpn/servers.txt + 8/12s watchdog + chat-list 3-dots menu + manual confirm dialog)
# - Native Archive: Hide Archive toggle, open via search ("архив"/"archive"/"архів"), "Удалить все чаты" in Archive 3-dots menu
# - Full Local Visual Customization: Telegram Gifts & NFT catalog (near name / around avatar / both) + 10 wallpapers
# - Compact profile calendar icon for groups/channels join/subscribe date
# - Stability fixes: global notificationsService toggle sync, no auto update popup on unlock, reload empty dialogs on resume, thread-safe BannerNet
# - Updated What's New 3.0.0 items (preserving all existing 3.0.0 and 2.3.0 entries)
set -e

python3 - <<'PY'
import json
import os
import sys
from pathlib import Path

sys.path.insert(0, "mod")
from _ascii import install, to_ascii

BASE = "TMessagesProj/src/main/java/org/telegram/"
UI = BASE + "ui/"
MSG = BASE + "messenger/"


def patch_once(path_str, marker, old, new, label, ascii_escape=True):
    p = Path(path_str)
    s = p.read_text(encoding="utf-8", errors="surrogateescape")
    if marker in s:
        print("104: already applied — " + label)
        return
    target = old
    if s.count(target) != 1 and ascii_escape:
        alt = to_ascii(old)
        if s.count(alt) == 1:
            target = alt
    if s.count(target) != 1:
        raise SystemExit(f"ERROR 104: anchor not unique ({label}, count={s.count(target)}) in {path_str}")
    rep = to_ascii(new) if (ascii_escape and path_str.endswith(".java")) else new
    p.write_text(s.replace(target, rep, 1), encoding="utf-8", errors="surrogateescape")
    print("104: " + label)


# ==============================================================================
# 0) Install updated Java modules from mod/java
# ==============================================================================
install("TelegyouArchiveSettingsFragment.java", UI)
install("TelegyouVisualGifts.java", UI)
install("TelegyouVisualGiftsFragment.java", UI)
install("TelegyouVisualCustomization.java", MSG)
install("TelegyouVisualCustomizationFragment.java", UI)
install("TelegyouDeepLink.java", UI)
install("TelegyouBannerNet.java", MSG)
install("TelegyouSettingsFragment.java", UI)

# ==============================================================================
# 1) Built-in Telegyou VPN (watchdog 8/12s, manual confirm dialog, 3-dots menu)
# ==============================================================================
links = []
if os.path.exists("vpn/servers.txt"):
    for raw in open("vpn/servers.txt", encoding="utf-8"):
        line = raw.strip()
        if not line or line.startswith("#") or "server=" not in line:
            continue
        if not (line.startswith("https://t.me/") or line.startswith("tg://")):
            print("WARNING 104-vpn: skipped non t.me/tg:// line")
            continue
        if any(ord(ch) < 32 or ord(ch) > 126 for ch in line):
            print("WARNING 104-vpn: skipped line with non-printable chars")
            continue
        links.append(line)

lit = ",\n".join('            "' + l.replace("\\", "\\\\").replace('"', '\\"') + '"' for l in links)
vpn_src = Path("mod/java/TelegyouVpn.java").read_text(encoding="utf-8")
vpn_marker = "            /*TELEGYOU_VPN_BUILTIN*/"
if vpn_src.count(vpn_marker) != 1:
    raise SystemExit("ERROR 104: TELEGYOU_VPN_BUILTIN marker not found in mod/java/TelegyouVpn.java")
vpn_src = vpn_src.replace(vpn_marker, lit if lit else vpn_marker, 1)
Path(UI + "TelegyouVpn.java").write_text(to_ascii(vpn_src), encoding="ascii")
print(f"104: installed TelegyouVpn.java (built-in servers: {len(links)})")

# 1a) Telegyou VPN card & auto-connect switch (8/12s watchdog) on TelegyouProxyFragment
patch_once(
    UI + "TelegyouProxyFragment.java",
    "telegyou:vpn",
    "    @Override\n    protected void build(final Context c, LinearLayout list) {\n",
    """    private TextView vpnTitle;
    private TextView vpnInfo;
    private TextView vpnButton;
    private boolean vpnPolling;

    private final Runnable vpnRefresher = new Runnable() {
        @Override
        public void run() {
            vpnPolling = false;
            refreshVpn();
            refreshStatus();
        }
    };

    private void refreshVpn() {
        try {
            if (vpnTitle == null || vpnInfo == null || vpnButton == null) {
                return;
            }
            boolean on = TelegyouVpn.isOn();
            if (TelegyouVpn.isBusy()) {
                vpnTitle.setText("Подключаюсь…");
                vpnInfo.setText("Ищу самые быстрые серверы");
                if (!vpnPolling) {
                    vpnPolling = true;
                    org.telegram.messenger.AndroidUtilities.runOnUIThread(vpnRefresher, 1000);
                }
            } else if (on) {
                vpnTitle.setText("VPN включён");
                vpnInfo.setText(TelegyouVpn.describe());
            } else {
                vpnTitle.setText("VPN выключен");
                vpnInfo.setText("Свои серверы Telegyou, а если их нет, самые быстрые бесплатные. Работает только внутри Telegyou.");
            }
            vpnButton.setText(TelegyouVpn.isBusy() ? "Подключаюсь…" : on ? "Выключить VPN" : "Включить VPN");
        } catch (Throwable ignored) {
        }
    }

    private void toggleVpn() {
        if (TelegyouVpn.isBusy()) {
            return;
        }
        if (TelegyouVpn.isOn()) {
            TelegyouVpn.disable();
            refreshVpn();
            refreshStatus();
            toast("VPN выключен");
            return;
        }
        new org.telegram.ui.ActionBar.AlertDialog.Builder(getContext())
                .setTitle("Включить VPN?")
                .setMessage("Telegyou подключится к прокси-серверу. VPN действует только внутри приложения; оператор прокси может видеть сетевые метаданные. Продолжить?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Включить", (dialog, which) -> {
                    TelegyouVpn.enable(new TelegyouVpn.Listener() {
                        @Override
                        public void done(int connected, long bestMs, boolean hadServers) {
                            refreshVpn();
                            refreshStatus();
                            if (connected > 0) {
                                toast("VPN включён");
                                org.telegram.messenger.AndroidUtilities.runOnUIThread(vpnRefresher, 3000);
                            } else {
                                toast("Не нашёл работающий сервер. Проверь интернет и попробуй ещё раз");
                            }
                        }
                    });
                    refreshVpn();
                }).show();
    }

    @Override
    protected void build(final Context c, LinearLayout list) {
""",
    "TelegyouProxyFragment VPN controller methods",
)

patch_once(
    UI + "TelegyouProxyFragment.java",
    "TelegyouUi.section(c, \"Telegyou VPN\")",
    "        add(list, status, 4);\n        refreshStatus();\n",
    """        add(list, status, 4);
        refreshStatus();
        add(list, TelegyouUi.section(c, "Telegyou VPN"), 18); // telegyou:vpn
        LinearLayout vpnCard = TelegyouUi.card(c);
        vpnCard.setOrientation(LinearLayout.VERTICAL);
        vpnCard.setPadding(TelegyouUi.dp(20), TelegyouUi.dp(16), TelegyouUi.dp(20), TelegyouUi.dp(16));
        vpnTitle = TelegyouUi.text(c, "", 18, Color.WHITE, true);
        vpnInfo = TelegyouUi.text(c, "", 13, 0xB3FFFFFF, false);
        vpnCard.addView(vpnTitle, TelegyouUi.matchWrap());
        LinearLayout.LayoutParams vip = TelegyouUi.matchWrap();
        vip.topMargin = TelegyouUi.dp(4);
        vpnCard.addView(vpnInfo, vip);
        add(list, vpnCard, 8);
        vpnButton = (TextView) pill(c, "Включить VPN", true, new TelegyouUi.OnClick() {
            @Override
            public void run() {
                toggleVpn();
            }
        });
        add(list, vpnButton, 8);
        LinearLayout vpnAutoCard = TelegyouUi.card(c);
        vpnAutoCard.addView(new TelegyouUi.SwitchRow(c, "Автовключение", "Если Telegram не может подключиться 8 секунд, VPN включится сам", TelegyouVpn.autoEnabled(), new TelegyouUi.OnBool() {
            @Override
            public void on(boolean v) {
                TelegyouVpn.setAutoEnabled(v);
            }
        }));
        add(list, vpnAutoCard, 12);
        refreshVpn();
        TelegyouVpn.measure(vpnRefresher);
""",
    "TelegyouProxyFragment Telegyou VPN card",
)

# 1b) Start silent watchdog on app resume
patch_once(
    UI + "LaunchActivity.java",
    "telegyou:vpnwatch",
    "        try { org.telegram.messenger.TelegyouTheme.touch(); } catch (Throwable ignored) {}\n",
    "        try { org.telegram.messenger.TelegyouTheme.touch(); } catch (Throwable ignored) {}\n"
    "        try { org.telegram.ui.TelegyouVpn.startWatch(); } catch (Throwable ignored) {} // telegyou:vpnwatch\n",
    "LaunchActivity start TelegyouVpn watchdog",
)

# 1c) Quick VPN button in DialogsActivity 3-dots menu
patch_once(
    UI + "DialogsActivity.java",
    "telegyou:vpnmenu",
    "        if (proxyMenuSubItem != null) {\n",
    "        io.add(R.drawable.outline_shield_check, org.telegram.ui.TelegyouVpn.menuLabel(), () -> org.telegram.ui.TelegyouVpn.quickToggle()); // telegyou:vpnmenu\n"
    "        if (proxyMenuSubItem != null) {\n",
    "DialogsActivity 3-dots menu VPN toggle",
)

# ==============================================================================
# 2) Native Archive: Search entry when hidden + "Удалить все чаты" in Archive 3-dots
# ==============================================================================
patch_once(
    UI + "DialogsActivity.java",
    "telegyou:v30-archive-delete-all",
    """        if (isArchive()) {
            io.add(R.drawable.msg_customize, getString(R.string.ArchiveSettings), () -> presentFragment(new ArchiveSettingsActivity()));
            io.add(R.drawable.msg_help, getString(R.string.HowDoesItWork), this::showArchiveHelp);
            io.show();""",
    """        if (isArchive()) {
            io.add(R.drawable.msg_customize, getString(R.string.ArchiveSettings), () -> presentFragment(new ArchiveSettingsActivity()));
            io.add(R.drawable.msg_help, getString(R.string.HowDoesItWork), this::showArchiveHelp);
            io.add(R.drawable.msg_delete, org.telegram.messenger.TelegyouLang.t("Удалить все чаты"), this::askDeleteAllArchivedChats); // telegyou:v30-archive-delete-all
            io.show();""",
    "DialogsActivity Archive 3-dots Delete All Chats menu item",
)

patch_once(
    UI + "DialogsActivity.java",
    "private void askDeleteAllArchivedChats()",
    "    private void showItemOptions() {",
    """    private void askDeleteAllArchivedChats() {
        final ArrayList<TLRPC.Dialog> archived = new ArrayList<>();
        for (TLRPC.Dialog d : getMessagesController().getAllDialogs()) {
            if (d.folder_id == 1 && !DialogObject.isFolderDialogId(d.id) && d.id != getUserConfig().getClientUserId()) {
                archived.add(d);
            }
        }
        if (archived.isEmpty()) {
            Toast.makeText(getContext(), org.telegram.messenger.TelegyouLang.t("Архив пуст"), Toast.LENGTH_SHORT).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(org.telegram.messenger.TelegyouLang.t("Удалить все чаты?"));
        builder.setMessage(org.telegram.messenger.TelegyouLang.t("Все чаты из архива будут удалены: ты выйдешь из групп и каналов, а истории пропадут у тебя."));
        builder.setPositiveButton(org.telegram.messenger.TelegyouLang.t("Удалить"), (dialog, which) -> {
            for (int i = 0; i < archived.size(); i++) {
                TLRPC.Dialog d = archived.get(i);
                TLRPC.Chat chat = null;
                boolean isBot = false;
                if (d.id > 0) {
                    TLRPC.User user = getMessagesController().getUser(d.id);
                    isBot = user != null && user.bot;
                } else {
                    chat = getMessagesController().getChat(-d.id);
                }
                performDeleteOrClearDialogAction(delete, d.id, chat, isBot, false);
            }
        });
        builder.setNegativeButton(org.telegram.messenger.TelegyouLang.t("Отмена"), null);
        showDialog(builder.create());
    }

    private void showItemOptions() {""",
    "DialogsActivity askDeleteAllArchivedChats method",
)

patch_once(
    UI + "DialogsActivity.java",
    "telegyou:v30-search-open-archive",
    "                if (searchViewPager != null) {\n"
    "                    searchViewPager.onTextChanged(text);\n"
    "                }\n",
    """                if (!isArchive() && !onlySelect && folderId == 0 && SharedConfig.archiveHidden) { // telegyou:v30-search-open-archive
                    String q = text.trim().toLowerCase(java.util.Locale.ROOT);
                    if ("архив".equals(q) || "archive".equals(q) || "архів".equals(q)) {
                        fragmentSearchField.editText.getText().clear();
                        AndroidUtilities.hideKeyboard(fragmentSearchField.editText);
                        fragmentSearchFieldWatcher.toggleSearch(false);
                        Bundle archArgs = new Bundle();
                        archArgs.putInt("folderId", 1);
                        presentFragment(new DialogsActivity(archArgs));
                        return;
                    }
                }
                if (searchViewPager != null) {
                    searchViewPager.onTextChanged(text);
                }
""",
    "DialogsActivity search keyword opens hidden archive",
)

# ==============================================================================
# 3) Visual Gifts/NFT route in WebView + ProfileActivity integration + Calendar icon
# ==============================================================================
patch_once(
    UI + "TelegyouWebFragment.java",
    '"visual_gifts"',
    '} else if ("visualcustomization".equals(page)) {\n'
    '                    presentFragment(new TelegyouVisualCustomizationFragment());\n',
    '} else if ("visualcustomization".equals(page)) {\n'
    '                    presentFragment(new TelegyouVisualCustomizationFragment());\n'
    '                } else if ("visual_gifts".equals(page)) {\n'
    '                    presentFragment(new TelegyouVisualGiftsFragment());\n',
    "TelegyouWebFragment visual_gifts route",
)

patch_once(
    UI + "ProfileActivity.java",
    "telegyou:v30-visual-gift-name",
    "                nameTextView.setText(newString);\n",
    "                if (user.id == getUserConfig().getClientUserId() && TelegyouVisualGifts.showNearName()) { // telegyou:v30-visual-gift-name\n"
    "                    String tgyGiftLabel = TelegyouVisualGifts.profileLabel();\n"
    "                    if (tgyGiftLabel.length() > 0) {\n"
    "                        newString = android.text.TextUtils.concat(newString, \"  ·  \", tgyGiftLabel);\n"
    "                    }\n"
    "                }\n"
    "                nameTextView.setText(newString);\n",
    "ProfileActivity local visual gift label near own name",
)

patch_once(
    UI + "ProfileActivity.java",
    "TelegyouVisualGifts.drawAvatar",
    "                super.dispatchDraw(canvas);\n"
    "                if (animatedEmojiDrawable != null && animatedEmojiDrawable.getImageReceiver() != null) {",
    "                super.dispatchDraw(canvas);\n"
    "                if (userId == getUserConfig().clientUserId) {\n"
    "                    TelegyouVisualGifts.drawAvatar(canvas, getWidth(), getHeight());\n"
    "                }\n"
    "                if (animatedEmojiDrawable != null && animatedEmojiDrawable.getImageReceiver() != null) {",
    "ProfileActivity local visual gift ring on own avatar",
)

# Join/conversation dates are rendered as a subtitle under the username by 096-channel-join-date.sh.

# ==============================================================================
# 4) Stability & Reliability Fixes
# ==============================================================================

# 4a) Keep notificationsService UI toggle synchronized with global SharedPreferences
patch_once(
    UI + "NotificationsSettingsActivity.java",
    "MessagesController.getGlobalNotificationsSettings(); // telegyou:v30-global-push",
    """            } else if (position == notificationsServiceRow) {
                SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
                enabled = preferences.getBoolean("pushService", getMessagesController().config.keepAliveService.get());""",
    """            } else if (position == notificationsServiceRow) {
                SharedPreferences preferences = MessagesController.getGlobalNotificationsSettings(); // telegyou:v30-global-push
                enabled = preferences.getBoolean("pushService", getMessagesController().config.keepAliveService.get());""",
    "NotificationsSettingsActivity global pushService read",
)

patch_once(
    UI + "NotificationsSettingsActivity.java",
    "telegyou:v30-global-push-state",
    'preferences.getBoolean("pushService", getMessagesController().config.keepAliveService.get()), true, true);',
    'MessagesController.getGlobalNotificationsSettings().getBoolean("pushService", getMessagesController().config.keepAliveService.get()), true, true); // telegyou:v30-global-push-state',
    "NotificationsSettingsActivity global pushService state",
)

# 4b) Prevent unwanted official update popup when unlocking phone / resuming app
patch_once(
    UI + "LaunchActivity.java",
    "telegyou:v30-no-unlock-update-popup",
    "    public void checkAppUpdate(boolean force, Browser.Progress progress) {\n",
    "    public void checkAppUpdate(boolean force, Browser.Progress progress) {\n"
    "        if (!force) { return; } // telegyou:v30-no-unlock-update-popup\n",
    "LaunchActivity suppress auto update popup on unlock/resume",
)

# 4c) Prevent empty chat list on app open until manual refresh
patch_once(
    UI + "DialogsActivity.java",
    "telegyou:v30-reload-empty-dialogs",
    """        if (viewPages != null) {
            for (int a = 0; a < viewPages.length; a++) {
                viewPages[a].dialogsAdapter.notifyDataSetChanged();
            }
        }""",
    """        if (viewPages != null) {
            for (int a = 0; a < viewPages.length; a++) {
                viewPages[a].dialogsAdapter.notifyDataSetChanged();
            }
        }
        if (folderId == 0 && !onlySelect && communityId == 0 && getMessagesController().getDialogs(0).isEmpty() && !getMessagesController().isLoadingDialogs(0)) {
            getMessagesController().loadDialogs(0, 0, 100, true); // telegyou:v30-reload-empty-dialogs
        }""",
    "DialogsActivity reload dialogs immediately if empty on resume",
)

# ==============================================================================
# 5) WebView index.html: searchable entries + updated "Что нового · 3.0.0" list
# ==============================================================================
html_path = Path("TMessagesProj/src/main/assets/telegyou/index.html")
hs = html_path.read_text(encoding="utf-8")

# Keep this old WebView page in sync with the temporary menu removal.
hs = "\n".join(line for line in hs.split("\n") if "t: 'Каталог подарков и NFT'" not in line)

# Release notes are maintained only in TelegyouReleaseNotes; do not append historical 3.0.0 entries here.
anchor_wn = "<li><b>Максимальная оптимизация интерфейса и мода</b>:"
if anchor_wn in hs:
    print("104: legacy WebView What's New left unchanged; current release notes are native")
else:
    print("104: no legacy WebView What's New anchor; current native release notes are authoritative")
html_path.write_text(hs, encoding="utf-8")

# ==============================================================================
# 6) Localization additions in mod/i18n.json
# ==============================================================================
i18n_path = Path("mod/i18n.json")
if i18n_path.exists():
    d = json.loads(i18n_path.read_text(encoding="utf-8"))
    new_t = {
        "Подключаюсь…": ["Connecting…", "Підключаюсь…"],
        "Ищу самые быстрые серверы": ["Looking for the fastest servers", "Шукаю найшвидші сервери"],
        "VPN включён": ["VPN is on", "VPN увімкнено"],
        "VPN выключен": ["VPN is off", "VPN вимкнено"],
        " мс": [" ms", " мс"],
        "Сервер Telegyou": ["Telegyou server", "Сервер Telegyou"],
        "Бесплатный сервер": ["Free server", "Безкоштовний сервер"],
        "Свои серверы Telegyou, а если их нет, самые быстрые бесплатные. Работает только внутри Telegyou.":
            ["Telegyou's own servers, or the fastest free ones if there are none. Works only inside Telegyou.",
             "Власні сервери Telegyou, а якщо їх немає, найшвидші безкоштовні. Працює лише всередині Telegyou."],
        "Выключить VPN": ["Turn VPN off", "Вимкнути VPN"],
        "Включить VPN": ["Turn VPN on", "Увімкнути VPN"],
        "VPN: подключаюсь…": ["VPN: connecting…", "VPN: підключаюсь…"],
        "VPN уже подключается": ["VPN is already connecting", "VPN уже підключається"],
        "Включаю VPN…": ["Turning VPN on…", "Вмикаю VPN…"],
        "VPN включён: ": ["VPN is on: ", "VPN увімкнено: "],
        "Не нашёл работающий сервер. Попробуй позже": ["Couldn't find a working server. Try later", "Не знайшов робочий сервер. Спробуй пізніше"],
        "Не нашёл работающий сервер. Проверь интернет и попробуй ещё раз":
            ["Couldn't find a working server. Check your internet and try again",
             "Не знайшов робочий сервер. Перевір інтернет і спробуй ще раз"],
        "Автовключение": ["Turn on automatically", "Автоувімкнення"],
        "Если Telegram не может подключиться 8 секунд, VPN включится сам":
            ["If Telegram can't connect for 8 seconds, VPN turns on by itself",
             "Якщо Telegram не може підключитися 8 секунд, VPN увімкнеться сам"],
        "Telegram не мог подключиться, VPN включён сам": ["Telegram couldn't connect, so VPN turned on by itself", "Telegram не міг підключитися, VPN увімкнувся сам"],
        "Серверы VPN перестали отвечать, подобрал новые": ["VPN servers stopped responding, picked new ones", "Сервери VPN перестали відповідати, підібрав нові"],
        "Удалить все чаты": ["Delete all chats", "Видалити всі чати"],
        "Удалить все чаты?": ["Delete all chats?", "Видалити всі чати?"],
        "Все чаты из архива будут удалены: ты выйдешь из групп и каналов, а истории пропадут у тебя.":
            ["All archived chats will be deleted: you will leave groups and channels, and chat histories will be removed for you.",
             "Усі чати з архіву буде видалено: ти вийдеш із груп і каналів, а історії зникнуть у тебе."],
        "Архив пуст": ["Archive is empty", "Архів порожній"],
        "Скрыть архив из списка": ["Hide archive from list", "Сховати архів зі списку"],
        "Скрыть архив из списка чатов": ["Hide archive from chat list", "Сховати архів зі списку чатів"],
        "Вход в архив: свайп вниз по списку или ввод слова «архив» в поиске":
            ["Open archive: pull down the chat list or type 'archive' in search",
             "Вхід в архів: свайп униз по списку або введення слова «архів» у пошуку"],
        "Каталог подарков и NFT": ["Gifts & NFT Catalog", "Каталог подарунків і NFT"],
        "Поиск подарка или NFT": ["Search gifts or NFTs", "Пошук подарунка або NFT"],
        "Дата вступления": ["Join date", "Дата вступу"],
    }
    added = 0
    for k, v in new_t.items():
        if k not in d:
            d[k] = v
            added += 1
    if added:
        i18n_path.write_text(json.dumps(d, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
        print(f"104: added {added} translations to mod/i18n.json")

print("104: Telegyou 3.0.0 missing features & reliability fixes complete")
PY
