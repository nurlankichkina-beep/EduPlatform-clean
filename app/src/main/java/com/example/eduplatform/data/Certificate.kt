package com.example.eduplatform.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.provider.MediaStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Certificate {
    fun create(context: Context, name: String, course: String, score: Int, total: Int): Uri? {
        return try {
            val w = 1600
            val h = 1130
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)

            val bg = Paint(Paint.ANTI_ALIAS_FLAG)
            bg.shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                0xFF0F172A.toInt(), 0xFF0F3460.toInt(), Shader.TileMode.CLAMP
            )
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

            val border = Paint(Paint.ANTI_ALIAS_FLAG)
            border.style = Paint.Style.STROKE
            border.color = 0xFF00D2FF.toInt()
            border.strokeWidth = 12f
            c.drawRect(40f, 40f, w - 40f, h - 40f, border)
            border.strokeWidth = 3f
            c.drawRect(70f, 70f, w - 70f, h - 70f, border)

            fun line(t: String, y: Float, size: Float, col: Int, bold: Boolean) {
                val p = Paint(Paint.ANTI_ALIAS_FLAG)
                p.color = col
                p.textAlign = Paint.Align.CENTER
                p.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                p.textSize = size
                while (p.measureText(t) > w - 240 && p.textSize > 24f) p.textSize -= 4f
                c.drawText(t, w / 2f, y, p)
            }

            val percent = if (total > 0) score * 100 / total else 0
            val date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

            line("EduPlatform", 190f, 60f, 0xFF00D2FF.toInt(), true)
            line("SERTIFIKAT", 330f, 130f, 0xFFFFFFFF.toInt(), true)
            line("Ushbu sertifikat", 450f, 44f, 0xFF94A3B8.toInt(), false)
            line(name, 590f, 100f, 0xFF00D2FF.toInt(), true)
            line("quyidagi fan bo'yicha testni muvaffaqiyatli topshirgani uchun beriladi", 680f, 40f, 0xFFCBD5E1.toInt(), false)
            line(course, 800f, 80f, 0xFFFFFFFF.toInt(), true)
            line("Natija: $score / $total  ($percent%)", 900f, 50f, 0xFF22C55E.toInt(), true)
            line("Sana: $date", 1020f, 36f, 0xFF94A3B8.toInt(), false)

            @Suppress("DEPRECATION")
            val url = MediaStore.Images.Media.insertImage(
                context.contentResolver, bmp,
                "Sertifikat_${System.currentTimeMillis()}",
                "EduPlatform sertifikati"
            )
            if (url == null) null else Uri.parse(url)
        } catch (e: Exception) {
            null
        }
    }
}