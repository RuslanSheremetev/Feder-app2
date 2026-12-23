package com.feder.compose.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private fun builder(name: String) = ImageVector.Builder(
    name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
    viewportWidth = 24f, viewportHeight = 24f
)

object FederIcons {

    val VideoCall: ImageVector by lazy {
        builder("VideoCall").apply {
            path(fill = null, stroke = SolidColor(Color.White), strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                // корпус камеры (скруглённый прямоугольник x2..16, y6..18, r2)
                moveTo(4f, 6f)
                lineTo(14f, 6f)
                curveTo(15.1f, 6f, 16f, 6.9f, 16f, 8f)
                lineTo(16f, 16f)
                curveTo(16f, 17.1f, 15.1f, 18f, 14f, 18f)
                lineTo(4f, 18f)
                curveTo(2.9f, 18f, 2f, 17.1f, 2f, 16f)
                lineTo(2f, 8f)
                curveTo(2f, 6.9f, 2.9f, 6f, 4f, 6f)
                close()
                // объектив-конус (остриё вправо, как в образце)
                moveTo(16f, 9f)
                lineTo(22f, 12f)
                lineTo(16f, 15f)
                close()
            }
        }.build()
    }

    val AudioCall: ImageVector by lazy {
        builder("AudioCall").apply {
            path(fill = null, stroke = SolidColor(Color.White), strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(22f, 16.92f)
                lineTo(22f, 19.92f)
                arcTo(2f, 2f, 0f, false, true, 19.82f, 21.92f)
                arcTo(19.79f, 19.79f, 0f, false, true, 11.19f, 18.85f)
                arcTo(19.5f, 19.5f, 0f, false, true, 5.19f, 12.85f)
                arcTo(19.79f, 19.79f, 0f, false, true, 2.12f, 4.18f)
                arcTo(2f, 2f, 0f, false, true, 4.11f, 2f)
                lineTo(7.11f, 2f)
                arcTo(2f, 2f, 0f, false, true, 9.11f, 3.72f)
                arcTo(12.84f, 12.84f, 0f, false, false, 9.81f, 6.53f)
                arcTo(2f, 2f, 0f, false, true, 9.36f, 8.64f)
                lineTo(8.09f, 9.91f)
                arcTo(16f, 16f, 0f, false, false, 14.09f, 15.91f)
                lineTo(15.36f, 14.64f)
                arcTo(2f, 2f, 0f, false, true, 17.47f, 14.19f)
                arcTo(12.84f, 12.84f, 0f, false, false, 20.28f, 14.89f)
                arcTo(2f, 2f, 0f, false, true, 22f, 16.92f)
                close()
            }
        }.build()
    }

    val Stickers: ImageVector by lazy {
        builder("Stickers").apply {
            // контур стикера со скруглёнными углами и загнутым нижним правым уголком
            path(fill = null, stroke = SolidColor(Color.White), strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 4f)
                lineTo(16f, 4f)
                curveTo(18.2f, 4f, 20f, 5.8f, 20f, 8f)
                lineTo(20f, 14f)
                lineTo(14f, 20f)
                lineTo(8f, 20f)
                curveTo(5.8f, 20f, 4f, 18.2f, 4f, 16f)
                lineTo(4f, 8f)
                curveTo(4f, 5.8f, 5.8f, 4f, 8f, 4f)
                close()
                // линия загиба уголка
                moveTo(20f, 14f)
                lineTo(15f, 14f)
                curveTo(14.4f, 14f, 14f, 14.4f, 14f, 15f)
                lineTo(14f, 20f)
            }
            // глаза — закрашенные точки
            path(fill = SolidColor(Color.White), stroke = null) {
                moveTo(9.5f, 9.9f)
                arcTo(1.1f, 1.1f, 0f, true, true, 9.5f, 12.1f)
                arcTo(1.1f, 1.1f, 0f, true, true, 9.5f, 9.9f)
                close()
                moveTo(14.5f, 9.9f)
                arcTo(1.1f, 1.1f, 0f, true, true, 14.5f, 12.1f)
                arcTo(1.1f, 1.1f, 0f, true, true, 14.5f, 9.9f)
                close()
            }
            // улыбка
            path(fill = null, stroke = SolidColor(Color.White), strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 14.5f)
                curveTo(10f, 15.8f, 11f, 16.2f, 12f, 16.2f)
                curveTo(13f, 16.2f, 14f, 15.8f, 15f, 14.5f)
            }
        }.build()
    }
}
