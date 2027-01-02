package com.jflash.browser;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.widget.*;
import android.graphics.Color;
import android.view.Gravity;
import android.os.Handler;
import android.os.Looper;
import android.content.*;
import android.app.DownloadManager;
import android.net.Uri;
import android.os.Environment;
import android.app.AlertDialog;
import android.text.TextUtils;
import java.util.*;

public class MainActivity extends Activity {
    WebView webView;
    EditText urlBar;
    Handler handler = new Handler(Looper.getMainLooper());
    Runnable injectLoop;
    SharedPreferences prefs;
    boolean dataSaver = false;

    String HOME_HTML = "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'><style>body{background:#121212;color:white;font-family:sans-serif;text-align:center;padding-top:60px}h1{font-size:50px;margin:0}h1 span{color:#FF6D00}p{color:#aaa}input{width:80%;padding:15px;border-radius:25px;border:none;background:#2D2D2D;color:white;font-size:16px;text-align:center}button{margin-top:15px;padding:12px 30px;border-radius:25px;border:none;background:#FF6D00;color:white;font-size:16px;font-weight:bold}.grid{margin-top:30px;display:flex;justify-content:center;gap:15px}a{color:white;text-decoration:none;background:#1F1F1F;padding:15px;border-radius:15px;width:70px}.credit{margin-top:50px;padding-top:20px;border-top:1px solid #333}.credit img{width:70px;height:70px;border-radius:50%;object-fit:cover;background:#333;border:2px solid #FF6D00}.credit b{font-size:14px}.credit i{font-size:12px;color:#888;display:block;margin-top:4px;padding:0 30px}</style></head><body><h1>⚡<span>JFlash</span></h1><p>Browser Super Ringan</p><br><input id='q' placeholder='Cari apa hari ini?'><br><button onclick=\"location.href='https://www.google.com/search?q='+document.getElementById('q').value\">CARI</button><div class='grid'><a href='https://youtube.com'>▶<br>YouTube</a><a href='https://google.com'>G<br>Google</a><a href='https://wikipedia.org'>W<br>Wiki</a></div><div class='credit'><img src='file:///android_asset/owner.jpg'><br><b>JFlash by juryahmad</b><i>\"Browser ringan yg dibuat hanya untuk iseng saja, semoga bermanfaat\"</i></div></body></html>";

    String BLOCK_JS = "(function(){"
        + "var skip=document.querySelector('.ytp-ad-skip-button'); if(skip) skip.click();"
        + "var skip2=document.querySelector('.ytp-skip-ad-button'); if(skip2) skip2.click();"
        + "var video=document.querySelector('video'); var ad=document.querySelector('.ad-showing'); if(video && ad){ video.muted=true; video.playbackRate=16; video.currentTime=video.duration; }"
        + "})();";

    void loadHome(){ webView.loadDataWithBaseURL("file:///android_asset/", HOME_HTML, "text/html", "UTF-8", null); urlBar.setText(""); }

    void startInjectLoop(){
        if(injectLoop != null) handler.removeCallbacks(injectLoop);
        injectLoop = new Runnable(){
            @Override public void run(){
                if(webView != null){
                    webView.evaluateJavascript(BLOCK_JS, null);
                    handler.postDelayed(this, 2000);
                }
            }
        };
        handler.post(injectLoop);
    }

    void saveToList(String key, String value){
        Set<String> set = new LinkedHashSet<>(prefs.getStringSet(key, new LinkedHashSet<>()));
        set.add(value);
        prefs.edit().putStringSet(key, set).apply();
    }

    void showList(String title, String key){
        Set<String> set = prefs.getStringSet(key, new LinkedHashSet<>());
        ArrayList<String> list = new ArrayList<>(set);
        if(list.isEmpty()){
            Toast.makeText(this, title + " masih kosong", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] arr = list.toArray(new String[0]);
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(arr, (d, i) -> webView.loadUrl(arr[i]))
            .setPositiveButton("Hapus Semua", (d, i) -> prefs.edit().remove(key).apply())
            .setNegativeButton("Tutup", null)
            .show();
    }

    Button smallBtn(String text){
        Button b = new Button(this);
        b.setText(text);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(12, 8, 12, 8);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setTextColor(Color.WHITE);
        return b;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("jflash", MODE_PRIVATE);
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setBackgroundColor(Color.parseColor("#121212"));
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(Color.parseColor("#1F1F1F"));
        topBar.setPadding(8, 20, 8, 12);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = new TextView(this);
        logo.setText("⚡");
        logo.setTextSize(20);
        logo.setPadding(4, 0, 4, 0);
        urlBar = new EditText(this);
        urlBar.setHint("Cari atau ketik URL...");
        urlBar.setHintTextColor(Color.GRAY);
        urlBar.setTextColor(Color.WHITE);
        urlBar.setTextSize(13);
        urlBar.setSingleLine(true);
        urlBar.setEllipsize(TextUtils.TruncateAt.START);
        urlBar.setHorizontallyScrolling(true);
        urlBar.setBackgroundColor(Color.parseColor("#2D2D2D"));
        urlBar.setPadding(16, 12, 16, 12);
        LinearLayout.LayoutParams urlParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        urlParams.setMargins(4, 0, 4, 0);
        urlBar.setLayoutParams(urlParams);
        Button goBtn = smallBtn("GO");
        goBtn.setBackgroundColor(Color.parseColor("#FF6D00"));
        goBtn.setPadding(16, 12, 16, 12);
        Button starBtn = smallBtn("⭐");
        starBtn.setTextColor(Color.parseColor("#FFD600"));
        Button menuBtn = smallBtn("⋮");
        topBar.addView(logo);
        topBar.addView(urlBar);
        topBar.addView(goBtn);
        topBar.addView(starBtn);
        topBar.addView(menuBtn);
        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setAllowFileAccess(true);
        s.setUserAgentString("Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.setWebViewClient(new WebViewClient(){
            @Override
            public void onPageFinished(WebView v, String url){
                startInjectLoop();
                if(url != null && !url.startsWith("file:///") && !url.equals("about:blank")){
                    saveToList("history", url);
                    urlBar.setText(url);
                }
            }
        });
        webView.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            try{
                DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
                req.setMimeType(mimetype);
                req.addRequestHeader("User-Agent", userAgent);
                req.setTitle(URLUtil.guessFileName(url, contentDisposition, mimetype));
                req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url, contentDisposition, mimetype));
                ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(req);
                Toast.makeText(this, "Download dimulai...", Toast.LENGTH_SHORT).show();
            }catch(Exception e){ Toast.makeText(this, "Gagal download", Toast.LENGTH_SHORT).show(); }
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
        Button saverBtn = new Button(this);
        saverBtn.setText("⚡ Hemat: OFF");
        saverBtn.setTextColor(Color.GRAY);
        saverBtn.setBackgroundColor(Color.TRANSPARENT);
        backBtn.setOnClickListener(v -> { if(webView.canGoBack()) webView.goBack(); });
        homeBtn.setOnClickListener(v -> loadHome());
        refreshBtn.setOnClickListener(v -> webView.reload());
        saverBtn.setOnClickListener(v -> {
            dataSaver = !dataSaver;
            webView.getSettings().setLoadsImagesAutomatically(!dataSaver);
            webView.getSettings().setBlockNetworkImage(dataSaver);
            if(dataSaver){
                saverBtn.setText("⚡ Hemat: ON");
                saverBtn.setTextColor(Color.parseColor("#00E676"));
                Toast.makeText(this, "Mode Hemat ON - Gambar dimatiin", Toast.LENGTH_SHORT).show();
            } else {
                saverBtn.setText("⚡ Hemat: OFF");
                saverBtn.setTextColor(Color.GRAY);
                Toast.makeText(this, "Mode Hemat OFF", Toast.LENGTH_SHORT).show();
            }
            webView.reload();
        });
        starBtn.setOnClickListener(v -> {
            String url = webView.getUrl();
            if(url == null || url.startsWith("file:///")){ Toast.makeText(this, "Buka web dulu baru bookmark", Toast.LENGTH_SHORT).show(); return; }
            saveToList("bookmark", url);
            Toast.makeText(this, "Disimpan ke Bookmark ⭐", Toast.LENGTH_SHORT).show();
        });
        menuBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Menu JFlash")
                .setItems(new String[]{"🔖 Bookmark", "📜 History", "⚡ Mode Hemat Kuota"}, (d, i) -> {
                    if(i==0) showList("Bookmark", "bookmark");
                    else if(i==1) showList("History", "history");
                    else saverBtn.performClick();
                })
                .show();
        });
        bottomBar.addView(backBtn);
        bottomBar.addView(homeBtn);
        bottomBar.addView(refreshBtn);
        bottomBar.addView(saverBtn);
        goBtn.setOnClickListener(v -> {
            String u = urlBar.getText().toString();
            if(!u.startsWith("http")) u = "https://www.google.com/search?q=" + u;
            webView.loadUrl(u);
        });
        main.addView(topBar);
        main.addView(webView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        main.addView(bottomBar);
        setContentView(main);
        loadHome();
        startInjectLoop();
    }
    @Override
    public void onBackPressed(){
        if(webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
