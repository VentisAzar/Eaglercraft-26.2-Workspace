package com.noxcrew.noxesium.core.fabric.mixin.feature.qib;

import com.llamalad7.mixinextras.sugar.Local;
import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.core.fabric.feature.qib.QibBehaviorModule;
import com.noxcrew.noxesium.core.registry.CommonItemComponentTypes;
import net.kyori.adventure.key.Key;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseCooldown;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class QibItemMixin {
   @Inject(
      method = "startAttack",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;",
         ordinal = 0,
         shift = Shift.BEFORE
      ),
      cancellable = true
   )
   public void triggerAttack(CallbackInfoReturnable<Boolean> cir) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && !player.isSpectator()) {
         ItemStack itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
         Key qibBehavior = (Key)itemStack.noxesium$getComponent(CommonItemComponentTypes.QIB_BEHAVIOR);
         if (qibBehavior != null && !itemStack.isEmpty()) {
            if (!player.getCooldowns().isOnCooldown(itemStack)) {
               NoxesiumApi.getInstance().getFeatureOptional(QibBehaviorModule.class).ifPresent(module -> {
                  if (module.attackItemBehavior(player, qibBehavior)) {
                     player.onAttack();
                     player.swing(InteractionHand.MAIN_HAND);
                     cir.setReturnValue(true);
                  }
               });
            }
         }
      }
   }

   @Inject(
      method = "startUseItem",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"
      ),
      cancellable = true
   )
   public void triggerUse(CallbackInfo ci, @Local InteractionHand hand) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && !player.isSpectator()) {
         ItemStack itemStack = player.getItemInHand(hand);
         Key qibBehavior = (Key)itemStack.noxesium$getComponent(CommonItemComponentTypes.QIB_BEHAVIOR);
         if (qibBehavior != null && !itemStack.isEmpty()) {
            if (!player.getCooldowns().isOnCooldown(itemStack)) {
               NoxesiumApi.getInstance().getFeatureOptional(QibBehaviorModule.class).ifPresent(module -> {
                  if (module.useItemBehavior(player, qibBehavior)) {
                     UseCooldown useCooldown = (UseCooldown)itemStack.get(DataComponents.USE_COOLDOWN);
                     if (useCooldown != null) {
                        useCooldown.apply(itemStack, player);
                     }

                     player.swing(hand);
                     minecraft.gameRenderer.itemInHandRenderer.itemUsed(hand);
                     ci.cancel();
                  }
               });
            }
         }
      }
   }
}
