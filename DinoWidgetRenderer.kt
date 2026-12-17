package com.dinopet.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import java.util.Calendar

object DinoWidgetRenderer {

    private const val PW = 240
    private const val PH = 110
    private const val SCALE = 2

    fun render(mood: String, routine: String, fallen: Boolean): Bitmap {
        val raw = Bitmap.createBitmap(PW, PH, Bitmap.Config.ARGB_8888)
        val c = Canvas(raw)
        val p = Paint().apply { isAntiAlias = false }

        fun rect(x: Float, y: Float, w: Float, h: Float, color: Int) {
            p.shader = null
            p.color = color
            c.drawRect(x, y, x + w, y + h, p)
        }

        fun gradRect(x: Float, y: Float, w: Float, h: Float, c1: Int, c2: Int) {
            p.shader = LinearGradient(x, y, x, y + h, c1, c2, Shader.TileMode.CLAMP)
            c.drawRect(x, y, x + w, y + h, p)
            p.shader = null
        }

        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val month = cal.get(Calendar.MONTH) + 1
        val isNight = hour < 6 || hour >= 22
        val isEvening = hour in 18..21
        val isMorning = hour in 6..10
        val isWinter = month == 12 || month <= 2

        val sleepDark = (routine == "SLEEPING" && !fallen)

        // Wall & floor
        gradRect(0f, 0f, PW.toFloat(), 80f, Color.parseColor("#3B2D27"), Color.parseColor("#1F1714"))
        p.color = Color.parseColor("#19120F")
        var by = 0
        while (by < 80) {
            c.drawRect(0f, by.toFloat(), PW.toFloat(), (by + 1).toFloat(), p)
            by += 10
        }
        rect(0f, 78f, PW.toFloat(), 4f, Color.parseColor("#4A3528"))
        gradRect(0f, 82f, PW.toFloat(), 28f, Color.parseColor("#6E4A38"), Color.parseColor("#38241A"))
        rect(0f, 82f, PW.toFloat(), 3f, Color.argb(70, 0, 0, 0))

        // Stone Fireplace
        rect(6f, 78f, 38f, 3f, Color.argb(90, 0, 0, 0))
        gradRect(9f, 44f, 32f, 35f, Color.parseColor("#64748B"), Color.parseColor("#334155"))
        rect(6f, 42f, 38f, 4f, Color.parseColor("#6B4F3B"))
        rect(13f, 55f, 24f, 24f, Color.parseColor("#090D16"))
        rect(17f, 73f, 16f, 4f, Color.parseColor("#7C2D12"))
        rect(19f, 65f, 12f, 9f, Color.parseColor("#EA580C"))
        rect(21f, 67f, 8f, 7f, Color.parseColor("#F59E0B"))
        rect(23f, 69f, 4f, 5f, Color.parseColor("#FEF08A"))

        // Window synced to real time & season
        val wx = 60f
        val wy = 12f
        val ww = 50f
        val wh = 42f
        val skyTop = when {
            isNight -> Color.parseColor("#0F172A")
            isEvening -> Color.parseColor("#4C1D95")
            isMorning -> Color.parseColor("#F97316")
            else -> Color.parseColor("#38BDF8")
        }
        val skyBot = when {
            isNight -> Color.parseColor("#1E293B")
            isEvening -> Color.parseColor("#F59E0B")
            isMorning -> Color.parseColor("#FDE68A")
            else -> Color.parseColor("#BAE6FD")
        }
        gradRect(wx, wy, ww, wh, skyTop, skyBot)
        val groundColor = if (isWinter) Color.parseColor("#E2E8F0") else Color.parseColor("#4ADE80")
        rect(wx, wy + wh - 12f, ww, 12f, groundColor)
        if (isNight) {
            rect(wx + 34f, wy + 7f, 6f, 6f, Color.parseColor("#FEF08A"))
        } else {
            rect(wx + 34f, wy + 7f, 7f, 7f, Color.parseColor("#FDE047"))
        }
        if (isWinter) {
            rect(wx + 12f, wy + 16f, 2f, 2f, Color.WHITE)
            rect(wx + 24f, wy + 26f, 2f, 2f, Color.WHITE)
            rect(wx + 38f, wy + 20f, 2f, 2f, Color.WHITE)
        }
        // Window frame & curtains
        rect(wx - 4f, wy - 2f, 6f, wh + 4f, Color.parseColor("#7F1D1D"))
        rect(wx + ww - 2f, wy - 2f, 6f, wh + 4f, Color.parseColor("#7F1D1D"))
        rect(wx + ww / 2 - 1f, wy, 2f, wh, Color.parseColor("#6B4F3B"))
        rect(wx, wy + wh / 2 - 1f, ww, 2f, Color.parseColor("#6B4F3B"))
        rect(wx - 3f, wy + wh, ww + 6f, 3f, Color.parseColor("#A47E62"))

        // Rug
        rect(68f, 88f, 108f, 16f, Color.parseColor("#7F1D1D"))
        gradRect(71f, 90f, 102f, 12f, Color.parseColor("#B91C1C"), Color.parseColor("#7F1D1D"))
        var rx = 80
        while (rx < 166) {
            rect(rx.toFloat(), 95f, 4f, 3f, Color.parseColor("#F59E0B"))
            rx += 14
        }

        // Bowls & bookshelf
        gradRect(164f, 80f, 12f, 5f, Color.parseColor("#D97706"), Color.parseColor("#78350F"))
        rect(166f, 79f, 8f, 2f, Color.parseColor("#EF4444"))
        gradRect(180f, 80f, 12f, 5f, Color.parseColor("#3B82F6"), Color.parseColor("#1E3A8A"))
        rect(182f, 79f, 8f, 2f, Color.parseColor("#38BDF8"))

        rect(194f, 34f, 34f, 46f, Color.parseColor("#5C3D2E"))
        rect(196f, 36f, 30f, 17f, Color.parseColor("#231712"))
        rect(196f, 55f, 30f, 22f, Color.parseColor("#231712"))
        rect(198f, 40f, 4f, 13f, Color.parseColor("#E63946"))
        rect(203f, 41f, 5f, 12f, Color.parseColor("#2EC4B6"))
        rect(209f, 39f, 4f, 14f, Color.parseColor("#F59E0B"))
        rect(214f, 42f, 5f, 11f, Color.parseColor("#3B82F6"))
        rect(205f, 67f, 10f, 9f, Color.parseColor("#C26D47"))
        rect(207f, 60f, 6f, 7f, Color.parseColor("#4CAF50"))

        if (sleepDark) {
            rect(0f, 0f, PW.toFloat(), PH.toFloat(), Color.argb(95, 6, 10, 24))
        }

        // Hanging lamp
        rect(164f, 0f, 2f, 16f, Color.parseColor("#171311"))
        gradRect(154f, 16f, 22f, 6f,
            if (sleepDark) Color.parseColor("#475569") else Color.parseColor("#FBBF24"),
            if (sleepDark) Color.parseColor("#1E293B") else Color.parseColor("#B45309")
        )
        rect(161f, 22f, 8f, 3f, if (sleepDark) Color.parseColor("#64748B") else Color.parseColor("#FEF08A"))

        // Dragon colors by mood
        val effMood = if (fallen) "ANGRY" else mood
        val (outC, midC, lightC, bellyC, hornC, wingC) = when (effMood) {
            "SAD" -> listOf(
                Color.parseColor("#161F4D"), Color.parseColor("#5C7AEA"), Color.parseColor("#88A1FF"),
                Color.parseColor("#E0E7FF"), Color.parseColor("#94A3B8"), Color.parseColor("#7B93E8")
            )
            "ANGRY" -> listOf(
                Color.parseColor("#42080E"), Color.parseColor("#E63946"), Color.parseColor("#FF6B78"),
                Color.parseColor("#FFE5B4"), Color.parseColor("#FFB703"), Color.parseColor("#FF7F11")
            )
            else -> listOf(
                Color.parseColor("#08332E"), Color.parseColor("#2EC4B6"), Color.parseColor("#66E3D7"),
                Color.parseColor("#E6FBF8"), Color.parseColor("#FFBF69"), Color.parseColor("#FF9F1C")
            )
        }

        // Draw Dragon
        c.save()
        val dx = if (routine == "COOKING" || routine == "LIGHTING_FIRE") 64f else 118f
        val dy = 74f
        c.translate(dx, dy)
        if (routine == "COOKING" || routine == "LIGHTING_FIRE") {
            c.scale(-1f, 1f)
        }
        if (fallen) {
            c.translate(0f, 8f)
            c.rotate(-90f)
        }

        // Shadow
        rect(-15f, 19f, 30f, 3f, Color.argb(70, 0, 0, 0))
        // Wing
        rect(-22f, -9f, 17f, 13f, outC)
        gradRect(-21f, -8f, 15f, 11f, hornC, wingC)
        // Tail
        rect(-26f, 5f, 13f, 7f, outC)
        gradRect(-25f, 6f, 12f, 5f, lightC, midC)
        rect(-33f, 2f, 8f, 5f, outC)
        rect(-37f, 0f, 4f, 7f, hornC)
        // Torso & belly
        rect(-12f, -7f, 24f, 23f, outC)
        gradRect(-11f, -6f, 22f, 21f, lightC, midC)
        rect(-1f, -1f, 11f, 15f, bellyC)
        // Legs
        rect(-10f, 13f, 8f, 7f, outC)
        rect(-9f, 13f, 6f, 6f, midC)
        rect(2f, 13f, 9f, 7f, outC)
        rect(3f, 13f, 7f, 6f, lightC)

        // Maid dress when cleaning
        if (routine == "CLEANING" && !fallen) {
            rect(-12f, 1f, 24f, 14f, Color.parseColor("#1F2937"))
            rect(-12f, 13f, 24f, 2f, Color.WHITE)
            rect(-3f, 2f, 13f, 11f, Color.WHITE)
            rect(-6f, 3f, 4f, 3f, Color.parseColor("#F472B6"))
        }

        // Blanket when sleeping
        if (routine == "SLEEPING" && !fallen) {
            rect(-13f, 2f, 24f, 13f, Color.parseColor("#312E81"))
            gradRect(-12f, 3f, 22f, 11f, Color.parseColor("#6366F1"), Color.parseColor("#312E81"))
            rect(-12f, 7f, 22f, 2f, Color.parseColor("#2EC4B6"))
        }

        // Head & horns
        val hx = 1f
        val hy = -19f
        rect(hx - 5f, hy - 9f, 4f, 8f, hornC)
        rect(hx + 2f, hy - 10f, 4f, 9f, hornC)
        rect(hx - 8f, hy - 3f, 21f, 16f, outC)
        gradRect(hx - 7f, hy - 2f, 19f, 14f, lightC, midC)
        rect(hx + 10f, hy + 1f, 9f, 11f, outC)
        gradRect(hx + 10f, hy + 2f, 8f, 9f, lightC, midC)

        // Eyes
        if (fallen || routine == "SLEEPING") {
            rect(hx + 3f, hy + 3f, 5f, 1f, outC)
        } else {
            rect(hx + 3f, hy + 1f, 5f, 5f, Color.WHITE)
            rect(hx + 4f, hy + 2f, 3f, 4f, Color.parseColor("#0F172A"))
            rect(hx + 6f, hy + 1f, 1f, 1f, Color.WHITE)
        }

        // Arms
        rect(-2f, 2f, 8f, 4f, outC)
        rect(-1f, 3f, 6f, 2f, lightC)
        rect(7f, 1f, 7f, 4f, outC)
        rect(8f, 2f, 5f, 2f, midC)

        // Maid headband or chef hat
        if (routine == "CLEANING" && !fallen) {
            rect(hx - 3f, hy - 5f, 12f, 2f, Color.WHITE)
            rect(10f, 1f, 2f, 17f, Color.parseColor("#92400E"))
            rect(8f, 16f, 7f, 4f, Color.parseColor("#FBBF24"))
        } else if (routine == "COOKING" && !fallen) {
            rect(hx - 4f, hy - 7f, 13f, 3f, Color.WHITE)
            rect(hx - 5f, hy - 12f, 15f, 6f, Color.parseColor("#F8FAFC"))
        }

        c.restore()

        return Bitmap.createScaledBitmap(raw, PW * SCALE, PH * SCALE, false)
    }
}
