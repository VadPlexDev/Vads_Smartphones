package de.kobyakov.vads_smartphones.client.gui.phone

import de.kobyakov.vads_smartphones.VadsSmartphones
import de.kobyakov.vads_smartphones.client.gui.widget.background.BackgroundImageCompatible
import de.kobyakov.vads_smartphones.client.registry.VadsSmartphonesClientPhoneApplicationRegistry
import de.kobyakov.vads_smartphones.client.util.PhoneApplicationFactoryAndSupplierHolder
import de.kobyakov.vads_smartphones.client.util.PhoneApplicationFactoryAndSupplierHolder.Companion.construct
import de.kobyakov.vads_smartphones.client.util.PhoneApplicationFactoryAndSupplierHolder.Companion.get
import de.kobyakov.vads_smartphones.data.VadsSmartphonesDataComponents
import de.kobyakov.vads_smartphones.items.phone.PhoneItem
import de.kobyakov.vads_smartphones.networking.payload.PhoneProfilePacketPayload
import de.kobyakov.vads_smartphones.util.InventoryUtils
import de.kobyakov.vads_smartphones.util.phone.PhoneApplication
import de.kobyakov.vads_smartphones.util.phone.PhoneProfile
import de.kobyakov.vads_smartphones.util.phone.VadsSmartphonesDefaultPhoneApplications
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.*
import net.minecraft.client.gui.layouts.Layout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack


open class PhoneScreen(
    val phoneItemStack: ItemStack,
    title: Component
) : Screen(title) {
    init {
        //PhoneScreen may not be initialized if it is not attached to a PhoneItem.
        require(phoneItemStack.item is PhoneItem)
    }

    // Convert the Color, which is rbg, to ARGB with "bitwise and" and "bitwise or". The and is used for cleaning any Alpha values that sneaked in,
    //the or to enforce a fully opaque color. Provide a defualt white color as a fallback
    private val phoneColor: Int =
        (0xFF000000.toInt() or ((phoneItemStack[DataComponents.DYED_COLOR]?.rgb ?: 0xFFFFFF) and 0x00FFFFFF.toInt()))

    // Force a not-null check (!!), as we assume that a profile is already attached to the phone.
    // Any "normal" way would force a phoneProfile() execution before opening the GUI.
    private val profile: PhoneProfile = phoneItemStack[VadsSmartphonesDataComponents.PHONE_PROFILE]!!

    // Default texture size
    // Keep it for simplicity!
    protected val textureHeight = 200
    protected val textureWidth = 100

    //TODO: think about making phones of customizable size / ratio.

    // Item Screen / Display
    // We need to retain the 1:2 ratio of the phone
    // Can be NOT protected, as it is val. May be useful for some suppliers
    val phoneItemDisplayWidth = 94
    val phoneItemDisplayHeight = 188

    // Item Background
    protected val phoneItemBackgroundWidth = 100
    protected val phoneItemBackgroundHeight = 200

    //Keep a reference to the rendered widgets. Used to remove the widgets when phone turned off
    private var currentPhoneAppScreenLayout: Layout? = null

    // Reference to the home-screen-button :)
    // Allows exit from any app
    private val backToHomeScreenButton = ImageButton(
        0,
        0,
        phoneItemDisplayWidth / 10,
        phoneItemDisplayWidth / 10,
        WidgetSprites(VadsSmartphones.id("phone/button/test_button"))
    ) { _ ->
        this.setApplication(VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN)
    }

    override fun init() {
        super.init()
        this.addRenderableOnly(
            DebugLabel(
                profile.profileId.toString(),
                (this.width - this.font.width(profile.profileId.toString())) / 2,
                13,
                this.font
            )
        )
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        // Ensure this stays so that we keep the other extract-BlaBlaBlas.
        // Doing main logic here ensures the background behind the Phone Screen stays rendered at the top (Stack principle)
        super.extractBackground(graphics, mouseX, mouseY, a)
        val x = (this.width - phoneItemDisplayWidth) / 2
        val y = (this.height - phoneItemDisplayHeight) / 2

        renderScreen(graphics, x, y)
    }

    //Is rendered BEFORE the rest of extractBackground
    override fun extractTransparentBackground(graphics: GuiGraphicsExtractor) {
        // get middle of screen
        val x = (this.width - phoneItemBackgroundWidth) / 2
        val y = (this.height - phoneItemBackgroundHeight) / 2
        // Place the "Phone" bckground GUI texture
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            PHONE_GUI_BACKGROUND_TEXTURE,
            x, y,
            0f, 0f,
            phoneItemBackgroundWidth, phoneItemBackgroundHeight,
            textureWidth, textureHeight,
            phoneColor
        )
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        // TODO: Add custom functionality if applicable
        return super.mouseClicked(event, doubleClick)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, a)
        // Add the return button
        if (this.profile.currentApplication != VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN) {
            backToHomeScreenButton.extractRenderState(graphics, mouseX, mouseY, a)
        }
        //Overlay corners to have the effect of a rounded screen.
        //Makes GUI prettier and the screen rendering simpler
        val x = (this.width - phoneItemDisplayWidth) / 2
        val y = (this.height - phoneItemDisplayHeight) / 2
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            PHONE_GUI_CORNERS_TEXTURE,
            x, y,
            0f, 0f,
            phoneItemDisplayWidth, phoneItemDisplayHeight,
            textureWidth, textureHeight,
            textureWidth, textureHeight,
            phoneColor
        )
    }

    /**
     *  Remove the widget rendered if the phone is on. Used for turning off the phone :)
     */
    private fun removeCurrentPhoneScreenWidget() {
        this.currentPhoneAppScreenLayout?.visitChildren {
            if (it is AbstractWidget) removeWidget(it)
        }
        this.currentPhoneAppScreenLayout = null
        // Remove the button in all cases. It will be readded if needed
        removeWidget(backToHomeScreenButton)
    }

    private fun addPhoneApplicationScreenWidget(x: Int, y: Int) {
        // Get out factories for the current application
        val (layoutFactory, layoutElementsSupplier) = VadsSmartphonesClientPhoneApplicationRegistry.getFactoryAndSupplierMethod(
            this.profile.currentApplication
        ) ?: PhoneApplicationFactoryAndSupplierHolder.empty() //Fallback to avoid errors but show something is wrong

        this.currentPhoneAppScreenLayout = layoutFactory.construct(
            Minecraft.getInstance(),
            layoutElementsSupplier.get(this),
            phoneItemDisplayWidth,
            phoneItemDisplayHeight
        ).positionedAt(x, y)
        // Background image handling
        if (this.currentPhoneAppScreenLayout is BackgroundImageCompatible
            && this.profile.backgroundImageLookupMap[this.profile.currentApplication] != null
        ) {
            // We need this cast as we know for certain that we passed the check but Kotlin thinks
            // that the property might change
            try {
                (this.currentPhoneAppScreenLayout as BackgroundImageCompatible)
                    .setBackground(this.profile.backgroundImageLookupMap[this.profile.currentApplication])
            } catch (e: ClassCastException) {
                //If we had a race condition or similar, we just don't render if we are not Background compatible
            }
        }

        // If not Home Screen, add a back button to come back to HOME_SCREEN
        // Has to be added before the Layout, as else it would not function properly
        if (this.profile.currentApplication != VadsSmartphonesDefaultPhoneApplications.HOME_SCREEN) {
            backToHomeScreenButton.x = x + 2
            backToHomeScreenButton.y = y + 2
            // Only add
            this.addWidget(
                backToHomeScreenButton
            )
        }
        // Prepare the inner workings
        this.currentPhoneAppScreenLayout?.arrangeElements()
        this.currentPhoneAppScreenLayout?.visitChildren {
            // We know for sure that it is AbstractContainerWidget if it exists
            if (it is AbstractContainerWidget) {
                this.addRenderableWidget(it)
            }
        }
    }

    private fun renderScreen(graphics: GuiGraphicsExtractor, x: Int, y: Int) {
        val phoneOn = phoneItemStack[VadsSmartphonesDataComponents.PHONE_ON_OFF]!!
        if (phoneOn) {
            if (this.currentPhoneAppScreenLayout == null) {
                addPhoneApplicationScreenWidget(x, y)
            }
        } else {
            // This will remove any widget if it is shown. Can be nullable, not problem there
            removeCurrentPhoneScreenWidget()
            // Show turned off screen
            graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                PHONE_GUI_SCREEN_OFF_TEXTURE,
                x, y,
                0f, 0f,
                phoneItemDisplayWidth, phoneItemDisplayHeight,
                // Source cutout + Whole Texture
                textureWidth, textureHeight,
                textureWidth, textureHeight
            )
        }
    }

    /**
     * Method to set the current application of the app. Recommended to use this as it also handles Client->Server networking
     */
    fun setApplication(phoneApplication: PhoneApplication) {
        // As profile is mutable, it needs to be updated here. Even on Server
        ClientPlayNetworking.send(
            PhoneProfilePacketPayload(
                InventoryUtils.phoneItemStackMatchingProfileIdSlot(
                    this.phoneItemStack,
                    Minecraft.getInstance().player!!.inventory
                ),
                this.profile
            )
        )
        // First sync to server, then change client side
        this.profile.currentApplication = phoneApplication
        // Then remove widget to rebuild
        removeCurrentPhoneScreenWidget()
    }

    override fun resize(width: Int, height: Int) {
        super.resize(width, height)
        //Force rebuilding of Scrollable Widget
        //Else we will display >1 of the widget --> we don't want that.
        removeCurrentPhoneScreenWidget()
    }

    override fun isInGameUi(): Boolean {
        return true
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

    private fun Layout.positionedAt(x: Int, y: Int): Layout {
        this.setPosition(x, y)
        return this
    }

    companion object {
        @JvmStatic
        fun fromItemStack(phoneItemStack: ItemStack): PhoneScreen {
            return PhoneScreen(
                phoneItemStack,
                Component.empty()
            )
        }

        private val PHONE_GUI_BACKGROUND_TEXTURE =
            VadsSmartphones.id("textures/gui/phone/screen/phone_background_colorless.png")
        private val PHONE_GUI_CORNERS_TEXTURE =
            VadsSmartphones.id("textures/gui/phone/screen/phone_foreground_corners_colorless.png")
        private val PHONE_GUI_SCREEN_OFF_TEXTURE = VadsSmartphones.id("textures/gui/phone/screen/phone_screen_off.png")
    }

    private class DebugLabel(
        private val text: String,
        private val x: Int,
        private val y: Int,
        private val font: Font
    ) : Renderable {
        override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
            graphics.text(
                this.font,
                this.text,
                //(IMAGE_WIDTH / 2) - (this.font.width(profileUUIDString) / 4),
                this.x,
                this.y,
                0xFFFFFFFF.toInt(),
                false
            )
        }
    }
}