package ui.tree

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.detc.uiviewer.UiAutomatorModel
import com.detc.uiviewer.tree.BasicTreeNode

private data class Bounds(
    val l: Float, val t: Float,
    val r: Float, val b: Float
) {
    val w get() = r - l
    val h get() = b - t
    val cx get() = (l + r) / 2f
    val cy get() = (t + b) / 2f
}

@Composable
fun ScreenshotView(
    painter: Painter,
    originalWidth: Int,
    originalHeight: Int,
    model: UiAutomatorModel?,
    selectedNode: BasicTreeNode?,
    hoverNode: BasicTreeNode?,
    onNodeClick: (BasicTreeNode) -> Unit,
    onNodeHover: (BasicTreeNode?) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color.Black)
            .border(width = Dp(1f), color = Color(0xFF444444))
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        val textMeasurer = rememberTextMeasurer()

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(model) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val position = event.changes.firstOrNull()?.position ?: continue

                            val (scale, offsetX, offsetY) = computeScaleAndOffset(
                                size.width.toFloat(), size.height.toFloat(),
                                originalWidth.toFloat(), originalHeight.toFloat()
                            )

                            val origX = ((position.x - offsetX) / scale).toInt()
                            val origY = ((position.y - offsetY) / scale).toInt()

                            if (origX < 0 || origY < 0 || origX > originalWidth || origY > originalHeight) {
                                onNodeHover(null)
                                continue
                            }

                            val action = event.changes.first()
                            val found = model?.updateSelectionForCoordinates(origX, origY)
                            if (found != null) {
                                onNodeHover(found)
                                if (action.pressed && !action.previousPressed) {
                                    onNodeClick(found)
                                }
                            } else if (!action.pressed) {
                                onNodeHover(null)
                            }
                        }
                    }
                }
        ) {
            val (scale, offsetX, offsetY) = computeScaleAndOffset(
                size.width, size.height,
                originalWidth.toFloat(), originalHeight.toFloat()
            )

            val sel = selectedNode?.toBounds(scale, offsetX, offsetY)
            val hov = hoverNode?.toBounds(scale, offsetX, offsetY)
            val same = sel != null && hov != null &&
                       sel.l == hov.l && sel.t == hov.t && sel.r == hov.r && sel.b == hov.b

            val extendDash = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
            val measureDash = PathEffect.dashPathEffect(floatArrayOf(5f, 3f))

            val selExtendColor = Color(0x554CAF50)
            val hovExtendColor = Color(0x55FFEB3B)
            val selFrameColor = Color(0xFF4CAF50)
            val hovFrameColor = Color(0xFFFFEB3B)
            val measureColor = Color(0xFF00E5FF)

            if (hov != null && !same) {
                drawExtendLines(hov, hovExtendColor, extendDash, size)
                drawHoverFrame(hov, hovFrameColor)
            }

            if (sel != null) {
                drawExtendLines(sel, selExtendColor, extendDash, size)
                drawSelectedFrame(sel, selFrameColor)
                drawOwnSizeLabels(sel, textMeasurer)

                if (hov != null && !same) {
                    drawMeasureLines(sel, hov, measureColor, measureDash, textMeasurer, size)
                }
            }
        }
    }
}

private fun BasicTreeNode.toBounds(scale: Float, ox: Float, oy: Float): Bounds? {
    if (width <= 0 && height <= 0) return null
    return Bounds(
        l = ox + x * scale,
        t = oy + y * scale,
        r = ox + (x + width) * scale,
        b = oy + (y + height) * scale
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawExtendLines(
    b: Bounds, color: Color, dash: PathEffect, canvasSize: Size
) {
    drawLine(color, Offset(b.l, b.t), Offset(b.l, 0f), 1f, pathEffect = dash)
    drawLine(color, Offset(b.l, b.b), Offset(b.l, canvasSize.height), 1f, pathEffect = dash)
    drawLine(color, Offset(b.r, b.t), Offset(b.r, 0f), 1f, pathEffect = dash)
    drawLine(color, Offset(b.r, b.b), Offset(b.r, canvasSize.height), 1f, pathEffect = dash)
    drawLine(color, Offset(b.l, b.t), Offset(0f, b.t), 1f, pathEffect = dash)
    drawLine(color, Offset(b.r, b.t), Offset(canvasSize.width, b.t), 1f, pathEffect = dash)
    drawLine(color, Offset(b.l, b.b), Offset(0f, b.b), 1f, pathEffect = dash)
    drawLine(color, Offset(b.r, b.b), Offset(canvasSize.width, b.b), 1f, pathEffect = dash)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSelectedFrame(b: Bounds, color: Color) {
    drawRect(color = Color(0x224CAF50), topLeft = Offset(b.l, b.t), size = Size(b.w, b.h))
    drawRect(color = color, topLeft = Offset(b.l, b.t), size = Size(b.w, b.h), style = Stroke(width = 3f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHoverFrame(b: Bounds, color: Color) {
    drawRect(color = Color(0x22FFEB3B), topLeft = Offset(b.l, b.t), size = Size(b.w, b.h))
    drawRect(color = color, topLeft = Offset(b.l, b.t), size = Size(b.w, b.h), style = Stroke(width = 2f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOwnSizeLabels(
    b: Bounds, textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val textStyle = TextStyle(color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    val padX = 4f
    val padY = 2f

    val wStr = b.w.toInt().toString()
    val wTm = textMeasurer.measure(text = wStr, style = textStyle)
    val wLabelW = wTm.size.width.toFloat() + padX * 2
    val wLabelH = wTm.size.height.toFloat() + padY * 2
    drawRoundRect(
        color = Color(0xFF4CAF50),
        topLeft = Offset(b.cx - wLabelW / 2f, b.t - wLabelH - 3f),
        size = Size(wLabelW, wLabelH),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawText(
        textMeasurer = textMeasurer, text = wStr, style = textStyle,
        topLeft = Offset(b.cx - wLabelW / 2f + padX, b.t - wLabelH - 3f + padY)
    )

    val hStr = b.h.toInt().toString()
    val hTm = textMeasurer.measure(text = hStr, style = textStyle)
    val hLabelW = hTm.size.width.toFloat() + padX * 2
    val hLabelH = hTm.size.height.toFloat() + padY * 2
    val hLabelLeft = if (b.l - hLabelW - 3f >= 0f) b.l - hLabelW - 3f else b.r + 3f
    drawRoundRect(
        color = Color(0xFF4CAF50),
        topLeft = Offset(hLabelLeft, b.cy - hLabelH / 2f),
        size = Size(hLabelW, hLabelH),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawText(
        textMeasurer = textMeasurer, text = hStr, style = textStyle,
        topLeft = Offset(hLabelLeft + padX, b.cy - hLabelH / 2f + padY)
    )
}

/**
 * 从 dist_draw.md 提炼的规则:
 *
 *  === X 方向 (水平距离线) ===
 *
 *  1. hov 严格在 sel 右边 (hov.l > sel.r):
 *     画 sel右边 → hov左边, 锚定 Y = sel.cy
 *
 *  2. hov 严格在 sel 左边 (hov.r < sel.l):
 *     画 sel左边 → hov右边, 锚定 Y = sel.cy
 *
 *  3. 边缘紧贴 (hov.l == sel.r 或 hov.r == sel.l):
 *     不画 (距离=0)
 *
 *  4. X 有交集 (交叉 / 互相包含 / 完全包含):
 *     - sel.l != hov.l → 画 sel左边 → hov左边, 锚定 Y = sel.cy
 *     - sel.r != hov.r → 画 sel右边 → hov右边, 锚定 Y = sel.cy
 *
 *  === Y 方向 (垂直距离线, 完全对称) ===
 *
 *  1. hov 严格在 sel 下方 (hov.t > sel.b):
 *     画 sel下边 → hov上边, 锚定 X = sel.cx
 *
 *  2. hov 严格在 sel 上方 (hov.b < sel.t):
 *     画 sel上边 → hov下边, 锚定 X = sel.cx
 *
 *  3. 边缘紧贴 (hov.t == sel.b 或 hov.b == sel.t):
 *     不画 (距离=0)
 *
 *  4. Y 有交集 (交叉 / 互相包含 / 完全包含):
 *     - sel.t != hov.t → 画 sel上边 → hov上边, 锚定 X = sel.cx
 *     - sel.b != hov.b → 画 sel下边 → hov下边, 锚定 X = sel.cx
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMeasureLines(
    sel: Bounds, hov: Bounds,
    color: Color, dash: PathEffect,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    canvasSize: Size
) {
    val textStyle = TextStyle(color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    val padX = 4f
    val padY = 2f

    val midY = sel.cy
    val midX = sel.cx

    // ========== X 方向 ==========
    val xSeparatedRight = hov.l > sel.r
    val xSeparatedLeft  = hov.r < sel.l
    val xTouching       = hov.l == sel.r || hov.r == sel.l

    if (xSeparatedRight) {
        val dist = (hov.l - sel.r).toInt()
        if (dist > 0) drawMeasureH(sel.r, hov.l, midY, dist, color, dash, textMeasurer, textStyle, padX, padY, canvasSize)
    } else if (xSeparatedLeft) {
        val dist = (sel.l - hov.r).toInt()
        if (dist > 0) drawMeasureH(hov.r, sel.l, midY, dist, color, dash, textMeasurer, textStyle, padX, padY, canvasSize)
    } else if (!xTouching) {
        if (sel.l != hov.l) {
            val dist = Math.abs(sel.l - hov.l).toInt()
            if (dist > 0) {
                val x1 = minOf(sel.l, hov.l)
                val x2 = maxOf(sel.l, hov.l)
                drawMeasureH(x1, x2, midY, dist, color, dash, textMeasurer, textStyle, padX, padY, canvasSize)
            }
        }
        if (sel.r != hov.r) {
            val dist = Math.abs(sel.r - hov.r).toInt()
            if (dist > 0) {
                val x1 = minOf(sel.r, hov.r)
                val x2 = maxOf(sel.r, hov.r)
                drawMeasureH(x1, x2, midY, dist, color, dash, textMeasurer, textStyle, padX, padY, canvasSize)
            }
        }
    }

    // ========== Y 方向 ==========
    val ySeparatedBottom = hov.t > sel.b
    val ySeparatedTop    = hov.b < sel.t
    val yTouching        = hov.t == sel.b || hov.b == sel.t

    if (ySeparatedBottom) {
        val dist = (hov.t - sel.b).toInt()
        if (dist > 0) drawMeasureV(sel.b, hov.t, midX, dist, color, dash, textMeasurer, textStyle, padX, padY, canvasSize)
    } else if (ySeparatedTop) {
        val dist = (sel.t - hov.b).toInt()
        if (dist > 0) drawMeasureV(hov.b, sel.t, midX, dist, color, dash, textMeasurer, textStyle, padX, padY, canvasSize)
    } else if (!yTouching) {
        if (sel.t != hov.t) {
            val dist = Math.abs(sel.t - hov.t).toInt()
            if (dist > 0) {
                val y1 = minOf(sel.t, hov.t)
                val y2 = maxOf(sel.t, hov.t)
                drawMeasureV(y1, y2, midX, dist, color, dash, textMeasurer, textStyle, padX, padY, canvasSize)
            }
        }
        if (sel.b != hov.b) {
            val dist = Math.abs(sel.b - hov.b).toInt()
            if (dist > 0) {
                val y1 = minOf(sel.b, hov.b)
                val y2 = maxOf(sel.b, hov.b)
                drawMeasureV(y1, y2, midX, dist, color, dash, textMeasurer, textStyle, padX, padY, canvasSize)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMeasureH(
    x1: Float, x2: Float, lineY: Float, value: Int,
    color: Color, dash: PathEffect,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    textStyle: TextStyle, padX: Float, padY: Float, canvasSize: Size
) {
    drawLine(color, Offset(x1, lineY), Offset(x2, lineY), 2f, pathEffect = dash)
    drawLine(color, Offset(x1, lineY - 5f), Offset(x1, lineY + 5f), 2f)
    drawLine(color, Offset(x2, lineY - 5f), Offset(x2, lineY + 5f), 2f)

    val tm = textMeasurer.measure(text = value.toString(), style = textStyle)
    val lw = tm.size.width.toFloat() + padX * 2
    val lh = tm.size.height.toFloat() + padY * 2
    val cx = (x1 + x2) / 2f

    var labelTop = lineY - lh - 6f
    var labelLeft = cx - lw / 2f
    if (labelTop < 0f) labelTop = lineY + 6f
    if (labelLeft < 0f) labelLeft = 0f
    if (labelLeft + lw > canvasSize.width) labelLeft = canvasSize.width - lw

    drawRoundRect(
        color = color, topLeft = Offset(labelLeft, labelTop),
        size = Size(lw, lh), cornerRadius = CornerRadius(2f, 2f)
    )
    drawText(
        textMeasurer = textMeasurer, text = value.toString(), style = textStyle,
        topLeft = Offset(labelLeft + padX, labelTop + padY)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMeasureV(
    y1: Float, y2: Float, lineX: Float, value: Int,
    color: Color, dash: PathEffect,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    textStyle: TextStyle, padX: Float, padY: Float, canvasSize: Size
) {
    drawLine(color, Offset(lineX, y1), Offset(lineX, y2), 2f, pathEffect = dash)
    drawLine(color, Offset(lineX - 5f, y1), Offset(lineX + 5f, y1), 2f)
    drawLine(color, Offset(lineX - 5f, y2), Offset(lineX + 5f, y2), 2f)

    val tm = textMeasurer.measure(text = value.toString(), style = textStyle)
    val lw = tm.size.width.toFloat() + padX * 2
    val lh = tm.size.height.toFloat() + padY * 2
    val cy = (y1 + y2) / 2f

    var labelLeft = lineX + 6f
    var labelTop = cy - lh / 2f
    if (labelLeft + lw > canvasSize.width) labelLeft = lineX - lw - 6f
    if (labelTop < 0f) labelTop = 0f
    if (labelTop + lh > canvasSize.height) labelTop = canvasSize.height - lh

    drawRoundRect(
        color = color, topLeft = Offset(labelLeft, labelTop),
        size = Size(lw, lh), cornerRadius = CornerRadius(2f, 2f)
    )
    drawText(
        textMeasurer = textMeasurer, text = value.toString(), style = textStyle,
        topLeft = Offset(labelLeft + padX, labelTop + padY)
    )
}

private fun computeScaleAndOffset(
    canvasW: Float, canvasH: Float,
    imgW: Float, imgH: Float
): Triple<Float, Float, Float> {
    if (imgW == 0f || imgH == 0f) return Triple(1f, 0f, 0f)
    val scale = minOf(canvasW / imgW, canvasH / imgH)
    val displayW = imgW * scale
    val displayH = imgH * scale
    val offsetX = (canvasW - displayW) / 2f
    val offsetY = (canvasH - displayH) / 2f
    return Triple(scale, offsetX, offsetY)
}
