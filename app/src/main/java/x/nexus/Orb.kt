package x.nexus
import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.provider.Settings
import android.view.*
import android.widget.*

class Orb : Service() {
  private lateinit var wm: WindowManager
  private var orb: View? = null
  private var fx: Fx? = null
  private var panel: View? = null
  private var tab = 0
  private val e = IntArray(7)
  private val effects = listOf("Vinheta", "Grão de filme", "Linhas CRT", "Barras de cinema", "Moldura neon", "Modo noite", "Tom roxo")
  private val looks = linkedMapOf(
    "Limpo" to intArrayOf(0,0,0,0,0,0,0), "Cinema" to intArrayOf(55,12,0,60,0,0,0),
    "Retrô" to intArrayOf(50,40,60,0,0,0,0), "Neon" to intArrayOf(30,0,0,0,90,0,10),
    "Noite" to intArrayOf(20,0,0,0,0,40,0), "Roxo" to intArrayOf(40,0,0,0,50,0,35))

  override fun onBind(i: Intent?) = null
  private fun params(w: Int, h: Int, extra: Int = 0) = WindowManager.LayoutParams(w, h,
    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or extra, PixelFormat.TRANSLUCENT)

  override fun onCreate() {
    super.onCreate()
    getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("orb", "Painel", NotificationManager.IMPORTANCE_LOW))
    startForeground(1, Notification.Builder(this, "orb").setSmallIcon(R.drawable.icon).setContentTitle("PRISMA X ativo").build())
    if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
    wm = getSystemService(WindowManager::class.java)
    fx = Fx(this, e).also { wm.addView(it, params(-1, -1, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
      WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS).apply { alpha = .8f }) }
    val button = ImageView(this).apply { setImageResource(R.drawable.icon); background = box(BLACK, BLACK, radius = 40); clipToOutline = true }
    val p = params(dp(58), dp(58)).apply { gravity = Gravity.TOP or Gravity.START; x = dp(8); y = dp(160) }
    var dx = 0f; var dy = 0f; var sx = 0; var sy = 0; var moved = false
    button.setOnTouchListener { _, ev ->
      when (ev.action) {
        MotionEvent.ACTION_DOWN -> { dx = ev.rawX; dy = ev.rawY; sx = p.x; sy = p.y; moved = false }
        MotionEvent.ACTION_MOVE -> { val x = (ev.rawX - dx).toInt(); val y = (ev.rawY - dy).toInt()
          if (Math.abs(x) + Math.abs(y) > dp(8)) moved = true
          if (moved) { p.x = sx + x; p.y = sy + y; wm.updateViewLayout(button, p) } }
        MotionEvent.ACTION_UP -> if (!moved) { if (panel == null) open() else close() }
      }
      true
    }
    orb = button; wm.addView(button, p)
  }

  private fun close() { panel?.let { wm.removeView(it) }; panel = null }
  private fun label(s: String, size: Float) = TextView(this).apply { text = s; textSize = size; setTextColor(WHITE); setPadding(0, dp(4), 0, dp(6)) }
  private fun row(parent: LinearLayout, vararg items: Pair<String, () -> Unit>) {
    val line = LinearLayout(this)
    items.forEach { (name, action) -> line.addView(chip(name, action), LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }) }
    parent.addView(line)
  }

  private fun open() {
    close()
    val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(12), dp(16), dp(16))
      background = box(0xEE1D0F33.toInt(), 0xEE08070D.toInt(), radius = 26) }
    body.addView(label("PRISMA X", 23f))
    body.addView(View(this).apply { background = box(BLUE, PURPLE, RED) }, LinearLayout.LayoutParams(-1, dp(4)))
    row(body, "Perfis" to { tab = 0; open() }, "Ajustes" to { tab = 1; open() })
    if (tab == 0) looks.entries.chunked(2).forEach { pair ->
      row(body, *pair.map { (name, x) -> name to { x.copyInto(e); fx?.invalidate(); Unit } }.toTypedArray()) }
    else effects.forEachIndexed { i, name -> body.slider(name, 100, e[i], { e[i] = it; fx?.invalidate() }, {}) }
    row(body, "Recolher" to { close() }, "Desligar tudo" to { stopSelf() })
    val scroll = ScrollView(this).apply { addView(body) }
    panel = scroll
    wm.addView(scroll, params(dp(320), minOf(dp(540), resources.displayMetrics.heightPixels - dp(90))))
  }

  override fun onDestroy() {
    listOfNotNull<View>(panel, orb, fx).forEach { wm.removeView(it) }
    super.onDestroy()
  }
}
