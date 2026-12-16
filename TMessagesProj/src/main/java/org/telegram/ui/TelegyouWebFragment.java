package org.telegram.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.GhostMode;
import org.telegram.messenger.TelegyouDeletedArchive;
import org.telegram.messenger.TelegyouLang;
import org.telegram.messenger.TelegyouStyle;
import org.telegram.messenger.TelegyouTheme;
import org.telegram.messenger.TelegyouTranslate;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Telegyou: новая страница мода (HTML из assets), связанная с настоящими настройками. */
public class TelegyouWebFragment extends BaseFragment {

    private static final String PAGE = "file:///android_asset/telegyou/index.html";
    private static final String[] FLAGS = {"keep_deleted", "keep_burn", "no_online", "no_typing", "no_read", "no_stories"};

    private WebView web;
    private boolean loaded;
    private Boolean lightPage;

    private static int hostBgColor() {
        return org.telegram.messenger.TelegyouExpressive.design()
                ? org.telegram.messenger.TelegyouExpressive.surfaceContainerLow()
                : 0xFF09070E;
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    public View createView(Context context) {
        TelegyouTranslate.ensureTelegramLanguage(currentAccount);
        actionBar.setAddToContainer(false);
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(hostBgColor());
        fragmentView = root;
        web = new WebView(context);
        web.setBackgroundColor(Color.TRANSPARENT);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "TgyNative");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true; // страница локальная, никуда не уходим
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                loaded = true;
            }
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.topMargin = AndroidUtilities.statusBarHeight;
        root.addView(web, lp);
        web.loadUrl(PAGE);
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (fragmentView != null) {
            fragmentView.setBackgroundColor(hostBgColor());
        }
        if (web != null && loaded) {
            web.evaluateJavascript("refreshFromNative()", null);
        }
    }


    @Override
    public boolean isSwipeBackEnabled(android.view.MotionEvent event) {
        return false; // внутри есть перетаскивание
    }

    @Override
    public void onFragmentDestroy() {
        if (web != null) {
            ViewGroup p = (ViewGroup) web.getParent();
            if (p != null) {
                p.removeView(web);
            }
            web.destroy();
            web = null;
        }
        super.onFragmentDestroy();
    }

    private final class Bridge {
        @JavascriptInterface
        public String t(String s) {
            return TelegyouLang.t(s);
        }

        /** Скролл страницы из JS: пауза снега, пока пользователь листает меню. */
        @JavascriptInterface
        public void onScroll() {
            org.telegram.ui.TelegyouSnow.onListScroll();
        }

        @JavascriptInterface
        public String load() {
            try {
                JSONObject o = new JSONObject();
                for (String k : FLAGS) {
                    o.put(k, GhostMode.get(k));
                }
                o.put("label", TelegyouStyle.labelStyle());
                o.put("dim", TelegyouStyle.dimPercent());
                o.put("accent", TelegyouTheme.accentIndex());
                o.put("bg", TelegyouTheme.bgIndex());
                o.put("blocked", GhostMode.blocked());
                o.put("isOwner", TelegyouBadgeAdmin.isOwner(currentAccount)); // telegyou:webfeatures
                o.put("designStatus", TelegyouDesignFragment.shortStatus());
                try {
                    android.content.Context ctx = org.telegram.messenger.ApplicationLoader.applicationContext;
                    String[] pm = org.telegram.messenger.NotificationsService.mood(ctx);
                    o.put("petName", org.telegram.messenger.NotificationsService.petName(ctx));
                    o.put("petFace", pm[0]);
                    o.put("petMood", pm[1]);
                    o.put("petBgOn", org.telegram.messenger.MessagesController.getGlobalNotificationsSettings().getBoolean("pushService", true));
                } catch (Throwable ignored) {}
                boolean dark = Theme.isCurrentThemeDark();
                int m3Acc = org.telegram.messenger.TelegyouExpressive.m3Accent(dark);
                o.put("m3e", org.telegram.messenger.TelegyouExpressive.design());
                o.put("m3e_dark", dark);
                o.put("m3e_accent", String.format(Locale.US, "#%06X", 0xFFFFFF & m3Acc));
                o.put("m3e_accent_rgb", Color.red(m3Acc) + ", " + Color.green(m3Acc) + ", " + Color.blue(m3Acc));
                o.put("show_seconds", TelegyouTheme.showSeconds());
                o.put("archive_notify", TelegyouDeletedArchive.notifyEnabled());
                o.put("arch_cfg", TelegyouDeletedArchive.settingsJson(currentAccount));
                JSONArray arr = new JSONArray();
                SimpleDateFormat f = new SimpleDateFormat(TelegyouTheme.showSeconds() ? "dd.MM HH:mm:ss" : "dd.MM HH:mm", Locale.getDefault());
                for (JSONObject r : TelegyouDeletedArchive.latest(100)) {
                    JSONObject it = new JSONObject();
                    String from = r.optString("from_name");
                    String chat = r.optString("chat_name");
                    String text = r.optString("text");
                    it.put("sender", chat.length() == 0 || chat.equals(from) ? from : from + " • " + chat);
                    it.put("text", text.length() > 0 ? text : TelegyouLang.t("Медиа") + ": " + r.optString("media"));
                    it.put("time", f.format(new Date(r.optLong("deleted_at") * 1000L)));
                    it.put("cat", r.optLong("dialog") < 0 ? "Группы и каналы" : "Чаты");
                    it.put("edited", r.optInt("edited", 0) != 0);
                    it.put("acc_name", r.optString("acc_name"));
                    it.put("id", TelegyouDeletedArchive.id(r));
                    arr.put(it);
                }
                o.put("archive", arr);
                o.put("snow", TelegyouSnow.isOn());
                o.put("garland", TelegyouGarland.isOn());
                return o.toString();
            } catch (Throwable t) {
                return "";
            }
        }

        @JavascriptInterface
        public void setFlag(String key, boolean value) {
            for (String k : FLAGS) {
                if (k.equals(key)) {
                    GhostMode.set(k, value);
                }
            }
        }

        @JavascriptInterface
        public void remove(String id) {
            TelegyouDeletedArchive.remove(id);
        }

        @JavascriptInterface
        public void clearArchive() {
            TelegyouDeletedArchive.clear();
        }

        @JavascriptInterface
        public void setSnow(boolean value) {
            TelegyouSnow.setOn(value);
        }

        @JavascriptInterface
        public void setGarland(boolean value) {
            TelegyouGarland.setOn(value);
        }

        @JavascriptInterface
        public void setLabel(int v) {
            if (v >= 0) {
                TelegyouStyle.setLabelStyle(v);
            }
        }

        @JavascriptInterface
        public void setDim(int v) {
            TelegyouStyle.setDimPercent(v);
        }

        @JavascriptInterface
        public void vibrate() {
            AndroidUtilities.runOnUIThread(() -> {
                if (web != null) {
                    try {
                        web.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                    } catch (Throwable ignored) {
                    }
                }
            });
        }

        @JavascriptInterface
        public void setAccent(int v) {
            TelegyouTheme.setAccentIndex(v);
            AndroidUtilities.runOnUIThread(() -> {
                org.telegram.ui.ActionBar.Theme.refreshThemeColors();
                if (getParentLayout() != null) {
                    getParentLayout().rebuildAllFragmentViews(false, false);
                }
            });
        }

        @JavascriptInterface
        public void setBg(int v) {
            TelegyouTheme.setBgIndex(v);
            AndroidUtilities.runOnUIThread(() -> {
                org.telegram.ui.ActionBar.Theme.refreshThemeColors();
                if (getParentLayout() != null) {
                    getParentLayout().rebuildAllFragmentViews(false, false);
                }
            });
        }

        @JavascriptInterface
        public void setShowSeconds(boolean v) {
            TelegyouTheme.setShowSeconds(v);
        }

        @JavascriptInterface
        public void setArchiveNotify(boolean v) {
            TelegyouDeletedArchive.setNotifyEnabled(v);
        }

        @JavascriptInterface
        public void setArchiveMatrix(String what, boolean edit, int kind, boolean on) {
            if ("save".equals(what)) {
                TelegyouDeletedArchive.setSaveOn(edit, kind, on);
            } else if ("notify".equals(what)) {
                TelegyouDeletedArchive.setNotifyOn(edit, kind, on);
            }
        }

        @JavascriptInterface
        public void removeForcedChat(String idStr) {
            try {
                long id = Long.parseLong(idStr);
                TelegyouDeletedArchive.setChatForced(currentAccount, id, false);
            } catch (Throwable ignored) {
            }
        }

        @JavascriptInterface
        public void petAction(final String kind) {
            try {
                android.content.Context ctx = org.telegram.messenger.ApplicationLoader.applicationContext;
                String act = "feed".equals(kind)
                        ? org.telegram.messenger.NotificationsService.ACT_FEED
                        : org.telegram.messenger.NotificationsService.ACT_PET;
                org.telegram.messenger.NotificationsService.send(ctx, act);
                AndroidUtilities.runOnUIThread(() -> {
                    if (web != null && loaded) {
                        web.evaluateJavascript("refreshFromNative()", null);
                    }
                }, 150);
            } catch (Throwable ignored) {}
        }

        @JavascriptInterface
        public void open(final String page) {
            AndroidUtilities.runOnUIThread(() -> {
                if (web == null) {
                    return;
                }
                if ("colors".equals(page)) {
                    presentFragment(new TelegyouLookFragment());
                } else if ("close".equals(page)) {
                    finishFragment();
                } else if ("proxy".equals(page)) {
                    presentFragment(new TelegyouProxyFragment());
                } else if ("security".equals(page)) {
                    presentFragment(new TelegyouSecurityFragment());
                } else if ("appearance".equals(page)) {
                    presentFragment(new TelegyouLookFragment());
                } else if ("design".equals(page)) {
                    presentFragment(new TelegyouDesignFragment());
                } else if ("banner".equals(page)) {
                    presentFragment(new TelegyouBannerFragment());
                } else if ("language".equals(page)) {
                    presentFragment(new TelegyouLanguageFragment());
                } else if ("typing".equals(page)) {
                    presentFragment(new TelegyouTypingFragment());
                } else if ("voice".equals(page)) {
                    presentFragment(new TelegyouDesignFragment.Voice());
                } else if ("pet".equals(page)) {
                    presentFragment(new TelegyouPetFragment());
                } else if ("quests".equals(page)) {
                    presentFragment(new TelegyouQuestsFragment());
                } else if ("badges".equals(page)) {
                    presentFragment(new TelegyouBadgeAdmin());
                } else if ("plugins".equals(page)) {
                    presentFragment(new TelegyouPluginsFragment());
                } else if ("archive".equals(page)) {
                    presentFragment(new TelegyouArchiveFragment());
                } else if ("archive_settings".equals(page)) {
                    presentFragment(new TelegyouArchiveSettingsFragment());
                } else if ("admin".equals(page)) {
                    presentFragment(new TelegyouAdminFragment());
                } else if ("icon".equals(page)) { // telegyou:iconpoint
                    presentFragment(new TelegyouIconFragment());
                } else if ("notifications".equals(page)) {
                    presentFragment(new NotificationsSettingsActivity());
                } else if ("data".equals(page)) {
                    presentFragment(new DataSettingsActivity());
                } else if ("privacy".equals(page)) {
                    presentFragment(new PrivacySettingsActivity());
                } else if ("folders".equals(page)) {
                    presentFragment(new FiltersSetupActivity());
                } else if ("sessions".equals(page)) {
                    presentFragment(new SessionsActivity(0));
                } else if ("theme".equals(page)) {
                    presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                } else if ("wallpaper".equals(page)) {
                    presentFragment(new WallpapersListActivity(WallpapersListActivity.TYPE_ALL));
                } else if ("lite".equals(page)) {
                    presentFragment(new LiteModeSettingsActivity());
                } else if ("stats".equals(page)) {
                    presentFragment(new TelegyouStatsFragment());
                } else if ("channel".equals(page)) {
                    Browser.openUrl(getParentActivity(), "https://t.me/telegyoumod");
                } else if ("chat".equals(page)) {
                    Browser.openUrl(getParentActivity(), "https://t.me/+VvfmgwAyxYM4Njcy");
                }
            });
        }
    }
}
