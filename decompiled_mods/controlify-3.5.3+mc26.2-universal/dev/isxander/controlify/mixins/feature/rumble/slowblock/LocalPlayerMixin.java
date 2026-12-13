package dev.isxander.controlify.mixins.feature.rumble.slowblock;

import com.mojang.authlib.GameProfile;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.rumble.ContinuousRumbleEffect;
import dev.isxander.controlify.rumble.RumbleSource;
import dev.isxander.controlify.rumble.RumbleState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends AbstractClientPlayer {
   @Shadow
   public ClientInput input;
   @Unique
   private ContinuousRumbleEffect slowBlockRumble = null;

   @Shadow
   protected abstract boolean isMoving();

   public LocalPlayerMixin(ClientLevel world, GameProfile profile) {
      super(world, profile);
   }

   @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V"))
   private void manageSlowBlockRumble(CallbackInfo ci) {
      float speed = this.getBlockSpeedFactor();
      if (speed < 1.0F && this.isMoving()) {
         this.ensureRumbleStarted();
      } else {
         this.ensureRumbleStopped();
      }
   }

   @Unique
   private void ensureRumbleStarted() {
      if (this.slowBlockRumble != null && !this.slowBlockRumble.isFinished()) {
         this.slowBlockRumble.heartbeat();
      } else {
         this.slowBlockRumble = ContinuousRumbleEffect.builder().byTick(i -> {
            float movementAmount = this.input.getMoveVector().length();
            return new RumbleState(0.3F * movementAmount, 0.5F * movementAmount);
         }).timeout(100).build();
         ControlifyApi.get().playRumbleEffect(RumbleSource.PLAYER, this.slowBlockRumble);
      }
   }

   @Unique
   private void ensureRumbleStopped() {
      if (this.slowBlockRumble != null && !this.slowBlockRumble.isFinished()) {
         this.slowBlockRumble.stop();
      }
   }
}
