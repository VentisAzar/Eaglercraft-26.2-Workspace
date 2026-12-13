package com.lion.nyctophobia.world.biomes;

import com.lion.nyctophobia.Nyctophobia;
import com.lion.nyctophobia.config.BiomeConfigEntry;
import com.lion.nyctophobia.init.NBiomes;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import terrablender.api.Region;
import terrablender.api.RegionType;

public class NBiomeProvider extends Region {
   public NBiomeProvider(Identifier name, int overworldWeight) {
      super(name, RegionType.OVERWORLD, overworldWeight);
   }

   public void addBiomes(Registry<Biome> registry, Consumer<Pair<ParameterPoint, ResourceKey<Biome>>> mapper) {
      this.addModifiedVanillaOverworldBiomes(mapper, builder -> NBiomes.byPath().forEach((path, biome) -> {
         BiomeConfigEntry entry = Nyctophobia.config.biomeConfigEntries.get(path);
         if (entry != null && entry.canGenerate) {
            for (String host : entry.replaceableBiomes) {
               Identifier hostId = hostId(host);
               if (hostId == null) {
                  Nyctophobia.LOGGER.error("Malformed biome id \"" + host + "\" configured for " + path + ", skipping it.");
               } else {
                  ResourceKey<Biome> hostKey = ResourceKey.create(Registries.BIOME, hostId);
                  if (!registry.containsKey(hostKey)) {
                     Nyctophobia.LOGGER.error("Unknown biome \"" + hostId + "\" configured for " + path + ", skipping it.");
                  } else {
                     builder.replaceBiome(hostKey, biome);
                  }
               }
            }
         }
      }));
   }

   private static Identifier hostId(String host) {
      return Identifier.tryParse(host.indexOf(58) < 0 ? "minecraft:" + host : host);
   }
}
