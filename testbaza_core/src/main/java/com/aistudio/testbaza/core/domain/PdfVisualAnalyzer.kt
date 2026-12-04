package com.aistudio.testbaza.core.domain

import com.tom_roush.pdfbox.contentstream.PDFStreamEngine
import com.tom_roush.pdfbox.contentstream.operator.Operator
import com.tom_roush.pdfbox.contentstream.operator.state.Concatenate
import com.tom_roush.pdfbox.contentstream.operator.state.Restore
import com.tom_roush.pdfbox.contentstream.operator.state.Save
import com.tom_roush.pdfbox.contentstream.operator.state.SetMatrix
import com.tom_roush.pdfbox.cos.COSBase
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.cos.COSNumber
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.graphics.form.PDFormXObject
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import com.tom_roush.pdfbox.util.Matrix
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class PdfVisualRegion(
    val pageIndex: Int,
    val leftNorm: Float,
    val topNorm: Float,
    val rightNorm: Float,
    val bottomNorm: Float,
    val hasRasterImage: Boolean = false,
)

internal data class PdfGraphicPrimitive(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val kind: Kind,
    val colorRgb: Int,
    val imageSig: String = "",
    val isRotated: Boolean = false,
) {
    enum class Kind {
        STROKE_SHAPE,
        FILL_SHAPE,
        IMAGE,
    }

    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
}

internal data class PdfPageVisualData(
    val pageIndex: Int,
    val displayWidth: Float,
    val displayHeight: Float,
    val primitives: List<PdfGraphicPrimitive>,
)

internal object PdfVisualAnalyzer {

    fun collectPageVisualData(pageIndex: Int, page: PDPage): PdfPageVisualData {
        val cropBox = page.cropBox ?: page.mediaBox
        val pageWidth = cropBox.width.coerceAtLeast(1f)
        val pageHeight = cropBox.height.coerceAtLeast(1f)
        val rotation = ((page.rotation % 360) + 360) % 360
        val dispW = if (rotation == 90 || rotation == 270) pageHeight else pageWidth
        val dispH = if (rotation == 90 || rotation == 270) pageWidth else pageHeight

        val primitives = mutableListOf<PdfGraphicPrimitive>()

        fun ctmTransform(ctm: Matrix, ux: Float, uy: Float): Pair<Float, Float> {
            val px = ux * ctm.getValue(0, 0) + uy * ctm.getValue(1, 0) + ctm.getValue(2, 0)
            val py = ux * ctm.getValue(0, 1) + uy * ctm.getValue(1, 1) + ctm.getValue(2, 1)
            return px to py
        }

        fun toDisplayPoint(pdfX: Float, pdfY: Float): Pair<Float, Float> {
            val rx = pdfX - cropBox.lowerLeftX
            val ry = pdfY - cropBox.lowerLeftY
            return when (rotation) {
                90 -> ry to rx
                180 -> (pageWidth - rx) to ry
                270 -> (pageHeight - ry) to (pageWidth - rx)
                else -> rx to (pageHeight - ry)
            }
        }

        val engine = object : PDFStreamEngine() {
            private var minX = Float.POSITIVE_INFINITY
            private var maxX = Float.NEGATIVE_INFINITY
            private var minY = Float.POSITIVE_INFINITY
            private var maxY = Float.NEGATIVE_INFINITY
            private var pointCount = 0

            init {
                addOperator(Concatenate())
                addOperator(Save())
                addOperator(Restore())
                addOperator(SetMatrix())
            }

            private fun resetPath() {
                minX = Float.POSITIVE_INFINITY
                maxX = Float.NEGATIVE_INFINITY
                minY = Float.POSITIVE_INFINITY
                maxY = Float.NEGATIVE_INFINITY
                pointCount = 0
            }

            private fun recordUserPoint(ux: Float, uy: Float) {
                val ctm = graphicsState.currentTransformationMatrix
                val (px, py) = ctmTransform(ctm, ux, uy)
                val (dx, dy) = toDisplayPoint(px, py)
                minX = min(minX, dx)
                maxX = max(maxX, dx)
                minY = min(minY, dy)
                maxY = max(maxY, dy)
                pointCount++
            }

            private fun emitPath(isStroke: Boolean, isFilledOnly: Boolean) {
                if (pointCount >= 2 && minX.isFinite() && maxX.isFinite() && minY.isFinite() && maxY.isFinite()) {
                    val w = (maxX - minX).coerceAtLeast(0f)
                    val h = (maxY - minY).coerceAtLeast(0f)
                    val isFullPage = w > dispW * 0.88f && h > dispH * 0.88f
                    if ((w >= 2f || h >= 2f) && !isFullPage) {
                        val colorRgb = runCatching {
                            if (isStroke) graphicsState.strokingColor.toRGB()
                            else graphicsState.nonStrokingColor.toRGB()
                        }.getOrDefault(0)
                        primitives.add(
                            PdfGraphicPrimitive(
                                left = minX,
                                top = minY,
                                right = maxX,
                                bottom = maxY,
                                kind = if (isFilledOnly) PdfGraphicPrimitive.Kind.FILL_SHAPE else PdfGraphicPrimitive.Kind.STROKE_SHAPE,
                                colorRgb = colorRgb,
                            )
                        )
                    }
                }
                resetPath()
            }

            private fun numArg(operands: List<COSBase>, idx: Int): Float? =
                (operands.getOrNull(idx) as? COSNumber)?.floatValue()

            override fun processOperator(operator: Operator, operands: List<COSBase>) {
                val name = operator.name
                when (name) {
                    "q", "Q", "cm", "Tm" -> super.processOperator(operator, operands)
                    "m", "l" -> {
                        val x = numArg(operands, 0)
                        val y = numArg(operands, 1)
                        if (x != null && y != null) recordUserPoint(x, y)
                    }
                    "c" -> {
                        val x1 = numArg(operands, 0)
                        val y1 = numArg(operands, 1)
                        val x2 = numArg(operands, 2)
                        val y2 = numArg(operands, 3)
                        val x3 = numArg(operands, 4)
                        val y3 = numArg(operands, 5)
                        if (x1 != null && y1 != null) recordUserPoint(x1, y1)
                        if (x2 != null && y2 != null) recordUserPoint(x2, y2)
                        if (x3 != null && y3 != null) recordUserPoint(x3, y3)
                    }
                    "v", "y" -> {
                        val x1 = numArg(operands, 0)
                        val y1 = numArg(operands, 1)
                        val x2 = numArg(operands, 2)
                        val y2 = numArg(operands, 3)
                        if (x1 != null && y1 != null) recordUserPoint(x1, y1)
                        if (x2 != null && y2 != null) recordUserPoint(x2, y2)
                    }
                    "re" -> {
                        val x = numArg(operands, 0)
                        val y = numArg(operands, 1)
                        val w = numArg(operands, 2)
                        val h = numArg(operands, 3)
                        if (x != null && y != null && w != null && h != null) {
                            recordUserPoint(x, y)
                            recordUserPoint(x + w, y)
                            recordUserPoint(x, y + h)
                            recordUserPoint(x + w, y + h)
                        }
                    }
                    "S", "s" -> emitPath(isStroke = true, isFilledOnly = false)
                    "f", "F", "f*" -> emitPath(isStroke = false, isFilledOnly = true)
                    "B", "B*", "b", "b*" -> emitPath(isStroke = true, isFilledOnly = false)
                    "n" -> resetPath()
                    "Do" -> {
                        val xObjName = operands.firstOrNull() as? COSName ?: return
                        val xObj = resources?.getXObject(xObjName) ?: return
                        when (xObj) {
                            is PDImageXObject -> {
                                val ctm = graphicsState.currentTransformationMatrix
                                val corners = listOf(
                                    ctmTransform(ctm, 0f, 0f),
                                    ctmTransform(ctm, 1f, 0f),
                                    ctmTransform(ctm, 0f, 1f),
                                    ctmTransform(ctm, 1f, 1f),
                                )
                                val dispPts = corners.map { toDisplayPoint(it.first, it.second) }
                                val left = dispPts.minOf { it.first }
                                val right = dispPts.maxOf { it.first }
                                val top = dispPts.minOf { it.second }
                                val bottom = dispPts.maxOf { it.second }
                                val w = right - left
                                val h = bottom - top
                                val sx = abs(ctm.getValue(0, 0))
                                val sy = abs(ctm.getValue(1, 1))
                                val shX = abs(ctm.getValue(1, 0))
                                val shY = abs(ctm.getValue(0, 1))
                                val maxScale = max(max(sx, sy), max(shX, shY)).coerceAtLeast(1f)
                                val hasDiagonalShear = (shX > maxScale * 0.15f && sx > maxScale * 0.15f) ||
                                    (shY > maxScale * 0.15f && sy > maxScale * 0.15f)
                                val isFullPage = w > dispW * 0.88f && h > dispH * 0.88f
                                if (w >= 14f && h >= 14f && !isFullPage) {
                                    primitives.add(
                                        PdfGraphicPrimitive(
                                            left = left,
                                            top = top,
                                            right = right,
                                            bottom = bottom,
                                            kind = PdfGraphicPrimitive.Kind.IMAGE,
                                            colorRgb = 0,
                                            imageSig = "${xObj.width}x${xObj.height}",
                                            isRotated = hasDiagonalShear,
                                        )
                                    )
                                }
                            }
                            is PDFormXObject -> {
                                runCatching { showForm(xObj) }
                            }
                        }
                    }
                    "rg" -> {
                        val r = numArg(operands, 0)
                        val g = numArg(operands, 1)
                        val b = numArg(operands, 2)
                        if (r != null && g != null && b != null) {
                            runCatching { super.processOperator(operator, operands) }
                        }
                    }
                    else -> {
                        // Ignore operators unrelated to geometric/image bounds
                    }
                }
            }
        }

        runCatching { engine.processPage(page) }
        return PdfPageVisualData(
            pageIndex = pageIndex,
            displayWidth = dispW,
            displayHeight = dispH,
            primitives = primitives,
        )
    }

    /**
     * Removes rotated diagonal watermarks, vector primitives inside those watermark frames,
     * and identical repeating header/footer/logo graphics appearing across >= 3 pages.
     */
    fun filterNonWatermarkPrimitives(pages: List<PdfPageVisualData>): Map<Int, List<PdfGraphicPrimitive>> {
        if (pages.isEmpty()) return emptyMap()
        val repeatedSignatures = mutableMapOf<String, Int>()
        if (pages.size >= 3) {
            for (p in pages) {
                val perPageSet = p.primitives.mapTo(mutableSetOf()) { quantizeSignature(it) }
                perPageSet.forEach { sig ->
                    repeatedSignatures[sig] = (repeatedSignatures[sig] ?: 0) + 1
                }
            }
        }
        val minRepeatThreshold = maxOf(3, (pages.size + 1) / 2)

        return pages.associate { page ->
            val watermarkBoxes = page.primitives.filter { it.kind == PdfGraphicPrimitive.Kind.IMAGE && it.isRotated }
            val filtered = page.primitives.filter { prim ->
                if (prim.kind == PdfGraphicPrimitive.Kind.IMAGE && prim.isRotated) {
                    return@filter false
                }
                if ((repeatedSignatures[quantizeSignature(prim)] ?: 0) >= minRepeatThreshold) {
                    return@filter false
                }
                val insideWatermarkBox = watermarkBoxes.any { wb ->
                    prim.left >= wb.left - 10f &&
                        prim.right <= wb.right + 10f &&
                        prim.top >= wb.top - 10f &&
                        prim.bottom <= wb.bottom + 10f
                }
                !insideWatermarkBox
            }
            page.pageIndex to filtered
        }
    }

    fun hasSignificantVisualContent(
        primitivesInRegion: List<PdfGraphicPrimitive>,
        optionsStartBelowRegion: Boolean,
        hasMathOrSpecialGlyphs: Boolean,
    ): Boolean {
        if (primitivesInRegion.isEmpty()) return false

        // 1. Unrotated embedded raster image (e.g. Q28 cryptarithm + choices)
        val hasRasterImage = primitivesInRegion.any {
            it.kind == PdfGraphicPrimitive.Kind.IMAGE && !it.isRotated && it.width >= 28f && it.height >= 22f
        }
        if (hasRasterImage) return true

        // 2. Stroked geometry / coordinate axes / shapes
        val strokes = primitivesInRegion.filter { it.kind == PdfGraphicPrimitive.Kind.STROKE_SHAPE }
        if (strokes.any { (it.height >= 12f && it.width >= 10f) || it.height >= 14f }) {
            return true
        }
        val nonFlatOrVerticalStrokes = strokes.any { it.height >= 4f }
        if (strokes.size >= 2 && nonFlatOrVerticalStrokes) {
            val sW = strokes.maxOf { it.right } - strokes.minOf { it.left }
            val sH = strokes.maxOf { it.bottom } - strokes.minOf { it.top }
            if (sW >= 16f && sH >= 16f) return true
        }

        // 3. Word tables / grids drawn as thin filled border lines
        val thinLines = primitivesInRegion.filter { prim ->
            val minDim = min(prim.width, prim.height)
            val maxDim = max(prim.width, prim.height)
            minDim <= 3.5f && maxDim >= 8f
        }
        if (thinLines.size >= 4) {
            val horizCount = thinLines.count { it.width >= 8f && it.height <= 3.5f }
            val vertCount = thinLines.count { it.height >= 8f && it.width <= 3.5f }
            val spanW = thinLines.maxOf { it.right } - thinLines.minOf { it.left }
            val spanH = thinLines.maxOf { it.bottom } - thinLines.minOf { it.top }
            if ((horizCount >= 2 && vertCount >= 2) || (spanW >= 20f && spanH >= 18f && vertCount >= 1)) {
                return true
            }
        }

        // 4. Stacked fraction / formula clusters when options sit strictly below and stem contains math cues
        if (optionsStartBelowRegion && hasMathOrSpecialGlyphs) {
            val fractionBars = primitivesInRegion.filter {
                it.kind == PdfGraphicPrimitive.Kind.FILL_SHAPE && it.width in 4f..28f && it.height <= 2.5f
            }
            if (fractionBars.size >= 2) {
                val barSpanH = fractionBars.maxOf { it.bottom } - fractionBars.minOf { it.top }
                if (barSpanH >= 14f) return true
            }
        }

        return false
    }

    private fun quantizeSignature(prim: PdfGraphicPrimitive): String {
        val l = (prim.left / 6f).roundToInt()
        val t = (prim.top / 6f).roundToInt()
        val w = (prim.width / 6f).roundToInt()
        val h = (prim.height / 6f).roundToInt()
        return "${prim.kind.name}:$l:$t:$w:$h:${prim.imageSig}"
    }

    fun debugSummaryForDocument(doc: PDDocument, maxPages: Int = 8): String = buildString {
        val pages = (0 until minOf(doc.numberOfPages, maxPages)).map { idx ->
            collectPageVisualData(idx, doc.getPage(idx))
        }
        val filteredMap = filterNonWatermarkPrimitives(pages)
        for (page in pages) {
            val prims = filteredMap[page.pageIndex].orEmpty()
            val imgs = prims.filter { it.kind == PdfGraphicPrimitive.Kind.IMAGE }
            val strokes = prims.count { it.kind == PdfGraphicPrimitive.Kind.STROKE_SHAPE }
            val fills = prims.count { it.kind == PdfGraphicPrimitive.Kind.FILL_SHAPE }
            appendLine("  p${page.pageIndex + 1} (filtered): total=${prims.size} img=${imgs.size} stroke=$strokes fill=$fills")
            imgs.forEach { p ->
                appendLine("    IMAGE[${p.imageSig} rot=${p.isRotated}] x=[${p.left.toInt()}..${p.right.toInt()}] y=[${p.top.toInt()}..${p.bottom.toInt()}]")
            }
        }
    }
}
