// Copyright (c) 2026 Adya Satapathy. All rights reserved.
package com.adyasatapathy.bloomwise;
import android.app.Activity;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import org.json.*;
public class MainActivity extends Activity {
  private WebView w;
  private SQLiteDatabase db;
  static class Db extends SQLiteOpenHelper {
    Db(Context c) { super(c, "bloomwise.db", null, 1); }
    @Override public void onConfigure(SQLiteDatabase d) { d.setForeignKeyConstraintsEnabled(true); }
    @Override public void onCreate(SQLiteDatabase d) {
      d.execSQL("CREATE TABLE User(user_id INTEGER PRIMARY KEY AUTOINCREMENT, first_name TEXT NOT NULL, last_name TEXT NOT NULL, dob TEXT NOT NULL, gender TEXT NOT NULL, email TEXT NOT NULL UNIQUE, phone TEXT NOT NULL, occupation TEXT NOT NULL)");
      String ref = "(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL REFERENCES User(user_id) ON DELETE CASCADE, subject TEXT NOT NULL, ";
      d.execSQL("CREATE TABLE Notes" + ref + "content TEXT)");
      d.execSQL("CREATE TABLE Guide" + ref + "content TEXT)");
      d.execSQL("CREATE TABLE Cards" + ref + "question TEXT, answer TEXT)");
      d.execSQL("CREATE TABLE Quiz" + ref + "question TEXT, answer TEXT, wrong1 TEXT, wrong2 TEXT)");
    }
    @Override public void onUpgrade(SQLiteDatabase d, int a, int b) {}
  }
  class Bridge {
    private String[] args(String json) throws JSONException {
      JSONArray a = new JSONArray(json);
      String[] s = new String[a.length()];
      for (int i = 0; i < s.length; i++) s[i] = a.getString(i);
      return s;
    }
    @JavascriptInterface public boolean exec(String sql, String json) {
      try { db.execSQL(sql, args(json)); return true; } catch (Exception e) { return false; }
    }
    @JavascriptInterface public String query(String sql, String json) {
      JSONArray out = new JSONArray();
      try (Cursor c = db.rawQuery(sql, args(json))) {
        while (c.moveToNext()) {
          JSONObject o = new JSONObject();
          for (int i = 0; i < c.getColumnCount(); i++) o.put(c.getColumnName(i), c.getString(i));
          out.put(o);
        }
      } catch (Exception e) { return "[]"; }
      return out.toString();
    }
    @JavascriptInterface public void translate(String text, String lang) {
      Uri u = Uri.parse("https://translate.google.com/?sl=auto&op=translate&tl=" + Uri.encode(lang) + "&text=" + Uri.encode(text));
      try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (ActivityNotFoundException e) {}
    }
  }
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    db = new Db(this).getWritableDatabase();
    w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.setWebChromeClient(new WebChromeClient());
    w.addJavascriptInterface(new Bridge(), "DB");
    android.widget.FrameLayout f = new android.widget.FrameLayout(this);
    f.setFitsSystemWindows(true);
    f.addView(w);
    setContentView(f);
    w.loadUrl("file:///android_asset/index.html");
  }
  @Override public void onBackPressed() {
    w.evaluateJavascript("back()", new ValueCallback<String>() { public void onReceiveValue(String r) { if (!"true".equals(r)) finish(); } });
  }
}
