package dev.voidedaries.aries.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import dev.voidedaries.aries.client.feature.AriesFeatures;
import net.minecraft.world.entity.LivingEntity;

//? if 26.3
import net.minecraft.world.item.component.SwingAnimation;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Unique
    private int aries$scaleSwingDuration(int originalDuration) {
        float speed = AriesFeatures.HELD_ITEM_CUSTOMISATION.swingSpeed.get();

        return Math.max(1, Math.round(originalDuration / (1.0F + speed * 0.25F)));
    }

    //? if 26.2 {
    /*@ModifyReturnValue(method = "getCurrentSwingDuration", at = @At("RETURN"))
    private int aries$modifySwingDuration(int original) {
        return aries$scaleSwingDuration(original);
    }
    *///?}

    //? if 26.3 {
    @ModifyReturnValue(method = "getModifiedSwingDuration", at = @At("RETURN"))
    private int aries$modifySwingDuration(int original, SwingAnimation animation) {
        return aries$scaleSwingDuration(original);
    }
    //?}

}
