package com.lion.nyctophobia.platform;

import com.lion.nyctophobia.platform.fabric.RegistryHelperImpl;
import com.mojang.serialization.MapCodec;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.function.Supplier;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

public class RegistryHelper {
   @ExpectPlatform
   @Transformed
   public static <C extends FeatureConfiguration, F extends Feature<C>> Supplier<F> registerFeature(String name, Supplier<F> feature) {
      return RegistryHelperImpl.registerFeature(name, feature);
   }

   @ExpectPlatform
   @Transformed
   public static <P extends TrunkPlacer> Supplier<TrunkPlacerType<P>> registerTrunkPlacerType(String name, MapCodec<P> codec) {
      return RegistryHelperImpl.registerTrunkPlacerType(name, codec);
   }

   @ExpectPlatform
   @Transformed
   public static <S extends Structure> Supplier<StructureType<S>> registerStructureType(String name, MapCodec<S> codec) {
      return RegistryHelperImpl.registerStructureType(name, codec);
   }
}
