package dev.voidedaries.aries.client.feature.features;

import com.mojang.blaze3d.platform.InputConstants;
import dev.voidedaries.aries.client.feature.AriesFeature;
import dev.voidedaries.aries.client.feature.types.AriesCategory;
import dev.voidedaries.aries.client.feature.types.KeybindConfig;
import net.minecraft.network.chat.Component;

public class GUILocationKeyFeature extends AriesFeature {
    public final KeybindConfig keybind =
        addConfig(new KeybindConfig("gui_location.keybind", InputConstants.UNKNOWN.getValue()));

    public GUILocationKeyFeature() {
        super(
            Component.translatable("gui.category.settings.gui_location_keybind.name"),
            Component.translatable("gui.category.settings.gui_location_keybind.description"),
            AriesCategory.SETTINGS
        );
    }
}
