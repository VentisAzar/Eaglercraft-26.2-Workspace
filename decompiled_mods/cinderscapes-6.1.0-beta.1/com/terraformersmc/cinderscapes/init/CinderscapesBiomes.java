package com.terraformersmc.cinderscapes.init;

import com.terraformersmc.cinderscapes.biome.AshyShoalsBiome;
import com.terraformersmc.cinderscapes.biome.BlackstoneShalesBiome;
import com.terraformersmc.cinderscapes.biome.LuminousGroveBiome;
import com.terraformersmc.cinderscapes.biome.QuartzCavernBiome;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public class CinderscapesBiomes {
   public static final ResourceKey<Biome> ASHY_SHOALS = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("cinderscapes", "ashy_shoals"));
   public static final ResourceKey<Biome> BLACKSTONE_SHALES = ResourceKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("cinderscapes", "blackstone_shales")
   );
   public static final ResourceKey<Biome> LUMINOUS_GROVE = ResourceKey.create(
      Registries.BIOME, Identifier.fromNamespaceAndPath("cinderscapes", "luminous_grove")
   );
   public static final ResourceKey<Biome> QUARTZ_CAVERN = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("cinderscapes", "quartz_cavern"));
   public static final List<ResourceKey<Biome>> BIOMES = List.of(ASHY_SHOALS, BLACKSTONE_SHALES, LUMINOUS_GROVE, QUARTZ_CAVERN);

   public static void bootstrap(BootstrapContext<Biome> context) {
      context.register(ASHY_SHOALS, AshyShoalsBiome.create(context));
      context.register(BLACKSTONE_SHALES, BlackstoneShalesBiome.create(context));
      context.register(LUMINOUS_GROVE, LuminousGroveBiome.create(context));
      context.register(QUARTZ_CAVERN, QuartzCavernBiome.create(context));
   }
}
