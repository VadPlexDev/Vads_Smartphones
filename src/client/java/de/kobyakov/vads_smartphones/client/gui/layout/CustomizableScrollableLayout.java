package de.kobyakov.vads_smartphones.client.gui.layout;

import de.kobyakov.vads_smartphones.client.gui.texture.TextureUtils;
import de.kobyakov.vads_smartphones.client.gui.widget.background.BackgroundImageCompatible;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;


public class CustomizableScrollableLayout implements Layout, BackgroundImageCompatible {

    @Nullable
    private Identifier backgroundTexture;
    private int[] backgroundTextureDimensions;
    private final Layout content;
    private final Container container;
    private final int scrollbarSpacing;
    private final ReserveStrategy reserveStrategy;
    private int minWidth;
    private int maxWidth;
    private int minHeight;
    private int maxHeight;
    private final boolean autoconfigureWidth;
    private final ScrollbarAlignment scrollbarAlignment;

    private CustomizableScrollableLayout(
            @NotNull final Minecraft minecraft,
            final AbstractScrollArea.ScrollbarSettings scrollbarSettings,
            @Nullable final Identifier backgroundTexture,
            @NotNull final Layout content,
            final Integer scrollbarSpacing,
            final Component message, ReserveStrategy reserveStrategy,
            final int maxHeight,
            final int maxWidth,
            final int minWidth,
            final int minHeight,
            final Integer scrollRate,
            boolean autoconfigureWidth,
            ScrollbarAlignment scrollbarAlignment
    ) {
        this.scrollbarSpacing = scrollbarSpacing == null ? 0 : scrollbarSpacing;
        this.autoconfigureWidth = autoconfigureWidth;
        this.scrollbarAlignment = scrollbarAlignment;
        if (backgroundTexture != null) {
            this.setBackground(backgroundTexture);
        }
        this.content = content;
        this.reserveStrategy = reserveStrategy;
        this.maxHeight = maxHeight;
        this.maxWidth = maxWidth;
        this.minWidth = minWidth;
        this.minHeight = minHeight;
        this.container = new Container(
                minecraft,
                maxWidth,
                maxHeight,
                // Ensure a default setting
                scrollbarSettings == null ? AbstractScrollArea.defaultSettings(scrollRate == null ? 10 : scrollRate) : scrollbarSettings,
                message
        );
    }

    /**
     * Builder-pattern like method to make setPosition(int x, int y) nicer and cleaner and
     * return the newly-positioned layout back
     *
     * @param x x-coordinate on the screen
     * @param y y-coordinate on the screen
     * @return reference to the same object, now positioned at specified x and y
     */
    public CustomizableScrollableLayout positionedAt(final int x, final int y) {
        this.setPosition(x, y);
        return this;
    }

    @Override
    public void setBackground(@NotNull final Identifier textureId) {
        this.backgroundTexture = textureId;
        this.backgroundTextureDimensions = TextureUtils.getTextureSize(textureId);
    }

    public void setMinWidth(final int minWidth) {
        this.minWidth = minWidth;
        this.container.setWidth(Math.max(this.content.getWidth(), minWidth));
    }

    public void setMaxWidth(final int maxWidth) {
        this.maxWidth = maxWidth;
        this.container.setWidth(Math.max(this.content.getWidth(), maxWidth));
    }

    public void setMinHeight(final int minHeight) {
        this.minHeight = minHeight;
        this.container.setHeight(Math.max(this.content.getHeight(), minHeight));
    }

    public void setMaxHeight(final int maxHeight) {
        this.maxHeight = maxHeight;
        this.container.setHeight(Math.min(this.content.getHeight(), maxHeight));
        this.container.refreshScrollAmount();
    }

    @Override
    public void arrangeElements() {
        this.content.arrangeElements();

        // Depending on where we put the padding, this will change how much the widget can take up
        int scrollbarReserve = switch (this.reserveStrategy) {
            case LEFT, RIGHT -> this.container.scrollbarReserve();
            case BOTH -> this.container.scrollbarReserve() * 2;
            case NONE -> 0;
        };

        // Autoconfigure if maxWidth is set. Enforce the ScrollbarReserve
        if (this.autoconfigureWidth) {
            this.content.visitWidgets(
                    widget -> {
                        if (widget.getWidth() + scrollbarReserve > maxWidth) {
                            widget.setWidth(widget.getWidth() - scrollbarReserve);
                        }
                    }
            );
        }
        int contentWidth = this.content.getWidth();

        this.container.setWidth(Math.min(
                //This is the content out layout takes up. If autoconfigure is on, this would be at most maxWidth
                Math.max(contentWidth, this.minWidth) + scrollbarReserve,
                this.maxWidth)
        );
        this.container.setHeight(Math.clamp(this.container.getHeight(), this.minHeight, this.maxHeight));
        this.container.refreshChildren();
        this.container.refreshScrollAmount();
    }

    @Override
    public void visitChildren(final Consumer<LayoutElement> layoutElementVisitor) {
        layoutElementVisitor.accept(this.container);
    }

    @Override
    public void removeChildren() {
        this.container.children().clear();
        this.content.removeChildren();
    }

    @Override
    public void setX(int x) {
        this.container.setX(x);
    }

    @Override
    public void setY(int y) {
        this.container.setY(y);
    }

    @Override
    public int getX() {
        return this.container.getX();
    }

    @Override
    public int getY() {
        return this.container.getY();
    }

    @Override
    public int getWidth() {
        return this.container.getWidth();
    }

    @Override
    public int getHeight() {
        return this.container.getHeight();
    }

    @Override
    public void setPosition(int x, int y) {
        Layout.super.setPosition(x, y);
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> widgetVisitor) {
        Layout.super.visitWidgets(widgetVisitor);
    }

    public double getScrollAmount() {
        return this.container.scrollAmount();
    }

    private class Container extends AbstractContainerWidget {

        private final Minecraft minecraft;
        private final List<AbstractWidget> children = new ArrayList<>();

        private Container(
                final Minecraft minecraft,
                final int width,
                final int height,
                final AbstractScrollArea.ScrollbarSettings scrollbarSettings,
                final Component message
        ) {
            super(0, 0, width, height, message, scrollbarSettings);
            this.minecraft = minecraft;
            this.refreshChildren();
        }

        public void refreshChildren() {
            this.children.clear();
            CustomizableScrollableLayout.this.content.visitWidgets(this.children::add);
        }

        @Override
        protected int contentHeight() {
            return CustomizableScrollableLayout.this.content.getHeight();
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            graphics.enableScissor(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height);


            //Manually print the background picture if possible
            if (CustomizableScrollableLayout.this.backgroundTexture != null) {
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        CustomizableScrollableLayout.this.backgroundTexture,
                        this.getX(), this.getY(),
                        0, 0,
                        this.width, this.height,
                        CustomizableScrollableLayout.this.backgroundTextureDimensions[0],
                        CustomizableScrollableLayout.this.backgroundTextureDimensions[1],
                        CustomizableScrollableLayout.this.backgroundTextureDimensions[0],
                        CustomizableScrollableLayout.this.backgroundTextureDimensions[1]
                );
            }

            for (AbstractWidget child : this.children) {
                child.extractRenderState(graphics, mouseX, mouseY, a);
            }

            graphics.disableScissor();
            this.extractScrollbar(graphics, mouseX, mouseY);
        }

        @Override
        protected int scrollBarX() {
            if (CustomizableScrollableLayout.this.scrollbarAlignment.equals(ScrollbarAlignment.RIGHT)) {
                // Align outselves so that we would render the scroller exactly to the end of the frame
                return this.getRight() - this.scrollbarWidth();
            } else if (CustomizableScrollableLayout.this.scrollbarAlignment.equals(ScrollbarAlignment.LEFT)) {
                // If left, we can just use x, as graphics render to the right
                return this.getX();
            } else {
                // In unknown cases, just let the super do it :)
                return super.scrollBarX();
            }
        }

        @Override
        public @NonNull ScreenRectangle getBorderForArrowNavigation(final @NonNull ScreenDirection opposite) {
            GuiEventListener focused = this.getFocused();
            return focused != null
                    ? focused.getBorderForArrowNavigation(opposite)
                    : new ScreenRectangle(this.getX(), this.getY(), this.width, this.contentHeight()).getBorder(opposite);
        }

        //copied from ScrollableLayout.java
        @Override
        public void setFocused(final @org.jspecify.annotations.Nullable GuiEventListener focused) {
            super.setFocused(focused);
            if (focused != null && this.minecraft.getLastInputType().isKeyboard()) {
                ScreenRectangle area = this.getRectangle();
                ScreenRectangle focusedRect = focused.getRectangle();
                int topDelta = focusedRect.top() - area.top();
                int bottomDelta = focusedRect.bottom() - area.bottom();
                double scrollRate = this.scrollRate();
                if (topDelta < 0) {
                    this.setScrollAmount(this.scrollAmount() + topDelta - scrollRate);
                } else if (bottomDelta > 0) {
                    this.setScrollAmount(this.scrollAmount() + bottomDelta + scrollRate);
                }
            }
        }

        @Override
        public void setY(final int y) {
            super.setY(y);
            CustomizableScrollableLayout.this.content.setY(y - (int) this.scrollAmount());
        }

        @Override
        public void setX(final int x) {
            super.setX(x);
            CustomizableScrollableLayout.this.content.setX(x +
                    switch (CustomizableScrollableLayout.this.reserveStrategy) {
                        case RIGHT, NONE -> 0;
                        case LEFT, BOTH -> this.scrollbarReserve();
                    }
            );
        }

        @Override
        public void setScrollAmount(final double scrollAmount) {
            super.setScrollAmount(scrollAmount);
            CustomizableScrollableLayout.this.content.setY(this.getRectangle().top() - (int) this.scrollAmount());
        }

        @Override
        protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        }

        @Override
        public @NonNull List<? extends GuiEventListener> children() {
            return this.children;
        }

        private int scrollbarReserve() {
            return CustomizableScrollableLayout.this.scrollbarSpacing + this.scrollbarWidth();
        }
    }

    /**
     * Enum used for creation of CustomizableScrollableLayout. Allows to add padding/reserve between ScrollBar and Content.
     * Also includes option on left side, so more of a padding there.
     */
    public enum ReserveStrategy {
        RIGHT,
        LEFT,
        BOTH,
        NONE
    }

    /**
     * Enum used to place the scrollbar on either side of a scrollable content pane
     */
    public enum ScrollbarAlignment {
        RIGHT,
        LEFT
    }

    public static CustomizableScrollableLayoutBuilder builder() {
        return new CustomizableScrollableLayoutBuilder();
    }

    /**
     * Builder pattern class for CustomizableScrollableLayout to allow for efficient customization
     */
    public static class CustomizableScrollableLayoutBuilder {
        private @NotNull Minecraft minecraft;
        private AbstractScrollArea.ScrollbarSettings scrollbarSettings;
        private @Nullable Identifier backgroundTexture;
        private @NotNull Layout content;
        private Integer scrollbarSpacing;
        private Component message;
        private ReserveStrategy reserveStrategy = ReserveStrategy.BOTH;
        private ScrollbarAlignment scrollbarAlignment = ScrollbarAlignment.RIGHT;
        private int maxHeight;
        private int maxWidth;
        private int minHeight;
        private int minWidth;
        // Default parameter is true
        private boolean autoconfigureWidth = true;
        private Integer scrollRate;

        CustomizableScrollableLayoutBuilder() {
        }

        public CustomizableScrollableLayoutBuilder minecraft(@NotNull Minecraft minecraft) {
            this.minecraft = minecraft;
            return this;
        }

        public CustomizableScrollableLayoutBuilder scrollbarSettings(AbstractScrollArea.ScrollbarSettings scrollbarSettings) {
            this.scrollbarSettings = scrollbarSettings;
            return this;
        }

        public CustomizableScrollableLayoutBuilder backgroundTexture(@Nullable Identifier backgroundTexture) {
            this.backgroundTexture = backgroundTexture;
            return this;
        }

        public CustomizableScrollableLayoutBuilder content(@NotNull Layout content) {
            this.content = content;
            return this;
        }

        public CustomizableScrollableLayoutBuilder scrollbarSpacing(Integer scrollbarSpacing) {
            this.scrollbarSpacing = scrollbarSpacing;
            return this;
        }

        public CustomizableScrollableLayoutBuilder message(Component message) {
            this.message = message;
            return this;
        }

        /**
         * If a maxWidth is set, can be used to scale down child widgets to keep the scrollbar reserve (so no overlapping occurs).
         * true by default
         */
        public CustomizableScrollableLayoutBuilder autoconfigureWidth(boolean autoconfigureWidth) {
            this.autoconfigureWidth = autoconfigureWidth;
            return this;
        }

        /**
         * Reserve Strategy points to where the Content will have the scrollbar width + spacing distance from the scrollbar.
         * Default is {@code BOTH} (padded on either side). If {@link ScrollbarAlignment} is chosen as {@code LEFT}, choosing {@code LEFT}
         * is recommended if {@code BOTH} is not wanted.
         */
        public CustomizableScrollableLayoutBuilder reserveStrategy(ReserveStrategy reserveStrategy) {
            this.reserveStrategy = reserveStrategy;
            return this;
        }

        /**
         * Alignment of the Scrollbar on either side of the Layout container. Default is {@code RIGHT}.
         */
        public CustomizableScrollableLayoutBuilder scrollbarAlignment(ScrollbarAlignment scrollbarAlignment) {
            this.scrollbarAlignment = scrollbarAlignment;
            return this;
        }

        public CustomizableScrollableLayoutBuilder maxHeight(int maxHeight) {
            this.maxHeight = maxHeight;
            return this;
        }

        public CustomizableScrollableLayoutBuilder maxWidth(int maxWidth) {
            this.maxWidth = maxWidth;
            return this;
        }

        public CustomizableScrollableLayoutBuilder minHeight(int minHeight) {
            this.minHeight = minHeight;
            return this;
        }

        public CustomizableScrollableLayoutBuilder minWidth(int minWidth) {
            this.minWidth = minWidth;
            return this;
        }

        /**
         * Allows customization of the scrollRate for the scrollbar settings. IS OVERRIDEN if
         * a suitable ScrollbarSettings instance is provided.
         */
        public CustomizableScrollableLayoutBuilder scrollRate(Integer scrollRate) {
            this.scrollRate = scrollRate;
            return this;
        }

        public CustomizableScrollableLayout build() {
            return new CustomizableScrollableLayout(this.minecraft, this.scrollbarSettings, this.backgroundTexture, this.content, this.scrollbarSpacing, this.message, this.reserveStrategy, this.maxHeight, this.maxWidth,this.minWidth, this.minHeight, this.scrollRate, this.autoconfigureWidth, this.scrollbarAlignment);
        }

        public String toString() {
            return "CustomizableScrollableLayout.CustomizableScrollableLayoutBuilder(minecraft=" + this.minecraft + ", scrollbarSettings=" + this.scrollbarSettings + ", backgroundTexture=" + this.backgroundTexture + ", content=" + this.content + ", scrollbarSpacing=" + this.scrollbarSpacing + ", message=" + this.message + ", reserveStrategy=" + this.reserveStrategy + ", maxWidth=" + this.maxWidth + ", maxHeight=" + this.maxHeight+ ", minWidth=" + this.minWidth + ", minHeight=" + this.minHeight + ", autoconfigureWidth=" + this.autoconfigureWidth + ", scrollbarAlignment=" + this.scrollbarAlignment + ")";
        }
    }
}
