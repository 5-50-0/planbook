package kr.planbook.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import java.time.LocalDate

// 위젯 길게 누르기 > 설정: 투명도 조절 (미리보기 바로 반영, 적용 누르면 위젯에 반영)
class WidgetConfigActivity : Activity() {
    private var id = AppWidgetManager.INVALID_APPWIDGET_ID
    private var op = 0
    private var dark = false
    private var isMonth = true
    private lateinit var img: ImageView
    private lateinit var pct: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        id = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }
        val mgr = AppWidgetManager.getInstance(this)
        isMonth = mgr.getAppWidgetInfo(id)?.provider?.className?.endsWith("MonthWidget") != false
        val m = Model(Store.loadData(this))
        op = (Store.widgetAlpha(this, id) ?: m.widgetAlpha).coerceIn(0, 90)
        dark = Store.widgetDark(this, id) ?: m.widgetDark
        val d = resources.displayMetrics.density
        val pc = m.pointColor
        fun px(v: Int) = (v * d).toInt()

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(px(18), px(16), px(18), px(14)); setBackgroundColor(Color.WHITE) }
        root.addView(TextView(this).apply { text = if (isMonth) "달력 위젯" else "오늘 위젯"; textSize = 16f; setTextColor(Color.parseColor("#222222")); setPadding(0, 0, 0, px(10)) })
        val pv = LinearLayout(this).apply { setPadding(px(10), px(10), px(10), px(10)); background = GradientDrawable().apply { setColor(Color.parseColor("#9AA3A0")); cornerRadius = 10 * d } }
        img = ImageView(this).apply { adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER }
        pv.addView(img, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(pv)
        // 테마: 기본 / 다크
        val trow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, px(14), 0, 0) }
        trow.addView(TextView(this).apply { text = "테마"; textSize = 14f; setTextColor(Color.parseColor("#222222")); minWidth = px(52) })
        val seg = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(px(3), px(3), px(3), px(3)); background = GradientDrawable().apply { setColor(Color.parseColor("#F2F4F3")); cornerRadius = 999f } }
        val tLight = TextView(this); val tDark = TextView(this)
        fun paintSeg() {
            listOf(tLight to !dark, tDark to dark).forEach { (tv, on) ->
                tv.setTextColor(if (on) Model.textOn(pc) else Color.parseColor("#666666"))
                tv.background = if (on) GradientDrawable().apply { setColor(pc); cornerRadius = 999f } else null
            }
        }
        listOf(tLight to "기본", tDark to "다크").forEach { (tv, t) ->
            tv.text = t; tv.textSize = 13f; tv.gravity = Gravity.CENTER; tv.setPadding(0, px(7), 0, px(7))
            seg.addView(tv, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        tLight.setOnClickListener { dark = false; paintSeg(); draw() }
        tDark.setOnClickListener { dark = true; paintSeg(); draw() }
        paintSeg()
        trow.addView(seg, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(trow)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, px(14), 0, px(4)) }
        row.addView(TextView(this).apply { text = "투명도"; textSize = 14f; setTextColor(Color.parseColor("#222222")); minWidth = px(52) })
        val sb = SeekBar(this).apply { max = 9; progress = op / 10 }
        row.addView(sb, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        pct = TextView(this).apply { textSize = 14f; setTextColor(Color.parseColor("#222222")); gravity = Gravity.END; minWidth = px(40) }
        row.addView(pct)
        root.addView(row)
        val bt = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, px(10), 0, 0) }
        fun btn(t: String, bg: Int, fg: Int) = Button(this).apply {
            text = t; textSize = 14f; setTextColor(fg); isAllCaps = false; stateListAnimator = null
            background = GradientDrawable().apply { setColor(bg); cornerRadius = 10 * d }
        }
        val cancel = btn("취소", Color.parseColor("#F2F4F3"), Color.parseColor("#222222"))
        val ok = btn("적용", pc, Model.textOn(pc))
        bt.addView(cancel, LinearLayout.LayoutParams(0, px(44), 1f).apply { marginEnd = px(8) })
        bt.addView(ok, LinearLayout.LayoutParams(0, px(44), 1f))
        root.addView(bt)
        setContentView(root)
        window?.setLayout((resources.displayMetrics.widthPixels * 0.9f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)

        sb.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, v: Int, fromUser: Boolean) { op = v * 10; draw() }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        cancel.setOnClickListener { finish() }
        ok.setOnClickListener {
            Store.setWidgetAlpha(this, id, op)
            Store.setWidgetDark(this, id, dark)
            if (isMonth) Widgets.updateMonth(this, mgr, id) else Widgets.updateToday(this, mgr, id)
            setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
            finish()
        }
        draw()
    }

    private fun draw() {
        pct.text = "$op%"
        val m = Model(Store.loadData(this))
        Render.theme(m, op, dark)
        val d = 2f
        val w = (resources.displayMetrics.widthPixels * 0.9f / resources.displayMetrics.density * d).toInt().coerceAtMost(900)
        val bmp = if (!m.hasData) Render.message(w, w / 2, d, "불러오는 중")
            else if (isMonth) Render.month(m, w, (w * 0.9f).toInt(), d, LocalDate.now())
            else Render.today(m, w, w / 2, d, LocalDate.now())
        img.setImageBitmap(bmp)
    }
}
