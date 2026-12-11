package de.kobyakov.vads_smartphones.client.gui.phone.applications

import de.kobyakov.vads_smartphones.client.gui.phone.PhoneScreen
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.layouts.Layout
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.network.chat.Component

object DebugApplication {

    fun debugScreenContent(phoneScreen: PhoneScreen): List<Layout> {
        val width = phoneScreen.phoneItemDisplayWidth
        val font = phoneScreen.font
        val content = LinearLayout.vertical().spacing(2)
        content.addChild(
            StringWidget(
                Component.translatable("debug"),
                font
            ).also { it.setMaxWidth(width) })
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test")) { btn -> }.width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )
        content.addChild(
            Button.builder(Component.translatable("test"), { btn -> }).width(width).build()
        )

        return listOf(content)
    }
}