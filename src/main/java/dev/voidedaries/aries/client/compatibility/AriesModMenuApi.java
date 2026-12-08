package dev.voidedaries.aries.client.compatibility;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.voidedaries.aries.client.gui.AriesScreen;
import org.jspecify.annotations.NonNull;

public class AriesModMenuApi implements ModMenuApi {

    @Override
    public @NonNull ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new AriesScreen(parent, null);
    }
}
