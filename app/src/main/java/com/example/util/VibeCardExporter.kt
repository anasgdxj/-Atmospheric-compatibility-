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
import com.example.model.CardReactionSticker
import com.example.model.CardThemeStyle
import com.example.model.CompatibilityResult
import com.example.model.QuizPlayMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object VibeCardExporter {

    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1920

    suspend fun saveCardPng(
        context: Context,
        result: CompatibilityResult,
        themeStyle: CardThemeStyle = CardThemeStyle.MIDNIGHT_VIOLET,
        sticker: CardReactionSticker = CardReactionSticker.NONE
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = renderStoryCardBitmap(context, result, themeStyle, sticker)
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

    suspend fun createShareablePngUri(
        context: Context,
        result: CompatibilityResult,
        themeStyle: CardThemeStyle = CardThemeStyle.MIDNIGHT_VIOLET,
        sticker: CardReactionSticker = CardReactionSticker.NONE
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = renderStoryCardBitmap(context, result, themeStyle, sticker)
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

    private fun renderStoryCardBitmap(
        context: Context,
        result: CompatibilityResult,
        themeStyle: CardThemeStyle,
        sticker: CardReactionSticker
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cairoTypeface = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.DEFAULT_BOLD
        val tajawalTypeface = ResourcesCompat.getFont(context, R.font.tajawal) ?: Typeface.DEFAULT

        val isLight = themeStyle == CardThemeStyle.LIGHT_PORCELAIN
        val gradientColors = when (themeStyle) {
            CardThemeStyle.MIDNIGHT_VIOLET -> intArrayOf(0xFF0C0B1A.toInt(), 0xFF14122B.toInt(), 0xFF1A163A.toInt())
            CardThemeStyle.NEON_BERRY -> intArrayOf(0xFF1B0920.toInt(), 0xFF2D0E34.toInt(), 0xFF3E133F.toInt())
            CardThemeStyle.LIGHT_PORCELAIN -> intArrayOf(0xFFF7F5FF.toInt(), 0xFFEDE8FF.toInt(), 0xFFE3DCFD.toInt())
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, CARD_HEIGHT.toFloat(),
                gradientColors,
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        val primaryTextColor = if (isLight) 0xFF14122B.toInt() else 0xFFF9F8FF.toInt()
        val secondaryTextColor = if (isLight) 0xFF4A4472.toInt() else 0xFFB9B5DC.toInt()
        val pillBgColor = when (themeStyle) {
            CardThemeStyle.MIDNIGHT_VIOLET -> 0xFF211E42.toInt()
            CardThemeStyle.NEON_BERRY -> 0xFF47184C.toInt()
            CardThemeStyle.LIGHT_PORCELAIN -> 0xFFFFFFFF.toInt()
        }

        val glowPrimary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (themeStyle) {
                CardThemeStyle.MIDNIGHT_VIOLET -> 0x337C4DFF
                CardThemeStyle.NEON_BERRY -> 0x38FF4D6D
                CardThemeStyle.LIGHT_PORCELAIN -> 0x227C4DFF
            }
        }
        canvas.drawCircle(890f, 260f, 270f, glowPrimary)

        val glowAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (themeStyle) {
                CardThemeStyle.MIDNIGHT_VIOLET -> 0x2400C896
                CardThemeStyle.NEON_BERRY -> 0x26FFB703
                CardThemeStyle.LIGHT_PORCELAIN -> 0x2400C896
            }
        }
        canvas.drawCircle(170f, 640f, 220f, glowAccent)

        // Header Title
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryTextColor
            textSize = 54f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطابق الأجواء  |  Vibe Match", CARD_WIDTH / 2f, 145f, headerPaint)

        // Pack Pill
        val packLabel = result.customPackTitle?.takeIf { it.isNotBlank() }?.let { "✍️  $it" }
            ?: "${result.pack.emoji}  ${result.pack.titleAr}"
        val packPillRect = RectF(220f, 185f, 860f, 258f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pillBgColor }
        canvas.drawRoundRect(packPillRect, 36f, 36f, pillPaint)

        val packTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryTextColor
            textSize = 31f
            typeface = Typeface.create(tajawalTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(truncateForCanvas(packLabel, 34), CARD_WIDTH / 2f, 233f, packTextPaint)

        // Optional Guess Mode Subtitle
        if (result.playMode == QuizPlayMode.GUESS_CREATOR) {
            val modePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isLight) 0xFF7C4DFF.toInt() else 0xFF3DF5C2.toInt()
                textSize = 27f
                typeface = Typeface.create(tajawalTypeface, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("🔮 وضع التحدي العكسي (تخمين الإجابات)", CARD_WIDTH / 2f, 298f, modePaint)
        }

        // Names Pill
        val namesPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryTextColor
            textSize = 44f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${result.playerAName}  ×  ${result.playerBName}", CARD_WIDTH / 2f, 355f, namesPaint)

        // Circular Gauge
        val cx = CARD_WIDTH / 2f
        val cy = 595f
        val radius = 190f
        val ringRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 34f
            color = if (isLight) 0x2214122B else 0x22FFFFFF
        }
        canvas.drawOval(ringRect, trackPaint)

        val activeRingColor = when {
            result.percentage >= 80 -> 0xFFFFB703.toInt()
            result.percentage >= 60 -> 0xFF00C896.toInt()
            result.percentage >= 40 -> 0xFF7C4DFF.toInt()
            else -> 0xFFFF4D6D.toInt()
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
            color = primaryTextColor
            textSize = 112f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${result.percentage}%", cx, cy + 30f, percentPaint)

        val matchCountPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryTextColor
            textSize = 28f
            typeface = tajawalTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${result.matchesCount} من ${result.totalQuestions} تطابق", cx, cy + 84f, matchCountPaint)

        // Optional Reaction Sticker Badge
        if (sticker != CardReactionSticker.NONE) {
            val stickerRect = RectF(cx - 210f, 775f, cx + 210f, 838f)
            val stickerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (themeStyle) {
                    CardThemeStyle.NEON_BERRY -> 0xFFFF4D6D.toInt()
                    else -> 0xFF7C4DFF.toInt()
                }
            }
            canvas.drawRoundRect(stickerRect, 32f, 32f, stickerBgPaint)
            val stickerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 31f
                typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(sticker.labelAr, cx, 818f, stickerPaint)
        }

        // Chemistry Title & Subtitle
        val titleY = if (sticker != CardReactionSticker.NONE) 905f else 880f
        val chemTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when {
                isLight -> 0xFF7C4DFF.toInt()
                result.percentage >= 80 -> 0xFFFFB703.toInt()
                else -> 0xFF3DF5C2.toInt()
            }
            textSize = 50f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(result.chemistryTitle, cx, titleY, chemTitlePaint)

        val chemSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isLight) 0xFF3E3A5E.toInt() else 0xFFE6E4F5.toInt()
            textSize = 32f
            typeface = tajawalTypeface
        }
        drawCenteredWrappedText(canvas, result.chemistrySubtitle, chemSubPaint, 900, cx, titleY + 38f)

        // Breakdown Card
        val cardRect = RectF(72f, 1065f, CARD_WIDTH - 72f, 1765f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isLight) 0xFFFFFFFF.toInt() else 0xFFF9F8FF.toInt()
        }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

        val sectionHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF00C896.toInt()
            textSize = 36f
            typeface = Typeface.create(cairoTypeface, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val itemPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF14122B.toInt()
            textSize = 29f
            typeface = tajawalTypeface
            textAlign = Paint.Align.RIGHT
        }
        val rightEdge = CARD_WIDTH - 122f
        var cursorY = 1145f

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
            color = 0xFFFF4D6D.toInt()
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
            color = secondaryTextColor
            textSize = 30f
            typeface = tajawalTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("vibematch.app  •  تحدي تطابق الأجواء", cx, 1840f, footerPaint)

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
