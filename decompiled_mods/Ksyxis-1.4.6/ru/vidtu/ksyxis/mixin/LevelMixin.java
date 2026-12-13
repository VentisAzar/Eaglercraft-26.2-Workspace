package ru.vidtu.ksyxis.mixin;

import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {"net.minecraft.world.World", "net.minecraft.class_1150", "net.minecraft.unmapped.C_5553933"}, remap = false)
@Pseudo
public final class LevelMixin {
   @Unique
   private static final Logger KSYXIS_LOGGER = null;

   private LevelMixin() {
   }

   @Inject(
      method = {"isSpawnChunk(II)Z", "isChunkInsideSpawnChunks(II)Z", "func_72916_c(II)Z", "method_3671(II)Z", "m_4821236(II)Z"},
      at = @At("HEAD"),
      cancellable = true,
      require = 0,
      expect = 0
   )
   private void ksyxis_isSpawnChunk_head(int x, int z, CallbackInfoReturnable<Boolean> cir) {
      cir.setReturnValue(false);
   }
}
