package com.president.algeria2026

import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.WindowManager
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import android.content.ContentValues
import android.content.Context

class GameDatabase(context: Context) : SQLiteOpenHelper(context, "president_algeria_2026.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE game_state (id INTEGER PRIMARY KEY CHECK(id=1), payload TEXT NOT NULL, updated_at INTEGER NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { }
    fun save(payload: String) {
        val values = ContentValues().apply {
            put("id", 1)
            put("payload", payload)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("game_state", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }
    fun load(): String {
        readableDatabase.rawQuery("SELECT payload FROM game_state WHERE id=1", null).use { c ->
            return if (c.moveToFirst()) c.getString(0) else ""
        }
    }
}

class StorageBridge(private val db: GameDatabase) {
    @JavascriptInterface fun save(payload: String) { db.save(payload) }
    @JavascriptInterface fun load(): String { return db.load() }
}

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var database: GameDatabase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        database = GameDatabase(this)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.allowContentAccess = false
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(StorageBridge(database), "AndroidStorage")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }
    override fun onPause() {
        if (::web.isInitialized) web.evaluateJavascript("if(typeof save==='function')save();", null)
        super.onPause()
    }
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
