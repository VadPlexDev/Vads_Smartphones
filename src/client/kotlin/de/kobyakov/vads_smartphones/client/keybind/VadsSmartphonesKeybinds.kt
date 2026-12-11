package de.kobyakov.vads_smartphones.client.keybind

import com.mojang.blaze3d.platform.InputConstants
import de.kobyakov.vads_smartphones.VadsSmartphones
import de.kobyakov.vads_smartphones.VadsSmartphones.LOGGER
import de.kobyakov.vads_smartphones.VadsSmartphones.MOD_ID
import de.kobyakov.vads_smartphones.client.gui.phone.PhoneScreen
import de.kobyakov.vads_smartphones.items.phone.PhoneItem
import de.kobyakov.vads_smartphones.items.phone.isPhoneOn
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents
import net.minecraft.client.KeyMapping

// Keybind Category to sort it nicely
val PLEXIS_SMARTPHONES_KEYBIND_CATEGORY: KeyMapping.Category = KeyMapping.Category.register(
    VadsSmartphones.id("ds_smartphones_keybind_category")
)

//Keybinds
val DEBUG_GUI_KEYBIND = KeyMappingHelper.registerKeyMapping(
    KeyMapping(
        "key.$MOD_ID.debug_phone",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_P,
        PLEXIS_SMARTPHONES_KEYBIND_CATEGORY
    )
)

val SWITCH_POWER_PHONE = KeyMappingHelper.registerKeyMapping(
    KeyMapping(
        "key.$MOD_ID.switch_phone_status",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_O,
        PLEXIS_SMARTPHONES_KEYBIND_CATEGORY
    )
)


// Register different KeyBind events
private fun registerClientTickEvents() {
    // Opening DEBUG_GUI Event
    LOGGER.info("Registered ClientTickEvents for $MOD_ID")
}

private fun registerScreenEvents() {
    ScreenEvents.BEFORE_INIT.register { minecraft, screen, i, i1 ->
        if (screen !is PhoneScreen) return@register

        ScreenKeyboardEvents.afterKeyPress(screen).register { screen, event ->
            if (!SWITCH_POWER_PHONE.matches(event)) return@register

            val itemStack = (minecraft.gui.screen() as PhoneScreen).phoneItemStack
            itemStack.isPhoneOn()?.let { phoneOn ->
                if (phoneOn) {
                    PhoneItem.turnOff(itemStack, minecraft.level!!, minecraft.player)
                } else {
                    PhoneItem.turnOn(itemStack, minecraft.level!!, minecraft.player)
                }
            }
        }
    }

    LOGGER.info("Registered ScreenEvents for $MOD_ID")
}

fun initializeKeyinds() {
    registerClientTickEvents()
    registerScreenEvents()

    // Notify Log that we are done
    LOGGER.info("Initialized Keybinds for $MOD_ID")
}