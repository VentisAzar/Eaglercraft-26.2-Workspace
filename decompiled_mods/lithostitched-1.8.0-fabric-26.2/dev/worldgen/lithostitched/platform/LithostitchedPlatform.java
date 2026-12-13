package dev.worldgen.lithostitched.platform;

import com.google.common.base.Suppliers;
import dev.worldgen.lithostitched.mixin.common.BiomeAccessor;
import dev.worldgen.lithostitched.mixin.common.BiomeGenerationSettingsAccessor;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class LithostitchedPlatform {
   public static boolean isModLoaded(String id) {
      return FabricLoader.getInstance().isModLoaded(id);
   }

   public static void rebuildSettings(Biome biome, List<HolderSet<PlacedFeature>> features) {
      ((BiomeAccessor)biome)
         .setGenerationSettings(
            BiomeGenerationSettingsAccessor.createGenerationSettings(((BiomeGenerationSettingsAccessor)biome.getGenerationSettings()).getCarvers(), features)
         );
   }

   public static <T> Supplier<T> memoize(Supplier<T> delegate) {
      return Suppliers.memoize(delegate::get);
   }
}
