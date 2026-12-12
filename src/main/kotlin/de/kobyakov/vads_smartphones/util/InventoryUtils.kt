package de.kobyakov.vads_smartphones.util

import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents
import net.minecraft.core.component.DataComponentType
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.ItemStack
import java.util.*

object InventoryUtils {

    /**
     * Allows filtering Slots in an inventory based solely on a single Component (value inside that one)
     */
    fun <T : Any, V : Any> Inventory.findFirstSlotMatchingComponent(
        component: DataComponentType<T>,
        expectedValue: V,
        componentModificationFunction: ((T?) -> V)?
    ): Int {
        for (i in 0..this.containerSize) {
            val stack = this.getItem(i)
            if (stack.has(component)) {
                val componentValue = stack.get(component)
                if (componentModificationFunction != null) {
                    if (Objects.equals(componentModificationFunction.invoke(componentValue), expectedValue)) {
                        return i
                    }
                } else {
                    if (Objects.equals(componentValue, expectedValue)) {
                        return i
                    }
                }
            }
        }
        return -1
    }

    fun <T : Any, V : Any> Inventory.findFirstSlotMatchingComponent(
        component: DataComponentType<T>,
        expectedValue: V
    ): Int {
        return this.findFirstSlotMatchingComponent(component, expectedValue, null)
    }


    fun phoneItemStackMatchingProfileIdSlot(itemStack: ItemStack, inventory: Inventory): Int {
        return inventory.findFirstSlotMatchingComponent(
            VadsSmartphonesDataComponents.PHONE_PROFILE,
            itemStack.get(VadsSmartphonesDataComponents.PHONE_PROFILE)!!.profileId
        ) { phoneProfile -> phoneProfile!!.profileId }
    }

}