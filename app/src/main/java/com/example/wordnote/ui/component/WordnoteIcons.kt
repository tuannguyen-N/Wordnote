package com.example.wordnote.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

object WordnoteIcons {
    val Search = icon("Search", "M4 11a7 7 0 1 0 14 0a7 7 0 1 0 -14 0M20 20l-4-4")
    val Add = icon("Add", "M12 5v14M5 12h14")
    val Close = icon("Close", "M6 6l12 12M18 6L6 18")
    val Back = icon("Back", "M19 12H5M12 19l-7-7 7-7", autoMirror = true)
    val Edit = icon("Edit", "M17 3l4 4L8 20l-5 1 1-5zM15 5l4 4")
    val More = icon("More", "M12 5v.01M12 12v.01M12 19v.01", strokeWidth = 2.5f)
    val Delete = icon(
        "Delete",
        "M4 7h16M9 7V4h6v3M6.5 7l1 13h9l1-13M10 11v5M14 11v5",
    )
    val Check = icon("Check", "M20 6L9 17l-5-5", strokeWidth = 2f)
    val ExpandMore = icon("ExpandMore", "M6 9l6 6 6-6")
    val ExpandLess = icon("ExpandLess", "M6 15l6-6 6 6")
    val Warning = icon("Warning", "M12 4L2.8 19.5h18.4zM12 10v4.2M12 17v.01")

    val Today = icon(
        "Today",
        "M7 5h10a3 3 0 0 1 3 3v9.5a3 3 0 0 1-3 3H7a3 3 0 0 1-3-3V8a3 3 0 0 1 3-3z" +
            "M8 3v4M16 3v4M4 10h16M9 15l2.2 2.2L15 13.5",
    )
    val Vocabulary = icon(
        "Vocabulary",
        "M5 19.5V5.5A2.5 2.5 0 0 1 7.5 3H19v18H6.5A1.5 1.5 0 0 1 5 19.5 2.5 2.5 0 0 1 7.5 17H19" +
            "M10 3v7l2.5-2L15 10V3",
    )
    val Practice = icon(
        "Practice",
        "M10.5 3.5h7a2.5 2.5 0 0 1 2.5 2.5v9a2.5 2.5 0 0 1-2.5 2.5h-7A2.5 2.5 0 0 1 8 15V6" +
            "a2.5 2.5 0 0 1 2.5-2.5zM5 7.5L4 8a2 2 0 0 0-1 2.3l2 8.5a2 2 0 0 0 2.5 1.7l6-.7",
    )
    val Reading = icon(
        "Reading",
        "M12 7v13.5M12 7c-1.5-2-4-2.5-9-2.5v13.5c5 0 7.5.5 9 2.5 1.5-2 4-2.5 9-2.5V4.5" +
            "c-5 0-7.5.5-9 2.5z",
    )

    private fun icon(
        name: String,
        pathData: String,
        strokeWidth: Float = 1.75f,
        autoMirror: Boolean = false,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).addPath(
        pathData = addPathNodes(pathData),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = strokeWidth,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()
}
