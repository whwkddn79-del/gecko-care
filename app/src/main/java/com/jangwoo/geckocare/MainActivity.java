package com.jangwoo.geckocare;

import android.app.Activity;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public final class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final String START = "https://" + HOST + "/assets/index.html";
    private static final int BG_LIGHT = 0xFFF4F6F1;
    private static final int BG_DARK = 0xFF121712;
    private static final int TEXT_LIGHT = 0xFF1C241B;
    private static final int TEXT_DARK = 0xFFE8EFE6;
    private WebView web;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout root = new FrameLayout(this);
        boolean dark = false;
        try {
            dark = (getResources().getConfiguration().uiMode & 0x30) == 0x20;
        } catch (Throwable ignored) { }
        try {
            root.setBackgroundColor(dark ? BG_DARK : BG_LIGHT);
        } catch (Throwable ignored) { }

        WebView wv = null;
        try {
            wv = new WebView(this);
        } catch (Throwable ignored) {
            wv = null;
        }

        if (wv != null) {
            web = wv;
            try {
                root.addView(wv, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));
            } catch (Throwable ignored) {
                web = null;
                wv = null;
            }
        }

        if (wv == null) {
            addFallback(root, dark);
        }

        setContentView(root);

        // API 30+ 전용 시스템 바/인셋 처리는 setContentView 이후에 전담 헬퍼로 실행하고,
        // 어떤 단말에서도 인셋 설정 때문에 앱이 종료되지 않도록 Throwable까지 막는다.
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                SystemBarsApi30.apply(this, root, dark);
            } catch (Throwable ignored) { }
        }
        try {
            root.requestApplyInsets();
        } catch (Throwable ignored) { }

        if (wv == null) return;

        boolean webReady = false;
        try {
            WebView.setWebContentsDebuggingEnabled(false);
            WebSettings settings = wv.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            settings.setJavaScriptCanOpenWindowsAutomatically(false);
            wv.setWebViewClient(new GeckoClient());
            wv.loadUrl(START);
            webReady = true;
        } catch (Throwable ignored) {
            webReady = false;
        }

        if (!webReady) {
            try {
                root.removeView(wv);
            } catch (Throwable ignored) { }
            try {
                wv.destroy();
            } catch (Throwable ignored) { }
            web = null;
            addFallback(root, dark);
        }
    }

    private void addFallback(FrameLayout root, boolean dark) {
        try {
            root.addView(buildFallbackView(dark), new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
        } catch (Throwable ignored) { }
    }

    private TextView buildFallbackView(boolean dark) {
        TextView tv = new TextView(this);
        tv.setText("앱 화면을 불러오지 못했어요.\n\nPlay 스토어에서 'Android System WebView'를 업데이트한 뒤 다시 열어 주세요.");
        tv.setTextSize(16f);
        tv.setTextColor(dark ? TEXT_DARK : TEXT_LIGHT);
        tv.setGravity(Gravity.CENTER);
        float density = 1f;
        try {
            density = getResources().getDisplayMetrics().density;
        } catch (Throwable ignored) { }
        int pad = Math.round(24f * density);
        tv.setPadding(pad, pad, pad, pad);
        tv.setLineSpacing(0f, 1.3f);
        return tv;
    }

    private final class GeckoClient extends WebViewClient {
        @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            try {
                Uri url = request == null ? null : request.getUrl();
                return url == null || !START.equals(url.toString());
            } catch (Throwable ignored) {
                return true;
            }
        }

        @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return url == null || !START.equals(url);
        }

        @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri uri = null;
            try {
                uri = request == null ? null : request.getUrl();
            } catch (Throwable ignored) { }
            return localResponse(uri);
        }

        @Override public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
            Uri uri = null;
            try {
                if (url != null) uri = Uri.parse(url);
            } catch (Throwable ignored) { }
            return localResponse(uri);
        }
    }

    private WebResourceResponse localResponse(Uri uri) {
        try {
            if (uri != null) {
                String scheme = uri.getScheme();
                String host = uri.getHost();
                String path = uri.getPath();
                if ("https".equals(scheme)
                        && host != null && HOST.equalsIgnoreCase(host)
                        && "/assets/index.html".equals(path)) {
                    InputStream in = null;
                    try {
                        in = getAssets().open("index.html");
                    } catch (IOException ignored) {
                        in = null;
                    }
                    if (in != null) {
                        Map<String, String> headers = new HashMap<>();
                        headers.put("Content-Type", "text/html; charset=utf-8");
                        headers.put("Cache-Control", "no-store");
                        return new WebResourceResponse("text/html", "UTF-8", 200, "OK", headers, in);
                    }
                }
            }
        } catch (Throwable ignored) { }
        return blockedResponse();
    }

    private static WebResourceResponse blockedResponse() {
        try {
            Map<String, String> headers = new HashMap<>();
            return new WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", headers,
                    new ByteArrayInputStream(new byte[0]));
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override protected void onDestroy() {
        WebView current = web;
        web = null;
        if (current != null) {
            try {
                if (current.getParent() instanceof ViewGroup) {
                    ((ViewGroup) current.getParent()).removeView(current);
                }
            } catch (Throwable ignored) { }
            try {
                current.destroy();
            } catch (Throwable ignored) { }
        }
        try {
            super.onDestroy();
        } catch (Throwable ignored) { }
    }
}
