package com.terraformersmc.cinderscapes.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CinderscapesBlockTags {
   public static final TagKey<Block> ASH_PERMEABLE = create("ash_permeable");
   public static final TagKey<Block> SUPPORTS_UMBRAL_FUNGUS = create("supports_umbral_fungus");

   private CinderscapesBlockTags() {
   }

   private static TagKey<Block> create(String path) {
      return create(Identifier.fromNamespaceAndPath("cinderscapes", path));
   }

   private static TagKey<Block> create(Identifier id) {
      return TagKey.create(Registries.BLOCK, id);
   }
}
