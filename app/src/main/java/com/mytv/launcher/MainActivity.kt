package com.mytv.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Collections
import java.util.Date
import java.util.Locale

/**
 * Главный экран. Две страницы друг под другом:
 * 1) дата, часы, закреплённые приложения; 2) раздел «Система» (плитки 2x2).
 */
class MainActivity : Activity() {

    private lateinit var sky: SkyView
    private lateinit var clockView: TextView
    private lateinit var dateView: TextView
    private lateinit var track: LinearLayout
    private lateinit var dockRow: LinearLayout
    private lateinit var store: PinStore
    private val cards = mutableListOf<SystemCard>()
    private val pages = mutableListOf<View>()

    private var pins: List<AppEntry> = emptyList()
    private var page = 0
    private var pageHeight = 0
    private var menu: AlertDialog? = null

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = updateTime()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = PinStore(this)
        pageHeight = resources.displayMetrics.heightPixels

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)
        track = LinearLayout(this)
        track.orientation = LinearLayout.VERTICAL
        root.addView(track, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, pageHeight * 2))

        val first = buildHomePage()
        val second = buildSystemPage()
        pages += first
        pages += second
        track.addView(first, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, pageHeight))
        track.addView(second, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, pageHeight))

        // Если реальная высота окна отличается — подгоняем страницы под неё
        root.addOnLayoutChangeListener { _, _, top, _, bottom, _, _, _, _ ->
            val h = bottom - top
            if (h > 0 && h != pageHeight) {
                pageHeight = h
                for (p in pages) p.layoutParams.height = h
                track.layoutParams.height = h * 2
                track.requestLayout()
                track.translationY = -page * h.toFloat()
            }
        }
        setContentView(root)
    }

    private fun buildHomePage(): View {
        val frame = FrameLayout(this)
        sky = SkyView(this)
        frame.addView(sky, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        val top = LinearLayout(this)
        top.orientation = LinearLayout.VERTICAL
        top.gravity = Gravity.CENTER_HORIZONTAL
        top.setPadding(0, dp(48), 0, 0)

        dateView = TextView(this)
        dateView.textDp(20f)
        dateView.typeface = weight(500)
        dateView.setTextColor(Color.parseColor("#DDD9EA"))
        dateView.gravity = Gravity.CENTER
        top.addView(dateView)

        clockView = TextView(this)
        clockView.textDp(128f)
        clockView.typeface = weight(600)
        clockView.setTextColor(Color.WHITE)
        clockView.letterSpacing = -0.03f
        clockView.includeFontPadding = false
        clockView.gravity = Gravity.CENTER
        top.addView(clockView)

        frame.addView(top, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        // Полка с плитками закреплённых приложений
        val dock = FrameLayout(this)
        val dockBg = GradientDrawable()
        dockBg.cornerRadius = dpf(34f)
        dockBg.setColor(0x14FFFFFF)
        dockBg.setStroke(dp(1), 0x24FFFFFF)
        dock.background = dockBg

        val scroller = HorizontalScrollView(this)
        scroller.isHorizontalScrollBarEnabled = false
        scroller.isFillViewport = true
        scroller.overScrollMode = View.OVER_SCROLL_NEVER
        scroller.clipChildren = false
        scroller.clipToPadding = false

        dockRow = LinearLayout(this)
        dockRow.orientation = LinearLayout.HORIZONTAL
        dockRow.gravity = Gravity.CENTER
        dockRow.clipChildren = false
        dockRow.setPadding(dp(24), dp(26), dp(24), dp(26))
        scroller.addView(dockRow, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        dock.addView(scroller, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val dockParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM)
        dockParams.setMargins(dp(44), 0, dp(44), dp(68))
        frame.addView(dock, dockParams)

        val chevron = ImageView(this)
        chevron.setImageResource(R.drawable.ic_chevron)
        chevron.alpha = 0.8f
        val chevronParams = FrameLayout.LayoutParams(dp(24), dp(24), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        chevronParams.bottomMargin = dp(18)
        frame.addView(chevron, chevronParams)
        return frame
    }

    private fun buildSystemPage(): View {
        val column = LinearLayout(this)
        column.orientation = LinearLayout.VERTICAL
        column.setBackgroundColor(Color.parseColor("#0E0E12"))

        val title = TextView(this)
        title.text = "Система"
        title.textDp(32f)
        title.typeface = weight(600)
        title.setTextColor(Color.WHITE)
        title.setPadding(dp(56), dp(38), 0, dp(24))
        column.addView(title)

        val specs = listOf(
            arrayOf("Настройки", "Wi-Fi, Bluetooth, звук"),
            arrayOf("Приложения", "Закрепить и удалить"),
            arrayOf("Файлы", "Память и USB"),
            arrayOf("HDMI", "Источники сигнала")
        )
        val icons = intArrayOf(R.drawable.ic_sliders, R.drawable.ic_apps, R.drawable.ic_folder, R.drawable.ic_screen)
        val colors = arrayOf(
            arrayOf("#6B7080", "#2C2F3A"), arrayOf("#3F7CF0", "#2438A8"),
            arrayOf("#2FB5A8", "#146070"), arrayOf("#A465E8", "#53268F")
        )

        for (rowIndex in 0..1) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = Gravity.CENTER_HORIZONTAL
            for (col in 0..1) {
                val i = rowIndex * 2 + col
                val card = SystemCard(
                    this, specs[i][0], specs[i][1], icons[i],
                    Color.parseColor(colors[i][0]), Color.parseColor(colors[i][1])
                )
                card.setOnFocusChangeListener { _, has -> if (has) showPage(1) }
                card.setOnClickListener {
                    // Заглушка: рабочие действия появятся на этапе 2
                    Toast.makeText(this, "${specs[i][0]}: появится на этапе 2", Toast.LENGTH_SHORT).show()
                }
                cards += card
                val params = LinearLayout.LayoutParams(dp(412), dp(196))
                params.setMargins(dp(12), dp(12), dp(12), dp(12))
                row.addView(card, params)
            }
            column.addView(row)
        }
        return column
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter()
        filter.addAction(Intent.ACTION_TIME_TICK)
        filter.addAction(Intent.ACTION_TIME_CHANGED)
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED)
        registerReceiver(timeReceiver, filter)
        updateTime()

        val focused = currentFocus
        val index = if (focused != null && focused.parent === dockRow) dockRow.indexOfChild(focused) else -1
        rebuildDock()
        if (index >= 0 && dockRow.childCount > 0) {
            dockRow.getChildAt(minOf(index, dockRow.childCount - 1)).requestFocus()
        } else if (currentFocus == null) {
            focusDefault()
        }
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(timeReceiver)
        menu?.dismiss()
    }

    // Кнопка «Домой» при открытом лаунчере: вернуться на первую плитку
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        menu?.dismiss()
        if (dockRow.childCount > 0) {
            dockRow.getChildAt(0).requestFocus()
            showPage(0)
        }
    }

    // «Назад» никогда не закрывает главный экран
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (page == 1 && dockRow.childCount > 0) dockRow.getChildAt(0).requestFocus()
    }

    private fun focusDefault() {
        if (dockRow.childCount > 0) dockRow.getChildAt(0).requestFocus()
        else if (cards.isNotEmpty()) cards[0].requestFocus()
    }

    private fun updateTime() {
        val now = Date()
        clockView.text = SimpleDateFormat("HH:mm", Locale.US).format(now)
        dateView.text = SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(now)
            .replaceFirstChar { it.uppercase() }
        sky.part = DayPart.forHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    }

    private fun showPage(target: Int) {
        if (page == target) return
        page = target
        track.animate()
            .translationY(-target * pageHeight.toFloat())
            .setDuration(280)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun rebuildDock() {
        pins = store.load(packageManager)
        dockRow.removeAllViews()
        for ((i, entry) in pins.withIndex()) {
            val tile = AppTile(this, entry.label, entry.icon)
            val params = LinearLayout.LayoutParams(dp(140), dp(104))
            params.setMargins(dp(9), 0, dp(9), 0)
            tile.setOnClickListener { launch(entry) }
            tile.setOnLongClickListener { showTileMenu(i); true }
            tile.setOnFocusChangeListener { _, has -> if (has) showPage(0) }
            dockRow.addView(tile, params)
        }
    }

    private fun launch(entry: AppEntry) {
        try {
            startActivity(Intent(entry.intent))
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось открыть: ${entry.label}", Toast.LENGTH_SHORT).show()
        }
    }

    // Долгое «ОК» на плитке: сдвинуть или открепить
    private fun showTileMenu(index: Int) {
        val labels = mutableListOf<String>()
        val actions = mutableListOf<() -> Unit>()
        if (index > 0) {
            labels += "Сдвинуть влево"
            actions += { move(index, -1) }
        }
        if (index < pins.size - 1) {
            labels += "Сдвинуть вправо"
            actions += { move(index, 1) }
        }
        labels += "Открепить"
        actions += { unpin(index) }

        menu = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(pins[index].label)
            .setItems(labels.toTypedArray()) { _, which -> actions[which]() }
            .show()
    }

    private fun move(index: Int, delta: Int) {
        val list = pins.map { it.pkg }.toMutableList()
        Collections.swap(list, index, index + delta)
        store.save(list)
        rebuildDock()
        dockRow.getChildAt(index + delta)?.requestFocus()
    }

    private fun unpin(index: Int) {
        val list = pins.map { it.pkg }.toMutableList()
        list.removeAt(index)
        store.save(list)
        rebuildDock()
        if (dockRow.childCount > 0) dockRow.getChildAt(minOf(index, dockRow.childCount - 1)).requestFocus()
        else focusDefault()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density + 0.5f).toInt()
    private fun dpf(v: Float) = v * resources.displayMetrics.density
}
