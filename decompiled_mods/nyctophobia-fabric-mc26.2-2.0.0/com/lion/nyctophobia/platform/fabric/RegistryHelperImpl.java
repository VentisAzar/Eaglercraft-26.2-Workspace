package com.lion.nyctophobia.platform.fabric;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

public class RegistryHelperImpl {
   public static <C extends FeatureConfiguration, F extends Feature<C>> Supplier<F> registerFeature(String name, Supplier<F> feature) {
      F registered = (F)Registry.register(BuiltInRegistries.FEATURE, Identifier.fromNamespaceAndPath("nyctophobia", name), feature.get());
      return () -> registered;
   }

   public static <P extends TrunkPlacer> Supplier<TrunkPlacerType<P>> registerTrunkPlacerType(String name, MapCodec<P> codec) {
      TrunkPlacerType<P> registered = (TrunkPlacerType<P>)Registry.register(
         BuiltInRegistries.TRUNK_PLACER_TYPE, Identifier.fromNamespaceAndPath("nyctophobia", name), new TrunkPlacerType(codec)
      );
      return () -> registered;
   }

   public static <S extends Structure> Supplier<StructureType<S>> registerStructureType(String name, MapCodec<S> codec) {
      StructureType<S> registered = (StructureType<S>)Registry.register(
         BuiltInRegistries.STRUCTURE_TYPE, Identifier.fromNamespaceAndPath("nyctophobia", name), (StructureType)() -> codec
      );
      return () -> registered;
   }
}
