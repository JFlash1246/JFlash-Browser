package com.jflash.browser;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.widget.*;
import android.view.View;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {
    WebView webView;
    EditText urlBar;
    boolean blockShorts = true;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setBackgroundColor(Color.parseColor("#121212"));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(Color.parseColor("#1F1F1F"));
        topBar.setPadding(16, 24, 16, 16);

        TextView logo = new TextView(this);
        logo.setText("⚡");
        logo.setTextSize(24);

        urlBar = new EditText(this);
        urlBar.setHint("Cari atau ketik URL...");
        urlBar.setHintTextColor(Color.GRAY);
        urlBar.setTextColor(Color.WHITE);
        urlBar.setBackgroundColor(Color.parseColor("#2D2D2D"));
        urlBar.setPadding(24, 18, 24, 18);
        LinearLayout.LayoutParams urlParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        urlParams.setMargins(12, 0, 12, 0);
        urlBar.setLayoutParams(urlParams);

        Button goBtn = new Button(this);
        goBtn.setText("GO");
        goBtn.setTextColor(Color.WHITE);
        goBtn.setBackgroundColor(Color.parseColor("#FF6D00"));

        topBar.addView(logo);
        topBar.addView(urlBar);
        topBar.addView(goBtn);

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setUserAgentString("Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient(){
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req){
                String url = req.getUrl().toString();
                if(url.contains("recaptcha") || url.contains("gstatic") || url.contains("google.com")){
                    return super.shouldInterceptRequest(v, req);
                }
                if(url.contains("doubleclick.net") || url.contains("googlesyndication")){
                    return new WebResourceResponse("text/plain","utf-8",null);
                }
                return super.shouldInterceptRequest(v, req);
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req){
                String url = req.getUrl().toString();
                if(blockShorts && url.contains("/shorts/")){
                    Toast.makeText(MainActivity.this, "Shorts diblokir JFlash!", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            }
        });

        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setBackgroundColor(Color.parseColor("#1F1F1F"));
        bottomBar.setPadding(16, 12, 16, 12);
        bottomBar.setGravity(Gravity.CENTER);

        Button backBtn = new Button(this);
        backBtn.setText("◀");
        backBtn.setTextColor(Color.WHITE);
        backBtn.setBackgroundColor(Color.TRANSPARENT);
        Button homeBtn = new Button(this);
        homeBtn.setText("🏠");
        homeBtn.setBackgroundColor(Color.TRANSPARENT);
        Button refreshBtn = new Button(this);
        refreshBtn.setText("↻");
        refreshBtn.setTextColor(Color.WHITE);
        refreshBtn.setBackgroundColor(Color.TRANSPARENT);
        Button shieldBtn = new Button(this);
        shieldBtn.setText("🛡 ON");
        shieldBtn.setTextColor(Color.parseColor("#00E676"));
        shieldBtn.setBackgroundColor(Color.TRANSPARENT);

        backBtn.setOnClickListener(v -> { if(webView.canGoBack()) webView.goBack(); });
        homeBtn.setOnClickListener(v -> webView.loadUrl("https://duckduckgo.com"));
        refreshBtn.setOnClickListener(v -> webView.reload());
        shieldBtn.setOnClickListener(v -> {
            blockShorts = !blockShorts;
            shieldBtn.setText(blockShorts ? "🛡 ON" : "🛡 OFF");
        });

        bottomBar.addView(backBtn);
        bottomBar.addView(homeBtn);
        bottomBar.addView(refreshBtn);
        bottomBar.addView(shieldBtn);

        goBtn.setOnClickListener(v -> {
            String u = urlBar.getText().toString();
            if(!u.startsWith("http")) u = "https://duckduckgo.com/?q=" + u;
            webView.loadUrl(u);
        });

        main.addView(topBar);
        main.addView(webView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        main.addView(bottomBar);
        setContentView(main);
        webView.loadUrl("https://duckduckgo.com");
    }
    @Override
    public void onBackPressed(){
        if(webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
