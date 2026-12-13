package dev.isxander.controlify.mixins.feature.rumble.damage;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.rumble.BasicRumbleEffect;
import dev.isxander.controlify.rumble.RumbleSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.tags.DamageTypeTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
   @Inject(method = "handleDamageEvent", at = @At("RETURN"))
   private void onDamageEvent(ClientboundDamageEventPacket packet, CallbackInfo ci) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         if (packet.entityId() == player.getId()) {
            this.playIncomingDamageRumble();
         } else if (packet.sourceCauseId() == player.getId()
            && packet.sourceDirectId() == player.getId()
            && packet.sourceType().is(DamageTypeTags.IS_PLAYER_ATTACK)) {
            this.playOutgoingDamageRumble();
         }
      }
   }

   @Inject(method = "handleHurtAnimation", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;animateHurt(F)V"))
   private void onHurtAnimation(ClientboundHurtAnimationPacket packet, CallbackInfo ci) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && packet.id() == player.getId() && player.hurtTime < 10) {
         this.playIncomingDamageRumble();
      }
   }

   @Unique
   private void playIncomingDamageRumble() {
      ControlifyApi.get().playRumbleEffect(RumbleSource.PLAYER, BasicRumbleEffect.constant(0.8F, 0.5F, 5));
   }

   @Unique
   private void playOutgoingDamageRumble() {
      ControlifyApi.get()
         .playRumbleEffect(
            RumbleSource.INTERACTION, BasicRumbleEffect.seq(BasicRumbleEffect.constant(0.18F, 0.4F, 1), BasicRumbleEffect.constant(0.06F, 0.16F, 1))
         );
   }
}
