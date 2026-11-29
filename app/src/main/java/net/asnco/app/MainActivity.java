package net.asnco.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.view.View;
import android.widget.*;
import android.webkit.*;

public class MainActivity extends Activity {
    private static final String HOME="https://www.asnco.net/";
    private WebView web;
    private static final String SHOP=HOME+"?post_type=product";
    private static final String ACCOUNT=HOME+"my-account/";
    private static final String ORDERS=HOME+"my-account/orders/";
    private static final String CART=HOME+"cart/";
    private static final String CONTACT=HOME+"تماس-با-ما/";
    private void nav(LinearLayout bar,String title,Runnable action){
        Button b=new Button(this,null,android.R.attr.borderlessButtonStyle); b.setText(title); b.setTextSize(12); b.setTextColor(Color.WHITE); b.setAllCaps(false); b.setPadding(0,0,0,0); bar.addView(b,new LinearLayout.LayoutParams(0,dp(54),1)); b.setOnClickListener(v->action.run());
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void more(){String[] labels={"حساب کاربری","پیگیری سفارش‌ها","تماس با فروش","جستجوی محصولات","اشتراک‌گذاری سایت","بارگذاری مجدد"}; new android.app.AlertDialog.Builder(this).setTitle("خدمات ASN").setItems(labels,(d,i)->{switch(i){case 0:load(ACCOUNT);break;case 1:load(ORDERS);break;case 2:load(CONTACT);break;case 3:search();break;case 4: Intent a=new Intent(Intent.ACTION_SEND);a.setType("text/plain");a.putExtra(Intent.EXTRA_TEXT,HOME);startActivity(Intent.createChooser(a,"اشتراک‌گذاری"));break;case 5:load(web.getUrl()==null?HOME:web.getUrl());break;}}).show();}
    private void search(){EditText q=new EditText(this);q.setSingleLine(true);q.setHint("نام محصول");new android.app.AlertDialog.Builder(this).setTitle("جستجوی محصولات").setView(q).setPositiveButton("جستجو",(d,w)->load(HOME+"?post_type=product&s="+Uri.encode(q.getText().toString()))).setNegativeButton("انصراف",null).show();}

    private ProgressBar progress;
    private LinearLayout error;
    private ValueCallback<Uri[]> upload;
    private String retry=HOME;
    private boolean failed=false;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.WHITE);
        root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
        LinearLayout bar=new LinearLayout(this); bar.setGravity(android.view.Gravity.CENTER_VERTICAL); bar.setBackgroundColor(Color.rgb(18,75,66));
        Button home=new Button(this); home.setText("خانه"); home.setOnClickListener(v->load(HOME)); bar.addView(home);
        TextView title=new TextView(this); title.setText("ASN | آیدا صنعت نویان"); title.setTextColor(Color.WHITE); title.setGravity(17); title.setTextSize(16); bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        Button refresh=new Button(this); refresh.setText("↻"); refresh.setContentDescription("بارگذاری مجدد"); refresh.setOnClickListener(v->load(failed?retry:(web.getUrl()==null?HOME:web.getUrl()))); bar.addView(refresh); root.addView(bar);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); root.addView(progress,new LinearLayout.LayoutParams(-1,6));
        web=new WebView(this); root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        error=new LinearLayout(this); error.setOrientation(1); error.setGravity(17); error.setPadding(24,24,24,24); TextView msg=new TextView(this); msg.setText("اتصال به سایت برقرار نشد. اینترنت را بررسی کنید."); error.addView(msg); Button again=new Button(this); again.setText("تلاش مجدد"); again.setOnClickListener(v->load(retry)); error.addView(again); root.addView(error,new LinearLayout.LayoutParams(-1,0,1)); error.setVisibility(View.GONE);
        LinearLayout bottom=new LinearLayout(this);bottom.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);bottom.setBackgroundColor(Color.rgb(18,75,66));
        nav(bottom,"خانه",()->load(HOME));nav(bottom,"فروشگاه",()->load(SHOP));nav(bottom,"جستجو",()->search());nav(bottom,"سبد خرید",()->load(CART));nav(bottom,"بیشتر",()->more());root.addView(bottom);
        setContentView(root);
        WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW); s.setSupportZoom(true); s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false);
        CookieManager.getInstance().setAcceptCookie(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl(); String host=u.getHost(); if(!r.isForMainFrame())return false; if("https".equals(u.getScheme())&&("asnco.net".equalsIgnoreCase(host)||"www.asnco.net".equalsIgnoreCase(host)))return false; if(r.isForMainFrame())external(u); return true;}
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())showError(r.getUrl().toString());}
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse e){if(r.isForMainFrame()&&e.getStatusCode()>=400)showError(r.getUrl().toString());}
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView v,int n){progress.setProgress(n);progress.setVisibility(n==100||failed?View.GONE:View.VISIBLE);}
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(upload!=null)upload.onReceiveValue(null);upload=cb;try{startActivityForResult(p.createIntent(),10);}catch(Exception e){upload.onReceiveValue(null);upload=null;}return true;}
        });
        web.setDownloadListener((url,ua,disposition,mime,length)->external(Uri.parse(url)));
        if(state==null||web.restoreState(state)==null){
            web.setAlpha(0f);web.animate().alpha(1f).setDuration(350).start();load(HOME);
        }
    }
    private void load(String url){failed=false;retry=url;error.setVisibility(View.GONE);web.setVisibility(View.VISIBLE);web.loadUrl(url);}
    private void showError(String url){failed=true;retry=url;web.setVisibility(View.GONE);progress.setVisibility(View.GONE);error.setVisibility(View.VISIBLE);}
    private void external(Uri u){String s=u.getScheme();if(!("https".equals(s)||"http".equals(s)||"tel".equals(s)||"mailto".equals(s)||"sms".equals(s)||"whatsapp".equals(s)))return;try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(this,"برنامه مناسب یافت نشد",Toast.LENGTH_SHORT).show();}}
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==10&&upload!=null){upload.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));upload=null;}}
    @Override protected void onSaveInstanceState(Bundle b){web.saveState(b);super.onSaveInstanceState(b);}
    @Override public void onBackPressed(){if(web.canGoBack()){failed=false;error.setVisibility(View.GONE);web.setVisibility(View.VISIBLE);web.goBack();}else super.onBackPressed();}
    @Override protected void onDestroy(){if(upload!=null)upload.onReceiveValue(null);web.destroy();super.onDestroy();}
}
