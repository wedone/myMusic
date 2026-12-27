package com.github.mytv.music.ui.car

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.mytv.music.ui.MusicActions
import com.github.mytv.music.ui.MusicUiState
import com.github.mytv.music.ui.adaptive.PhoneBottomBar
import com.github.mytv.music.ui.components.AppWindow
import com.github.mytv.music.ui.components.LocalCoverVisibilityScope
import com.github.mytv.music.ui.components.LocalSelectionChrome
import com.github.mytv.music.ui.theme.BlurPolicy
import com.github.mytv.music.ui.theme.LayoutMode
import com.github.mytv.music.ui.theme.LocalAppearance
import com.github.mytv.music.ui.theme.LocalBlurPolicy
import com.github.mytv.music.ui.theme.PlayerTheme

/**
 * 车机竖屏播放页底部常驻导航条高度：仅当布局是车机模式、手机骨架（竖屏）、非矮窗口且播放页打开时返回
 * [CarDockHeight]，其余情况返回 0.dp（非车机手机恢复上游行为，播放页会盖住底栏）。
 * 调用方用它给播放页容器、更新胶囊和 Snackbar 让位，避免盖住播放页底部的上下曲、播放/暂停和工具栏。
 * [window] 由调用方传入当前外壳窗口；不能在这里读 LocalAppWindow——调用点在外壳提供之前拿不到真实窗口。
 */
@Composable
fun rememberCarPlayerDockHeight(window: AppWindow, playerVisible: Boolean): Dp {
    val layout = LocalAppearance.current.layout
    return if (layout == LayoutMode.Car && window.isPhone && !window.short && playerVisible) CarDockHeight else 0.dp
}

/**
 * 车机竖屏播放页常驻四入口：盖在播放页之上，复用外壳的 [PhoneBottomBar] 导航条（不显示迷你播放器、隐藏多选 Dock）。
 * 用播放页的深色主题与实色底，避免深色播放页下面露出浅色外壳。
 */
@Composable
fun CarPlayerDock(
    state: MusicUiState,
    position: State<Long>,
    selected: String,
    actions: MusicActions,
    onSelect: (String) -> Unit,
    onOpenQueue: () -> Unit,
    visible: Boolean,
    modifier: Modifier = Modifier,
    leadingBack: (() -> Unit)? = null,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        CompositionLocalProvider(LocalCoverVisibilityScope provides this) {
            PlayerTheme {
                CompositionLocalProvider(
                    LocalBlurPolicy provides BlurPolicy(enabled = false),
                    LocalSelectionChrome provides null,
                ) {
                    PhoneBottomBar(
                        state = state,
                        position = position,
                        selected = selected,
                        actions = actions,
                        onSelect = onSelect,
                        onOpenQueue = onOpenQueue,
                        showMiniPlayer = false,
                        leadingBack = leadingBack,
                    )
                }
            }
        }
    }
}
