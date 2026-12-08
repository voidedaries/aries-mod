package dev.voidedaries.aries.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if 26.3
import com.mojang.authlib.services.MinecraftServicesKeyInfo;
//? if 26.2
//import com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo;
import dev.voidedaries.aries.client.feature.AriesFeatures;
import dev.voidedaries.aries.client.hypixel.HypixelState;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if 26.2
//@Mixin(YggdrasilServicesKeyInfo.class)
//? if 26.3
@Mixin(MinecraftServicesKeyInfo.class)
public class MinecraftServicesKeyInfoMixin {

    @WrapOperation(method = "validateProperty", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"))
    private void aries$suppressPropertyValidationErrors(
        Logger logger,
        String message,
        Object property,
        Object exception,
        Operation<Void> original
    ) {
        if (!AriesFeatures.PROPERTY_VALIDATION_ERROR_SUPPRESSION.isEnabled() || !HypixelState.isOnHypixelNetwork()) {
            original.call(logger, message, property, exception);
        }
    }

}
