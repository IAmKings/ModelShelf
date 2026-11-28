package com.modelshelf.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Native 风格的全部 Token —— 单一来源。
 *
 * 上游规范：`DESIGN.md`（<https://stringers.io/styles/cards/native.md>）。
 * 界面代码只从这里取色值、圆角、间距与字号，不写死具体数值。
 *
 * 暗色只取了规范给出的值；当前 App 强制浅色（`isSystemInDarkTheme()` 暂不接，
 * 因为参考图与验收截图都是浅色），Dark 表留给后续接入。
 */
object NativeTokens {

    // ---------------------------------------------------------------- 颜色

    object Light {
        val canvas = Color(0xFFF6F6F4)
        val well = Color(0xFFECECE9)
        val hairline = Color(0xFFDCDCD8)
        val ink = Color(0xFF111113)
        val ink2 = Color(0xFF6E6E73)
        val ink3 = Color(0xFFB4B4B9)
        /** 唯一的琥珀色：选中页签、当前行、图表高亮。 */
        val tint = Color(0xFFB4791F)
        /** 同一个色相的浅版本：只作为光、面积填充与主按钮底色。 */
        val glow = Color(0xFFF2C97A)
        val mist = Color(0xFFDCE5EB)
        /** 没有系统材质时把玻璃调得更实一点，避免和背景叠成脏灰（规范 §8 的回落）。 */
        val glass = Color(0xF4FFFFFF)
        val glassClear = Color(0xD9FFFFFF)
        val rimTop = Color(0xFFFFFFFF)
        val rimBottom = Color(0x40FFFFFF)
        val shadow = Color(0xFF111113)
        val error = Color(0xFFC2452D)
        val success = Color(0xFF3F7D58)
    }

    object Dark {
        val canvas = Color(0xFF0B0B0D)
        val well = Color(0xFF2A2A2E)
        val hairline = Color(0xFF303034)
        val ink = Color(0xFFF5F5F7)
        val ink2 = Color(0xFF98989F)
        val ink3 = Color(0xFF4A4A50)
        val tint = Color(0xFFE9B45C)
        val glow = Color(0xFFF3CB84)
        val mist = Color(0xFF141A20)
        val glass = Color(0xE62C2C30)
        val glassClear = Color(0xB32C2C30)
        val rimTop = Color(0x2EFFFFFF)
        val rimBottom = Color(0x0AFFFFFF)
        val shadow = Color(0xFF000000)
        val error = Color(0xFFE07A64)
        val success = Color(0xFF79B091)
    }

    // ---------------------------------------------------------------- 形状

    object Radius {
        val ribbon = 8.dp
        val tile = 24.dp
        val panel = 26.dp
        val heroPanel = 28.dp
        val track = 4.dp
    }

    // ---------------------------------------------------------------- 间距

    object Space {
        val pageHero = 20.dp
        val pageList = 16.dp
        val panelGap = 14.dp
        val relatedPair = 12.dp
        val panelPad = 18.dp
        val panelPadV = 16.dp
        val row = 54.dp
        val rowTwoLine = 66.dp
        val contentBottom = 190.dp
    }

    // ---------------------------------------------------------------- 字号

    object Type {
        val heroFigureSize = 96.sp
        val heroUnitSize = 38.sp
        val panelFigureSize = 64.sp
        val panelUnitSize = 26.sp
        val tileFigureSize = 36.sp
        val tileUnitSize = 17.sp
        val largeTitleSize = 34.sp
        val keyWordSize = 26.sp
        val statementSize = 20.sp
        val bodySize = 17.sp
        val labelSize = 15.sp
        val captionSize = 13.sp
        val axisSize = 12.sp
        val tabLabelSize = 10.sp
    }

    /** 所有正文都走系统字体；中文自然落到 PingFang SC / Noto Sans CJK。 */
    val fontFamily: FontFamily = FontFamily.Default

    /** 表格数字：行值、邮票、图表标签统一用等宽数字，避免跳动。 */
    private const val TABULAR = "tnum"

    fun body(weight: FontWeight = FontWeight.Normal) = TextStyle(
        fontFamily = fontFamily,
        fontSize = Type.bodySize,
        fontWeight = weight,
        lineHeight = 22.sp,
    )

    fun label(weight: FontWeight = FontWeight.SemiBold) = TextStyle(
        fontFamily = fontFamily,
        fontSize = Type.labelSize,
        fontWeight = weight,
        lineHeight = 20.sp,
    )

    fun caption() = TextStyle(
        fontFamily = fontFamily,
        fontSize = Type.captionSize,
        fontWeight = FontWeight.Normal,
        lineHeight = 18.sp,
    )

    fun title() = TextStyle(
        fontFamily = fontFamily,
        fontSize = Type.largeTitleSize,
        fontWeight = FontWeight.Bold,
        lineHeight = 40.sp,
        letterSpacing = (-0.2).sp,
    )

    fun statement() = TextStyle(
        fontFamily = fontFamily,
        fontSize = Type.statementSize,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 26.sp,
    )

    fun value() = TextStyle(
        fontFamily = fontFamily,
        fontSize = Type.bodySize,
        fontWeight = FontWeight.Normal,
        lineHeight = 22.sp,
        fontFeatureSettings = TABULAR,
    )

    fun figure(size: androidx.compose.ui.unit.TextUnit, unitRatio: Float = 0.40f) = Pair(
        TextStyle(
            fontFamily = fontFamily,
            fontSize = size,
            fontWeight = FontWeight.Medium,
            lineHeight = size * 1.05f,
            letterSpacing = (size.value * -0.025f).sp,
            fontFeatureSettings = TABULAR,
        ),
        size * unitRatio,
    )

    fun unit(size: androidx.compose.ui.unit.TextUnit) = TextStyle(
        fontFamily = fontFamily,
        fontSize = size,
        fontWeight = FontWeight.Medium,
        lineHeight = size * 1.05f,
    )

    fun tabLabel() = TextStyle(
        fontFamily = fontFamily,
        fontSize = Type.tabLabelSize,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 12.sp,
    )
}

/**
 * 当前生效的色板。现在只有浅色；接暗色时把这里换成组合局部即可，调用方不用改。
 */
@Composable
@ReadOnlyComposable
fun nativeColors(): NativeColors = NativeColors(
    canvas = NativeTokens.Light.canvas,
    well = NativeTokens.Light.well,
    hairline = NativeTokens.Light.hairline,
    ink = NativeTokens.Light.ink,
    ink2 = NativeTokens.Light.ink2,
    ink3 = NativeTokens.Light.ink3,
    tint = NativeTokens.Light.tint,
    glow = NativeTokens.Light.glow,
    mist = NativeTokens.Light.mist,
    glass = NativeTokens.Light.glass,
    glassClear = NativeTokens.Light.glassClear,
    rimTop = NativeTokens.Light.rimTop,
    rimBottom = NativeTokens.Light.rimBottom,
    shadow = NativeTokens.Light.shadow,
    error = NativeTokens.Light.error,
    success = NativeTokens.Light.success,
)

data class NativeColors(
    val canvas: Color,
    val well: Color,
    val hairline: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val tint: Color,
    val glow: Color,
    val mist: Color,
    val glass: Color,
    val glassClear: Color,
    val rimTop: Color,
    val rimBottom: Color,
    val shadow: Color,
    val error: Color,
    val success: Color,
)
