package com.noxcrew.noxesium.core.fabric.mixin.feature;

import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class DisableMusicMixin {
   @Shadow
   @Nullable
   private SoundInstance currentMusic;

   @Shadow
   public abstract void stopPlaying();

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
   public void tick(CallbackInfo ci) {
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.DISABLE_VANILLA_MUSIC)) {
         ci.cancel();
         if (this.currentMusic != null) {
            this.stopPlaying();
         }
      }
   }
}
