package com.lion.nyctophobia.config;

import com.lion.nyctophobia.config.annotations.Description;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.Identifier;

public class NyctophobiaConfig implements Config {
   private static final int CONFIG_VERSION = 2;
   @Description(
      " Bookkeeping, not a setting. It records which defaults this file has already been brought\n up to date with. A file written before this existed reads back as 0.\n\n"
   )
   public int configVersion = 0;
   @Description(
      " Welcome to the Nyctophobia Config!\n\n Configure the weight of the biomes by changing \"nyctophobiaBiomeWeight\".\n Configure which minecraft biomes can be replaced by Nyctophobia Biomes.\n A full list of all the biomes can be found here https:minecraft.fandom.com/wiki/Biome#Biome_IDs.\n A biome from another mod needs its full id, for example \"biomesoplenty:bayou\".\n Configure fog density and fog height.\n\n"
   )
   public final Map<String, BiomeConfigEntry> biomeConfigEntries = new HashMap<>();
   public final Map<String, BiomeFogConfigEntry> biomeFogConfigEntries = new HashMap<>();
   public final Map<String, Boolean> miscConfigEntries = new HashMap<>();
   public final Map<String, Integer> biomeGeneration = new HashMap<>();

   @Override
   public String getName() {
      return "nyctophobia_config";
   }

   @Override
   public String getExtension() {
      return "json5";
   }

   public boolean biomeFogSpawn(Identifier id) {
      return this.getFog(id).enabled;
   }

   public BiomeConfigEntry getBiome(Identifier id) {
      for (Entry<String, BiomeConfigEntry> entry : this.biomeConfigEntries.entrySet()) {
         if (entry.getKey().equals(id.getPath())) {
            return entry.getValue();
         }
      }

      throw new NullPointerException("Tried BiomeConfigEntry with id: " + id + ", but it was null!");
   }

   public BiomeFogConfigEntry getFog(Identifier id) {
      for (Entry<String, BiomeFogConfigEntry> entry : this.biomeFogConfigEntries.entrySet()) {
         if (entry.getKey().equals(id.getPath())) {
            return entry.getValue();
         }
      }

      throw new NullPointerException("Tried BiomeFogConfigEntry with id: " + id + ", but it was null!");
   }

   @Override
   public void save() {
      this.biomeGeneration.putIfAbsent("nyctophobiaBiomeWeight", 1);
      this.miscConfigEntries.putIfAbsent("useSoulLanternsInHauntedLakes", false);
      this.biomeConfigEntries.putIfAbsent("haunted_forest", BiomeConfigEntry.of(Arrays.asList("windswept_forest", "taiga")));
      this.biomeConfigEntries.putIfAbsent("haunted_lakes", BiomeConfigEntry.of(Arrays.asList("swamp")));
      this.biomeConfigEntries.putIfAbsent("eroded_haunted_forest", BiomeConfigEntry.of(Arrays.asList("meadow")));
      this.biomeConfigEntries.putIfAbsent("ancient_dead_coral_reef", BiomeConfigEntry.of(Arrays.asList("beach")));
      this.biomeConfigEntries.putIfAbsent("deep_dark_forest", BiomeConfigEntry.of(Arrays.asList("dark_forest")));
      this.biomeConfigEntries.putIfAbsent("marshlands", BiomeConfigEntry.of(Arrays.asList("mangrove_swamp", "birch_forest")));
      this.biomeConfigEntries
         .putIfAbsent("burnt_forest", BiomeConfigEntry.of(Arrays.asList("old_growth_pine_taiga", "old_growth_spruce_taiga", "windswept_hills")));
      this.biomeFogConfigEntries.putIfAbsent("haunted_forest_fog", BiomeFogConfigEntry.of(0.35F, 63, 148));
      this.biomeFogConfigEntries.putIfAbsent("haunted_lakes_fog", BiomeFogConfigEntry.of(0.3F, 63, 128));
      this.biomeFogConfigEntries.putIfAbsent("eroded_haunted_forest_fog", BiomeFogConfigEntry.of(0.35F, 93, 160));
      this.biomeFogConfigEntries.putIfAbsent("marshlands_fog", BiomeFogConfigEntry.of(0.25F, 55, 110));
      this.migrate();
      Config.super.save();
   }

   private void migrate() {
      if (this.configVersion < 1) {
         this.addHost("haunted_forest", "taiga");
      }

      if (this.configVersion < 2) {
         this.addHost("marshlands", "birch_forest");
      }

      this.configVersion = 2;
   }

   private void addHost(String biome, String host) {
      BiomeConfigEntry entry = this.biomeConfigEntries.get(biome);
      if (entry != null && !entry.replaceableBiomes.contains(host)) {
         List<String> hosts = new ArrayList<>(entry.replaceableBiomes);
         hosts.add(host);
         this.biomeConfigEntries.put(biome, BiomeConfigEntry.of(entry.canGenerate, hosts));
      }
   }
}
