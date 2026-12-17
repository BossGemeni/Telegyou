#!/bin/bash
# Telegyou: show the current user's channel join date as a full-size action next
# to the public @username row; also keep a clear first-conversation label.
set -e
python3 - <<'PY'
import sys
sys.path.insert(0, "mod")
from _ascii import to_ascii

p = "TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java"
s = open(p, encoding="utf-8").read()
marker = "telegyou:channelJoinDate"
if marker in s:
    print("join-date: ProfileActivity already patched")
    raise SystemExit(0)


def patch(old, new, label):
    global s
    count = s.count(old)
    if count != 1:
        raise SystemExit("join-date: expected one anchor for %s, found %d" % (label, count))
    s = s.replace(old, to_ascii(new), 1)


patch(
    "    private TLRPC.ChannelParticipant currentChannelParticipant;",
    "    private TLRPC.ChannelParticipant currentChannelParticipant;\n"
    "    private int telegyouSelfJoinDate; // " + marker + "\n"
    "    private int telegyouJoinDateRow = -1;",
    "join date fields",
)

patch(
    "                getMessagesController().loadFullChat(chatId, classGuid, true);",
    """                getMessagesController().loadFullChat(chatId, classGuid, true);
                final TLRPC.Chat telegyouJoinChat = currentChat;
                final TLRPC.User telegyouSelf = getUserConfig().getCurrentUser();
                if (telegyouSelf != null) {
                    getMessagesController().getChannelParticipant(telegyouJoinChat, telegyouSelf, participant -> {
                        if (participant == null || participant.left || participant.date <= 0) {
                            return;
                        }
                        AndroidUtilities.runOnUIThread(() -> {
                            if (getParentActivity() == null || currentChat == null || currentChat.id != chatId) {
                                return;
                            }
                            telegyouSelfJoinDate = participant.date;
                            if (listAdapter != null) {
                                updateListAnimated(false);
                            }
                        });
                    });
                }""",
    "fetch current user's channel join date",
)

patch(
    "        channelInfoRow = -1;\n        usernameRow = -1;",
    "        channelInfoRow = -1;\n        usernameRow = -1;\n        telegyouJoinDateRow = -1;",
    "reset join date row",
)

patch(
    "                if (ChatObject.isPublic(currentChat)) {\n                    usernameRow = rowCount++;\n                }",
    "                if (ChatObject.isPublic(currentChat)) {\n"
    "                    usernameRow = rowCount++;\n"
    "                    if (telegyouSelfJoinDate > 0) {\n"
    "                        telegyouJoinDateRow = rowCount++;\n"
    "                    }\n"
    "                }",
    "place join date row after public username",
)

# Add the join-date row at the top of the shared text-detail binding branch.
patch(
    "                    boolean containsQr = false;\n                    boolean containsGift = false;\n                    if (position == birthdayRow) {",
    """                    boolean containsQr = false;
                    boolean containsGift = false;
                    if (position == telegyouJoinDateRow) {
                        String joinDate = LocaleController.formatDateTime(telegyouSelfJoinDate, true);
                        detailCell.setTextAndValue(
                                org.telegram.messenger.TelegyouLang.t("Дата подписки на канал"),
                                joinDate,
                                true
                        );
                    } else if (position == birthdayRow) {""",
    "bind join date text",
)

patch(
    "                    if (containsGift) {\n                        Drawable drawable = ContextCompat.getDrawable(detailCell.getContext(), R.drawable.msg_input_gift);",
    """                    if (position == telegyouJoinDateRow) {
                        Drawable drawable = ContextCompat.getDrawable(detailCell.getContext(), R.drawable.msg_calendar);
                        if (drawable != null) {
                            drawable.setColorFilter(new PorterDuffColorFilter(dontApplyPeerColor(getThemedColor(Theme.key_actionBarDefaultIcon), false), PorterDuff.Mode.MULTIPLY));
                        }
                        detailCell.setImage(drawable, org.telegram.messenger.TelegyouLang.t("Показать дату подписки"));
                        android.widget.ImageView calendarIcon = detailCell.getImageView();
                        calendarIcon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                        int calendarInset = AndroidUtilities.dp(7);
                        calendarIcon.setPadding(calendarInset, calendarInset, calendarInset, calendarInset);
                        calendarIcon.setTranslationY(AndroidUtilities.dp(5));
                        detailCell.setImageClickListener(v -> showTelegyouJoinDate());
                    } else if (containsGift) {
                        Drawable drawable = ContextCompat.getDrawable(detailCell.getContext(), R.drawable.msg_input_gift);""",
    "calendar icon and click target",
)

patch(
    "            if (position == affiliateRow) {",
    "            if (position == telegyouJoinDateRow) {\n"
    "                showTelegyouJoinDate();\n"
    "            } else if (position == affiliateRow) {",
    "open join date from row",
)

patch(
    "            } else if (position == phoneRow || position == locationRow || position == numberRow || position == birthdayRow) {",
    "            } else if (position == phoneRow || position == locationRow || position == numberRow || position == birthdayRow || position == telegyouJoinDateRow) {",
    "assign text-detail row type",
)

patch(
    "    private void onTextDetailCellImageClicked(View view) {",
    """    private void showTelegyouJoinDate() {
        if (telegyouSelfJoinDate <= 0 || getParentActivity() == null) {
            return;
        }
        String date = LocaleController.formatDateTime(telegyouSelfJoinDate, true);
        new AlertDialog.Builder(getParentActivity(), resourcesProvider)
                .setTitle(org.telegram.messenger.TelegyouLang.t("Дата подписки на канал"))
                .setMessage(date)
                .setPositiveButton(LocaleController.getString(R.string.OK), null)
                .show();
    }

    private void onTextDetailCellImageClicked(View view) {""",
    "show join date dialog",
)

open(p, "w", encoding="utf-8").write(s)
print("join-date: ProfileActivity patched")
PY

echo "join-date: готово"
