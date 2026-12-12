package de.kobyakov.vads_smartphones.util.phone

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import de.kobyakov.vads_smartphones.VadsSmartphones
import net.minecraft.core.UUIDUtil
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.Identifier
import java.util.*


data class PhoneProfile(
    val profileId: UUID,
    var currentApplication: PhoneApplication,
    val backgroundImageLookupMap: MutableMap<PhoneApplication, Identifier>,
    val installedApplications: MutableList<PhoneApplication>
) {
    //No Args Constructor kept private. Is used for the empty() funcitonality. Use the NIL-UUID
    private constructor() : this(
        UUID.fromString("00000000-0000-0000-0000-000000000000"),
        VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN,
        mutableMapOf(VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN to DEBUG_DISPLAY_TEXTURE),
        mutableListOf(
            VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN,
            VadsSmartphonesDefaultPhoneApplications.DEBUG_APP
        )
    )

    companion object {
        // Empty Profile for "null" cases
        @JvmStatic
        fun empty() = PhoneProfile()

        @JvmStatic
        fun random() = PhoneProfile(
            UUID.randomUUID(),
            VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN,
            mutableMapOf(VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN to DEBUG_DISPLAY_TEXTURE),
            mutableListOf(
                VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN,
                VadsSmartphonesDefaultPhoneApplications.DEBUG_APP,
                VadsSmartphonesDefaultPhoneApplications.DEBUG_APP_2
            )
        )

        @JvmStatic
        val STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            PhoneProfile::profileId,
            PhoneApplication.STREAM_CODEC,
            PhoneProfile::currentApplication,
            ByteBufCodecs.map(
                ::HashMap,
                PhoneApplication.STREAM_CODEC,
                Identifier.STREAM_CODEC
            ),
            PhoneProfile::backgroundImageLookupMap,
            ByteBufCodecs.collection(
                ::ArrayList,
                PhoneApplication.STREAM_CODEC
            ),
            PhoneProfile::installedApplications,
            ::PhoneProfile
        )

        @JvmStatic
        val CODEC: Codec<PhoneProfile> = RecordCodecBuilder.create {
            it.group(
                UUIDUtil.CODEC.fieldOf("profile_id").forGetter(PhoneProfile::profileId),
                PhoneApplication.CODEC.fieldOf("current_application").forGetter(PhoneProfile::currentApplication),
                Codec.unboundedMap<PhoneApplication, Identifier>(PhoneApplication.CODEC, Identifier.CODEC)
                    // Ensure that the unmapping also is a Mutable Map (kotlin quirk)
                    .xmap({ map -> map.toMutableMap() }, { map -> map })
                    .fieldOf("background_image_lookup_map").forGetter(PhoneProfile::backgroundImageLookupMap),
                Codec.list(PhoneApplication.CODEC).fieldOf("installed_applications")
                    .forGetter(PhoneProfile::installedApplications)
            ).apply(it, ::PhoneProfile)
        }

        //TODO: Change to "cooler" background texture and move to a collection class
        private val DEBUG_DISPLAY_TEXTURE = VadsSmartphones.id("textures/gui/phone/screen/debug_phone_off.png")
    }
}