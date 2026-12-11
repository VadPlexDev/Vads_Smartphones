package de.kobyakov.vads_smartphones.networking

import de.kobyakov.vads_smartphones.VadsSmartphones.LOGGER
import de.kobyakov.vads_smartphones.VadsSmartphones.MOD_ID
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.LAST_CHARGE_DRAIN_TICK
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.PHONE_PROFILE
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.PHONE_TURNED_OFF_TICK
import de.kobyakov.vads_smartphones.networking.payload.PhoneOnOffPacketPayload
import de.kobyakov.vads_smartphones.networking.payload.PhoneProfilePacketPayload
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking

fun initializeNetworking() {

    PayloadTypeRegistry.serverboundPlay().register(PhoneOnOffPacketPayload.TYPE, PhoneOnOffPacketPayload.CODEC)
    PayloadTypeRegistry.serverboundPlay().register(PhoneProfilePacketPayload.TYPE, PhoneProfilePacketPayload.CODEC)

    //PhoneOnOffPacketPayload
    ServerPlayNetworking.registerGlobalReceiver(
        PhoneOnOffPacketPayload.TYPE
    ) { payload, context ->
        val targetItemStack = context.player().inventory.getItem(payload.targetItemStackSlot)
        //Has to be a packet to ensure synchronization between Client and Server
        targetItemStack[VadsSmartphonesDataComponents.PHONE_ON_OFF] = payload.onOff
        //Mirror logic from PhoneItem turnOn() / turnOff()
        //If onOff is true, it is turned
        if (payload.onOff) {
            if (!targetItemStack.has(PHONE_TURNED_OFF_TICK)) {
                targetItemStack[LAST_CHARGE_DRAIN_TICK] = payload.gameTime
            }
        }
        //If onOff is false, we want to turn off, therefore we need to update the turned off tick
        else {
            targetItemStack[PHONE_TURNED_OFF_TICK] = payload.gameTime
        }
    }

    //PhoneProfilePackoutLayout
    ServerPlayNetworking.registerGlobalReceiver(PhoneProfilePacketPayload.TYPE) { payload, context ->
        val targetItemStack = context.player().inventory.getItem(payload.targetItemStackSlot)
        // Ensure that the itemStack is registered on the server too
        targetItemStack[PHONE_PROFILE] = payload.phoneProfile
    }
    LOGGER.info("Initializing networking for $MOD_ID")
}