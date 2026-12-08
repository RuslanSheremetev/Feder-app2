package com.feder.compose.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val FederChatsIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "FederChats",
        defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(21f, 11.5f)
            arcTo(8.38f, 8.38f, 0f, false, true, 20.1f, 15.3f)
            arcTo(8.5f, 8.5f, 0f, false, true, 12.5f, 20f)
            arcTo(8.38f, 8.38f, 0f, false, true, 8.7f, 19.1f)
            lineTo(3f, 21f)
            lineTo(4.9f, 15.3f)
            arcTo(8.38f, 8.38f, 0f, false, true, 4f, 11.5f)
            arcTo(8.5f, 8.5f, 0f, false, true, 8.7f, 3.9f)
            arcTo(8.38f, 8.38f, 0f, false, true, 12.5f, 3f)
            lineTo(13f, 3f)
            arcTo(8.48f, 8.48f, 0f, false, true, 21f, 11f)
            lineTo(21f, 11.5f)
            close()
        }
    }.build()
}

val FederContactsIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "FederContacts",
        defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(16f, 8f)
            curveTo(16f, 10.21f, 14.21f, 12f, 12f, 12f)
            curveTo(9.79f, 12f, 8f, 10.21f, 8f, 8f)
            curveTo(8f, 5.79f, 9.79f, 4f, 12f, 4f)
            curveTo(14.21f, 4f, 16f, 5.79f, 16f, 8f)
            close()
        }
        path(
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4f, 21f)
            lineTo(4f, 19f)
            curveTo(4f, 15.69f, 6.69f, 13f, 10f, 13f)
            lineTo(14f, 13f)
            curveTo(17.31f, 13f, 20f, 15.69f, 20f, 19f)
            lineTo(20f, 21f)
        }
    }.build()
}
