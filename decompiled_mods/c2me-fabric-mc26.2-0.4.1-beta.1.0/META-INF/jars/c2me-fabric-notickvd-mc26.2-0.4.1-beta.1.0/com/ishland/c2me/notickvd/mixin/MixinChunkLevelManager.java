package com.ishland.c2me.notickvd.mixin;

import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorageLevelManager;
import com.ishland.c2me.notickvd.common.ChunkLevelManagerExtension;
import com.ishland.c2me.notickvd.common.NoTickSystem;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.DistanceManager.PlayerTicketTracker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DistanceManager.class)
public class MixinChunkLevelManager implements ChunkLevelManagerExtension {
   @Shadow
   @Final
   private PlayerTicketTracker playerTicketManager;
   @Unique
   private NoTickSystem noTickSystem;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo ci) {
      this.noTickSystem = new NoTickSystem(((IThreadedAnvilChunkStorageLevelManager)this).c2me$getSuperClass());
   }

   @Inject(
      method = "addPlayer",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/DistanceManager$FixedPlayerDistanceChunkTracker;update(JIZ)V", shift = Shift.AFTER)
   )
   private void onHandleChunkEnter(SectionPos pos, ServerPlayer player, CallbackInfo ci) {
      this.noTickSystem.addPlayerSource(pos.chunk());
   }

   @Inject(
      method = "removePlayer",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/DistanceManager$FixedPlayerDistanceChunkTracker;update(JIZ)V", shift = Shift.AFTER)
   )
   private void onHandleChunkLeave(SectionPos pos, ServerPlayer player, CallbackInfo ci) {
      this.noTickSystem.removePlayerSource(pos.chunk());
   }

   @Inject(method = "runAllUpdates", at = @At("HEAD"))
   private void beforeTick(ChunkMap chunkStorage, CallbackInfoReturnable<Boolean> cir) {
      this.noTickSystem.beforeTicketTicks();
   }

   @Inject(method = "runAllUpdates", at = @At("RETURN"))
   private void onTick(ChunkMap chunkStorage, CallbackInfoReturnable<Boolean> cir) {
      this.noTickSystem.afterTicketTicks();
      this.noTickSystem.tick();
   }

   @Inject(method = "updateSimulationDistance", at = @At("HEAD"))
   public void mapSimulationDistance(int simulationDistance, CallbackInfo ci) {
      this.playerTicketManager.updateViewDistance(simulationDistance);
   }

   @Overwrite
   public void updatePlayerTickets(int viewDistance) {
      this.noTickSystem.setNoTickViewDistance(viewDistance + 1);
   }

   @Unique
   @Override
   public long c2me$getPendingLoadsCount() {
      return this.noTickSystem.getPendingLoadsCount();
   }

   @Override
   public void c2me$closeNoTickVD() {
      this.noTickSystem.close();
   }
}
