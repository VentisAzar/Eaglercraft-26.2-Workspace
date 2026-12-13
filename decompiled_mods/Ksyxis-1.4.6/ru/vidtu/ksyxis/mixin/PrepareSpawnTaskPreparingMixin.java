package ru.vidtu.ksyxis.mixin;

import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {
         "net.minecraft.server.network.config.PrepareSpawnTask$Preparing",
         "net.minecraft.server.network.PrepareSpawnTask$LoadPlayerChunks",
         "net.minecraft.class_11549$class_11550"
   },
   remap = false
)
@Pseudo
public final class PrepareSpawnTaskPreparingMixin {
   @Unique
   private static final Logger KSYXIS_LOGGER = null;

   private PrepareSpawnTaskPreparingMixin() {
   }

   @ModifyConstant(
      method = {"lambda$tick$0(Lnet/minecraft/world/level/ChunkPos;)V", "method_72300(Lnet/minecraft/class_1923;)V"},
      constant = @Constant(intValue = 3),
      remap = false,
      require = 0,
      expect = 0
   )
   private int ksyxis_lambdaTick0_addTicketAndLoadWithRadius(int ticket) {
      return 0;
   }
}
