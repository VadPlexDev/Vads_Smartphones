package de.kobyakov.vads_smartphones.client.gui.phone.applications

import de.kobyakov.vads_smartphones.client.gui.layout.CustomizableScrollableLayout
import de.kobyakov.vads_smartphones.client.gui.phone.PhoneScreen
import de.kobyakov.vads_smartphones.client.gui.widget.rounded_button.RoundedImageButton
import de.kobyakov.vads_smartphones.client.gui.widget.scroll.ScrollbarSettingsUtils
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents
import de.kobyakov.vads_smartphones.util.phone.PhoneApplication
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.layouts.GridLayout
import net.minecraft.client.gui.layouts.Layout
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component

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

    private const val HOME_SCREEN_SPACING = 5
    fun homeScreenContent(phoneScreen: PhoneScreen): List<Layout> {
        val font = phoneScreen.font
        val content = GridLayout().spacing(HOME_SCREEN_SPACING)
        // GridLayout deals with rows and columns.
        // We have a spacing between children of w in all directions
        // So for width we have:
        // displayWidth = w + child + w + child + w + child + w etc.
        // All Applications (Will be buttons) have to be exactly square.
        // The design:
        // app1 app2 app3
        // app4 app5 app6 ...
        // Three apps per row.
        // So: width (per icon) = (phoneDisplayWidth - 4*w (for spacing) ) / 3
        val width = (phoneScreen.phoneItemDisplayWidth - 4 * HOME_SCREEN_SPACING) / 3
        // Add a padding to the top
        content.addChild(
            // Padding
            StringWidget(phoneScreen.phoneItemDisplayWidth, 5, Component.empty(), font), 0, 0
        )
        // We go through the list of installed apps, and filter out exludables
        phoneScreen.phoneItemStack[VadsSmartphonesDataComponents.PHONE_PROFILE]!!
            .installedApplications
            .filter { !it.isExcludedFromHomeScreen() }
            .forEachIndexed { index, application ->
                // We need to infer 2 things:
                // 1. Placement in column: we take index mod 3. So first element is 0, second 1, third 2
                // 2. Placement in row: We divide by 3 (automatic floor by Kotlin). This should place it right
                content.addChild(
                    appIconButton(application, width) { _ -> phoneScreen.setApplication(application) },
                    // Add a row because of padding row
                    index / 3 + 1,
                    index % 3
                )
            }
        return listOf(content)
    }

    private fun appIconButton(phoneApp: PhoneApplication, length: Int, onPress: Button.OnPress): RoundedImageButton {
        return RoundedImageButton(
            length,
            length,
            WidgetSprites(phoneApp.getAppIcon()),
            onPress,
            Component.empty(),
            5f
        )
    }
}