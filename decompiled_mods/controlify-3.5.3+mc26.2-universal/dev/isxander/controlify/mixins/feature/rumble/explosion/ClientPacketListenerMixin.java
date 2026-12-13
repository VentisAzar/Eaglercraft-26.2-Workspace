package dev.isxander.controlify.mixins.feature.rumble.explosion;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.rumble.BasicRumbleEffect;
import dev.isxander.controlify.rumble.RumbleSource;
import dev.isxander.controlify.rumble.RumbleState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
   @Unique
   private static final float RUMBLE_FALLOFF_DISTANCE = 32.0F;
   @Unique
   private static final float FULL_STRENGTH_EXPLOSION_RADIUS = 6.0F;

   @Inject(method = "handleExplosion", at = @At("RETURN"))
   private void onClientExplosion(ClientboundExplodePacket packet, CallbackInfo ci) {
      float magnitude = this.calculateMagnitude(packet);
      if (!(magnitude <= 0.0F)) {
         ControlifyApi.get()
            .playRumbleEffect(RumbleSource.WORLD, BasicRumbleEffect.seq(BasicRumbleEffect.constant(magnitude, magnitude, 2), BasicRumbleEffect.byTime(t -> {
               float decay = 1.0F - t;
               decay *= decay;
               return new RumbleState(magnitude * 0.8F * decay, magnitude * 0.2F * decay);
            }, 8)));
      }
   }

   @Unique
   private float calculateMagnitude(ClientboundExplodePacket packet) {
      double x = packet.center().x();
      double y = packet.center().y();
      double z = packet.center().z();
      float radius = Math.max(packet.radius(), 0.0F);
      double distance = Math.sqrt(Minecraft.getInstance().player.distanceToSqr(x, y, z));
      float surfaceDistance = Math.max((float)distance - radius, 0.0F);
      if (surfaceDistance >= 32.0F) {
         return 0.0F;
      }

      float proximity = 1.0F - surfaceDistance / 32.0F;
      float radiusMagnitude = Math.min((float)Math.sqrt(radius / 6.0F), 1.0F);
      return proximity * proximity * proximity * radiusMagnitude;
   }
}
