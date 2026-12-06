package kr.planbook.app

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

// 위젯 동기화 버튼: 화면 없이 바로 받아 와서 위젯을 다시 그리고 닫힘
class SyncActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ctx = applicationContext
        if (Store.uid(ctx) == null) {
            Toast.makeText(ctx, "플랜북 앱에서 로그인해 주세요", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        Toast.makeText(ctx, "동기화하는 중", Toast.LENGTH_SHORT).show()
        Thread {
            val ok = try { Fetch.fetchAll(ctx) } catch (e: Exception) { false }
            try { Widgets.renderAll(ctx) } catch (e: Exception) { }
            runOnUiThread {
                Toast.makeText(ctx, if (ok) "동기화했어요" else "동기화하지 못했어요. 인터넷 연결을 확인해 주세요", Toast.LENGTH_SHORT).show()
            }
        }.start()
        finish()
        overridePendingTransition(0, 0)
    }
}
