package com.modelshelf.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 自绘的线性图标：1.5pt 描边、24×24 视口、无填充。
 *
 * 为什么不用 Material Outlined：规范要求“线图标”，Material 的线性集在 24dp 下偏粗、
 * 端点圆角不一致，和 62pt 胶囊页签的细线节奏对不上。这里只画 App 真正用到的六个，
 * 每个都是单条 Path，`Icon(tint = …)` 直接染色。
 */
object NativeIcons {

    private const val STROKE = 1.5f

    private fun icon(name: String, build: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(build).build()

    private fun ImageVector.Builder.line(vararg points: Float, close: Boolean = false) {
        path(
            stroke = SolidColor(Color(0xFF111113)),
            strokeLineWidth = STROKE,
            strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
            strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round,
            fill = null,
        ) {
            var i = 0
            while (i + 1 < points.size) {
                val x = points[i]
                val y = points[i + 1]
                if (i == 0) moveTo(x, y) else lineTo(x, y)
                i += 2
            }
            if (close) close()
        }
    }

    private fun ImageVector.Builder.circle(cx: Float, cy: Float, r: Float) {
        path(
            stroke = SolidColor(Color(0xFF111113)),
            strokeLineWidth = STROKE,
            strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
            fill = null,
        ) {
            moveTo(cx - r, cy)
            arcTo(
                horizontalEllipseRadius = r,
                verticalEllipseRadius = r,
                theta = 0f,
                isMoreThanHalf = true,
                isPositiveArc = true,
                x1 = cx + r,
                y1 = cy,
            )
            arcTo(
                horizontalEllipseRadius = r,
                verticalEllipseRadius = r,
                theta = 0f,
                isMoreThanHalf = true,
                isPositiveArc = true,
                x1 = cx - r,
                y1 = cy,
            )
        }
    }

    /** 存储位置：房子轮廓 + 地平线。 */
    val Storage: ImageVector = icon("NativeStorage") {
        line(4f, 10.5f, 12f, 3.5f, 20f, 10.5f, 20f, 20f, 4f, 20f, 4f, 10.5f, close = true)
        line(9f, 20f, 9f, 14f, 15f, 14f, 15f, 20f)
    }

    /** 模型列表：三行「点 + 线」。 */
    val List: ImageVector = icon("NativeList") {
        line(4.5f, 6.5f, 5.5f, 6.5f)
        line(9f, 6.5f, 20f, 6.5f)
        line(4.5f, 12f, 5.5f, 12f)
        line(9f, 12f, 20f, 12f)
        line(4.5f, 17.5f, 5.5f, 17.5f)
        line(9f, 17.5f, 20f, 17.5f)
    }

    /** 传输：下行箭头 + 托盘。 */
    val Transfer: ImageVector = icon("NativeTransfer") {
        line(12f, 3.5f, 12f, 14f)
        line(7.5f, 9.5f, 12f, 14f, 16.5f, 9.5f)
        line(4f, 16.5f, 4f, 20.5f, 20f, 20.5f, 20f, 16.5f)
    }

    /** 导入：加号 + 托盘。 */
    val Import: ImageVector = icon("NativeImport") {
        line(12f, 3.5f, 12f, 11.5f)
        line(8.5f, 7.5f, 15.5f, 7.5f)
        line(4f, 14.5f, 4f, 20.5f, 20f, 20.5f, 20f, 14.5f)
    }

    /** 诊断：放大镜。 */
    val Diagnose: ImageVector = icon("NativeDiagnose") {
        circle(10.5f, 10.5f, 6f)
        line(14.8f, 14.8f, 20f, 20f)
    }

    /** 关于：圆圈 + 感叹号。 */
    val About: ImageVector = icon("NativeAbout") {
        circle(12f, 12f, 8f)
        line(12f, 8.2f, 12f, 8.3f)
        line(12f, 11.5f, 12f, 16.4f)
    }

    val Folder: ImageVector by lazy {
        icon("Folder") { line(3f,8f, 10f,8f, 12f,10f, 21f,10f, 21f,19f, 3f,19f, close = true) }
    }

    val Refresh: ImageVector by lazy {
        icon("Refresh") {
            line(20f,7f, 20f,12f, 15f,12f)
            line(15f,12f, 17f,14f, 19f,15.5f)
            line(4f,17f, 4f,12f, 9f,12f)
            line(9f,12f, 7f,10f, 5f,8.5f)
        }
    }

    val Lock: ImageVector by lazy {
        icon("Lock") {
            line(5f,11f, 19f,11f, 19f,20f, 5f,20f, close = true)
            line(8f,11f, 8f,8f, 12f,6f, 16f,8f, 16f,11f)
        }
    }

    val Undo: ImageVector by lazy {
        icon("Undo") {
            line(9f,7f, 4f,12f, 9f,17f)
            line(4f,12f, 15f,12f)
            line(15f,12f, 18f,13f, 19f,16f, 19f,18f)
        }
    }

    /** 校验：勾。 */
    val Check: ImageVector by lazy {
        icon("Check") { line(5f,12.5f, 10f,17.5f, 19f,7f) }
    }

    /** 查看详情：眼睛。 */
    val Eye: ImageVector by lazy {
        icon("Eye") {
            line(2.5f,12f, 6f,7.5f, 12f,7f, 18f,7.5f, 21.5f,12f)
            line(21.5f,12f, 18f,16.5f, 12f,17f, 6f,16.5f, 2.5f,12f)
            circle(12f,12f,3f)
        }
    }

    /** 删除：垃圾桶。 */
    val Trash: ImageVector by lazy {
        icon("Trash") {
            line(4f,7f, 20f,7f)
            line(9f,7f, 9f,4.5f, 15f,4.5f, 15f,7f)
            line(6f,7f, 7f,20f, 17f,20f, 18f,7f)
            line(10f,11f, 10f,16f)
            line(14f,11f, 14f,16f)
        }
    }
}
