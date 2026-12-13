package net.caffeinemc.mods.lithium.mixin.util.data_storage;

import net.caffeinemc.mods.lithium.common.world.LithiumData;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public class LevelMixin implements LithiumData {
   @Unique
   private LithiumData.Data storage;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void initLithiumData(
      WritableLevelData writableLevelData,
      ResourceKey<?> resourceKey,
      RegistryAccess registryAccess,
      Holder<?> holder,
      boolean bl,
      boolean bl2,
      long l,
      int i,
      CallbackInfo ci
   ) {
      this.storage = new LithiumData.Data(registryAccess);
   }

   @Override
   public LithiumData.Data lithium$getData() {
      return this.storage;
   }
}
