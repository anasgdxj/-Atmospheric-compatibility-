package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.CompatibilityResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object VibeCardExporter {

    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1920

    suspend fun saveCardPng(context: Context, result: CompatibilityResult): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = renderStoryCardBitmap(context, result)
                val fileName = "vibe_match_${System.currentTimeMillis()}.png"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/VibeMatch"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("تعذر إنشاء ملف الصورة في المعرض")

                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    } ?: error("تعذر فتح مجرى الكتابة للصورة")

                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    bitmap.recycle()
                    "تم حفظ بطاقة النتيجة في الصور (Pictures/VibeMatch)"
                } else {
                    val dir = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                        "VibeMatch"
                    ).apply { mkdirs() }
                    val file = File(dir, fileName)
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    bitmap.recycle()
                    "تم حفظ البطاقة بنجاح في مجلد التطبيق"
                }
            }
        }

    suspend fun createShareablePngUri(context: Context, result: CompatibilityResult): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = renderStoryCardBitmap(context, result)
                val cacheDir = File(context.cacheDir, "vibe_cards").apply { mkdirs() }
                val file = File(cacheDir, "vibe_match_share_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                bitmap.recycle()
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            }
        }

    fun launchShareImageIntent(context: Context, imageUri: Uri, result: CompatibilityResult) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(
                Intent.EXTRA_TEXT,
                "نسبة توافق الأجواء بين ${result.playerAName} و${result.playerBName}: ${result.percentage}% — ${result.chemistryTitle}"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة بطاقة تطابق الأجواء"))
    }

    private fun renderStoryCardBitmap(context: Context, result: CompatibilityResult): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cairoTypeface = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD
        val tajawalTypeface = ResourcesCompat.getFont(context, R.font.tajawal) ?: Typeface.DEFAULT

        // Background Gradient (#0C211D -> #12302A -> #0E2722)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, CARD_HEIGHT.toFloat(),
                intArrayOf(0xFF0C211D.toInt(), 0xFF12302A.toInt(), 0xFF0A1D19.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        // Decorative emerald & coral glow accents
        val glowEmerald = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x29167A5A
        }
        canvas.drawCircle(890f, 260f, 260f, glowEmerald)

        val glowCoral = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x1FD64545
        }
        canvas.drawCircle(170f, 640f, 210f, glowCoral)

        // Header Title
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF6F6F3.toInt()
            textSize = 54f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطابق الأجواء  |  Vibe Match", CARD_WIDTH / 2f, 150f, headerPaint)

        // Pack Pill
        val packPillRect = RectF(270f, 190f, 810f, 262f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1A423A.toInt() }
        canvas.drawRoundRect(packPillRect, 36f, 36f, pillPaint)

        val packTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB5CEC7.toInt()
            textSize = 32f
            typeface = Typeface.create(tajawalTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${result.pack.emoji}  ${result.pack.titleAr}", CARD_WIDTH / 2f, 238f, packTextPaint)

        // Names Pill
        val namesPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF6F6F3.toInt()
            textSize = 44f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${result.playerAName}  ×  ${result.playerBName}", CARD_WIDTH / 2f, 345f, namesPaint)

        // Circular Gauge
        val cx = CARD_WIDTH / 2f
        val cy = 595f
        val radius = 190f
        val ringRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 34f
            color = 0x22FFFFFF
        }
        canvas.drawOval(ringRect, trackPaint)

        val activeRingColor = when {
            result.percentage >= 65 -> 0xFF21A179.toInt()
            result.percentage >= 40 -> 0xFFE6A832.toInt()
            else -> 0xFFD64545.toInt()
        }
        val activeRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 34f
            strokeCap = Paint.Cap.ROUND
            color = activeRingColor
        }
        val sweep = (result.percentage / 100f) * 360f
        canvas.drawArc(ringRect, -90f, sweep, false, activeRingPaint)

        val percentPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF6F6F3.toInt()
            textSize = 112f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${result.percentage}%", cx, cy + 30f, percentPaint)

        val matchCountPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB5CEC7.toInt()
            textSize = 28f
            typeface = tajawalTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${result.matchesCount} من ${result.totalQuestions} تطابق", cx, cy + 84f, matchCountPaint)

        // Chemistry Title & Subtitle
        val chemTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF21A179.toInt()
            textSize = 52f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(result.chemistryTitle, cx, 880f, chemTitlePaint)

        val chemSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE3ECE9.toInt()
            textSize = 33f
            typeface = tajawalTypeface
        }
        drawCenteredWrappedText(canvas, result.chemistrySubtitle, chemSubPaint, 900, cx, 920f)

        // Warm Off-White Breakdown Card
        val cardRect = RectF(72f, 1055f, CARD_WIDTH - 72f, 1755f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF6F6F3.toInt() }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

        val sectionHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF167A5A.toInt()
            textSize = 36f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val itemPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF102420.toInt()
            textSize = 29f
            typeface = tajawalTypeface
            textAlign = Paint.Align.RIGHT
        }
        val rightEdge = CARD_WIDTH - 122f
        var cursorY = 1135f

        canvas.drawText("أبرز نقاط التطابق:", rightEdge, cursorY, sectionHeaderPaint)
        cursorY += 54f
        if (result.topMatches.isEmpty()) {
            canvas.drawText("• اختلافكم هو سر الكيمياء المميزة بينكم!", rightEdge, cursorY, itemPaint)
            cursorY += 54f
        } else {
            result.topMatches.take(3).forEach { point ->
                val text = "• ${point.topicTag}: ${point.playerAChoice}"
                canvas.drawText(truncateForCanvas(text, 44), rightEdge, cursorY, itemPaint)
                cursorY += 52f
            }
        }

        cursorY += 36f
        val diffHeaderPaint = TextPaint(sectionHeaderPaint).apply {
            color = 0xFFD64545.toInt()
        }
        canvas.drawText("أبرز نقاط الاختلاف:", rightEdge, cursorY, diffHeaderPaint)
        cursorY += 54f
        if (result.topDifferences.isEmpty()) {
            canvas.drawText("• تطابق كامل في كل المواقف!", rightEdge, cursorY, itemPaint)
        } else {
            result.topDifferences.take(3).forEach { point ->
                val text = "• ${point.topicTag}: (${point.playerAChoice}) vs (${point.playerBChoice})"
                canvas.drawText(truncateForCanvas(text, 46), rightEdge, cursorY, itemPaint)
                cursorY += 52f
            }
        }

        // Footer watermark
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB5CEC7.toInt()
            textSize = 30f
            typeface = tajawalTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("vibematch.app  •  تحدي تطابق الأجواء", cx, 1835f, footerPaint)

        return bitmap
    }

    private fun drawCenteredWrappedText(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        maxWidth: Int,
        centerX: Float,
        topY: Float
    ) {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(6f, 1f)
            .build()
        canvas.save()
        canvas.translate(centerX - maxWidth / 2f, topY)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun truncateForCanvas(text: String, maxChars: Int): String {
        return if (text.length <= maxChars) text else text.take(maxChars - 1) + "…"
    }
}
