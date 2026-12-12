package de.kobyakov.vads_smartphones.client.registry

import de.kobyakov.vads_smartphones.VadsSmartphones.LOGGER
import de.kobyakov.vads_smartphones.VadsSmartphones.MOD_ID
import de.kobyakov.vads_smartphones.client.gui.phone.applications.DebugApplication
import de.kobyakov.vads_smartphones.client.gui.phone.applications.HomeScreenApplication
import de.kobyakov.vads_smartphones.client.util.PhoneApplicationFactoryAndSupplierHolder
import de.kobyakov.vads_smartphones.util.VadsSmartphonesRegistries
import de.kobyakov.vads_smartphones.util.phone.PhoneApplication
import de.kobyakov.vads_smartphones.util.phone.VadsSmartphonesDefaultPhoneApplications.DEBUG_APP
import de.kobyakov.vads_smartphones.util.phone.VadsSmartphonesDefaultPhoneApplications.DEBUG_APP_2
import de.kobyakov.vads_smartphones.util.phone.VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap

object VadsSmartphonesClientPhoneApplicationRegistry {

    private val LAYOUT_FACTORIES: MutableMap<PhoneApplication, PhoneApplicationFactoryAndSupplierHolder> =
        Reference2ObjectOpenHashMap()

    /**
     * Register the factory under the Instance of an already registered
     */
    fun register(
        entry: PhoneApplication,
        phoneApplicationFactoryAndSupplierHolder: PhoneApplicationFactoryAndSupplierHolder
    ) {
        if (!VadsSmartphonesRegistries.PHONE_APPLICATION_REGISTRY.contains(entry)) {
            throw IllegalStateException("The application instance must be registered.")
        }
        if (LAYOUT_FACTORIES.putIfAbsent(entry, phoneApplicationFactoryAndSupplierHolder) != null) {
            throw IllegalStateException(
                "Duplicate Layout registered for: " + VadsSmartphonesRegistries.PHONE_APPLICATION_REGISTRY.getKey(
                    entry
                )
            );
        }
    }

    /**
     *  Get the factory method based on the PhoneApplicationType. May return null
     */
    fun getFactoryAndSupplierMethod(application: PhoneApplication): PhoneApplicationFactoryAndSupplierHolder? {
        return LAYOUT_FACTORIES[application]
    }

    fun initialize() {
        LOGGER.info("Registering Layouts associated to PhoneApplication for $MOD_ID")
        // Note to self: Initialize here
        register(
            HOME_SCREEN, PhoneApplicationFactoryAndSupplierHolder(
                layoutFactory = HomeScreenApplication::createCustomizableScrollBarForHomescreen,
                layoutElementsSupplier = HomeScreenApplication::homeScreenContent
            )
        )
        register(
            DEBUG_APP, PhoneApplicationFactoryAndSupplierHolder(
                layoutFactory = HomeScreenApplication::createCustomizableScrollBarForHomescreen,
                layoutElementsSupplier = DebugApplication::debugScreenContent
            )
        )
        register(
            DEBUG_APP_2, PhoneApplicationFactoryAndSupplierHolder(
                layoutFactory = HomeScreenApplication::createCustomizableScrollBarForHomescreen,
                layoutElementsSupplier = DebugApplication::debugScreenContent
            )
        )
    }
}