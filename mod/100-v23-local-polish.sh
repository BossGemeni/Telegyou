#!/bin/bash
# Telegyou 3.9.0: local visual options, release notes, and stability polish.
set -e
python3 - <<'PY'
import re
import sys
from pathlib import Path
sys.path.insert(0, "mod")
from _ascii import install, to_ascii

BASE = "TMessagesProj/src/main/java/org/telegram/"
install("TelegyouMemorySaver.java", BASE + "messenger/")
install("TelegyouReleaseNotes.java", BASE + "messenger/")
install("TelegyouVisualCustomization.java", BASE + "messenger/")
install("TelegyouVisualCustomizationFragment.java", BASE + "ui/")
install("TelegyouSettingsFragment.java", BASE + "ui/")
install("TelegyouSnow.java", BASE + "ui/")
install("TelegyouGarland.java", BASE + "ui/")
install("TelegyouQuests.java", BASE + "messenger/")

# One-time 3.9 rollout: remove cosmetics users previously selected through the now-hidden screen.
app_loader = Path(BASE + "messenger/ApplicationLoader.java")
app_source = app_loader.read_text(encoding="utf-8")
cleanup_marker = "telegyou:clear-visual-customizations-39"
if cleanup_marker not in app_source:
    cleanup_anchor = "        try {\n            connectivityManager = (ConnectivityManager) ApplicationLoader.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE);"
    cleanup_call = "        try { org.telegram.messenger.TelegyouVisualCustomization.clearExistingCustomizationsFor39(); } catch (Throwable ignored) {} // " + cleanup_marker + "\n\n" + cleanup_anchor
    if app_source.count(cleanup_anchor) != 1:
        raise SystemExit("100: ApplicationLoader cosmetic-cleanup anchor not unique")
    app_loader.write_text(app_source.replace(cleanup_anchor, cleanup_call, 1), encoding="utf-8")

# Resume Telegram's existing push/network connections when the activity returns to foreground.
service = Path(BASE + "messenger/NotificationsService.java")
svc = service.read_text(encoding="utf-8")
if "public static void resumePushConnections()" not in svc:
    anchor = "    private static void resumeAllAccounts() {"
    wrapper = "    public static void resumePushConnections() { resumeAllAccounts(); }\n\n" + anchor
    if svc.count(anchor) != 1:
        raise SystemExit("100: NotificationsService network-resume anchor not unique")
    service.write_text(svc.replace(anchor, wrapper, 1), encoding="utf-8")
launch = Path(BASE + "ui/LaunchActivity.java")
launch_source = launch.read_text(encoding="utf-8")
resume_anchor = "        try { org.telegram.messenger.TelegyouTheme.touch(); } catch (Throwable ignored) {}"
resume_patch = resume_anchor + "\n        try { org.telegram.messenger.NotificationsService.resumePushConnections(); } catch (Throwable ignored) {} // telegyou:resume-push-on-foreground"
if "telegyou:resume-push-on-foreground" not in launch_source:
    if launch_source.count(resume_anchor) != 1:
        raise SystemExit("100: LaunchActivity onResume anchor not unique")
    launch_source = launch_source.replace(resume_anchor, resume_patch, 1)
release_marker = "telegyou:release-notes-launch"
if release_marker not in launch_source:
    push_anchor = "        try { org.telegram.messenger.NotificationsService.resumePushConnections(); } catch (Throwable ignored) {} // telegyou:resume-push-on-foreground"
    release_call = "        try { org.telegram.messenger.TelegyouReleaseNotes.showIfNeeded(this); } catch (Throwable ignored) {} // " + release_marker
    if launch_source.count(push_anchor) == 1:
        launch_source = launch_source.replace(push_anchor, push_anchor + "\n" + release_call, 1)
    elif launch_source.count(resume_anchor) == 1:
        launch_source = launch_source.replace(resume_anchor, resume_anchor + "\n" + release_call, 1)
    else:
        raise SystemExit("100: LaunchActivity release-note anchor not unique")

# Reapply the device-only chat wallpaper after Telegram rebuilds colors for a theme change.
theme_anchor = "        } else if (id == NotificationCenter.didSetNewTheme) {\n            ThemeBind.updateAll();"
theme_marker = "telegyou:local-chat-wallpaper-on-theme-change"
if theme_marker not in launch_source:
    theme_patch = theme_anchor + "\n            org.telegram.messenger.TelegyouVisualCustomization.applyLocalWallpaper(); // " + theme_marker
    if launch_source.count(theme_anchor) != 1:
        raise SystemExit("100: LaunchActivity didSetNewTheme anchor not unique")
    launch_source = launch_source.replace(theme_anchor, theme_patch, 1)
launch.write_text(launch_source, encoding="utf-8")

# Apply the selected local name ornament only to the account owner's profile title.
profile = Path(BASE + "ui/ProfileActivity.java")
s = profile.read_text(encoding="utf-8")
marker = "telegyou:local-visual-name"
anchor = "                nameTextView.setText(newString);"
patch = "                newString = org.telegram.messenger.TelegyouVisualCustomization.decorateName(user.id == getUserConfig().getClientUserId(), newString); // " + marker + "\n" + anchor
if marker not in s:
    if s.count(anchor) != 1:
        raise SystemExit("100: ProfileActivity name anchor not unique")
    profile.write_text(s.replace(anchor, patch, 1), encoding="utf-8")

# Add the same private ornament to collectible previews without touching Telegram gift data.
gifts = Path(BASE + "ui/Stars/ProfileGiftsView.java")
g = gifts.read_text(encoding="utf-8")
gift_anchor = "            gift.draw(canvas, gx, gy, scale, 0, alpha, 1f);"
gift_patch = gift_anchor + "\n            org.telegram.messenger.TelegyouVisualCustomization.drawGiftMarker(canvas, dialogId == org.telegram.messenger.UserConfig.getInstance(currentAccount).getClientUserId(), gx + dp(25) * scale, gy - dp(22) * scale, scale, (int) (255 * alpha)); // telegyou:local-gift-marker"
if "telegyou:local-gift-marker" not in g:
    if g.count(gift_anchor) != 1:
        raise SystemExit("100: ProfileGiftsView gift draw anchor not unique")
    gifts.write_text(g.replace(gift_anchor, gift_patch, 1), encoding="utf-8")

# Make the chat-history shortcut use Telegram's date loader even before the first page exists.
chat = Path(BASE + "ui/ChatActivity.java")
s = chat.read_text(encoding="utf-8")
create_anchor = "        fragmentView = contentView = new ChatActivityFragmentView(context, parentLayout);"
if "TelegyouVisualCustomization.applyLocalWallpaper();" not in s:
    if s.count(create_anchor) != 1:
        raise SystemExit("100: ChatActivity fragment creation anchor not unique")
    s = s.replace(create_anchor, create_anchor + "\n        org.telegram.messenger.TelegyouVisualCustomization.applyLocalWallpaper(); // telegyou:local-chat-wallpaper", 1)
if "telegyouJumpToBeginning" not in s:
    anchor = "    public void jumpToDate(int date) {"
    method = '''    public void telegyouJumpToBeginning() {
        if (messages == null || messages.isEmpty()) {
            if (!DialogObject.isEncryptedDialog(dialog_id)) {
                getMessagesController().loadMessages(dialog_id, mergeDialogId, false, 50, 0, 1, true, 0, classGuid, 4, 0, chatMode, threadMessageId, replyMaxReadId, lastLoadIndex++, isTopic);
            }
            return;
        }
        jumpToDate(1);
    }

'''
    if s.count(anchor) != 1:
        raise SystemExit("100: ChatActivity jumpToDate anchor not unique")
    s = s.replace(anchor, method + anchor, 1)
if "jumpToDate(1);" in s:
    s = s.replace("                    jumpToDate(1);", "                    telegyouJumpToBeginning();", 1)
chat.write_text(s, encoding="utf-8")

# Skip expensive Spanned-to-HTML serialization for large copied messages.
utils = Path(BASE + "messenger/AndroidUtilities.java")
s = utils.read_text(encoding="utf-8", errors="surrogateescape")
old = '''            if (str instanceof Spanned) {
                android.content.ClipData clip = android.content.ClipData.newHtmlText("label", str, CustomHtml.toHtml((Spanned) str));
                clipboard.setPrimaryClip(clip);
                return true;
            } else {'''
new = '''            boolean safeHtml = str instanceof Spanned && str.length() <= 4096;
            if (safeHtml) {
                try {
                    safeHtml = ((Spanned) str).getSpans(0, str.length(), Object.class).length <= 256;
                } catch (Throwable ignored) {
                    safeHtml = false;
                }
            }
            if (safeHtml) {
                android.content.ClipData clip = android.content.ClipData.newHtmlText("label", str, CustomHtml.toHtml((Spanned) str));
                clipboard.setPrimaryClip(clip);
                return true;
            } else {'''
if "boolean safeHtml = str instanceof Spanned" not in s:
    if s.count(old) != 1:
        raise SystemExit("100: AndroidUtilities clipboard block not unique")
    utils.write_text(s.replace(old, new, 1), encoding="utf-8", errors="surrogateescape")

# Keep the approved notes available from the WebView button; the one-time app-start dialog is native.
html = Path("TMessagesProj/src/main/assets/telegyou/index.html")
s = html.read_text(encoding="utf-8")
version_line = '<div class="version-trigger" onclick="handleVersionTap()">${T(\'Версия\')} 3.9.0 • Telegyou</div>'
# The button opens the single native release-notes dialog also used by app startup.
button_html = '<button class="tgy-whats-new-button" onclick="nativeOpen(\'whatsnew\')">Что нового</button>'
if "tgy-whats-new-button" not in s:
    if s.count(version_line) != 1:
        raise SystemExit("100: Web settings version row not found exactly once")
    s = s.replace(version_line, version_line + '\n        ' + button_html, 1)
    style_anchor = "</style>"
    button_style = "\n.tgy-whats-new-button{display:block;margin:2px auto 14px;padding:9px 18px;border:1px solid rgba(255,255,255,.18);border-radius:999px;background:linear-gradient(135deg,rgba(168,126,255,.32),rgba(92,70,158,.22));color:#fff;font:600 14px sans-serif;box-shadow:0 8px 24px rgba(0,0,0,.16);}\n"
    if style_anchor not in s:
        raise SystemExit("100: Web settings style end not found")
    s = s.replace(style_anchor, button_style + style_anchor, 1)
# Remove legacy WebView-specific modal and route every entry to the native dialog.
s = re.sub(r'<div class="tgy-whats-new-overlay".*?</div>\s*<script>\s*function showTelegyouWhatsNew.*?</script>', '', s, flags=re.S)
s = re.sub(r'<button class="tgy-whats-new-button"[^>]*>.*?</button>', '', s)
if s.count(version_line) != 1:
    raise SystemExit("100: Web settings version row not unique after migration")
s = s.replace(version_line, version_line + '\n        ' + button_html, 1)
html.write_text(s, encoding="utf-8")

# Entry point for the new customization screen in the WebView settings.
web = Path(BASE + "ui/TelegyouWebFragment.java")
s = web.read_text(encoding="utf-8")
anchor = '} else if ("plugins".equals(page)) {'
route = '''} else if ("visualcustomization".equals(page)) {
                    presentFragment(new TelegyouVisualCustomizationFragment());
                } else if ("plugins".equals(page)) {'''
if "visualcustomization" not in s:
    if s.count(anchor) != 1:
        raise SystemExit("100: TelegyouWebFragment route anchor not unique")
    web.write_text(s.replace(anchor, to_ascii(route), 1), encoding="utf-8")

print("100: Telegyou 3.9.0 local features and release notes installed")
PY
