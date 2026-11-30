package com.doradux.tradesearchcycler.mixin;

import com.doradux.tradesearchcycler.MerchantContext;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.x merged interact and interactAt into the four-argument interact method. */
@Mixin(MultiPlayerGameMode.class)
public abstract class MerchantInteractionMixin {
    @Inject(method = "interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/EntityHitResult;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;", at = @At("HEAD"))
    private void tradeSearch$remember(Player player, Entity entity, EntityHitResult hit,
                                      InteractionHand hand, CallbackInfoReturnable<InteractionResult> ci) {
        MerchantContext.remember(entity);
    }
}
