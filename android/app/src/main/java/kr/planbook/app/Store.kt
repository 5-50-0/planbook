package kr.planbook.app

import android.content.Context
import org.json.JSONObject
import java.io.File

// 로그인 정보와 마지막으로 받은 데이터 보관
object Store {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("pb", Context.MODE_PRIVATE)

    fun setAuth(ctx: Context, refreshToken: String, uid: String) {
        prefs(ctx).edit().putString("rt", refreshToken).putString("uid", uid).apply()
    }

    fun clearAuth(ctx: Context) {
        prefs(ctx).edit().clear().apply()
        File(ctx.filesDir, "data.json").delete()
    }

    fun refreshToken(ctx: Context): String? = prefs(ctx).getString("rt", null)
    fun uid(ctx: Context): String? = prefs(ctx).getString("uid", null)
    fun setRefreshToken(ctx: Context, t: String) { prefs(ctx).edit().putString("rt", t).apply() }

    // 위젯별 투명도 (로그아웃해도 남도록 따로 보관). 없으면 null → 앱 설정값
    private fun wprefs(ctx: Context) = ctx.getSharedPreferences("pbw", Context.MODE_PRIVATE)
    fun widgetAlpha(ctx: Context, id: Int): Int? = wprefs(ctx).getInt("a$id", -1).takeIf { it >= 0 }
    fun setWidgetAlpha(ctx: Context, id: Int, v: Int) { wprefs(ctx).edit().putInt("a$id", v).apply() }

    fun widgetDark(ctx: Context, id: Int): Boolean? = if (wprefs(ctx).contains("d$id")) wprefs(ctx).getBoolean("d$id", false) else null
    fun setWidgetDark(ctx: Context, id: Int, v: Boolean) { wprefs(ctx).edit().putBoolean("d$id", v).apply() }

    fun saveData(ctx: Context, data: JSONObject) {
        File(ctx.filesDir, "data.json").writeText(data.toString())
    }

    fun loadData(ctx: Context): JSONObject? {
        val f = File(ctx.filesDir, "data.json")
        if (!f.exists()) return null
        return try { JSONObject(f.readText()) } catch (e: Exception) { null }
    }
}
