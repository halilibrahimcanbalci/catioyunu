package com.baerbyte.catisercesi;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.charset.Charset;
import org.json.JSONObject;

/** Oyunu uygulama içindeki dosyadan açar. İnternet izni istemez. */
public final class MainActivity extends Activity {
    private static final String OYUN = "file:///android_asset/index.html";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final int KAYDET = 1, AC = 2, SINIR = 2 * 1024 * 1024;
    private WebView web;
    private String bekleyen;

    @Override protected void onCreate(Bundle durum) {
        super.onCreate(durum);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(29, 24, 48));
        web.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        WebSettings a = web.getSettings();
        a.setJavaScriptEnabled(true);
        a.setDomStorageEnabled(true);
        a.setMediaPlaybackRequiresUserGesture(false);
        a.setTextZoom(100);
        a.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            // Oyun sayfası dışındaki hiçbir adres uygulamanın içinde açılmaz.
            @SuppressWarnings("deprecation")
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { return !OYUN.equals(url); }
        });
        web.addJavascriptInterface(new Kopru(), "Cihaz");
        final FrameLayout kok = new FrameLayout(this);
        kok.setBackgroundColor(Color.rgb(29, 24, 48));
        kok.addView(web, new FrameLayout.LayoutParams(-1, -1));
        // Android 15+ kenardan kenara çizer: çentik, çubuklar ve klavye için boşluk bırak.
        kok.setOnApplyWindowInsetsListener((v, i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(), i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
            return i.consumeSystemWindowInsets();
        });
        setContentView(kok);
        if (Build.VERSION.SDK_INT >= 33) geriHareketi();
        web.loadUrl(OYUN);
    }

    /** Android 13+ geri hareketi. Android 16 hedefinde onBackPressed artık çağrılmaz. */
    private void geriHareketi() {
        try {
            Class<?> tur = Class.forName("android.window.OnBackInvokedCallback");
            InvocationHandler h = (vekil, m, arg) -> {
                switch (m.getName()) {
                    case "onBackInvoked": geri(); return null;
                    case "hashCode": return System.identityHashCode(vekil);
                    case "equals": return vekil == arg[0];
                    case "toString": return "OyunGeri";
                    default: return null;
                }
            };
            Object geriCagri = Proxy.newProxyInstance(tur.getClassLoader(), new Class<?>[]{tur}, h);
            Object dagitici = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(this);
            Class.forName("android.window.OnBackInvokedDispatcher")
                .getMethod("registerOnBackInvokedCallback", int.class, tur).invoke(dagitici, 0, geriCagri);
        } catch (ReflectiveOperationException e) {
            android.util.Log.w("CatiSercesi", "Geri hareketi bağlanamadı", e);
        }
    }

    @Override public void onBackPressed() { geri(); }

    private void geri() {
        web.evaluateJavascript("window.oyunGeri?oyunGeri():false", s -> { if (!"true".equals(s)) moveTaskToBack(true); });
    }

    @Override protected void onPause() {
        web.evaluateJavascript("window.oyunDur&&oyunDur()", null);
        web.onPause();
        super.onPause();
    }

    @Override protected void onResume() { super.onResume(); web.onResume(); }

    @Override protected void onDestroy() {
        ((FrameLayout) web.getParent()).removeView(web);
        web.destroy();
        super.onDestroy();
    }

    private void bildir(String mesaj) { web.evaluateJavascript("window.oyunBilgi&&oyunBilgi(" + JSONObject.quote(mesaj) + ")", null); }

    private void dosyaIste(Intent i, int kod) {
        i.addCategory(Intent.CATEGORY_OPENABLE);
        try { startActivityForResult(i, kod); }
        catch (ActivityNotFoundException e) { bildir("Bu telefonda dosya seçici bulunamadı. Yedek kodunu kullan."); }
    }

    @Override protected void onActivityResult(int kod, int sonuc, Intent veri) {
        super.onActivityResult(kod, sonuc, veri);
        Uri u = sonuc == RESULT_OK && veri != null ? veri.getData() : null;
        if (u == null) return;
        try {
            if (kod == KAYDET) {
                if (bekleyen == null) { bildir("Kaydetme yarıda kaldı, tekrar dene."); return; }
                try (OutputStream o = getContentResolver().openOutputStream(u)) { o.write(bekleyen.getBytes(UTF8)); }
                bekleyen = null;
                bildir("Yedek dosyası kaydedildi.");
            } else if (kod == AC) {
                ByteArrayOutputStream b = new ByteArrayOutputStream();
                try (InputStream g = getContentResolver().openInputStream(u)) {
                    byte[] t = new byte[8192];
                    for (int n; (n = g.read(t)) > 0; ) {
                        b.write(t, 0, n);
                        if (b.size() > SINIR) { bildir("Dosya çok büyük, bu bir yedek değil."); return; }
                    }
                }
                web.evaluateJavascript("oyunDosya(" + JSONObject.quote(new String(b.toByteArray(), UTF8)) + ")", null);
            }
        } catch (Exception e) { bildir("Dosya işlemi başarısız oldu, tekrar dene."); }
    }

    /** Oyunun telefona erişebildiği tek yer. */
    private final class Kopru {
        private SharedPreferences kayit() { return getSharedPreferences("kayit", Context.MODE_PRIVATE); }
        @JavascriptInterface public String oku() { return kayit().getString("oyun", "null"); }
        @JavascriptInterface public void yaz(String j) { kayit().edit().putString("oyun", j).apply(); }
        @JavascriptInterface public void kopyala(final String s) {
            runOnUiThread(() -> ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Çatı Serçesi yedeği", s)));
        }
        @JavascriptInterface public void dosyaKaydet(final String s) {
            runOnUiThread(() -> { bekleyen = s; dosyaIste(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/plain").putExtra(Intent.EXTRA_TITLE, "cati-sercesi-yedek.txt"), KAYDET); });
        }
        @JavascriptInterface public void dosyaAc() {
            runOnUiThread(() -> dosyaIste(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*"), AC));
        }
    }
}
