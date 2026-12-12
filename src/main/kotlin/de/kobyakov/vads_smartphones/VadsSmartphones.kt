package de.kobyakov.vads_smartphones

import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents.registerDataComponents
import de.kobyakov.vads_smartphones.items.initializeItems
import de.kobyakov.vads_smartphones.networking.initializeNetworking
import de.kobyakov.vads_smartphones.statistics.initializeStats
import net.fabricmc.api.ModInitializer
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object VadsSmartphones : ModInitializer {
    const val MOD_ID: String = "vads_smartphones"

    val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

    override fun onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.
        registerDataComponents()
        initializeNetworking()
        initializeItems()
        initializeStats()

        LOGGER.info("Loaded Vad's Smartphones :)")
    }

    @JvmStatic
    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)
}
