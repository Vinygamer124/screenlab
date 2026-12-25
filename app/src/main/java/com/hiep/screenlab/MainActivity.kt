package com.hiep.screenlab

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.widget.*
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private lateinit var box: LinearLayout
    private lateinit var status: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 100, 40, 100) }
        setContentView(ScrollView(this).apply { addView(box) })
    }

    override fun onResume() { super.onResume(); build() }

    private fun button(t: String, f: () -> Unit) =
        box.addView(Button(this).apply { text = t; isAllCaps = false; setOnClickListener { f() } })

    private fun run(f: () -> String) = Thread {
        val msg = try { f() } catch (e: Exception) { "Lỗi: ${e.cause?.message ?: e.message}" }
        runOnUiThread { status.text = msg }
    }.start()

    private fun apply(w: Int, h: Int, dpi: Int) = run {
        val out = Screen.apply(this, w, h, dpi)
        if (out.isEmpty()) "${w}x$h · $dpi dpi\nBấm GIỮ trong 15 giây, nếu không sẽ tự khôi phục." else out
    }

    private fun build() {
        box.removeAllViews()
        status = TextView(this).apply { textSize = 16f }
        box.addView(status)
        if (!Screen.ready()) {
            status.text = "Hãy mở Shizuku, khởi động dịch vụ rồi cấp quyền."
            button("Cấp quyền Shizuku") {
                if (Shizuku.pingBinder()) Shizuku.requestPermission(1)
                else status.text = "Shizuku chưa chạy."
            }
            button("Kiểm tra lại") { build() }
            return
        }
        button("✔ GIỮ cấu hình này") { run { Screen.keep(); "Đã giữ." } }
        button("↺ KHÔI PHỤC GỐC") { run { Screen.restore(this); "Đã khôi phục." } }

        val (w, h, d) = try { Screen.physical() } catch (e: Exception) { status.text = "Lỗi: ${e.message}"; return }
        status.text = "Máy gốc: ${w}x$h · $d dpi"
        // Tỉ lệ: giữ chiều rộng và dpi, đổi chiều cao
        for ((name, r) in listOf("4:3" to 4f / 3, "16:10" to 1.6f, "16:9" to 16f / 9,
            "18:9" to 2f, "19.5:9" to 19.5f / 9, "20:9" to 20f / 9, "21:9" to 21f / 9)) {
            val nh = (w * r).toInt() / 2 * 2
            button("Tỉ lệ $name  (${w}x$nh)") { apply(w, nh, d) }
        }
        // Độ phân giải giả lập: (tên, rộng, cao, dpi)
        for (s in listOf(listOf(480, 854, 240), listOf(720, 1280, 320), listOf(720, 1600, 320),
            listOf(1080, 1920, 420), listOf(1080, 2400, 420), listOf(1440, 3200, 560),
            listOf(1600, 2560, 320))) {
            val tag = if (s[0] == 1600) "Tablet " else ""
            button("$tag${s[0]}x${s[1]} · ${s[2]} dpi") { apply(s[0], s[1], s[2]) }
        }
        val inputs = listOf("Rộng", "Cao", "DPI").map { n ->
            EditText(this).apply { hint = n; inputType = InputType.TYPE_CLASS_NUMBER; box.addView(this) }
        }
        button("Áp dụng tùy chỉnh") {
            val v = inputs.map { it.text.toString().toIntOrNull() ?: 0 }
            if (v[0] in 320..4000 && v[1] in 480..6000 && v[2] in 120..800) apply(v[0], v[1], v[2])
            else status.text = "Giới hạn: rộng 320–4000, cao 480–6000, dpi 120–800."
        }
    }
}
