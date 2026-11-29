package com.modelshelf.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.isSystemInDarkTheme

/** 用户可选的外观，默认跟随系统。 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun parse(raw: String?): ThemeMode = entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

/** 当前生效的色板。界面只读这个局部值，不直接碰 [NativeTokens.Light]/[NativeTokens.Dark]。 */
val LocalNativeColors = staticCompositionLocalOf { lightNativeColors() }

/** 当前是否深色。极少数地方（状态栏图标、渐变遮罩）需要布尔值而不是色值。 */
val LocalNativeDark = staticCompositionLocalOf { false }

/**
 * 把 [ThemeMode] 解析成「这一帧到底是深还是浅」，再把色板喂给整棵树。
 *
 * `SYSTEM` 直接读 `isSystemInDarkTheme()`，系统切换时 Compose 会重组，不需要监听广播。
 */
@Composable
fun NativeTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    CompositionLocalProvider(
        LocalNativeColors provides if (dark) darkNativeColors() else lightNativeColors(),
        LocalNativeDark provides dark,
        content = content,
    )
}

/** 浅色板，取自 [NativeTokens.Light]。 */
fun lightNativeColors(): NativeColors = NativeColors(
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

/** 深色板，取自 [NativeTokens.Dark]。 */
fun darkNativeColors(): NativeColors = NativeColors(
    canvas = NativeTokens.Dark.canvas,
    well = NativeTokens.Dark.well,
    hairline = NativeTokens.Dark.hairline,
    ink = NativeTokens.Dark.ink,
    ink2 = NativeTokens.Dark.ink2,
    ink3 = NativeTokens.Dark.ink3,
    tint = NativeTokens.Dark.tint,
    glow = NativeTokens.Dark.glow,
    mist = NativeTokens.Dark.mist,
    glass = NativeTokens.Dark.glass,
    glassClear = NativeTokens.Dark.glassClear,
    rimTop = NativeTokens.Dark.rimTop,
    rimBottom = NativeTokens.Dark.rimBottom,
    shadow = NativeTokens.Dark.shadow,
    error = NativeTokens.Dark.error,
    success = NativeTokens.Dark.success,
)

/** 组件里统一用这个读色，读到的就是当前主题的色板。 */
@Composable
@ReadOnlyComposable
fun nativeColors(): NativeColors = LocalNativeColors.current

/** 当前是否深色，供状态栏、遮罩这类需要明暗判断的地方使用。 */
@Composable
@ReadOnlyComposable
fun nativeDark(): Boolean = LocalNativeDark.current
