#!/bin/bash
# Final small fixes for audited 2.1.x release-note gaps.
set -e
python3 - <<'PY'
from pathlib import Path

CHAT = Path("TMessagesProj/src/main/java/org/telegram/ui/ChatActivity.java")
s = CHAT.read_text(encoding="utf-8")
menu_anchor = '                headerItem.lazilyAddSubItem(search, R.drawable.msg_search, LocaleController.getString(R.string.Search));'
menu_add = menu_anchor + '\n                headerItem.lazilyAddSubItem(0x7e38, R.drawable.msg_archive, org.telegram.messenger.TelegyouLang.t("Архив этого чата"));\n                headerItem.lazilyAddSubItem(0x7e39, R.drawable.msg_search, org.telegram.messenger.TelegyouLang.t("Вернуться в начало"));'
if 'lazilyAddSubItem(0x7e38' not in s:
    if s.count(menu_anchor) != 1:
        raise SystemExit("097: ChatActivity menu anchor not unique")
    s = s.replace(menu_anchor, menu_add, 1)

click_anchor = '                } else if (id == charge_fee ) {'
click_add = '''                } else if (id == 0x7e38) {
                    presentFragment(new TelegyouArchiveFragment(dialog_id));
                } else if (id == 0x7e39) {
                    // Telegram's date-jump loader fetches history around the oldest possible timestamp.
                    jumpToDate(1);
                } else if (id == charge_fee ) {'''
if 'id == 0x7e38' not in s:
    if s.count(click_anchor) != 1:
        raise SystemExit("097: ChatActivity menu handler anchor not unique")
    s = s.replace(click_anchor, click_add, 1)
CHAT.write_text(s, encoding="utf-8")
print("097: chat overflow menu opens per-chat archive and jumps to oldest history")

# Exclude only the free-proxy sponsor dialog from normal lists, unread-only lists and unread badges.
MC = Path("TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java")
m = MC.read_text(encoding="utf-8")
filter_anchor = '                    final TLRPC.Dialog d = allDialogs.get(a);\n                    final boolean isCommunity = d instanceof TLRPC.TL_dialogCommunity;'
filter_patch = '                    final TLRPC.Dialog d = allDialogs.get(a);\n                    if (promoDialogType == PROMO_TYPE_PROXY && promoDialogId != 0 && d.id == promoDialogId) {\n                        continue;\n                    }\n                    final boolean isCommunity = d instanceof TLRPC.TL_dialogCommunity;'
if filter_patch not in m:
    if m.count(filter_anchor) != 1:
        raise SystemExit("097: MessagesController folder-filter anchor not unique")
    m = m.replace(filter_anchor, filter_patch, 1)
promo_anchor = '            if (!isNewsOnlyDialog(d.id) && (getDialogUnreadCount(d) != 0 || d.unread_mark) && !isDialogMuted(d.id, 0)) {'
promo_patch = '''            // telegyou:exclude-proxy-promo-unread-count
            if (promoDialogType == PROMO_TYPE_PROXY && promoDialogId != 0 && d.id == promoDialogId) {
                allDialogs.remove(a);
                a--;
                N--;
                continue;
            }
''' + promo_anchor
proxy_filter = '// telegyou:exclude-proxy-promo-unread-count'
if proxy_filter not in m:
    if m.count(promo_anchor) != 1:
        raise SystemExit("097: MessagesController unread-count anchor not unique")
    m = m.replace(promo_anchor, promo_patch, 1)
left_anchor = '        if (promoDialog != null && isLeftPromoChannel) {\n            allDialogs.add(0, promoDialog);\n            addDialogToItsFolder(-2, promoDialog);\n        }'
left_patch = '        if (promoDialog != null && isLeftPromoChannel && promoDialogType != PROMO_TYPE_PROXY) {\n            allDialogs.add(0, promoDialog);\n            addDialogToItsFolder(-2, promoDialog);\n        }'
if left_anchor in m:
    m = m.replace(left_anchor, left_patch, 1)
elif left_patch not in m:
    raise SystemExit("097: MessagesController proxy promo insertion anchor not found")
MC.write_text(m, encoding="utf-8")
print("097: proxy sponsor dialog excluded from ordinary/unread folders")
PY
