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
                // прямоугольник камеры
                moveTo(3f, 7f)
                lineTo(15f, 7f)
                curveTo(16.1f, 7f, 17f, 7.9f, 17f, 9f)
                lineTo(17f, 15f)
                curveTo(17f, 16.1f, 16.1f, 17f, 15f, 17f)
                lineTo(3f, 17f)
                curveTo(1.9f, 17f, 1f, 16.1f, 1f, 15f)
                lineTo(1f, 9f)
                curveTo(1f, 7.9f, 1.9f, 7f, 3f, 7f)
                close()
                // треугольник-объектив
                moveTo(17f, 10f)
                lineTo(22f, 7f)
                lineTo(22f, 17f)
                lineTo(17f, 14f)
                close()
            }
        }.build()
    }

    val AudioCall: ImageVector by lazy {
        builder("AudioCall").apply {
            path(fill = null, stroke = SolidColor(Color.White), strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(22f, 16.92f)
                verticalLineTo(19.92f)
                curveTo(22f, 21.02f, 21.1f, 21.92f, 20f, 21.92f)
                curveTo(17.5f, 21.72f, 15.1f, 20.92f, 13f, 19.52f)
                curveTo(11f, 18.12f, 9.3f, 16.32f, 8f, 14.22f)
                curveTo(6.6f, 12.12f, 5.8f, 9.72f, 5.6f, 7.22f)
                curveTo(5.6f, 6.12f, 6.5f, 5.22f, 7.6f, 5.22f)
                horizontalLineTo(10.6f)
                curveTo(11.5f, 5.22f, 12.3f, 5.82f, 12.5f, 6.72f)
                curveTo(12.7f, 7.62f, 13f, 8.52f, 13.4f, 9.32f)
                curveTo(13.6f, 9.72f, 13.5f, 10.22f, 13.2f, 10.52f)
                lineTo(11.8f, 11.92f)
                curveTo(13.2f, 14.52f, 15.4f, 16.72f, 18f, 18.12f)
                lineTo(19.4f, 16.72f)
                curveTo(19.7f, 16.42f, 20.2f, 16.32f, 20.6f, 16.52f)
                curveTo(21.4f, 16.92f, 22.3f, 17.22f, 23.2f, 17.42f)
                curveTo(24.1f, 17.62f, 24.7f, 18.42f, 24.7f, 19.32f)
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
