package dev.isxander.controlify.mixins.feature.rumble.waterland;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.rumble.BasicRumbleEffect;
import dev.isxander.controlify.rumble.RumbleSource;
import dev.isxander.controlify.rumble.RumbleState;
import java.util.Objects;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends PlayerMixin {
   protected LocalPlayerMixin(EntityType<? extends LivingEntity> entityType, Level level) {
      super(entityType, level);
   }

   @Override
   protected void splashRumble(CallbackInfo ci) {
      if (!this.isSpectator()) {
         ControlifyApi.get()
            .getCurrentController()
            .flatMap(ControllerEntity::rumble)
            .ifPresent(
               rumble -> {
                  Entity entity = Objects.requireNonNullElse(this.getControllingPassenger(), this);
                  float f = entity == this ? 0.2F : 0.9F;
                  Vec3 vec3 = entity.getDeltaMovement();
                  float impactForce = Math.min(1.0F, (float)Math.sqrt(vec3.x * vec3.x * 0.2F + vec3.y * vec3.y + vec3.z * vec3.z * 0.2F) * f);
                  if (impactForce >= 0.05F) {
                     float multiplier = Math.min(1.0F, impactForce / 0.5F);
                     rumble.rumbleManager()
                        .play(
                           RumbleSource.PLAYER,
                           BasicRumbleEffect.byTime(t -> new RumbleState(multiplier * (1.0F - t), multiplier * 0.5F), impactForce < 0.25F ? 10 : 20)
                        );
                  }
               }
            );
      }
   }
}
