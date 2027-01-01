package com.jflash.browser;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.widget.*;
import android.view.View;

public class MainActivity extends Activity {
    WebView webView;
    EditText urlBar;
    boolean blockShorts = true;
    boolean dataSaver = true;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        urlBar = new EditText(this);
        urlBar.setHint("Cari / ketik URL...");
        Button goBtn = new Button(this);
        goBtn.setText("GO JFLASH");

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadsImagesAutomatically(!dataSaver);

        webView.setWebViewClient(new WebViewClient(){
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req){
                String url = req.getUrl().toString();
                if(url.contains("doubleclick.net") || url.contains("googlesyndication") || url.contains("googleadservices") || url.contains("ads.youtube")){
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
            @Override
            public void onPageFinished(WebView v, String url){
                v.evaluateJavascript("document.querySelectorAll('a[title=\"Shorts\"]').forEach(e=>e.remove());", null);
            }
        });

        goBtn.setOnClickListener(v -> {
            String u = urlBar.getText().toString();
            if(!u.startsWith("http")) u = "https://www.google.com/search?q=" + u;
            webView.loadUrl(u);
        });

        layout.addView(urlBar);
        layout.addView(goBtn);
        layout.addView(webView);
        setContentView(layout);
        webView.loadUrl("https://www.google.com");
    }
    @Override
    public void onBackPressed(){
        if(webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
