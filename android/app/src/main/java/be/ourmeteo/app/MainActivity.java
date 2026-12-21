package be.ourmeteo.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.view.Window;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

public class MainActivity extends Activity {
    static final String URL = "https://skycrow2-cloud.github.io/our-meteo/";
    private static final int REQ_LOC = 1;

    private WebView web;
    private String pendingOrigin;
    private GeolocationPermissions.Callback pendingCallback;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        w.setStatusBarColor(Color.parseColor("#0e1217"));
        w.setNavigationBarColor(Color.parseColor("#0e1217"));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0e1217"));
        // Android 15 dessine sous les barres système et les découpes (caméras de l'écran externe du Razr) :
        // on décale le contenu pour que l'en-tête (localiser, engrenage) reste visible.
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0e1217"));
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        root.setOnApplyWindowInsetsListener((v, in) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets i = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                v.setPadding(i.left, i.top, i.right, i.bottom);
            } else {
                v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(),
                        in.getSystemWindowInsetRight(), in.getSystemWindowInsetBottom());
            }
            return in;
        });
        setContentView(root);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setGeolocationEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (u.toString().startsWith(URL)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) {}
                return true;
            }

            @Override
            public void onPageFinished(WebView v, String url) { syncPlace(); }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                if (hasLocation()) { cb.invoke(origin, true, false); return; }
                pendingOrigin = origin;
                pendingCallback = cb;
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOC);
            }
        });

        String link = linkUrl(getIntent());
        if (link != null) web.loadUrl(link);
        else if (state != null) web.restoreState(state);
        else web.loadUrl(URL);
    }

    /** Lien ourmeteo://open?lat=…&lon=…&n=… (alerte ntfy) → URL du site avec les mêmes paramètres. */
    private static String linkUrl(Intent i) {
        if (i == null || !Intent.ACTION_VIEW.equals(i.getAction()) || i.getData() == null) return null;
        Uri u = i.getData();
        if (!"ourmeteo".equals(u.getScheme())) return null;
        String q = u.getEncodedQuery();
        return q == null ? URL : URL + "?" + q;
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        String link = linkUrl(i);
        if (link != null && web != null) web.loadUrl(link);
    }

    private boolean hasLocation() {
        return checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        if (code == REQ_LOC && pendingCallback != null) {
            pendingCallback.invoke(pendingOrigin, hasLocation(), false);
            pendingCallback = null;
        }
    }

    /** Lit le lieu choisi dans l'app (localStorage "place") et le transmet au widget. */
    private void syncPlace() {
        if (web == null) return;
        web.evaluateJavascript("localStorage.getItem('place')", value -> {
            try {
                if (value == null || value.equals("null")) return;
                // evaluateJavascript renvoie une chaîne JSON encodée : on la décode deux fois.
                String raw = new org.json.JSONArray("[" + value + "]").getString(0);
                JSONObject p = new JSONObject(raw);
                if (!p.has("lat") || !p.has("lon")) return;
                String name = p.optString("name", "");
                if (name.equals("Position")) name = p.optString("label", "Ma position");
                if (WidgetData.savePlace(this, p.getDouble("lat"), p.getDouble("lon"), name))
                    WeatherWidget.refreshAll(this);
            } catch (Exception ignored) {}
        });
    }

    @Override
    protected void onPause() {
        syncPlace();
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
