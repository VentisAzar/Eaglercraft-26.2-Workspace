package com.ishland.c2me.notickvd.mixin.client;

import com.mojang.datafixers.DataFixer;
import java.net.Proxy;
import java.util.Optional;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IntegratedServer.class)
public abstract class MixinIntegratedServer extends MinecraftServer {
   public MixinIntegratedServer(
      Thread serverThread,
      LevelStorageAccess session,
      PackRepository dataPackManager,
      WorldStem saveLoader,
      Optional<GameRules> gameRules,
      Proxy proxy,
      DataFixer fixerUpper,
      Services apiServices,
      LevelLoadListener chunkLoadProgress,
      boolean propagatesCrashes,
      NotificationManager compositeManagementListener
   ) {
      super(
         serverThread,
         session,
         dataPackManager,
         saveLoader,
         gameRules,
         proxy,
         fixerUpper,
         apiServices,
         chunkLoadProgress,
         propagatesCrashes,
         compositeManagementListener
      );
   }

   @Inject(method = "tickServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/server/IntegratedServer;tickPaused()V", shift = Shift.AFTER))
   private void afterPauseLoop(CallbackInfo ci) {
      for (ServerPlayer serverPlayerEntity : this.getPlayerList().getPlayers()) {
         serverPlayerEntity.connection.suspendFlushing();
         serverPlayerEntity.connection.chunkSender.sendNextChunks(serverPlayerEntity);
         serverPlayerEntity.connection.resumeFlushing();
      }
   }
}
