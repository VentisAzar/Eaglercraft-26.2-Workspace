package ru.vidtu.ksyxis.mixin;

import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   targets = {
         "net.minecraft.server.network.config.PrepareSpawnTask$Ready",
         "net.minecraft.server.network.PrepareSpawnTask$PlayerSpawn",
         "net.minecraft.class_11549$class_11551"
   },
   remap = false
)
@Pseudo
public final class PrepareSpawnTaskReadyMixin {
   @Unique
   private static final Logger KSYXIS_LOGGER = null;

   private PrepareSpawnTaskReadyMixin() {
   }

   @ModifyConstant(method = {"keepAlive()V", "tick()V", "method_72302()V"}, constant = @Constant(intValue = 3), remap = false, require = 0, expect = 0)
   private int ksyxis_keepAlive_addTicketAndLoadWithRadius(int ticket) {
      return 0;
   }

   @ModifyConstant(
      method = {
            "spawn(Lnet/minecraft/network/Connection;Lnet/minecraft/server/network/CommonListenerCookie;)Lnet/minecraft/server/level/ServerPlayer;",
            "onReady(Lnet/minecraft/network/ClientConnection;Lnet/minecraft/server/network/ConnectedClientData;)Lnet/minecraft/server/network/ServerPlayerEntity;",
            "method_72305(Lnet/minecraft/class_2535;Lnet/minecraft/class_8792;)Lnet/minecraft/class_3222;"
      },
      constant = @Constant(intValue = 3),
      remap = false,
      require = 0,
      expect = 0
   )
   private int ksyxis_spawn_waitForEntities(int ticket) {
      return 0;
   }
}
