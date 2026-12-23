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
                moveTo(2.5f, 7.5f)
                lineTo(14f, 7.5f)
                curveTo(15.1f, 7.5f, 16f, 8.4f, 16f, 9.5f)
                lineTo(16f, 14.5f)
                curveTo(16f, 15.6f, 15.1f, 16.5f, 14f, 16.5f)
                lineTo(2.5f, 16.5f)
                curveTo(1.4f, 16.5f, 0.5f, 15.6f, 0.5f, 14.5f)
                lineTo(0.5f, 9.5f)
                curveTo(0.5f, 8.4f, 1.4f, 7.5f, 2.5f, 7.5f)
                close()
                moveTo(16f, 10.5f)
                lineTo(21f, 7.5f)
                lineTo(21f, 16.5f)
                lineTo(16f, 13.5f)
                close()
            }
        }.build()
    }

    val AudioCall: ImageVector by lazy {
        builder("AudioCall").apply {
            path(fill = null, stroke = SolidColor(Color.White), strokeLineWidth = 1.8f,
                 strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20.5f, 15.5f)
                curveTo(20.5f, 16.2f, 20.2f, 16.8f, 19.7f, 17.3f)
                curveTo(19.2f, 17.8f, 18.5f, 18f, 17.8f, 18f)
                curveTo(16.4f, 18f, 15f, 17.5f, 13.7f, 16.6f)
                curveTo(12.4f, 15.7f, 11.3f, 14.6f, 10.4f, 13.3f)
                curveTo(9.5f, 12f, 9f, 10.6f, 9f, 9.2f)
                curveTo(9f, 8.5f, 9.2f, 7.8f, 9.7f, 7.3f)
                curveTo(10.2f, 6.8f, 10.8f, 6.5f, 11.5f, 6.5f)
                curveTo(11.8f, 6.5f, 12f, 6.6f, 12.2f, 6.8f)
                lineTo(13.8f, 8.4f)
                curveTo(14f, 8.6f, 14f, 8.9f, 13.9f, 9.1f)
                lineTo(13f, 10.4f)
                curveTo(13.6f, 11.4f, 14.6f, 12.4f, 15.6f, 13f)
                lineTo(16.9f, 12.1f)
                curveTo(17.1f, 12f, 17.4f, 12f, 17.6f, 12.2f)
                lineTo(19.2f, 13.8f)
                curveTo(19.4f, 14f, 19.5f, 14.2f, 19.5f, 14.5f)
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
