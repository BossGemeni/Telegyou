#!/bin/bash
# Device-only decorative avatar frames; not a Telegram collectible and never synchronized.
set -e
python3 - <<'PY'
import sys
sys.path.insert(0, "mod")
from _ascii import install
from pathlib import Path

BASE = "TMessagesProj/src/main/java/org/telegram/"
install("TelegyouLocalAvatarDecoration.java", BASE + "ui/Components/")

profile = Path(BASE + "ui/ProfileActivity.java")
s = profile.read_text(encoding="utf-8")

avatar_anchor = '        avatarContainer.addView(avatarImage, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));'
avatar_insert = avatar_anchor + '''
        if (userId != 0 && userId == getUserConfig().getClientUserId()) {
            avatarContainer.addView(new org.telegram.ui.Components.TelegyouLocalAvatarDecoration(context, currentAccount),
                    LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        }'''
if "new org.telegram.ui.Components.TelegyouLocalAvatarDecoration(context, currentAccount)" not in s:
    if s.count(avatar_anchor) != 1:
        raise SystemExit("098: ProfileActivity avatar insertion anchor not unique")
    s = s.replace(avatar_anchor, avatar_insert, 1)

menu_anchor = "                selfUser = true;"
menu_insert = '''                otherItem.addSubItem(0x7e40, R.drawable.msg_gift_premium, org.telegram.messenger.TelegyouLang.t("Моё NFT-украшение"));
                selfUser = true;'''
if "otherItem.addSubItem(0x7e40" not in s:
    if s.count(menu_anchor) != 1:
        raise SystemExit("098: ProfileActivity self-menu anchor not unique")
    s = s.replace(menu_anchor, menu_insert, 1)

handler_anchor = "                } else if (id == edit_info) {"
handler_insert = '''                } else if (id == 0x7e40) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourcesProvider);
                    builder.setTitle(org.telegram.messenger.TelegyouLang.t("Моё NFT-украшение"));
                    builder.setMessage(org.telegram.messenger.TelegyouLang.t("Без Premium. Видно только вам на этом устройстве; другим пользователям мода не передаётся. Это декоративный стиль, не реальный NFT и не меняет профиль на серверах Telegram."));
                    int selectedDecoration = org.telegram.ui.Components.TelegyouLocalAvatarDecoration.selected(currentAccount);
                    builder.setItems(org.telegram.ui.Components.TelegyouLocalAvatarDecoration.choices(selectedDecoration), (dialog, which) -> {
                                org.telegram.ui.Components.TelegyouLocalAvatarDecoration.select(currentAccount, which);
                                if (avatarContainer != null) {
                                    avatarContainer.invalidate();
                                }
                                dialog.dismiss();
                            });
                    builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
                    showDialog(builder.create());
                } else if (id == edit_info) {'''
if "id == 0x7e40" not in s:
    if s.count(handler_anchor) != 1:
        raise SystemExit("098: ProfileActivity click-handler anchor not unique")
    s = s.replace(handler_anchor, handler_insert, 1)

profile.write_text(s, encoding="utf-8")
print("098: local-only avatar decoration enabled for the account owner's profile")
PY
