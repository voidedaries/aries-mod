package dev.voidedaries.aries.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.voidedaries.aries.client.feature.AriesFeatures;
//? if 26.3
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
//? if 26.2 {
/*import net.minecraft.client.player.AbstractClientPlayer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.ItemInHandRenderer;
*///?}
import net.minecraft.client.renderer.SubmitNodeCollector;
//? if 26.3 {
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
//?}
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if 26.2
//@Mixin(ItemInHandRenderer.class)
//? if 26.3
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class ItemInHandRendererMixin {

    //? if 26.2 {
    /*@Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"))
    private void aries$customiseHeldItem(
        AbstractClientPlayer player,
        float frameInterp,
        float xRot,
        InteractionHand hand,
        float attack,
        ItemStack itemStack,
        float inverseArmHeight,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        CallbackInfo ci
    ) {
        if (!AriesFeatures.HELD_ITEM_CUSTOMISATION.isEnabled()) {
            return;
        }

        float positionMultiplier = 0.25f;

        poseStack.translate(
            AriesFeatures.HELD_ITEM_CUSTOMISATION.positionX.get() * positionMultiplier,
            AriesFeatures.HELD_ITEM_CUSTOMISATION.positionY.get() * positionMultiplier,
            AriesFeatures.HELD_ITEM_CUSTOMISATION.positionZ.get() * positionMultiplier
        );

        float scaleModifier = AriesFeatures.HELD_ITEM_CUSTOMISATION.scale.get();

        float scale = (float) Math.pow(2, scaleModifier);

        poseStack.scale(scale, scale, scale);
    }
    *///?}

    //? if 26.3 {
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void aries$customiseHeldItem(
        PlayerRenderState playerState,
        FirstPersonHandsAndItemsRenderState state,
        float partialTicks,
        float xRot,
        InteractionHand hand,
        float attack,
        ItemStack itemStack,
        float inverseArmHeight,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        CallbackInfo ci
    ) {
        if (!AriesFeatures.HELD_ITEM_CUSTOMISATION.isEnabled()) {
            return;
        }

        float positionMultiplier = 0.25f;

        poseStack.translate(
            AriesFeatures.HELD_ITEM_CUSTOMISATION.positionX.get() * positionMultiplier,
            AriesFeatures.HELD_ITEM_CUSTOMISATION.positionY.get() * positionMultiplier,
            AriesFeatures.HELD_ITEM_CUSTOMISATION.positionZ.get() * positionMultiplier
        );

        float scaleModifier = AriesFeatures.HELD_ITEM_CUSTOMISATION.scale.get();

        float scale = (float) Math.pow(2, scaleModifier);

        poseStack.scale(scale, scale, scale);
    }
    //?}

    //? if 26.2 {
    /*@ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"))
    private float aries$disableEquipAnimation(float original) {
        if (!AriesFeatures.HELD_ITEM_CUSTOMISATION.isEnabled()) {
            return original;
        }

        return 1.0f;
    }
    *///?}

    //? if 26.3 {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"))
    private void aries$disableEquipAnimation(
        float partialTicks,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        PlayerRenderState playerState,
        FirstPersonHandsAndItemsRenderState state,
        CallbackInfo ci
    ) {
        if (!AriesFeatures.HELD_ITEM_CUSTOMISATION.isEnabled()) {
            return;
        }

        state.mainHandHeight = 1.0F;
        state.oldMainHandHeight = 1.0F;
        state.offHandHeight = 1.0F;
        state.oldOffHandHeight = 1.0F;
    }
    //?}

}
