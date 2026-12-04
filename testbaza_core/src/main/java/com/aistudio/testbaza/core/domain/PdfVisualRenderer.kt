package com.aistudio.testbaza.core.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

object PdfVisualRenderer {

    private const val TARGET_PAGE_WIDTH_PX = 1480f
    private const val MAX_PAGE_BITMAP_DIM = 2400

    /**
     * Renders only the question regions that contain diagrams, formulas, tables, or embedded images
     * into crisp white-backed PNG files under app-private storage (`filesDir/question_images/`).
     * Returns a map from question list index to the saved PNG file path.
     */
    fun renderRegionsToFiles(
        context: Context,
        pdfBytes: ByteArray,
        bankKey: String,
        questions: List<ParsedQuestion>,
    ): Map<Int, String> {
        val indexedWithRegions = questions.withIndex().filter { it.value.visualRegion != null }
        if (indexedWithRegions.isEmpty()) return emptyMap()

        val imagesDir = File(context.filesDir, "question_images").apply { mkdirs() }
        val resultPaths = mutableMapOf<Int, String>()
        var tempPdf: File? = null

        runCatching {
            tempPdf = File.createTempFile("tb_pdf_", ".pdf", context.cacheDir).apply {
                writeBytes(pdfBytes)
            }
            val pfd = ParcelFileDescriptor.open(tempPdf, ParcelFileDescriptor.MODE_READ_ONLY)
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val groupedByPage = indexedWithRegions.groupBy { it.value.visualRegion!!.pageIndex }
                    for ((pageIndex, itemsOnPage) in groupedByPage) {
                        if (pageIndex < 0 || pageIndex >= renderer.pageCount) continue
                        renderer.openPage(pageIndex).use { page ->
                            val scale = (TARGET_PAGE_WIDTH_PX / page.width.coerceAtLeast(1))
                                .coerceIn(1.5f, 3.0f)
                            var renderW = (page.width * scale).roundToInt().coerceAtLeast(200)
                            var renderH = (page.height * scale).roundToInt().coerceAtLeast(200)
                            if (maxOf(renderW, renderH) > MAX_PAGE_BITMAP_DIM) {
                                val clampRatio = MAX_PAGE_BITMAP_DIM.toFloat() / maxOf(renderW, renderH).toFloat()
                                renderW = (renderW * clampRatio).roundToInt().coerceAtLeast(100)
                                renderH = (renderH * clampRatio).roundToInt().coerceAtLeast(100)
                            }

                            val pageBitmap = Bitmap.createBitmap(renderW, renderH, Bitmap.Config.ARGB_8888)
                            try {
                                Canvas(pageBitmap).drawColor(Color.WHITE)
                                page.render(pageBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                                for ((qListIdx, parsedQ) in itemsOnPage) {
                                    val region = parsedQ.visualRegion ?: continue
                                    val cropLeft = (region.leftNorm * renderW).roundToInt().coerceIn(0, renderW - 2)
                                    val cropTop = (region.topNorm * renderH).roundToInt().coerceIn(0, renderH - 2)
                                    val cropRight = (region.rightNorm * renderW).roundToInt().coerceIn(cropLeft + 2, renderW)
                                    val cropBottom = (region.bottomNorm * renderH).roundToInt().coerceIn(cropTop + 2, renderH)
                                    val cropW = (cropRight - cropLeft).coerceAtLeast(2)
                                    val cropH = (cropBottom - cropTop).coerceAtLeast(2)

                                    val cropped = Bitmap.createBitmap(pageBitmap, cropLeft, cropTop, cropW, cropH)
                                    try {
                                        val outFile = File(imagesDir, "${bankKey}_q${qListIdx}_${parsedQ.questionNumber}.png")
                                        FileOutputStream(outFile).use { fos ->
                                            cropped.compress(Bitmap.CompressFormat.PNG, 100, fos)
                                        }
                                        resultPaths[qListIdx] = outFile.absolutePath
                                    } finally {
                                        cropped.recycle()
                                    }
                                }
                            } finally {
                                pageBitmap.recycle()
                            }
                        }
                    }
                }
            }
        }

        runCatching { tempPdf?.delete() }
        return resultPaths
    }

    fun deleteImageFiles(paths: Collection<String?>) {
        paths.forEach { raw ->
            if (!raw.isNullOrBlank()) {
                runCatching { File(raw).delete() }
            }
        }
    }
}
