package x.nexus
import android.content.Context
import android.graphics.*
import android.view.View

// e: vinheta, grão, CRT, barras de cinema, moldura neon
class Fx(context: Context, private val e: IntArray) : View(context) {
  private val p = Paint(Paint.ANTI_ALIAS_FLAG)
  private val noise = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).also { b ->
    val r = java.util.Random(3)
    for (x in 0 until 128) for (y in 0 until 128) { val g = r.nextInt(256); b.setPixel(x, y, Color.rgb(g, g, g)) }
  }
  override fun onDraw(c: Canvas) {
    val w = width.toFloat(); val h = height.toFloat()
    if (w == 0f) return
    c.drawColor(Color.argb(e[5] * 180 / 100, 0, 0, 0))
    c.drawColor((PURPLE and 0xFFFFFF) or ((e[6] * 90 / 100) shl 24))
    if (e[0] > 0) { p.color = Color.BLACK
      p.shader = RadialGradient(w / 2, h / 2, h * .62f, intArrayOf(0, 0, Color.argb(e[0] * 230 / 100, 0, 0, 0)), floatArrayOf(0f, .55f, 1f), Shader.TileMode.CLAMP)
      c.drawRect(0f, 0f, w, h, p) }
    if (e[1] > 0) { p.color = Color.BLACK; p.alpha = e[1] * 45 / 100
      p.shader = BitmapShader(noise, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT); c.drawRect(0f, 0f, w, h, p) }
    p.shader = null
    if (e[2] > 0) { p.color = Color.argb(e[2] * 120 / 100, 0, 0, 0); var y = 0f
      while (y < h) { c.drawRect(0f, y, w, y + 2, p); y += 6 } }
    p.color = Color.BLACK
    val bar = h * e[3] / 800f
    c.drawRect(0f, 0f, w, bar, p); c.drawRect(0f, h - bar, w, h, p)
    if (e[4] > 0) {
      p.style = Paint.Style.STROKE; p.shader = SweepGradient(w / 2, h / 2, intArrayOf(BLUE, PURPLE, RED, BLUE), null)
      for ((size, a) in listOf(.07f to 60, .012f to 255)) { p.strokeWidth = w * size; p.alpha = a * e[4] / 100
        c.drawRoundRect(0f, 0f, w, h, w * .07f, w * .07f, p) }
      p.style = Paint.Style.FILL; p.shader = null; p.alpha = 255
    }
  }
}
