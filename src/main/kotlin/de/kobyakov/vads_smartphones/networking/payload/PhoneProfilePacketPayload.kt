package de.kobyakov.vads_smartphones.networking.payload

import de.kobyakov.vads_smartphones.VadsSmartphones
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.PHONE_PROFILE
import de.kobyakov.vads_smartphones.util.phone.PhoneProfile
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.item.ItemStack

data class PhoneProfilePacketPayload(val targetItemStack: ItemStack, val phoneProfile: PhoneProfile) :
    CustomPacketPayload {

    init {
        require(targetItemStack.has(PHONE_PROFILE))
    }

    companion object {
        @JvmStatic
        val PHONE_PROFILE_PACKET = VadsSmartphones.id("phone_profile_packet")

        val TYPE: CustomPacketPayload.Type<PhoneProfilePacketPayload> = CustomPacketPayload.Type(PHONE_PROFILE_PACKET)

        val CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC,
            PhoneProfilePacketPayload::targetItemStack,
            PhoneProfile.STREAM_CODEC,
            PhoneProfilePacketPayload::phoneProfile,
            ::PhoneProfilePacketPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}
