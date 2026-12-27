package com.github.mytv.music.ui.car

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.github.mytv.music.ui.theme.LayoutMode

/**
 * 车机模式的虚拟设备规格：短边固定 540dp（竖屏窄于 600dp 走手机骨架，榜单 3 列；
 * 横屏长边随比例放大到 ≥600dp 走平板横屏骨架）。
 */
const val CAR_VIRTUAL_SHORT_DP = 540

/**
 * 车机竖屏播放页底部常驻导航条高度（不含系统导航栏）。
 * 与 PhoneBottomBar 的内部 `NavBarHeight`（64dp）保持一致；该值只在车机模式钩子里使用，不改 PhoneBottomBar。
 */
val CarDockHeight = 64.dp

/**
 * 当前窗口在车机模式（LayoutMode.Car）下要映射到的虚拟尺寸（dp）和密度倍率。
 * 缩放系数 = 540 / 系统短边，虚拟宽高 = 系统宽高 × 缩放系数；
 * 密度要反过来乘 1/缩放系数（即 系统短边 / 540）放大，逻辑宽度才等于虚拟宽度。
 * 非 Car 模式返回 null（不虚拟化）。
 */
data class VirtualDevice(val widthDp: Int, val heightDp: Int, val densityScale: Float)

fun virtualDeviceFor(layout: LayoutMode, widthDp: Int, heightDp: Int): VirtualDevice? {
    if (layout != LayoutMode.Car) return null
    val short = minOf(widthDp, heightDp)
    if (short <= 0) return null
    val shrink = CAR_VIRTUAL_SHORT_DP.toFloat() / short.toFloat()
    return VirtualDevice(
        widthDp = (widthDp * shrink).toInt().coerceAtLeast(1),
        heightDp = (heightDp * shrink).toInt().coerceAtLeast(1),
        // 逻辑宽度 = 像素 / 密度；要把短边缩到 540dp，密度要乘 短边/540（放大）。
        densityScale = 1f / shrink,
    )
}

/** 当前窗口在车机模式下的密度倍率（非车机返回 1f），由 MyMusicTheme 叠加到 LocalDensity。 */
@Composable
fun rememberCarDensityScale(layout: LayoutMode): Float {
    val configuration = LocalConfiguration.current
    return virtualDeviceFor(layout, configuration.screenWidthDp, configuration.screenHeightDp)?.densityScale ?: 1f
}
