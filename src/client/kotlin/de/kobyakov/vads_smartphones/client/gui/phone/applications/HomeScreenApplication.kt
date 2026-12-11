package de.kobyakov.vads_smartphones.client.gui.phone.applications

import de.kobyakov.vads_smartphones.client.gui.layout.CustomizableScrollableLayout
import de.kobyakov.vads_smartphones.client.gui.phone.PhoneScreen
import de.kobyakov.vads_smartphones.client.gui.widget.scroll.ScrollbarSettingsUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.layouts.Layout
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.layouts.LinearLayout

object HomeScreenApplication {
    fun createCustomizableScrollBarForHomescreen(
        minecraft: Minecraft,
        content: List<LayoutElement>,
        maxWidth: Int,
        maxHeight: Int
    ): CustomizableScrollableLayout {
        if (content.size != 1) {
            throw IllegalArgumentException("Passed list must contain exactly one LayoutElement")
        }
        if (content[0] !is Layout) {
            throw IllegalArgumentException("The passed content element must be of class Layout or subclass")
        }
        return CustomizableScrollableLayout.builder()
            .minecraft(minecraft)
            .content(content[0] as Layout)
            .maxWidth(maxWidth)
            .maxHeight(maxHeight)
            .minWidth(maxWidth)
            .minHeight(maxHeight)
            .scrollbarSpacing(2)
            //TODO: Investigate why this ReserveStartegy renders wrong
            .reserveStrategy(CustomizableScrollableLayout.ReserveStrategy.BOTH)
            .scrollbarSettings(
                ScrollbarSettingsUtils.settingsWithDefaultScroller(
                    5,
                    32,
                    10,
                    true
                )
            )
            .build()
    }

    fun homeScreenContent(phoneScreen: PhoneScreen): List<Layout> {
        val width = phoneScreen.phoneItemDisplayWidth
        val font = phoneScreen.font
        val content = LinearLayout.vertical().spacing(2)
        //TODO: Add content.addChild() for dynamic applications
        // Read applications from PhoneProfile
        return listOf(content)
    }
}