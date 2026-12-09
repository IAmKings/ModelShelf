package com.modelshelf.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Native 的基础组件。所有色值/圆角/间距都来自 [NativeTokens]。
 * 组件刻意保持“少而硬”：面板、行、图、胶囊按钮、胶囊页签，够拼出这个 App 的六个页面。
 */

/** 氛围背景：暖白画布 + 顶部冷雾 + 右上角一团暖光（规范 §1 / §4 Atmosphere）。 */
@Composable
fun NativeBackdrop(
    modifier: Modifier = Modifier,
    scenic: Boolean = false,
    content: @Composable () -> Unit,
) {
    val c = nativeColors()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.canvas),
    ) {
        // 顶部冷雾：竖直线性渐变，scenic 拉得更长。
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (scenic) 580.dp else 330.dp)
                .background(
                    Brush.verticalGradient(
                        0f to c.mist.copy(alpha = 0.90f),
                        // 浅色用一点暖白提亮；深色必须回到 well，否则会横着一条亮带。
                        if (scenic) 0.56f to if (nativeDark()) c.well else Color(0xFFF3EFE8)
                        else 0.62f to c.mist.copy(alpha = 0.25f),
                        1f to c.mist.copy(alpha = 0f),
                    ),
                ),
        )
        // 暖光：右上角一团径向光，绝不满屏泛黄。
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (scenic) 420.dp else 300.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            c.glow.copy(alpha = if (scenic) 0.55f else 0.34f),
                            c.glow.copy(alpha = 0.16f),
                            c.glow.copy(alpha = 0f),
                        ),
                        center = Offset(Float.POSITIVE_INFINITY, 0f),
                        radius = 700f,
                    ),
                ),
        )
        content()
    }
}

/** 玻璃面板：内容永远放在这里面（规范 §4 Glass Panel）。 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(NativeTokens.Radius.panel),
    clear: Boolean = false,
    content: @Composable () -> Unit,
) {
    val c = nativeColors()
    Box(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = c.shadow.copy(alpha = 0.07f),
                spotColor = c.shadow.copy(alpha = 0.07f),
            )
            .clip(shape)
            .background(if (clear) c.glassClear else c.glass)
            .border(
                width = 0.6.dp,
                brush = Brush.verticalGradient(listOf(c.rimTop, c.rimBottom)),
                shape = shape,
            ),
    ) {
        content()
    }
}

/** 34pt 大标题（列表页用）。 */
@Composable
fun NativeLargeTitle(text: String, modifier: Modifier = Modifier) {
    val c = nativeColors()
    Text(
        text = text,
        modifier = modifier,
        style = NativeTokens.title(),
        color = c.ink,
    )
}

/** 小节标签：15pt 半粗灰字，列表分组用。 */
@Composable
fun NativeSectionLabel(text: String, modifier: Modifier = Modifier) {
    val c = nativeColors()
    Text(
        text = text,
        modifier = modifier.padding(start = 4.dp, bottom = 8.dp),
        style = NativeTokens.label(),
        color = c.ink2,
    )
}

/**
 * 行：54pt 单行 / 66pt 带副行。leading 只放裸图标，不许加彩色底。
 * current = true 时图标与副行用琥珀，标题加粗（一屏最多一行）。
 */
@Composable
fun NativeRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: String? = null,
    icon: ImageVector? = null,
    current: Boolean = false,
    chevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: (@Composable RowScope.() -> Unit)? = null,
) {
    val c = nativeColors()
    val rowModifier = modifier
        .fillMaxWidth()
        .heightIn(min = if (subtitle == null) NativeTokens.Space.row else NativeTokens.Space.rowTwoLine)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(horizontal = NativeTokens.Space.panelPad, vertical = 10.dp)

    Row(modifier = rowModifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(30.dp), contentAlignment = Alignment.Center) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = when {
                        current -> c.tint
                        else -> c.ink2
                    },
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = NativeTokens.body(if (current) FontWeight.SemiBold else FontWeight.Normal),
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = NativeTokens.caption().copy(fontSize = NativeTokens.Type.labelSize),
                    color = if (current) c.tint else c.ink2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (content != null) {
            content()
        } else if (trailing != null) {
            Text(
                text = trailing,
                style = NativeTokens.value(),
                color = if (current) c.ink else c.ink2,
                maxLines = 1,
            )
            if (chevron) {
                Spacer(Modifier.width(8.dp))
                Text("›", style = NativeTokens.body().copy(fontSize = 18.sp), color = c.ink3)
            }
        }
    }
}

/** 行之间的 0.5pt 分隔线，左侧缩进 60pt。 */
@Composable
fun NativeDivider(modifier: Modifier = Modifier) {
    val c = nativeColors()
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = 60.dp)
            .height(0.6.dp)
            .background(c.hairline),
    )
}

/**
 * 大数字 + 小灰单位（规范 §4 Figure）。unit 与数字同基线，约 40% 大小。
 */
@Composable
fun NativeFigure(
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val c = nativeColors()
    val (figureStyle, unitSize) = NativeTokens.figure(size.value.sp)
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        Text(text = value, style = figureStyle, color = c.ink)
        Spacer(Modifier.width(3.dp))
        Text(
            text = unit,
            style = NativeTokens.unit(unitSize),
            color = c.ink2,
            modifier = Modifier.padding(bottom = size.value.dp * 0.16f),
        )
    }
}

/** 主按钮：glow 填充 + ink 文字，胶囊形，一屏最多一个。 */
@Composable
fun NativePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = nativeColors()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(CircleShape)
            .background(if (enabled) c.glow else c.well)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = NativeTokens.body(FontWeight.SemiBold),
            color = if (enabled) Color(0xFF111113) else c.ink3,
        )
    }
}

/** 次按钮：玻璃胶囊 + ink 文字；绝不用琥珀描边。 */
@Composable
fun NativeSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = nativeColors()
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(c.glass)
            .border(
                0.6.dp,
                Brush.verticalGradient(listOf(c.rimTop, c.rimBottom)),
                CircleShape,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = NativeTokens.body(FontWeight.Medium),
            color = if (enabled) c.ink else c.ink3,
            maxLines = 1,
        )
    }
}

/**
 * 进度带（规范 §4 Charts / Progress）：8pt 轨道 + 琥珀填充。
 */
@Composable
fun NativeProgressRibbon(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
) {
    val c = nativeColors()
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(NativeTokens.Radius.track))
            .background(c.well),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(height)
                .clip(RoundedCornerShape(NativeTokens.Radius.track))
                .background(c.tint),
        )
    }
}

/**
 * 悬浮胶囊页签栏。六个页签等分；选中项用 well 色药丸 + 琥珀图标文字。
 * 传 `items = listOf(label to icon)`，index 由调用方维护。
 */
@Composable
fun NativeCapsuleTabBar(
    items: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = nativeColors()
    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = NativeTokens.Space.pageList, vertical = 20.dp),
        shape = CircleShape,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, (label, icon) ->
                val selected = index == selectedIndex
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(if (selected) c.well else Color.Transparent)
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            modifier = Modifier.size(22.dp),
                            tint = if (selected) c.tint else c.ink,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = NativeTokens.tabLabel(),
                            color = if (selected) c.tint else c.ink,
                        )
                    }
                }
            }
        }
    }
}

/** 统计瓦片：两个并排，标签 → 36pt 数字 → 说明。 */
@Composable
fun NativeStatTile(
    label: String,
    value: String,
    note: String? = null,
    modifier: Modifier = Modifier,
) {
    val c = nativeColors()
    GlassPanel(modifier = modifier, shape = RoundedCornerShape(NativeTokens.Radius.tile)) {
        Column(Modifier.padding(18.dp, 16.dp)) {
            Text(label, style = NativeTokens.label(), color = c.ink2)
            Spacer(Modifier.height(6.dp))
            Text(
                value,
                style = NativeTokens.figure(NativeTokens.Type.tileFigureSize).first,
                color = c.ink,
            )
            if (note != null) {
                Spacer(Modifier.height(1.dp))
                Text(note, style = NativeTokens.label(FontWeight.Normal), color = c.ink2)
            }
        }
    }
}

/** 页面骨架：氛围背景 + 可滚动内容 + 悬浮胶囊页签。 */
@Composable
fun NativeScreen(
    tabs: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    scenic: Boolean = false,
    scrollable: Boolean = true,
    resetKey: Int = 0,
    content: @Composable (Modifier) -> Unit,
) {
    NativeBackdrop(modifier = modifier, scenic = scenic) {
        val c = nativeColors()
        // 每个页签各自记住滚动位置：从「诊断」切回「传输」时不该停在上次翻到一半的位置。
        val scrollState = remember(selectedIndex) { ScrollState(0) }
        // 再次点当前页签 = 回到顶部；切页也回到顶部，避免停在上一页翻到一半的位置。
        LaunchedEffect(selectedIndex, resetKey) { scrollState.scrollTo(0) }
        Box(Modifier.fillMaxSize()) {
            val inner = if (scrollable) {
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(
                        start = NativeTokens.Space.pageList,
                        end = NativeTokens.Space.pageList,
                        top = 8.dp,
                        bottom = NativeTokens.Space.contentBottom,
                    )
            } else {
                Modifier
                    .fillMaxSize()
                    .padding(
                        start = NativeTokens.Space.pageList,
                        end = NativeTokens.Space.pageList,
                        top = 10.dp,
                        bottom = 108.dp,
                    )
            }
            // 视口整体避开状态栏：背景继续铺到屏幕边缘，但正文不会滚到时钟底下。
            Box(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .clipToBounds(),
            ) {
                Column(inner) { content(Modifier.fillMaxWidth()) }
            }
            // 底部白色渐隐：胶囊页签浮在内容之上，不要让正文从它背后直接穿出来。
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to c.canvas.copy(alpha = 0f),
                            0.45f to c.canvas.copy(alpha = 0.94f),
                            1f to c.canvas,
                        ),
                    ),
            )
            NativeCapsuleTabBar(
                items = tabs,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
            )
        }
    }
}

/** 文本样式快捷：给面板标题用（15–17pt 半粗 inks）。 */
@Composable
fun PanelTitle(text: String, modifier: Modifier = Modifier) {
    val c = nativeColors()
    Text(text, modifier = modifier, style = NativeTokens.body(FontWeight.SemiBold), color = c.ink)
}

/**
 * 面板头：标题一行，摘要另起一行灰色小字。
 * 摘要不跟着标题抢宽度——窄屏上标题会被挤成竖排（回归里真出现过）。
 */
@Composable
fun PanelHeader(title: String, summary: String? = null, modifier: Modifier = Modifier) {
    val c = nativeColors()
    Column(modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = NativeTokens.body(FontWeight.SemiBold),
            color = c.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!summary.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = summary,
                style = NativeTokens.caption(),
                color = c.ink2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 内容间距：面板之间 14pt。 */
@Composable
fun PanelGap() = Spacer(Modifier.height(NativeTokens.Space.panelGap))

/** 面板内的操作按钮：面板本身是白玻璃，按钮要有一层 well 底 + 细边才看得出可点。 */
@Composable
fun NativePanelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    val c = nativeColors()
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(c.well)
            .border(0.6.dp, c.hairline, RoundedCornerShape(22.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = if (enabled) c.ink2 else c.ink3,
                    modifier = Modifier.size(17.dp),
                )
            }
            Text(
                text = text,
                fontSize = NativeTokens.Type.labelSize,
                fontWeight = FontWeight.Medium,
                color = if (enabled) c.ink else c.ink3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
