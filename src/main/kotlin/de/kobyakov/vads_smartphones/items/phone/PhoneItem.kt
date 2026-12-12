package de.kobyakov.vads_smartphones.items.phone

import de.kobyakov.vads_smartphones.VadsSmartphones
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.CHARGE_DURATION_TICK
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.LAST_CHARGE_DRAIN_TICK
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.PHONE_ON_OFF
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.PHONE_OUT_OF_CHARGE
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.PHONE_PROFILE
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.PHONE_TURNED_OFF_TICK
import de.kobyakov.vads_smartphones.networking.payload.PhoneOnOffPacketPayload
import de.kobyakov.vads_smartphones.networking.payload.PhoneProfilePacketPayload
import de.kobyakov.vads_smartphones.statistics.PHONES_CREATED
import de.kobyakov.vads_smartphones.statistics.PHONE_OPENED
import de.kobyakov.vads_smartphones.util.InventoryUtils
import de.kobyakov.vads_smartphones.util.phone.PhoneProfile
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.core.component.DataComponents
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.DyedItemColor
import net.minecraft.world.level.Level

class PhoneItem : Item {

    constructor(properties: Properties, phoneColor: DyedItemColor, singleChargeDuration: Int) : super(
        properties
            // Intially the phone is off. We also ensure here that we definitely have!!! the component
            .component(PHONE_ON_OFF, false)
            .component(PHONE_OUT_OF_CHARGE, false)
            // Ensure the backup color of White
            .component(DataComponents.DYED_COLOR, phoneColor)
            // Battery Life (Default) = 118800 ticks (1 Hour 39 minutes minutes) (99 * 1200)
            .component(CHARGE_DURATION_TICK, singleChargeDuration)
            .stacksTo(1)
            // 100 Percent charged
            .durability(100)
    )

    constructor(properties: Properties, singleChargeDuration: Int = 1200) :
            this(properties, DyedItemColor(0xFFFFFF), singleChargeDuration)

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        val itemStack = player.getItemInHand(hand);
        player.openItemGui(itemStack, hand);
        player.awardStat(Stats.ITEM_USED.get(this));
        player.awardStat(PHONE_OPENED)
        return InteractionResult.SUCCESS;
    }

    override fun allowComponentsUpdateAnimation(
        player: Player,
        hand: InteractionHand,
        oldStack: ItemStack,
        newStack: ItemStack
    ): Boolean {
        //We don't want this jitter to happen as we update the data constantly.
        return false
    }

    override fun inventoryTick(itemStack: ItemStack, level: ServerLevel, owner: Entity, slot: EquipmentSlot?) {
        super.inventoryTick(itemStack, level, owner, slot)
        if (level.isClientSide) return
        val powerStatus = itemStack.get(PHONE_ON_OFF) ?: return
        if (!powerStatus) return
        val currentTick = level.gameTime

        val duration = itemStack.get(CHARGE_DURATION_TICK) ?: return
        if (duration < 0) return

        val lastDrainTick = itemStack.get(LAST_CHARGE_DRAIN_TICK)
            ?: currentTick.also {
                itemStack.set(LAST_CHARGE_DRAIN_TICK, it)
            }
        val elapsedTicks = currentTick - lastDrainTick

        if (elapsedTicks >= duration) {
            itemStack.set(LAST_CHARGE_DRAIN_TICK, currentTick)
            val damageToApply = (elapsedTicks / duration).toInt()
            if (itemStack.maxDamage - (damageToApply + itemStack.damageValue) < 1) {
                itemStack.damageValue = itemStack.maxDamage;
                itemStack.set(PHONE_ON_OFF, false)
                itemStack.set(PHONE_OUT_OF_CHARGE, true)
            } else {
                itemStack.damageValue += damageToApply
            }
        }
    }

    companion object {
        /**
         *  Get the phone profile of an itemStack. Only works if associated item is PhoneItem.
         *  If the DataComponent of phone_profile exists, it will return it. If it is null, it will return
         *  the empty PhoneProfile Singleton. [de.kobyakov.vads_smartphones.util.phone.PhoneProfile.Companion.empty]
         */
        @JvmStatic
        fun phoneProfile(stack: ItemStack, player: Player?): PhoneProfile {
            if (stack.has(PHONE_PROFILE)) {
                // We always create a non-null profile so this should NOT happen.
                // But just in case, we will return an empty one if it happens to be null. The phone will break in that case
                return stack.get(PHONE_PROFILE) ?: run {
                    VadsSmartphones.LOGGER.error("Found Data component but was null. Returned empty")
                    return PhoneProfile.empty()
                }
            }
            return PhoneProfile.random().also {
                stack.set(PHONE_PROFILE, it)
                //Increment the counter if it is a new phone
                if (player is ServerPlayer) {
                    player.awardStat(PHONES_CREATED)
                } else if (player != null) {
                    //If player is not ServerPlayer, it must be client
                    ClientPlayNetworking.send(
                        PhoneProfilePacketPayload(
                            player.inventory.findSlotMatchingItem(stack),
                            it
                        )
                    )
                }
            }
        }

        /**
         *  Pass in an itemStack. If it has a PhoneItem associated to it, it will turn it on.
         */
        @JvmStatic
        fun turnOn(itemStack: ItemStack, level: Level, player: Player?) {
            // Validate that ItemStack even has a phone
            if (!itemStack.hasPhoneItem()) return
            // Validate that phone can be operated (has juice)
            if (itemStack.get(PHONE_OUT_OF_CHARGE) == true) return
            // Sync to server first
            if (level.isClientSide && player != null) {
                ClientPlayNetworking.send(
                    PhoneOnOffPacketPayload(
                        true,
                        InventoryUtils.phoneItemStackMatchingProfileIdSlot(itemStack, player.inventory),
                        level.gameTime
                    )
                )
            }
            // Then client side logic
            itemStack.set(PHONE_ON_OFF, true)
            //Init our timer (No turned off tick = never turned on before!)
            if (!itemStack.has(PHONE_TURNED_OFF_TICK)) {
                itemStack.set(LAST_CHARGE_DRAIN_TICK, level.gameTime)
            }
        }

        /**
         *  Pass in an itemStack. If it has a PhoneItem associated to it, it will turn it off.
         */
        @JvmStatic
        fun turnOff(itemStack: ItemStack, level: Level, player: Player?) {
            // Validate that ItemStack even has a phone
            if (!itemStack.hasPhoneItem()) return
            // Validate that phone can be operated (has juice)
            if (itemStack.get(PHONE_OUT_OF_CHARGE) == true) return
            // Sync to server if possible
            if (level.isClientSide && player != null) {
                ClientPlayNetworking.send(
                    PhoneOnOffPacketPayload(
                        false,
                        InventoryUtils.phoneItemStackMatchingProfileIdSlot(itemStack, player.inventory),
                        level.gameTime
                    )
                )
            }
            itemStack.set(PHONE_ON_OFF, false)
            itemStack.set(PHONE_TURNED_OFF_TICK, level.gameTime)

        }
    }
}

/**
 * Extension function on ItemStack.
 * If the ItemStack has the DataComponent "vads_smartphones.phone_on_off_status", it returns its value. Else return null.
 */
fun ItemStack.isPhoneOn(): Boolean? {
    if (this.item is PhoneItem) {
        //If it is phone but SOMEHOW it is null (which should not happen), return false to init anyway
        return this[PHONE_ON_OFF]
    }
    return null
}

/**
 * Extension function on ItemStack.
 * Ensures that the ItemStack even HAS a PhoneItem associated to it
 */
fun ItemStack.hasPhoneItem(): Boolean {
    return this.item is PhoneItem
}