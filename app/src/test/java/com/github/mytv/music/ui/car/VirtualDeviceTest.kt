package com.github.mytv.music.ui.car

import androidx.compose.ui.unit.Density
import com.github.mytv.music.ui.theme.FontScale
import com.github.mytv.music.ui.theme.LayoutMode
import com.github.mytv.music.ui.theme.appDensity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VirtualDeviceTest {
    @Test
    fun `non car layouts are not virtualized`() {
        assertNull(virtualDeviceFor(LayoutMode.Auto, 960, 540))
        assertNull(virtualDeviceFor(LayoutMode.Phone, 960, 540))
        assertNull(virtualDeviceFor(LayoutMode.Tablet, 960, 540))
        assertNull(virtualDeviceFor(LayoutMode.Tv, 960, 540))
    }

    @Test
    fun `landscape car maps to tablet skeleton`() {
        // 1920x1080 density 2 -> 系统 960x540dp，短边 540 已是目标值，倍率 1
        val v = virtualDeviceFor(LayoutMode.Car, 960, 540)!!
        assertEquals(960, v.widthDp)
        assertEquals(540, v.heightDp)
        assertEquals(1f, v.densityScale, 0.0001f)
        // 宽 >= 600 走平板横屏骨架
        assertEquals(true, v.widthDp >= 600)
    }

    @Test
    fun `portrait pad maps to phone skeleton with 540 short edge`() {
        // 小米 pad 5 竖屏约 800x1280dp（示意值），短边压到 540
        val v = virtualDeviceFor(LayoutMode.Car, 800, 1280)!!
        assertEquals(540, v.widthDp)
        assertEquals(864, v.heightDp)
        assertEquals(1.4815f, v.densityScale, 0.002f)
        // 竖屏宽 < 600 走手机骨架，榜单 3 列（480 <= 540 < 720）
        assertEquals(true, v.widthDp < 600)
        assertEquals(true, v.widthDp >= 480 && v.widthDp < 720)
    }

    @Test
    fun `density scaling shrinks logical width to match virtual width`() {
        // 物理像素不变时，密度乘上 densityScale 后，逻辑宽度 = 像素 / (density * densityScale)
        val rawWidthDp = 800
        val rawHeightDp = 1280
        val v = virtualDeviceFor(LayoutMode.Car, rawWidthDp, rawHeightDp)!!
        val source = Density(2f, 1f)
        val scaled = appDensity(source, 100, FontScale.Standard, v.densityScale)
        // 逻辑宽度 = 原始逻辑宽度 / densityScale
        val logicalWidth = rawWidthDp / scaled.density * source.density
        assertEquals(v.widthDp.toFloat(), logicalWidth, 1f)
    }

    @Test
    fun `car mode is not virtualized for other layouts`() {
        assertEquals(LayoutMode.Car, LayoutMode.entries.first { it.name == "Car" })
        assertNull(virtualDeviceFor(LayoutMode.Phone, 411, 915))
    }
}
