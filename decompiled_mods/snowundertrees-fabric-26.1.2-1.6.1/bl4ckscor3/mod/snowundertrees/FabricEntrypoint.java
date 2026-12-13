package bl4ckscor3.mod.snowundertrees;

import bl4ckscor3.mod.snowundertrees.manager.FabricSnowRealMagicManager;
import bl4ckscor3.mod.snowundertrees.manager.SnowManager;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.neoforged.fml.config.ModConfig.Type;

public class FabricEntrypoint implements ModInitializer, Platform {
   public void onInitialize() {
      SnowUnderTrees.initialize(this);
      ConfigRegistry.INSTANCE.register("snowundertrees", Type.COMMON, Configuration.CONFIG_SPEC);
      ServerTickEvents.START_LEVEL_TICK.register(LevelTickHandler::onLevelTickPre);
      ServerTickEvents.END_LEVEL_TICK.register(LevelTickHandler::onLevelTickPost);
      BiomeModifications.create(SnowUnderTrees.id("snow_under_trees"))
         .add(
            ModificationPhase.ADDITIONS,
            ctx -> SnowUnderTrees.shouldAddToBiome(ctx.getBiomeHolder(), ctx.getBiome().hasPrecipitation(), ctx.getBiome().getBaseTemperature()),
            ctx -> ctx.getGenerationSettings()
               .addFeature(Decoration.TOP_LAYER_MODIFICATION, ResourceKey.create(Registries.PLACED_FEATURE, SnowUnderTrees.id("snow_under_trees")))
         );
   }

   @Override
   public <R, T extends R> void register(ResourceKey<? extends Registry<R>> registryKey, Supplier<T> entry, String path) {
      Optional<Reference<R>> registry = BuiltInRegistries.REGISTRY.get(registryKey);
      if (registry.isEmpty()) {
         throw new IllegalArgumentException("Couldn't find registry " + registryKey);
      }

      Registry.register((Registry)registry.get().value(), SnowUnderTrees.id(path), entry.get());
   }

   @Override
   public boolean isModLoaded(String modid) {
      return FabricLoader.getInstance().isModLoaded(modid);
   }

   @Override
   public SnowManager getSnowRealMagicManager() {
      return new FabricSnowRealMagicManager();
   }
}
