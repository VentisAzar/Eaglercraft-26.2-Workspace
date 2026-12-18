package terrablender.core;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries.SyncOption;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import terrablender.api.TerraBlenderApi;
import terrablender.api.data.RegionDefinition;
import terrablender.config.TerraBlenderConfig;

public class TerraBlenderFabric implements ModInitializer {
   private static final TerraBlenderConfig CONFIG = new TerraBlenderConfig(FabricLoader.getInstance().getConfigDir().resolve("terrablender.toml"));

   public void onInitialize() {
      TerraBlender.setConfig(CONFIG);
      TerraBlenderRegistries.initialize(new TerraBlenderRegistries.RegistryBootstrap() {
         @Override
         public <T> Supplier<Registry<T>> create(ResourceKey<Registry<T>> key, Consumer<BiConsumer<Identifier, T>> entryRegistrar) {
            Registry<T> registry = FabricRegistryBuilder.create(key).buildAndRegister();
            entryRegistrar.accept((id, value) -> Registry.register(registry, id, value));
            return () -> registry;
         }
      });
      DynamicRegistries.registerSynced(Registries.REGION, RegionDefinition.CODEC, new SyncOption[0]);
      FabricLoader.getInstance().getEntrypointContainers("terrablender", TerraBlenderApi.class).forEach(entrypoint -> {
         TerraBlenderApi api = (TerraBlenderApi)entrypoint.getEntrypoint();
         api.onTerraBlenderInitialized();
      });
   }
}
