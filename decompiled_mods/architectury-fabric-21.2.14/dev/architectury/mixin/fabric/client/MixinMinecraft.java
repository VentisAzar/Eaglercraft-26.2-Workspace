package dev.architectury.mixin.fabric.client;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.common.InteractionEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Unique
@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
   @Shadow
   @Nullable
   public LocalPlayer player;
   @Shadow
   @Nullable
   public HitResult hitResult;

   @Inject(
      method = "Lnet/minecraft/client/Minecraft;disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GameNarrator;clear()V")
   )
   private void handleLogin(Screen screen, boolean retainDownloadedPacks, boolean bl2, CallbackInfo ci) {
      ClientPlayerEvent.CLIENT_PLAYER_QUIT.invoker().quit(this.player);
   }

   @Inject(
      method = "startUseItem",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 1),
      locals = LocalCapture.CAPTURE_FAILHARD
   )
   private void rightClickAir(CallbackInfo ci, InteractionHand[] var1, int var2, int var3, InteractionHand interactionHand, ItemStack itemStack) {
      if (itemStack.isEmpty() && (this.hitResult == null || this.hitResult.getType() == Type.MISS)) {
         InteractionEvent.CLIENT_RIGHT_CLICK_AIR.invoker().click(this.player, interactionHand);
      }
   }

   @Inject(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V", ordinal = 0))
   private void leftClickAir(CallbackInfoReturnable<Boolean> ci) {
      InteractionEvent.CLIENT_LEFT_CLICK_AIR.invoker().click(this.player, InteractionHand.MAIN_HAND);
   }
}
