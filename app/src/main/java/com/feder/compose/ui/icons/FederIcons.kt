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
                // треугольник-объектив (остриё вправо, как в образце)
                moveTo(17f, 9f)
                lineTo(22f, 12f)
                lineTo(17f, 15f)
                close()
            }
        }.build()
    }

    val AudioCall: ImageVector by lazy {
        builder("AudioCall").apply {
            path(fill = null, stroke = SolidColor(Color.White), strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                // стандартная телефонная трубка (Material Icons phone)
                moveTo(6.62f, 10.79f)
                curveTo(8.06f, 13.62f, 10.38f, 15.94f, 13.21f, 17.38f)
                lineTo(15.41f, 15.18f)
                curveTo(15.69f, 14.9f, 16.08f, 14.82f, 16.43f, 14.93f)
                curveTo(17.55f, 15.3f, 18.75f, 15.5f, 20f, 15.5f)
                curveTo(20.55f, 15.5f, 21f, 15.95f, 21f, 16.5f)
                verticalLineTo(20f)
                curveTo(21f, 20.55f, 20.55f, 21f, 20f, 21f)
                curveTo(10.61f, 21f, 3f, 13.39f, 3f, 4f)
                curveTo(3f, 3.45f, 3.45f, 3f, 4f, 3f)
                horizontalLineTo(7.5f)
                curveTo(8.05f, 3f, 8.5f, 3.45f, 8.5f, 4f)
                curveTo(8.5f, 5.25f, 8.7f, 6.45f, 9.07f, 7.57f)
                curveTo(9.18f, 7.92f, 9.1f, 8.31f, 8.82f, 8.59f)
                lineTo(6.62f, 10.79f)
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
