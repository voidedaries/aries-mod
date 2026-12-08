package dev.voidedaries.aries.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.voidedaries.aries.client.AriesConfig;
import dev.voidedaries.aries.client.feature.types.AriesCategory;
import dev.voidedaries.aries.client.feature.types.ColorConfig;
import dev.voidedaries.aries.client.feature.types.ListConfig;
import dev.voidedaries.aries.client.feature.types.interaction.*;
import dev.voidedaries.aries.client.render.feature.ConfigInteraction;
import dev.voidedaries.aries.client.render.feature.ConfigTypeRenderer;
import dev.voidedaries.aries.client.feature.types.interaction.OpenColorPicker;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
//? if 26.3
import com.mojang.blaze3d.Blaze3D;
//? if 26.2
//import net.minecraft.util.Util;

//? if 26.3
import java.net.URI;

import java.util.List;

public class AriesScreenMouseHandling {
    private final AriesScreen screen;

    private boolean draggingScrollbar;
    private int scrollbarOffset;

    private ColorPickerDrag activeColorPickerDrag;

    private enum ColorPickerDrag {
        HSV_AREA,
        HUE_BAR,
        ALPHA_BAR
    }

    public AriesScreenMouseHandling(AriesScreen screen) {
        this.screen = screen;
    }

    public boolean mouseClicked(MouseButtonEvent event) {
        int mouseX = (int) event.x();
        int mouseY = (int) event.y();

        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT && event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
            return false;
        }

        AriesScreen.SocialButton social = screen.getHoveredSocial(mouseX, mouseY);

        if (social != null) {
            //? if 26.3
            Blaze3D.openUri(URI.create(social.url()));

            //? if 26.2
            //Util.getPlatform().openUri(social.url());
            return true;
        }

        // cancel text editing when clicking elsewhere
        if (screen.getEditingState() != null) {
            screen.setEditingState(null);
        }

        // close color picker when clicking outside
        if (screen.getActiveColorPicker() != null && !screen.isOverColorPicker(mouseX, mouseY)) {
            screen.closeColorPicker();
            activeColorPickerDrag = null;
        }

        if (screen.getActiveColorPicker() != null) {
            if (handleColorPickerButtons(mouseX, mouseY)) {
                return true;
            }
        }

        // color picker HSV area
        if (screen.getActiveColorPicker() != null) {
            OpenColorPicker colorPicker = screen.getActiveColorPicker();
            ColorPickerState state = colorPicker.getState();

            int hsvBoxX = ColorPickerInteraction.getColorPickerHSVX(colorPicker);
            int hsvBoxY = ColorPickerInteraction.getColorPickerHSVY(colorPicker);
            int hsvBoxWidth = ColorPickerInteraction.getColorPickerHSVWidth(colorPicker);
            int hsvBoxHeight = ColorPickerInteraction.getColorPickerHSVHeight();

            if (ScreenHelper.isHovered(mouseX, mouseY, hsvBoxX, hsvBoxY, hsvBoxWidth, hsvBoxHeight)) {
                activeColorPickerDrag = ColorPickerDrag.HSV_AREA;

                ColorPickerInteraction.updateHSVArea(state, mouseX, mouseY, hsvBoxX, hsvBoxY, hsvBoxWidth, hsvBoxHeight);

                return true;
            }
        }

        // hue & alpha bars
        if (screen.getActiveColorPicker() != null) {
            OpenColorPicker colorPicker = screen.getActiveColorPicker();
            ColorPickerState state = colorPicker.getState();

            int barX = ColorPickerInteraction.getColorPickerHSVX(colorPicker);
            int barWidth = ColorPickerInteraction.getColorPickerHSVWidth(colorPicker);

            int hueY = ColorPickerInteraction.getColorPickerHueY(colorPicker);
            int alphaY = ColorPickerInteraction.getColorPickerAlphaY(colorPicker);

            int barHeight = (int) ((double) AriesScreen.PADDING / 2 * 1.75);

            if (ScreenHelper.isHovered(mouseX, mouseY, barX, hueY, barWidth, barHeight)) {
                activeColorPickerDrag = ColorPickerDrag.HUE_BAR;

                ColorPickerInteraction.updateHue(
                    state,
                    mouseX,
                    barX,
                    barWidth
                );

                return true;
            }


            if (ScreenHelper.isHovered(mouseX, mouseY, barX, alphaY, barWidth, barHeight)) {
                activeColorPickerDrag = ColorPickerDrag.ALPHA_BAR;

                ColorPickerInteraction.updateAlpha(
                    state,
                    mouseX,
                    barX,
                    barWidth
                );

                return true;
            }
        }

        // scrollbar
        int x = ScreenHelper.centreX(screen.getScreenWidth(), screen.getMenuWidth());
        int y = ScreenHelper.centreY(screen.getScreenHeight(), screen.getMenuHeight());

        int scrollbarX = x + screen.getMenuWidth() - AriesScreen.PADDING - AriesScreen.SCROLLBAR_WIDTH;

        int visibleHeight =
            AriesScreenLayout.getContentVisibleHeight(
                screen.getScreenHeight(), screen.getMenuHeight(), AriesScreen.PADDING, screen.getFont().lineHeight
            );

        int scrollbarHeight = AriesScreenLayout.calculateScrollbarHeight(visibleHeight, AriesScreen.PADDING);

        int thumbHeight = AriesScreenLayout.calculateThumbHeight(
            scrollbarHeight,
            screen.getContentHeight(),
            visibleHeight
        );

        int thumbY = AriesScreenLayout.calculateThumbY(
            AriesScreenLayout.getScrollbarTop(
                screen.getScreenHeight(),
                screen.getMenuHeight(),
                AriesScreen.PADDING,
                screen.getFont().lineHeight
            ),
            scrollbarHeight,
            thumbHeight,
            screen.getScrollOffset(),
            screen.getContentHeight(),
            visibleHeight
        );

        int scrollbarHitboxWidth = 12;

        if (ScreenHelper.isHovered(mouseX, mouseY,
            scrollbarX - (scrollbarHitboxWidth - AriesScreen.SCROLLBAR_WIDTH) / 2, thumbY,
            scrollbarHitboxWidth,
            thumbHeight)) {

            draggingScrollbar = true;
            scrollbarOffset = mouseY - thumbY;

            screen.closeColorPicker();
            activeColorPickerDrag = null;
            screen.setActiveSlider(null);
            screen.setEditingState(null);

            return true;
        }

        // search bar
        if (screen.isOverSearchBar(mouseX, mouseY)) {
            screen.getSearchBar().setFocused(true);
            return true;
        }

        if (!screen.isOverSearchBar(mouseX, mouseY)) {
            screen.getSearchBar().setFocused(false);
        }

        // categories
        int categoryTop = screen.getCategoryStartY();
        int categoryBottom = screen.getCategoryVisibleBottom();

        boolean categoryBounds = ScreenHelper.isHovered(
            mouseX, mouseY,
            x,
            categoryTop,
            screen.getCategoryWidth(),
            categoryBottom - categoryTop
        );

        if (categoryBounds) {
            List<AriesCategory> categories = screen.getSelectableCategories();

            for (int index = 0; index < categories.size(); index++) {
                AriesCategory category = categories.get(index);
                int entryY = screen.getCategoryEntryY(index);

                boolean insideVisibleArea = entryY >= categoryTop && entryY + screen.getFont().lineHeight <= categoryBottom;

                if (!insideVisibleArea) {
                    continue;
                }

                if (ScreenHelper.isHovered(
                    mouseX, mouseY,
                    x, entryY,
                    screen.getCategoryWidth(),
                    screen.getFont().lineHeight
                )) {
                    if (screen.getSelectedCategory() != category) {
                        screen.setSelectedCategory(category);
                        AriesScreenCache.category = category;

                        screen.setScrollOffset(0);
                        AriesScreenCache.savedScrollPosition = 0;
                    }

                    return true;
                }
            }
        }

        if (screen.getActiveListPicker() != null) {
            if (handleListPickerClick(mouseX, mouseY)) {
                return true;
            }

            return true;
        }

        if (screen.getActiveColorPicker() != null) {
            ColorPickerState state = screen.getActiveColorPicker().getState();

            int padding = AriesScreen.PADDING / 2;

            int hsvBoxX = screen.getActiveColorPicker().getX() + padding;
            int hsvBoxY = screen.getActiveColorPicker().getY();
            int hsvBoxWidth = screen.getActiveColorPicker().getWidth() - padding * 2;
            int hsvBoxHeight = (int) (AriesScreen.COLOR_PICKER_BOX_HEIGHT / 2.75);


            if (ScreenHelper.isHovered(mouseX, mouseY, hsvBoxX, hsvBoxY, hsvBoxWidth, hsvBoxHeight)) {
                activeColorPickerDrag = ColorPickerDrag.HSV_AREA;

                ColorPickerInteraction.updateHSVArea(
                    state,
                    mouseX, mouseY,
                    hsvBoxX, hsvBoxY,
                    hsvBoxWidth, hsvBoxHeight
                );

                return true;
            }
        }

        if (screen.getActiveColorPicker() == null && screen.getActiveListPicker() == null) {
            for (ConfigInteraction interaction : screen.getConfigTypeInteractions()) {

                if (!ScreenHelper.isHovered(
                    mouseX, mouseY,
                    interaction.x(), interaction.y(),
                    interaction.width(), interaction.height()
                )) {
                    continue;
                }

                if (interaction.click() != null) {
                    interaction.click().accept(event);
                    return true;
                }

                if (interaction.config() instanceof SliderValue slider) {
                    if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                        screen.setEditingState(new SliderEditState(slider));
                        return true;
                    }

                    if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                        screen.setActiveSlider(interaction);
                        ConfigTypeRenderer.updateSlider(mouseX, interaction);
                        return true;
                    }
                }

                if (interaction.config() instanceof ColorConfig color) {
                    if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                        screen.setEditingState(new ColorEditState(color));
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean mouseDragged(MouseButtonEvent event) {

        // scrollbar
        if (draggingScrollbar) {
            int visibleHeight =
                AriesScreenLayout.getContentVisibleHeight(
                    screen.height,
                    screen.getMenuHeight(),
                    AriesScreen.PADDING,
                    screen.getFont().lineHeight
                );

            int scrollbarHeight = AriesScreenLayout.calculateScrollbarHeight(
                visibleHeight,
                AriesScreen.PADDING
            );

            int thumbHeight = AriesScreenLayout.calculateThumbHeight(
                scrollbarHeight,
                screen.getContentHeight(),
                visibleHeight
            );

            int scrollOffset = AriesScreenLayout.calculateScrollOffsetFromDrag(
                event.y(),
                scrollbarOffset,
                AriesScreenLayout.getScrollbarTop(
                    screen.height,
                    screen.getMenuHeight(),
                    AriesScreen.PADDING,
                    screen.getFont().lineHeight
                ),
                scrollbarHeight,
                thumbHeight,
                screen.getContentHeight(),
                visibleHeight
            );

            scrollOffset = AriesScreenLayout.clampScroll(
                scrollOffset,
                screen.getContentHeight(),
                visibleHeight
            );

            screen.setScrollOffset(scrollOffset);

            AriesScreenCache.savedScrollPosition = scrollOffset;

            return true;
        }

        // color dragging
        if (activeColorPickerDrag != null && screen.getActiveColorPicker() != null) {
            OpenColorPicker colorPicker = screen.getActiveColorPicker();

            ColorPickerState state = colorPicker.getState();

            int barX = ColorPickerInteraction.getColorPickerHSVX(colorPicker);
            int barWidth = ColorPickerInteraction.getColorPickerHSVWidth(colorPicker);

            switch (activeColorPickerDrag) {

                case HSV_AREA -> ColorPickerInteraction.updateHSVArea(
                    state,
                    (int) event.x(),
                    (int) event.y(),
                    barX,
                    ColorPickerInteraction.getColorPickerHSVY(colorPicker),
                    barWidth,
                    ColorPickerInteraction.getColorPickerHSVHeight()
                );

                case HUE_BAR -> ColorPickerInteraction.updateHue(
                    state,
                    (int) event.x(),
                    barX,
                    barWidth
                );

                case ALPHA_BAR -> ColorPickerInteraction.updateAlpha(
                    state,
                    (int) event.x(),
                    barX,
                    barWidth
                );
            }

            return true;
        }

        // slider updater
        if (screen.getActiveSlider() != null) {
            ConfigTypeRenderer.updateSlider(
                (int) event.x(),
                screen.getActiveSlider()
            );

            return true;
        }


        return false;
    }

    public boolean mouseReleased() {
        boolean handled = false;

        if (screen.getActiveSlider() != null) {
            screen.setActiveSlider(null);
            handled = true;
        }

        if (draggingScrollbar) {
            draggingScrollbar = false;
            handled = true;
        }

        OpenColorPicker colorPicker = screen.getActiveColorPicker();

        if (activeColorPickerDrag != null && colorPicker != null) {
            colorPicker.getConfig().set(colorPicker.getState().getARGB());
            handled = true;
        }

        activeColorPickerDrag = null;

        if (handled) {
            AriesConfig.save();
        }

        return handled;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {

        if (screen.getActiveColorPicker() != null || screen.getActiveListPicker() != null) {
            return true;
        }

        int x = ScreenHelper.centreX(screen.getScreenWidth(), screen.getMenuWidth());
        int y = ScreenHelper.centreY(screen.getScreenHeight(), screen.getMenuHeight());

        int categoryTop = screen.getCategoryStartY();
        int categoryBottom = screen.getCategoryVisibleBottom();

        boolean categoryBounds = ScreenHelper.isHovered(
            (int) mouseX, (int) mouseY,
            x,
            categoryTop,
            screen.getCategoryWidth(),
            categoryBottom - categoryTop
        );

        if (categoryBounds) {
            screen.scrollCategories((int) (-scrollY * AriesScreen.CATEGORY_SCROLL_SPEED));
            return true;
        }

        int visibleHeight =
            AriesScreenLayout.getContentVisibleHeight(
                screen.getScreenHeight(),
                screen.getMenuHeight(),
                AriesScreen.PADDING,
                screen.getFont().lineHeight
            );

        int scrollbarTop =
            AriesScreenLayout.getScrollbarTop(
                screen.getScreenHeight(),
                screen.getMenuHeight(),
                AriesScreen.PADDING,
                screen.getFont().lineHeight
            );

        boolean menuBounds = ScreenHelper.isHovered(
            (int) mouseX,
            (int) mouseY,
            x + screen.getCategoryWidth(),
            scrollbarTop,
            screen.getMenuWidth() - screen.getCategoryWidth() - AriesScreen.PADDING,
            screen.getMenuHeight() - (scrollbarTop - y)
        );

        if (!menuBounds) {
            return false;
        }

        int scrollOffset = screen.getScrollOffset();

        scrollOffset -= (int) (scrollY * AriesScreen.CATEGORY_SCROLL_SPEED);

        scrollOffset = AriesScreenLayout.clampScroll(
            scrollOffset,
            screen.getContentHeight(),
            visibleHeight
        );

        screen.setScrollOffset(scrollOffset);
        AriesScreenCache.savedScrollPosition = scrollOffset;

        return true;
    }

    private boolean handleListPickerClick(int mouseX, int mouseY) {
        OpenListPicker picker = screen.getActiveListPicker();

        if (picker == null) {
            return false;
        }

        ListConfig<?> config = picker.getConfig();
        List<?> values = config.getValues();

        int optionHeight = (int) (AriesScreen.PADDING * 1.5);

        int width = Math.max(
            picker.getWidth(),
            values.stream()
                .map(value -> screen.getFont().width(Component.literal(String.valueOf(value))))
                .max(Integer::compareTo)
                .orElse(0) + AriesScreen.PADDING
        );

        int height = values.size() * optionHeight;

        int x = picker.getX() + picker.getWidth() / 2 - width / 2;

        int y = picker.getY() + picker.getHeight();

        if (y + height > screen.getScreenHeight() - AriesScreen.PADDING) {
            y = picker.getY() - height;
        }

        if (!ScreenHelper.isHovered(mouseX, mouseY, x, y, width, height)) {
            screen.closeListPicker();
            return true;
        }

        int index = (mouseY - y) / optionHeight;

        if (index >= 0 && index < values.size()) {
            config.setIndex(index);

            screen.closeListPicker();
            AriesConfig.save();
        }

        return true;
    }

    private boolean handleColorPickerButtons(int mouseX, int mouseY) {
        OpenColorPicker colorPicker = screen.getActiveColorPicker();

        int buttonY = screen.getColorPickerButtonY(colorPicker);
        int buttonHeight = screen.getColorPickerButtonHeight();
        int buttonWidth = screen.getColorPickerButtonWidth(colorPicker);
        int buttonGap = screen.getColorPickerButtonGap();

        int copyX = ColorPickerInteraction.getColorPickerHSVX(colorPicker);
        int pasteX = copyX + buttonWidth + buttonGap;
        int resetX = pasteX + buttonWidth + buttonGap;

        // copy
        if (ScreenHelper.isHovered(
            mouseX,
            mouseY,
            copyX,
            buttonY,
            buttonWidth,
            buttonHeight
        )) {
            ColorClipboard.copy(colorPicker.getState().getARGB());
            return true;
        }

        // paste
        if (ScreenHelper.isHovered(
            mouseX,
            mouseY,
            pasteX,
            buttonY,
            buttonWidth,
            buttonHeight
        )) {
            if (ColorClipboard.hasColor()) {
                int color = ColorClipboard.paste(colorPicker.getConfig().get());

                colorPicker.getState().setARGB(color);
                colorPicker.getConfig().set(color);
            }

            return true;
        }

        // reset
        if (ScreenHelper.isHovered(
            mouseX,
            mouseY,
            resetX,
            buttonY,
            buttonWidth,
            buttonHeight
        )) {
            if (colorPicker.getConfig() instanceof ColorConfig colorConfig) {
                colorConfig.reset();
                colorPicker.getState().setARGB(colorConfig.get());
            }
        }

        return false;
    }

}
