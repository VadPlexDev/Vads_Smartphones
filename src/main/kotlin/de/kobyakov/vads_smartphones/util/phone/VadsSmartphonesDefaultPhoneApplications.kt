package de.kobyakov.vads_smartphones.util.phone

import de.kobyakov.vads_smartphones.VadsSmartphones
import de.kobyakov.vads_smartphones.VadsSmartphones.LOGGER
import de.kobyakov.vads_smartphones.VadsSmartphones.MOD_ID
import de.kobyakov.vads_smartphones.util.VadsSmartphonesRegistries.PHONE_APPLICATION_REGISTRY
import net.minecraft.core.Registry
import net.minecraft.resources.Identifier

object VadsSmartphonesDefaultPhoneApplications {

    val HOME_SCREEN = Registry.register(
        PHONE_APPLICATION_REGISTRY,
        VadsSmartphones.id("home_screen"),
        HiddenDefaultPhoneApplication(VadsSmartphones.id("phone/app_icons/home_screen_app"))
    )

    val DEBUG_APP = Registry.register(
        PHONE_APPLICATION_REGISTRY,
        VadsSmartphones.id("debug_app"),
        DefaultPhoneApplication(VadsSmartphones.id("phone/app_icons/debug_app"))
    )

    val DEBUG_APP_2 = Registry.register(
        PHONE_APPLICATION_REGISTRY,
        VadsSmartphones.id("debug_app_2"),
        DefaultPhoneApplication(VadsSmartphones.id("phone/app_icons/debug_app"))
    )


    fun initialize() {
        LOGGER.info("Registering Default Phone Applications for $MOD_ID")
    }

    class DefaultPhoneApplication(
        private val appIcon: Identifier
    ) : PhoneApplication {

        override fun getAppIcon(): Identifier {
            return this.appIcon
        }

        override fun isExcludedFromHomeScreen(): Boolean {
            return false
        }
    }

    /**
     * The "hidden" means that it will now show up in the HomeScreen Application etc.
     * Example: The HomeScreen is a Hidden Application
     */
    class HiddenDefaultPhoneApplication(
        private val appIcon: Identifier
    ) : PhoneApplication {
        override fun getAppIcon(): Identifier {
            return appIcon
        }

        override fun isExcludedFromHomeScreen(): Boolean {
            return true
        }

    }
}