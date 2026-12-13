package net.fabricmc.fabric.mixin.event.lifecycle;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.impl.event.lifecycle.MinecraftServerHooks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.MinecraftServer.ReloadableResources;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.notifications.NotificationManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements MinecraftServerHooks {
   @Shadow
   private ReloadableResources resources;
   @Unique
   protected final AtomicBoolean startupReady = new AtomicBoolean(false);

   @Shadow
   public abstract NotificationManager notificationManager();

   @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;initServer()Z"), method = "runServer")
   private void beforeSetupServer(CallbackInfo info) {
      ((ServerLifecycleEvents.ServerStarting)ServerLifecycleEvents.SERVER_STARTING.invoker()).onServerStarting((MinecraftServer)this);
   }

   @Inject(
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/MinecraftServer;buildServerStatus()Lnet/minecraft/network/protocol/status/ServerStatus;",
         ordinal = 0
      ),
      method = "runServer"
   )
   private void afterSetupServer(CallbackInfo info) {
      ((ServerLifecycleEvents.ServerStarted)ServerLifecycleEvents.SERVER_STARTED.invoker()).onServerStarted((MinecraftServer)this);
      this.afterServerStartedEvent();
   }

   @Inject(at = @At("HEAD"), method = "stopServer")
   private void beforeShutdownServer(CallbackInfo info) {
      ((ServerLifecycleEvents.ServerStopping)ServerLifecycleEvents.SERVER_STOPPING.invoker()).onServerStopping((MinecraftServer)this);
   }

   @Inject(at = @At("TAIL"), method = "stopServer")
   private void afterShutdownServer(CallbackInfo info) {
      ((ServerLifecycleEvents.ServerStopped)ServerLifecycleEvents.SERVER_STOPPED.invoker()).onServerStopped((MinecraftServer)this);
   }

   @Inject(
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;tickChildren(Ljava/util/function/BooleanSupplier;)V"),
      method = "tickServer"
   )
   private void onStartTick(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
      ((ServerTickEvents.StartTick)ServerTickEvents.START_SERVER_TICK.invoker()).onStartTick((MinecraftServer)this);
   }

   @Inject(at = @At("TAIL"), method = "tickServer")
   private void onEndTick(BooleanSupplier shouldKeepTicking, CallbackInfo info) {
      ((ServerTickEvents.EndTick)ServerTickEvents.END_SERVER_TICK.invoker()).onEndTick((MinecraftServer)this);
   }

   @WrapOperation(method = "createLevels", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
   private <K, V> V onLoadWorld(Map<K, V> levels, K dimension, V level, Operation<V> original) {
      V result = (V)original.call(new Object[]{levels, dimension, level});
      ((ServerLevelEvents.Load)ServerLevelEvents.LOAD.invoker()).onLevelLoad((MinecraftServer)this, (ServerLevel)level);
      return result;
   }

   @Inject(method = "stopServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;close()V"))
   private void onUnloadWorldAtShutdown(CallbackInfo ci, @Local(name = "level") ServerLevel level) {
      ((ServerLevelEvents.Unload)ServerLevelEvents.UNLOAD.invoker()).onLevelUnload((MinecraftServer)this, level);
   }

   @Inject(method = "reloadResources", at = @At("HEAD"))
   private void startResourceReload(Collection<String> collection, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
      ((ServerLifecycleEvents.StartDataPackReload)ServerLifecycleEvents.START_DATA_PACK_RELOAD.invoker())
         .startDataPackReload((MinecraftServer)this, this.resources.resourceManager());
   }

   @Inject(method = "reloadResources", at = @At("TAIL"))
   private void endResourceReload(Collection<String> collection, CallbackInfoReturnable<CompletableFuture<Void>> cir) {
      ((CompletableFuture)cir.getReturnValue())
         .handleAsync(
            (value, throwable) -> {
               ((ServerLifecycleEvents.EndDataPackReload)ServerLifecycleEvents.END_DATA_PACK_RELOAD.invoker())
                  .endDataPackReload((MinecraftServer)this, this.resources.resourceManager(), throwable == null);
               return (Void)value;
            },
            (MinecraftServer)this
         );
   }

   @Inject(method = "saveAllChunks", at = @At("HEAD"))
   private void startSave(boolean suppressLogs, boolean flush, boolean force, CallbackInfoReturnable<Boolean> cir) {
      ((ServerLifecycleEvents.BeforeSave)ServerLifecycleEvents.BEFORE_SAVE.invoker()).onBeforeSave((MinecraftServer)this, flush, force);
   }

   @Inject(method = "saveAllChunks", at = @At("TAIL"))
   private void endSave(boolean suppressLogs, boolean flush, boolean force, CallbackInfoReturnable<Boolean> cir) {
      ((ServerLifecycleEvents.AfterSave)ServerLifecycleEvents.AFTER_SAVE.invoker()).onAfterSave((MinecraftServer)this, flush, force);
   }

   @Override
   public boolean fabric$isStartupReady() {
      return this.startupReady.get();
   }

   @Unique
   protected void afterServerStartedEvent() {
      if (this.startupReady.getAndSet(true)) {
         throw new IllegalStateException("Fabric: Server is already marked as started");
      }
   }
}
