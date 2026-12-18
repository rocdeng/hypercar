package io.github.hypercar.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class LiquidGlassNavBarTest {
    @Test
    fun lightLensHasStrongerSelectionTint() {
        assertEquals(0.42f, lensTintAlpha(dark = false, dragProgress = 0f), 0.0001f)
        assertEquals(0.30f, lensTintAlpha(dark = false, dragProgress = 1f), 0.0001f)
    }

    @Test
    fun darkLensKeepsExistingTint() {
        assertEquals(0.18f, lensTintAlpha(dark = true, dragProgress = 0f), 0.0001f)
        assertEquals(0.10f, lensTintAlpha(dark = true, dragProgress = 1f), 0.0001f)
    }
}
