package bl4ckscor3.mod.sit;

import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.fml.config.ModConfig.Type;

public class FabricEntrypoint implements ModInitializer, Platform {
   public void onInitialize() {
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(player, level, var2, hitResult) -> SitHandler.onRightClickBlock(player, level, hitResult.getDirection(), hitResult.getBlockPos())
         );
      PlayerBlockBreakEvents.AFTER.register((After)(level, var1, pos, var3, var4) -> SitHandler.onBreak(level, pos));
      Sit.initialize(this);
      ConfigRegistry.INSTANCE.register("sit", Type.SERVER, Configuration.CONFIG_SPEC);
   }

   @Override
   public <R, T extends R> void register(ResourceKey<? extends Registry<R>> registryKey, Supplier<T> entry, Identifier id) {
      Optional<Reference<R>> registry = BuiltInRegistries.REGISTRY.get(registryKey);
      if (registry.isEmpty()) {
         throw new IllegalArgumentException("Couldn't find registry " + registryKey);
      }

      Registry.register((Registry)registry.get().value(), id, entry.get());
   }
}
