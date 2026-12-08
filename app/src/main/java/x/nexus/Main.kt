package x.nexus
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class Main : Activity() {
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
      setPadding(dp(32), dp(32), dp(32), dp(32)); background = box(0xFF1D0F33.toInt(), BLACK, BLACK, radius = 0) }
    root.addView(ImageView(this).apply { setImageResource(R.drawable.icon) }, LinearLayout.LayoutParams(dp(150), dp(150)))
    root.addView(TextView(this).apply { text = "PRISMA X"; textSize = 34f; setTextColor(WHITE); gravity = Gravity.CENTER; setPadding(0, dp(20), 0, dp(36)) })
    root.addView(chip("ATIVAR PAINEL FLUTUANTE") { start() }, LinearLayout.LayoutParams(-1, dp(64)))
    setContentView(root)
  }
  private fun start() {
    if (!Settings.canDrawOverlays(this)) {
      startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))); return
    }
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 2)
    startForegroundService(Intent(this, Orb::class.java)); moveTaskToBack(true)
  }
}
