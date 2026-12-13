package biz.theangel.quietcreek;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import java.io.*;
public final class MainActivity extends Activity {
 private WebView web; private String pendingText;
 private static final String ORIGIN="https://appassets.androidplatform.net";
 @Override public void onCreate(Bundle saved) {
  super.onCreate(saved); getWindow().setStatusBarColor(0xff000000); getWindow().setNavigationBarColor(0xff000000);
  web=new WebView(this); setContentView(web);
  WebSettings settings=web.getSettings(); settings.setJavaScriptEnabled(true); settings.setDomStorageEnabled(true);
  settings.setAllowFileAccess(false); settings.setAllowContentAccess(false); settings.setMediaPlaybackRequiresUserGesture(true);
  web.addJavascriptInterface(new Downloads(),"AndroidDownloads");
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request){
    Uri uri=request.getUrl(); if(!uri.toString().startsWith(ORIGIN+"/")) return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
    String path=uri.getPath(); if(path.equals("/app/")) path="/app/index.html";
    if(!path.startsWith("/app/")||path.contains("..")) return null;
    String file=path.substring(5); String type=file.endsWith(".html")?"text/html":file.endsWith(".woff2")?"font/woff2":file.endsWith(".png")?"image/png":"application/octet-stream";
    try{return new WebResourceResponse(type,"UTF-8",getAssets().open("app/"+file));}catch(IOException e){return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));}
   }
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
    Uri uri=request.getUrl(); if(uri.toString().startsWith(ORIGIN+"/app/")) return false;
    if("https".equals(uri.getScheme())||"mailto".equals(uri.getScheme())) {try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(Exception ignored){}}
    return true;
   }
  });
  web.loadUrl(ORIGIN+"/app/");
 }
 public final class Downloads {
  @JavascriptInterface public void saveText(final String name,final String text){runOnUiThread(()->{pendingText=text;Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);intent.setType("text/plain");intent.addCategory(Intent.CATEGORY_OPENABLE);intent.putExtra(Intent.EXTRA_TITLE,name);startActivityForResult(intent,1);});}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==1&&result==RESULT_OK&&data!=null&&pendingText!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(pendingText.getBytes("UTF-8"));}catch(IOException e){android.widget.Toast.makeText(this,"Could not save Log. Please try again.",android.widget.Toast.LENGTH_LONG).show();}}pendingText=null;}
 @Override public void onBackPressed(){web.evaluateJavascript("(()=>{const b=document.querySelector('[data-act=back]');if(b&&!b.hidden&&getComputedStyle(b).display!=='none'){b.click();return true;}return false;})()",value->{if(!"true".equals(value))finish();});}
 @Override protected void onPause(){super.onPause();web.onPause();}
 @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
 @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}
