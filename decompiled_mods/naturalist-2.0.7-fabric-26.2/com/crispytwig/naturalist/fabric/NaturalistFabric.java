package com.crispytwig.naturalist.fabric;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.NaturalistConfig;
import com.crispytwig.naturalist.fabric.config.FabricNaturalistConfig;
import com.crispytwig.naturalist.tags.NaturalistBiomeTags;
import com.crispytwig.naturalist.world.level.NaturalistSpawns;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.FabricPotionBrewingBuilder;
import net.fabricmc.fabric.api.registry.FabricPotionBrewingBuilder.BuildCallback;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;

public class NaturalistFabric implements ModInitializer {
   public void onInitialize() {
      FabricNaturalistConfig.load();
      Naturalist.bootstrap();
      Naturalist.createAttributes((type, builder) -> FabricDefaultAttributeRegistry.register(type, builder.build()));
      Naturalist.registerSpawnPlacements(SpawnPlacements::register);
      Naturalist.registerDispenserBehaviors();
      FabricPotionBrewingBuilder.BUILD.register((BuildCallback)builder -> Naturalist.registerPotionMixes(builder::addMix));
      registerBiomeSpawns();
      registerBiomeFeatures();
   }

   private static void registerBiomeSpawns() {
      NaturalistSpawns.forEachSpawn(
         (hasTag, blacklistTag, category, type, weight, min, max) -> BiomeModifications.addSpawn(
            ctx -> !NaturalistConfig.isRemoved(type) && ctx.hasTag(hasTag) && (blacklistTag == null || !ctx.hasTag(blacklistTag)),
            category,
            type,
            weight,
            min,
            max
         )
      );
   }

   private static void registerBiomeFeatures() {
      for (String name : List.of("ant_hill_small", "ant_hill_big")) {
         BiomeModifications.addFeature(
            ctx -> ctx.hasTag(NaturalistBiomeTags.HAS_ANT_HILL),
            Decoration.SURFACE_STRUCTURES,
            ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath("naturalist", name))
         );
      }
   }
}
