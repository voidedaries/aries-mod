package dev.voidedaries.aries.client.feature.features;

import dev.voidedaries.aries.client.feature.AriesFeature;
import dev.voidedaries.aries.client.feature.types.AriesCategory;
import dev.voidedaries.aries.client.feature.types.BooleanConfig;
import net.minecraft.network.chat.Component;

public class PropertyValidationErrorSuppressionFeature extends AriesFeature {
    public final BooleanConfig enabled = addConfig(
        new BooleanConfig("property_validation_error_suppression.enabled", true)
    );

    public PropertyValidationErrorSuppressionFeature() {
        super(
            Component.translatable("gui.category.dev.property_validation_error_suppression.name"),
            Component.translatable("gui.category.dev.property_validation_error_suppression.description"),
            AriesCategory.DEV
        );
    }

    public boolean isEnabled() {
        return enabled.get();
    }

}
