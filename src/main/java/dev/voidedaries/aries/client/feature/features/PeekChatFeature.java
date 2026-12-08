package dev.voidedaries.aries.client.feature.features;

import com.mojang.blaze3d.platform.InputConstants;
import dev.voidedaries.aries.client.feature.types.AriesCategory;
import dev.voidedaries.aries.client.feature.AriesFeature;
import dev.voidedaries.aries.client.feature.types.KeybindConfig;
import net.minecraft.network.chat.Component;

public class PeekChatFeature extends AriesFeature {
    public final KeybindConfig keybind = addConfig(
        new KeybindConfig("peek_chat.keybind", InputConstants.KEY_Z)
    );

    public PeekChatFeature() {
        super(
            Component.translatable("gui.category.chat.peek_chat.name"),
            Component.translatable("gui.category.chat.peek_chat.description"),
            AriesCategory.CHAT
        );
    }

    public boolean isDown() {
        return keybind.isDown();
    }

}
