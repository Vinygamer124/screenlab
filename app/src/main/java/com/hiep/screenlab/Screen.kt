package com.hiep.screenlab

import android.content.Context
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

/** Đổi kích thước/mật độ của TOÀN thiết bị bằng lệnh `wm` qua Shizuku. */
object Screen {
    private const val TOKEN = "/data/local/tmp/screenlab_token"

    fun ready() = Shizuku.pingBinder() &&
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED

    fun sh(cmd: String): String {
        val m = Shizuku::class.java.getDeclaredMethod("newProcess",
            Array<String>::class.java, Array<String>::class.java, String::class.java)
        m.isAccessible = true
        val p = m.invoke(null, arrayOf("sh", "-c", "$cmd 2>&1"), null, null) as Process
        val out = p.inputStream.bufferedReader().readText()
        p.waitFor()
        return out.trim()
    }

    private fun find(text: String, key: String) =
        Regex("$key \\w+: (\\S+)").find(text)?.groupValues?.get(1)

    /** (rộng, cao, dpi) gốc của tấm nền */
    fun physical(): Triple<Int, Int, Int> {
        val (w, h) = find(sh("wm size"), "Physical")!!.split("x").map { it.toInt() }
        return Triple(w, h, find(sh("wm density"), "Physical")!!.toInt())
    }

    private fun prefs(c: Context) = c.getSharedPreferences("s", Context.MODE_PRIVATE)

    /** Trả về lệnh đưa máy về đúng trạng thái trước lần đổi đầu tiên. */
    private fun restoreCmd(c: Context): String {
        val p = prefs(c)
        val size = p.getString("size", null) ?: "reset"
        val dpi = p.getString("dpi", null) ?: "reset"
        return "wm size $size; wm density $dpi"
    }

    /** Áp dụng; tự hoàn tác sau 15 giây nếu không bấm Giữ. */
    fun apply(c: Context, w: Int, h: Int, dpi: Int): String {
        val p = prefs(c)
        if (!p.getBoolean("saved", false)) p.edit()
            .putString("size", find(sh("wm size"), "Override"))
            .putString("dpi", find(sh("wm density"), "Override"))
            .putBoolean("saved", true).commit()
        val id = System.currentTimeMillis()
        // Bộ đếm chạy ở phía shell nên vẫn hoạt động khi app bị tắt
        sh("echo $id > $TOKEN; nohup sh -c 'sleep 15; if [ \"\$(cat $TOKEN)\" = $id ]; then ${restoreCmd(c)}; fi' >/dev/null 2>&1 &")
        return sh("wm size ${w}x$h && wm density $dpi")
    }

    fun keep() { sh("echo keep > $TOKEN") }

    fun restore(c: Context) {
        sh("echo restored > $TOKEN; ${restoreCmd(c)}")
        prefs(c).edit().clear().commit()
    }
}
