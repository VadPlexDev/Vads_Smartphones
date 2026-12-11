package de.kobyakov.vads_smartphones.util.phone

import com.mojang.serialization.Codec
import de.kobyakov.vads_smartphones.util.VadsSmartphonesRegistries.PHONE_APPLICATION_REGISTRY
import de.kobyakov.vads_smartphones.util.VadsSmartphonesRegistries.PHONE_APPLICATION_REGISTRY_KEY
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.Identifier

/**
 * Interface used as a standard to make working with Apps easier
 */
interface PhoneApplication {
    /**
     * Method for obtaining a icon that can be rendered in the App. The implementation is up to the specific App Stereotype
     */
    fun getAppIcon(): Identifier

    /**
     * Method to check if the Application should be excluded from the HomeScreen
     */
    fun isExcludedFromHomeScreen(): Boolean

    companion object {
        val CODEC: Codec<PhoneApplication> = PHONE_APPLICATION_REGISTRY.byNameCodec()

        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PhoneApplication> =
            ByteBufCodecs.registry(PHONE_APPLICATION_REGISTRY_KEY)
    }
}