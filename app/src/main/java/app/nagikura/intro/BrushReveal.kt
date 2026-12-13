// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.intro

import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.asAndroidPath

private data class Brush(val width: Float, val route: String)

// Center lines traced over the approved art in a 720 x 436.74 coordinate space.
// Ink always comes from the original vector; these paths only reveal it.
private val brushStrokes = listOf(
    Brush(52f, "M84,116 Q104,127 92,184 Q90,263 34,340"),
    Brush(58f, "M118,108 Q183,86 263,80 Q292,84 281,119 Q252,240 293,303 Q318,341 344,333 L340,276"),
    Brush(38f, "M180,144 Q190,153 185,191 L184,291"),
    Brush(30f, "M184,219 Q200,209 232,208"),
    Brush(36f, "M134,212 Q147,226 136,299"),
    Brush(40f, "M108,315 Q167,295 220,294 Q241,295 249,305"),
    Brush(38f, "M466,59 Q481,64 481,88 Q483,110 491,133"),
    Brush(40f, "M571,36 Q585,45 574,61 Q564,92 546,122"),
    Brush(45f, "M419,111 Q513,89 609,83 Q627,80 640,91"),
    Brush(36f, "M624,129 Q644,134 652,156"),
    Brush(40f, "M426,188 Q491,170 553,156 Q585,150 606,155"),
    Brush(46f, "M431,189 Q452,218 422,290 Q409,330 387,348"),
    Brush(35f, "M472,213 Q475,265 471,325 L542,311"),
    Brush(33f, "M478,212 L531,203 M480,250 L533,241 M478,283 L526,272"),
    Brush(28f, "M511,213 L512,245 M537,243 L521,275 M512,280 L511,310"),
    Brush(52f, "M541,136 Q558,148 563,186 Q588,274 624,316 Q651,348 677,349 L669,293"),
    Brush(42f, "M614,206 Q632,215 612,253 Q570,326 534,345"),
    Brush(51f, "M602,392 L602,399"),
)

internal fun brushProgress(progress: Float, index: Int, strokes: Int): Float =
    (progress * strokes - index).coerceIn(0f, 1f)

internal fun Modifier.brushReveal(progress: () -> Float): Modifier = drawWithCache {
    val paint = Paint().apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    // Store each subpath independently so disconnected strokes never get joined by the mask.
    val measured = brushStrokes.map { brush ->
        brush to brush.route.split(" M").mapIndexed { index, route ->
            val path = PathParser().parsePathString(if (index == 0) route else "M$route")
                .toPath().asAndroidPath()
            PathMeasure(path, false)
        }
    }
    val segment = Path()
    val outline = Path()
    val mask = Path()
    val matrix = Matrix().apply { setScale(size.width / 720f, size.height / 436.74f) }
    onDrawWithContent {
        val value = progress()
        if (value >= 1f) {
            drawContent()
        } else if (value > 0f) {
            mask.rewind()
            measured.forEachIndexed { index, (brush, routes) ->
                val fraction = brushProgress(value, index, measured.size)
                paint.strokeWidth = brush.width
                routes.forEach { route ->
                    if (fraction > 0f) {
                        segment.rewind()
                        outline.rewind()
                        if (route.getSegment(0f, route.length * fraction, segment, true)) {
                            paint.getFillPath(segment, outline)
                            mask.addPath(outline)
                        }
                    }
                }
            }
            mask.transform(matrix)
            clipPath(mask.asComposePath()) { this@onDrawWithContent.drawContent() }
        }
    }
}
