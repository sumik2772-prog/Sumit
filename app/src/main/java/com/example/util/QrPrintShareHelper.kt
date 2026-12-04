package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object QrPrintShareHelper {

    fun renderBrandedTableQrCard(
        restaurantName: String,
        tableName: String,
        qrBitmap: Bitmap
    ): Bitmap {
        val width = 760
        val height = 960
        val card = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(card)
        canvas.drawColor(Color.WHITE)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF6B2C")
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        canvas.drawRoundRect(RectF(20f, 20f, width - 20f, height - 20f), 36f, 36f, borderPaint)

        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFF1EA")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(44f, 44f, width - 44f, 180f), 24f, 24f, headerBgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F2937")
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(restaurantName.ifBlank { "SRGO" }, width / 2f, 108f, titlePaint)

        val tablePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(tableName, width / 2f, 160f, tablePaint)

        val qrTargetSize = 540
        val qrLeft = (width - qrTargetSize) / 2f
        val qrTop = 225f
        val destRect = RectF(qrLeft, qrTop, qrLeft + qrTargetSize, qrTop + qrTargetSize)
        canvas.drawBitmap(qrBitmap, null, destRect, Paint(Paint.FILTER_BITMAP_FLAG))

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F2937")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Scan QR to View Menu & Order", width / 2f, 835f, footerPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6B7280")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Powered by SRGO", width / 2f, 885f, brandPaint)

        return card
    }

    suspend fun shareTableQrImage(
        context: Context,
        restaurantName: String,
        tableName: String,
        tableLink: String,
        qrBitmap: Bitmap,
        whatsappOnly: Boolean = false
    ): Boolean {
        val shareIntent = withContext(Dispatchers.IO) {
            runCatching {
                val cardBitmap = withContext(Dispatchers.Default) {
                    renderBrandedTableQrCard(restaurantName, tableName, qrBitmap)
                }
                val outFile = try {
                    val cacheDir = File(context.cacheDir, "qr_codes").apply { mkdirs() }
                    pruneOldQrFiles(cacheDir)
                    val safeFileName = tableName.lowercase()
                        .replace(Regex("[^a-z0-9]+"), "_")
                        .trim('_')
                        .ifEmpty { "table" }
                    File(cacheDir, "srgo_${safeFileName}_qr.png").also { target ->
                        FileOutputStream(target).use { stream ->
                            cardBitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
                        }
                    }
                } finally {
                    cardBitmap.recycle()
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )

                Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "$restaurantName - $tableName Menu QR")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "$restaurantName • $tableName Menu QR\nस्कैन करें या लिंक खोलें: $tableLink"
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }.getOrNull()
        } ?: return false

        return withContext(Dispatchers.Main) {
            runCatching {
                if (whatsappOnly) {
                    val waPackage = when {
                        UpiHelper.isPackageInstalled(context, "com.whatsapp") -> "com.whatsapp"
                        UpiHelper.isPackageInstalled(context, "com.whatsapp.w4b") -> "com.whatsapp.w4b"
                        else -> null
                    }
                    if (waPackage != null) {
                        shareIntent.setPackage(waPackage)
                        context.startActivity(shareIntent)
                        return@runCatching true
                    }
                }

                val chooser = Intent.createChooser(shareIntent, "$tableName QR शेयर करें")
                context.startActivity(chooser)
                true
            }.getOrDefault(false)
        }
    }

    suspend fun printTableQrCode(
        context: Context,
        restaurantName: String,
        tableName: String,
        qrBitmap: Bitmap
    ): Boolean {
        val activity = context.findActivity() ?: return false
        val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        val cardBitmap = withContext(Dispatchers.Default) {
            renderBrandedTableQrCard(restaurantName, tableName, qrBitmap)
        }
        val jobName = "SRGO_${tableName}_QR"

        val adapter = object : PrintDocumentAdapter() {
            private var attributes: PrintAttributes? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                attributes = newAttributes
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val attrs = attributes ?: PrintAttributes.Builder().build()
                val pdf = PrintedPdfDocument(activity, attrs)
                try {
                    val page = pdf.startPage(0)
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        pdf.close()
                        return
                    }
                    val canvas = page.canvas
                    val pageWidth = canvas.width.toFloat()
                    val pageHeight = canvas.height.toFloat()
                    val margin = 48f
                    val availableW = (pageWidth - margin * 2).coerceAtLeast(100f)
                    val availableH = (pageHeight - margin * 2).coerceAtLeast(100f)
                    val scale = minOf(availableW / cardBitmap.width, availableH / cardBitmap.height)
                    val drawW = cardBitmap.width * scale
                    val drawH = cardBitmap.height * scale
                    val left = (pageWidth - drawW) / 2f
                    val top = (pageHeight - drawH) / 2f
                    canvas.drawBitmap(
                        cardBitmap,
                        null,
                        RectF(left, top, left + drawW, top + drawH),
                        Paint(Paint.FILTER_BITMAP_FLAG)
                    )
                    pdf.finishPage(page)
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    pdf.close()
                }
            }

            override fun onFinish() {
                if (!cardBitmap.isRecycled) {
                    cardBitmap.recycle()
                }
            }
        }

        return withContext(Dispatchers.Main) {
            printManager.print(jobName, adapter, null)
            true
        }
    }

    private fun pruneOldQrFiles(cacheDir: File, maxKeep: Int = 12) {
        val files = cacheDir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        if (files.size > maxKeep) {
            files.drop(maxKeep).forEach { it.delete() }
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
