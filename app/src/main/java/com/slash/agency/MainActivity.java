package com.slash.agency;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Slash — social media agency app.
 * Single-activity shell hosting the bundled web UI (assets/index.html).
 * All agency data is stored on-device via WebView localStorage.
 */
public class MainActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(Color.BLACK);
        window.setNavigationBarColor(Color.BLACK);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        webView.setLayoutParams(new android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);      // localStorage persistence
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);

        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new SlashBridge(), "SlashNative");
        // Any download link (e.g. a release APK) opens in the system
        // browser / package installer instead of failing inside the WebView.
        webView.setDownloadListener(new android.webkit.DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent,
                                        String contentDisposition, String mimeType,
                                        long contentLength) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception ignored) {
                }
            }
        });
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl("file:///android_asset/index.html");
        }

        setContentView(webView);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) {
            webView.saveState(outState);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    /**
     * Native bridge used by the web UI for auto-update:
     * checks the latest GitHub Release of yeasinsharkar/slash-agency-app
     * and hands the result back to window.__slashUpdateResult(jsonString).
     * The UI compares versions and, if newer, offers the release APK,
     * which Android installs over this app (same package + signing key).
     */
    public class SlashBridge {
        private final Handler main = new Handler(Looper.getMainLooper());

        @JavascriptInterface
        public String getVersionName() {
            try {
                return getPackageManager()
                        .getPackageInfo(getPackageName(), 0).versionName;
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void openUrl(final String url) {
            main.post(new Runnable() {
                @Override public void run() {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception ignored) {
                    }
                }
            });
        }

        @JavascriptInterface
        public void checkForUpdate(final boolean manual) {
            new Thread(new Runnable() {
                @Override public void run() {
                JSONObject out = new JSONObject();
                try {
                    out.put("manual", manual);
                    HttpURLConnection conn = (HttpURLConnection) new URL(
                            "https://api.github.com/repos/yeasinsharkar/slash-agency-app/releases/latest")
                            .openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("Accept", "application/vnd.github+json");
                    conn.setRequestProperty("User-Agent", "Slash-Android-App");
                    int code = conn.getResponseCode();
                    if (code != 200) throw new Exception("HTTP " + code);
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader r = new BufferedReader(new InputStreamReader(
                            conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = r.readLine()) != null) sb.append(line);
                    }
                    JSONObject rel = new JSONObject(sb.toString());
                    out.put("ok", true);
                    out.put("tag", rel.optString("tag_name", ""));
                    out.put("name", rel.optString("name", ""));
                    out.put("notes", rel.optString("body", ""));
                    out.put("pageUrl", rel.optString("html_url", ""));
                    String apkUrl = "";
                    JSONArray assets = rel.optJSONArray("assets");
                    if (assets != null) {
                        for (int i = 0; i < assets.length(); i++) {
                            JSONObject a = assets.optJSONObject(i);
                            if (a == null) continue;
                            String name = a.optString("name", "");
                            if (name.equalsIgnoreCase("Slash.apk")) {
                                apkUrl = a.optString("browser_download_url", "");
                                break;
                            }
                            if (apkUrl.isEmpty() && name.toLowerCase().endsWith(".apk")) {
                                apkUrl = a.optString("browser_download_url", "");
                            }
                        }
                    }
                    out.put("apkUrl", apkUrl);
                } catch (Exception e) {
                    try {
                        out.put("ok", false);
                        out.put("manual", manual);
                    } catch (Exception ignored) {
                    }
                }
                final String payload = JSONObject.quote(out.toString());
                main.post(new Runnable() {
                    @Override public void run() {
                        if (webView != null) {
                            webView.evaluateJavascript(
                                    "window.__slashUpdateResult&&window.__slashUpdateResult(" + payload + ")",
                                    null);
                        }
                    }
                });
                }
            }).start();
        }
    }
}
