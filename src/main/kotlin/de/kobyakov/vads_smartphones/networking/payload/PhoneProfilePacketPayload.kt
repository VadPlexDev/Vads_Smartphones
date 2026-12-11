package de.kobyakov.vads_smartphones.networking.payload

import de.kobyakov.vads_smartphones.VadsSmartphones
import de.kobyakov.vads_smartphones.util.phone.PhoneProfile
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

data class PhoneProfilePacketPayload(val targetItemStackSlot: Int, val phoneProfile: PhoneProfile) :
    CustomPacketPayload {

    companion object {
        @JvmStatic
        val PHONE_PROFILE_PACKET = VadsSmartphones.id("phone_profile_packet")

        val TYPE: CustomPacketPayload.Type<PhoneProfilePacketPayload> = CustomPacketPayload.Type(PHONE_PROFILE_PACKET)

        val CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            PhoneProfilePacketPayload::targetItemStackSlot,
            PhoneProfile.STREAM_CODEC,
            PhoneProfilePacketPayload::phoneProfile,
            ::PhoneProfilePacketPayload
        )
    }

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }
}
