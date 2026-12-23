package com.feder.compose.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private fun fb(name: String) = ImageVector.Builder(
    name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
    viewportWidth = 24f, viewportHeight = 24f
)
private val W = SolidColor(Color.White)

object FederIcons {

    // Камера: скруглённый корпус + объектив-треугольник остриём вправо (Lucide "video")
    val VideoCall: ImageVector by lazy {
        fb("VideoCall").apply {
            path(pathData = PathParser("M4 6h10a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z").toPathData(),
                 stroke = W, strokeWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
            path(pathData = PathParser("M22 8l-6 4 6 4V8Z").toPathData(),
                 stroke = W, strokeWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        }.build()
    }

    // Телефон: контурная трубка (Lucide "phone")
    val AudioCall: ImageVector by lazy {
        fb("AudioCall").apply {
            path(pathData = PathParser("M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z").toPathData(),
                 stroke = W, strokeWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        }.build()
    }

    // Стикер: квадрат с загнутым нижним правым уголком + рожица (как на образце)
    val Stickers: ImageVector by lazy {
        fb("Stickers").apply {
            path(fill = null, stroke = W, strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 4f); lineTo(16f, 4f)
                curveTo(18.2f, 4f, 20f, 5.8f, 20f, 8f)
                lineTo(20f, 14f); lineTo(14f, 20f); lineTo(8f, 20f)
                curveTo(5.8f, 20f, 4f, 18.2f, 4f, 16f)
                lineTo(4f, 8f)
                curveTo(4f, 5.8f, 5.8f, 4f, 8f, 4f)
                close()
                moveTo(20f, 14f); lineTo(15f, 14f)
                curveTo(14.4f, 14f, 14f, 14.4f, 14f, 15f)
                lineTo(14f, 20f)
            }
            path(fill = W, stroke = null) {
                moveTo(9.5f, 9.9f); arcTo(1.1f, 1.1f, 0f, true, true, 9.5f, 12.1f)
                arcTo(1.1f, 1.1f, 0f, true, true, 9.5f, 9.9f); close()
                moveTo(14.5f, 9.9f); arcTo(1.1f, 1.1f, 0f, true, true, 14.5f, 12.1f)
                arcTo(1.1f, 1.1f, 0f, true, true, 14.5f, 9.9f); close()
            }
            path(fill = null, stroke = W, strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 14.5f)
                curveTo(10f, 15.8f, 11f, 16.2f, 12f, 16.2f)
                curveTo(13f, 16.2f, 14f, 15.8f, 15f, 14.5f)
            }
        }.build()
    }
}
