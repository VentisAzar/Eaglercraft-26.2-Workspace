package com.terraformersmc.cinderscapes.data;

import com.terraformersmc.cinderscapes.init.CinderscapesBiomes;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CinderscapesBiomeTagsProvider extends FabricTagsProvider<Biome> {
   protected CinderscapesBiomeTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registriesFuture) {
      super(output, Registries.BIOME, registriesFuture);
   }

   public void addTags(Provider registries) {
      this.builder(BiomeTags.IS_NETHER)
         .addOptional(CinderscapesBiomes.ASHY_SHOALS)
         .addOptional(CinderscapesBiomes.BLACKSTONE_SHALES)
         .addOptional(CinderscapesBiomes.LUMINOUS_GROVE)
         .addOptional(CinderscapesBiomes.QUARTZ_CAVERN);
      this.builder(ConventionalBiomeTags.IS_NETHER_FOREST).addOptional(CinderscapesBiomes.LUMINOUS_GROVE);
      this.builder(ConventionalBiomeTags.IS_VEGETATION_SPARSE).addOptional(CinderscapesBiomes.BLACKSTONE_SHALES);
      this.builder(ConventionalBiomeTags.IS_WASTELAND).addOptional(CinderscapesBiomes.ASHY_SHOALS);
      this.builder(BiomeTags.HAS_BASTION_REMNANT).addOptional(CinderscapesBiomes.ASHY_SHOALS).addOptional(CinderscapesBiomes.LUMINOUS_GROVE);
      this.builder(BiomeTags.HAS_NETHER_FORTRESS).addOptional(CinderscapesBiomes.BLACKSTONE_SHALES);
      this.builder(BiomeTags.HAS_NETHER_FOSSIL).addOptional(CinderscapesBiomes.ASHY_SHOALS).addOptional(CinderscapesBiomes.BLACKSTONE_SHALES);
      this.builder(BiomeTags.HAS_RUINED_PORTAL_NETHER).addOptional(CinderscapesBiomes.ASHY_SHOALS);
   }

   public String getName() {
      return "Cinderscapes Biome Tags";
   }
}
