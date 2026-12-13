package net.fabricmc.fabric.mixin.registry.sync;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.fabricmc.fabric.impl.registry.sync.DynamicRegistryViewImpl;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.RegistryLoadTask;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryDataLoader.RegistryData;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(RegistryDataLoader.class)
public class RegistryDataLoaderMixin {
   @Unique
   private static final ScopedValue<Boolean> IS_SERVER = ScopedValue.newInstance();

   @WrapOperation(
      method = "load(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/List;Ljava/util/List;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/resources/RegistryDataLoader;load(Lnet/minecraft/resources/RegistryDataLoader$LoaderFactory;Ljava/util/List;Ljava/util/List;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"
      )
   )
   private static CompletableFuture<Frozen> wrapIsServerCall(
      @Coerce Object loaderFactory,
      List<RegistryLookup<?>> contextRegistries,
      List<RegistryData<?>> registriesToLoad,
      Executor executor,
      Operation<CompletableFuture<Frozen>> original
   ) {
      return ScopedValue.where(IS_SERVER, true)
         .call(() -> (CompletableFuture)original.call(new Object[]{loaderFactory, contextRegistries, registriesToLoad, executor}));
   }

   @ModifyArg(
      method = "load(Lnet/minecraft/resources/RegistryDataLoader$LoaderFactory;Ljava/util/List;Ljava/util/List;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;",
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"
      )
   )
   private static Supplier<CompletableFuture<Frozen>> supplyAsync(Supplier<CompletableFuture<Frozen>> supplier) {
      boolean isServer = IS_SERVER.orElse(false);
      return () -> ScopedValue.where(IS_SERVER, isServer).call(supplier::get);
   }

   @ModifyArg(
      method = "lambda$load$0",
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/concurrent/CompletableFuture;thenApplyAsync(Ljava/util/function/Function;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"
      )
   )
   private static Function<Void, Frozen> thenApplyAsync(Function<Void, Frozen> function) {
      boolean isServer = IS_SERVER.get();
      return arg1 -> ScopedValue.where(IS_SERVER, isServer).call(() -> function.apply(arg1));
   }

   @WrapOperation(
      method = "lambda$load$0",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/resources/RegistryDataLoader;createContext(Ljava/util/List;Ljava/util/List;)Lnet/minecraft/resources/RegistryOps$RegistryInfoLookup;"
      )
   )
   private static RegistryInfoLookup beforeLoad(
      List<RegistryLookup<?>> contextRegistries, List<RegistryLoadTask<?>> loadTasks, Operation<RegistryInfoLookup> original
   ) {
      if (IS_SERVER.get()) {
         Map<ResourceKey<? extends Registry<?>>, Registry<?>> registries = new IdentityHashMap<>(loadTasks.size());

         for (RegistryLoadTask<?> entry : loadTasks) {
            registries.put(entry.registry.key(), entry.registry);
         }

         ((DynamicRegistrySetupCallback)DynamicRegistrySetupCallback.EVENT.invoker()).onRegistrySetup(new DynamicRegistryViewImpl(registries));
      }

      return (RegistryInfoLookup)original.call(new Object[]{contextRegistries, loadTasks});
   }
}
