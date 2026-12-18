#!/bin/bash
# Keep the local Telegyou asset page loadable in WebView, while refusing
# navigation away from the mod page. Log Android WebView/JS load failures.
set -e
python3 - <<'PY'
from pathlib import Path

p = Path("TMessagesProj/src/main/java/org/telegram/ui/TelegyouWebFragment.java")
if not p.is_file():
    raise SystemExit("webview-load-guard: TelegyouWebFragment.java is missing")
s = p.read_text(encoding="utf-8")
MARK = "telegyou:webview-load-guard"
if MARK in s:
    print("webview-load-guard: already applied")
    raise SystemExit(0)

def insert_import(anchor, addition):
    global s
    if addition not in s:
        if s.count(anchor) != 1:
            raise SystemExit("webview-load-guard: import anchor missing: " + anchor)
        s = s.replace(anchor, anchor + addition, 1)

insert_import("import android.webkit.WebResourceRequest;\n", "import android.webkit.WebResourceError;\nimport android.webkit.ConsoleMessage;\nimport android.webkit.WebChromeClient;\n")
insert_import("import org.telegram.messenger.AndroidUtilities;\n", "import org.telegram.messenger.FileLog;\n")

old = '''            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true; // страница локальная, никуда не уходим
            }
'''
new = '''            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Android WebView may route the initial local navigation here.
                // Allow the mod's packaged HTML page; block links leaving it.
                if (request == null || request.getUrl() == null) {
                    return false;
                }
                String url = request.getUrl().toString();
                return !"file:///android_asset/telegyou/index.html".equals(url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    loaded = false;
                    String url = request.getUrl() == null ? "?" : request.getUrl().toString();
                    String description = error == null ? "unknown error" : error.getDescription().toString();
                    int code = error == null ? 0 : error.getErrorCode();
                    FileLog.e("Telegyou WebView main-frame load error " + code + " at " + url + ": " + description);
                }
            }
'''
if s.count(old) != 1:
    raise SystemExit("webview-load-guard: expected URL interception block not found exactly once")
s = s.replace(old, new, 1)

anchor = '''        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
'''
chrome = '''        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage message) {
                if (message != null && message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                    FileLog.e("Telegyou WebView JavaScript error: " + message.message()
                            + " (" + message.sourceId() + ":" + message.lineNumber() + ")");
                }
                return true;
            }
        });
'''
if s.count(anchor) != 1:
    raise SystemExit("webview-load-guard: WebView layout anchor not found exactly once")
s = s.replace(anchor, chrome + anchor, 1)

# Mark the source so rerunning the module is safe and easy to audit.
s = s.replace("    private boolean loaded;", "    private boolean loaded; // " + MARK, 1)
p.write_text(s, encoding="utf-8")
print("webview-load-guard: local page navigation allowed; WebView failures logged")
PY
