package com.feder.compose.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object FederIcons {

    val VideoCall: ImageVector by lazy {
        ImageVector.Builder(
            name = "VideoCall",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero
            ) {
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
                moveTo(17f, 10f)
                lineTo(22f, 7f)
                lineTo(22f, 17f)
                lineTo(17f, 14f)
                close()
            }
        }.build()
    }

    val AudioCall: ImageVector by lazy {
        ImageVector.Builder(
            name = "AudioCall",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero
            ) {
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
        ImageVector.Builder(
            name = "Stickers",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(8f, 4f)
                horizontalLineTo(15f)
                lineTo(20f, 9f)
                verticalLineTo(16f)
                curveTo(20f, 18.2f, 18.2f, 20f, 16f, 20f)
                horizontalLineTo(8f)
                curveTo(5.8f, 20f, 4f, 18.2f, 4f, 16f)
                verticalLineTo(8f)
                curveTo(4f, 5.8f, 5.8f, 4f, 8f, 4f)
                close()
                moveTo(15f, 4f)
                lineTo(20f, 9f)
                horizontalLineTo(15f)
                close()
                moveTo(9.6f, 11.4f)
                arcTo(1.1f, 1.1f, 0f, isMoreThanHalf = false, isPositiveArc = true, 9.6f, 11.4f)
                close()
                moveTo(14.4f, 11.4f)
                arcTo(1.1f, 1.1f, 0f, isMoreThanHalf = false, isPositiveArc = true, 14.4f, 11.4f)
                close()
                moveTo(9f, 14.4f)
                curveTo(9.9f, 15.5f, 11.1f, 16.1f, 12f, 16.1f)
                curveTo(12.9f, 16.1f, 14.1f, 15.5f, 15f, 14.4f)
            }
        }.build()
    }
}
