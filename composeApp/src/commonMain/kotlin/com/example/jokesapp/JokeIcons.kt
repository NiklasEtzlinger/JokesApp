package com.example.jokesapp

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private val Mark = SolidColor(Color.Black)

private fun materialIcon(
    name: String,
    block: ImageVector.Builder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply(block).build()

private fun ImageVector.Builder.fill(path: String, evenOdd: Boolean = false) {
    addPath(
        pathData = addPathNodes(path),
        pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
        fill = Mark,
    )
}

private fun ImageVector.Builder.stroke(
    path: String,
    width: Float = 1.8f,
    cap: StrokeCap = StrokeCap.Round,
    join: StrokeJoin = StrokeJoin.Round,
) {
    addPath(
        pathData = addPathNodes(path),
        stroke = Mark,
        strokeLineWidth = width,
        strokeLineCap = cap,
        strokeLineJoin = join,
    )
}

private fun circlePath(cx: Float, cy: Float, r: Float): List<PathNode> =
    addPathNodes("M${cx - r} $cy a$r,$r 0 1,0 ${r * 2},0 a$r,$r 0 1,0 ${-r * 2},0 Z")

private fun ImageVector.Builder.fillCircle(cx: Float, cy: Float, r: Float) {
    addPath(pathData = circlePath(cx, cy, r), fill = Mark)
}

private fun ImageVector.Builder.strokeCircle(
    cx: Float, cy: Float, r: Float, width: Float = 1.8f,
) {
    addPath(
        pathData = circlePath(cx, cy, r),
        stroke = Mark,
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}

object JokeIcons {
    val Settings: ImageVector by lazy {
        materialIcon("Settings") {
            fill(
                "M19.14 12.94a7.07 7.07 0 0 0 0-1.88l2.03-1.58a.5.5 0 0 0 .12-.63l-1.92-3.32a.5.5 0 0 0-.6-.22l-2.39.96a7 7 0 0 0-1.62-.94l-.36-2.54A.5.5 0 0 0 13.9 2h-3.84a.5.5 0 0 0-.5.42l-.36 2.54a7 7 0 0 0-1.62.94l-2.39-.96a.5.5 0 0 0-.6.22L2.67 8.48a.5.5 0 0 0 .12.63l2.03 1.58a7.07 7.07 0 0 0 0 1.88l-2.03 1.58a.5.5 0 0 0-.12.63l1.92 3.32a.5.5 0 0 0 .6.22l2.39-.96a7 7 0 0 0 1.62.94l.36 2.54a.5.5 0 0 0 .5.42h3.84a.5.5 0 0 0 .5-.42l.36-2.54a7 7 0 0 0 1.62-.94l2.39.96a.5.5 0 0 0 .6-.22l1.92-3.32a.5.5 0 0 0-.12-.63l-2.03-1.58zM12 15.5a3.5 3.5 0 1 1 0-7 3.5 3.5 0 0 1 0 7z",
                evenOdd = true,
            )
        }
    }

    val Close: ImageVector by lazy {
        materialIcon("Close") {
            stroke("M6 6l12 12M18 6L6 18", width = 2f)
        }
    }

    val HeartFilled: ImageVector by lazy {
        materialIcon("HeartFilled") {
            fill("M12 21s-7.5-4.6-9.5-9.3C1.1 8.5 3 5 6.5 5c2 0 3.5 1 5.5 3 2-2 3.5-3 5.5-3 3.5 0 5.4 3.5 4 6.7C19.5 16.4 12 21 12 21z")
        }
    }

    val ThumbDown: ImageVector by lazy {
        materialIcon("ThumbDown") {
            stroke("M7 14V3m3 11l3 7c1.7 0 3-1.3 3-3v-4h4.3c1 0 1.7-.9 1.5-1.9l-1.4-7A2 2 0 0 0 18.4 4H10v10z")
        }
    }

    val Share: ImageVector by lazy {
        materialIcon("Share") {
            stroke("M12 3v13M12 3l-4 4M12 3l4 4M5 14v5a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-5")
        }
    }

    val Person: ImageVector by lazy {
        materialIcon("Person") {
            strokeCircle(12f, 8f, 4f)
            stroke("M4 21c1.3-4 4.5-6 8-6s6.7 2 8 6")
        }
    }

    val Info: ImageVector by lazy {
        materialIcon("Info") {
            strokeCircle(12f, 12f, 9f)
            stroke("M12 11v5M12 8v.5")
        }
    }

    val Palette: ImageVector by lazy {
        materialIcon("Palette") {
            stroke("M12 3a9 9 0 1 0 0 18c1 0 2-.5 2-1.5 0-1-1-1-1-2s.5-1.5 1.5-1.5H17a4 4 0 0 0 4-4c0-5-4-9-9-9z")
            fillCircle(7.5f, 11f, 1.2f)
            fillCircle(10.5f, 7f, 1.2f)
            fillCircle(15f, 7.5f, 1.2f)
            fillCircle(17f, 11.5f, 1.2f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        materialIcon("ChevronRight") {
            stroke("M9 6l6 6-6 6")
        }
    }

    val Categories: ImageVector by lazy {
        materialIcon("Categories") {
            fill("M4.25 5.61C6.27 8.2 10 13 10 13v5c0 .55.45 1 1 1h2c.55 0 1-.45 1-1v-5s3.72-4.8 5.74-7.39c.51-.66.04-1.61-.79-1.61H5.04c-.83 0-1.3.95-.79 1.61z")
        }
    }

    val Check: ImageVector by lazy {
        materialIcon("Check") {
            stroke("M5 12l5 5L20 7", width = 2.4f)
        }
    }
}
