package id.driverfinance;
import android.app.Activity;import android.os.Bundle;import android.webkit.*;import android.content.*;import android.net.Uri;import java.io.*;
public class MainActivity extends Activity {
 WebView web; String pending;
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);setContentView(web);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.setWebChromeClient(new WebChromeClient());web.addJavascriptInterface(new Bridge(),"LocalApp");web.loadUrl("file:///android_asset/index.html");}
 class Bridge {
 @JavascriptInterface public String read(){return getSharedPreferences("ledger",0).getString("data","");}
 @JavascriptInterface public boolean save(String data){return getSharedPreferences("ledger",0).edit().putString("data",data).commit();}
 @JavascriptInterface public void backup(String data){runOnUiThread(()->{pending=data;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"driver-finance.json");startActivityForResult(i,1);});}
 @JavascriptInterface public void restore(){runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,2);});}
 }
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(c!=RESULT_OK||d==null)return;try{if(r==1){try(OutputStream o=getContentResolver().openOutputStream(d.getData())){o.write(pending.getBytes("UTF-8"));}}else if(r==2){try(InputStream in=getContentResolver().openInputStream(d.getData());ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);if(out.size()>5000000)throw new IOException("File terlalu besar");}web.evaluateJavascript("restoreData("+org.json.JSONObject.quote(out.toString("UTF-8"))+")",null);}}}catch(Exception e){web.evaluateJavascript("alert('Gagal membaca atau menyimpan backup')",null);}}
}
