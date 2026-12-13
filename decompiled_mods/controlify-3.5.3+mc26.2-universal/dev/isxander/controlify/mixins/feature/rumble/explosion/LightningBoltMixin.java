package dev.isxander.controlify.mixins.feature.rumble.explosion;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.rumble.BasicRumbleEffect;
import dev.isxander.controlify.rumble.RumbleSource;
import dev.isxander.controlify.rumble.RumbleState;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightningBolt.class)
public class LightningBoltMixin {
   @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isClientSide()Z"))
   private boolean onLightningStrike(boolean client) {
      if (client) {
         ControlifyApi.get()
            .playRumbleEffect(
               RumbleSource.WORLD,
               BasicRumbleEffect.seq(BasicRumbleEffect.constant(1.0F, 0.2F, 6), BasicRumbleEffect.byTime(t -> new RumbleState(0.0F, 1.0F - t * 0.2F), 10))
            );
      }

      return client;
   }
}
