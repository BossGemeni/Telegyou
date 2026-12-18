#!/bin/bash
# Telegyou 2.3.0: local visual options, release notes, and stability polish.
set -e
python3 - <<'PY'
import sys
from pathlib import Path
sys.path.insert(0, "mod")
from _ascii import install, to_ascii

BASE = "TMessagesProj/src/main/java/org/telegram/"
install("TelegyouMemorySaver.java", BASE + "messenger/")
install("TelegyouVisualCustomization.java", BASE + "messenger/")
install("TelegyouVisualCustomizationFragment.java", BASE + "ui/")
install("TelegyouSettingsFragment.java", BASE + "ui/")
install("TelegyouSnow.java", BASE + "ui/")
install("TelegyouGarland.java", BASE + "ui/")
install("TelegyouQuests.java", BASE + "messenger/")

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
    launch.write_text(launch_source.replace(resume_anchor, resume_patch, 1), encoding="utf-8")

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

# Show the user-approved release notes once per Telegyou version, when the mod settings page opens.
html = Path("TMessagesProj/src/main/assets/telegyou/index.html")
s = html.read_text(encoding="utf-8")
version_line = '<div class="version-trigger" onclick="handleVersionTap()">${T(\'Версия\')} 2.3.0 • Telegyou</div>'
if "tgy-whats-new-button" not in s:
    if s.count(version_line) != 1:
        raise SystemExit("100: Web settings version row not found exactly once")
    s = s.replace(version_line, version_line + '\n        <button class="tgy-whats-new-button" onclick="showTelegyouWhatsNew(true)">Что нового</button>', 1)
    style_anchor = "</style>"
    style_at = s.rfind(style_anchor)
    styles = '''
.tgy-whats-new-button{display:block;margin:2px auto 14px;padding:9px 18px;border:1px solid rgba(255,255,255,.18);border-radius:999px;background:linear-gradient(135deg,rgba(168,126,255,.32),rgba(92,70,158,.22));color:#fff;font:600 14px sans-serif;box-shadow:0 8px 24px rgba(0,0,0,.16);}
.tgy-whats-new-overlay{position:fixed;inset:0;z-index:99999;display:none;align-items:center;justify-content:center;padding:22px;background:rgba(5,7,16,.72);backdrop-filter:blur(14px);}
.tgy-whats-new-card{width:min(100%,390px);max-height:82vh;overflow:auto;padding:24px;border:1px solid rgba(255,255,255,.16);border-radius:30px;background:linear-gradient(145deg,#29223b,#181923 70%);color:#fff;box-shadow:0 24px 80px rgba(0,0,0,.48);}
.tgy-whats-new-card h2{margin:0 0 10px;font-size:22px}.tgy-whats-new-card p{margin:0 0 16px;color:rgba(255,255,255,.76);line-height:1.5}.tgy-whats-new-card ul{padding-left:20px;color:rgba(255,255,255,.9);line-height:1.55}.tgy-whats-new-card li{margin:7px 0}.tgy-whats-new-card button{width:100%;margin-top:14px;padding:13px;border:0;border-radius:18px;background:linear-gradient(135deg,#b18aff,#8060d9);color:#17121f;font-weight:700;font-size:15px}
'''
    if style_at < 0:
        raise SystemExit("100: Web settings style end not found")
    s = s[:style_at] + styles + "\n" + s[style_at + len(style_anchor):]
    markup = '''
<div class="tgy-whats-new-overlay" id="tgyWhatsNew" onclick="if(event.target===this)showTelegyouWhatsNew(false)"><section class="tgy-whats-new-card"><h2>Что нового · 2.3.0</h2><p>Новые возможности и улучшения Telegyou.</p><ul>
<li>Архив удалённых и изменённых сообщений: фильтр по текущему чату, настройки типов записей и быстрый переход в начало истории.</li>
<li>Обновлены локальные метки удалённых и изменённых сообщений; время прочтения показывается без подписи «Проч.».</li>
<li>В профиле доступны локальные даты подписки, вступления и начала переписки; добавлены украшения аватара в NFT-стиле только для вашего устройства.</li>
<li>В настройках улучшены навигация и поиск, добавлены дата-параметры профиля и настройки архива; обновлены элементы Material You и режим прокси.</li>
<li>Промо-диалог прокси исключён из обычных и непрочитанных папок; настройки VPN открывают системный экран Android.</li>
<li>Локальная визуальная кастомизация: украшения имени, подарков и фона чатов — без изменения или синхронизации профиля Telegram.</li>
<li>Для снега доступны 24, 30, 60, 90 и 120 FPS, а также регулировка прозрачности; добавлена экономия памяти.</li>
<li>Улучшены переход к началу истории, позиционирование гирлянды и возобновление push-подключения при возвращении в приложение.</li>
<li>Оптимизировано копирование длинного форматированного текста и уточнено назначение времени прочтения.</li>
</ul><button onclick="showTelegyouWhatsNew(false)">Понятно</button></section></div>
<script>
function showTelegyouWhatsNew(markSeen){var e=document.getElementById('tgyWhatsNew');if(!e)return;e.style.display=markSeen?'flex':'none';if(markSeen){try{localStorage.setItem('telegyou_whats_new_version','2.3.0')}catch(x){}}}
(function(){try{if(localStorage.getItem('telegyou_whats_new_version')!=='2.3.0'){setTimeout(function(){showTelegyouWhatsNew(true)},650)}}catch(x){}})();
</script>
'''
    body_end = "</body>"
    if s.count(body_end) != 1:
        raise SystemExit("100: Web settings body end not unique")
    s = s.replace(body_end, markup + body_end, 1)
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

print("100: Telegyou 2.3.0 local features and release notes installed")
PY
