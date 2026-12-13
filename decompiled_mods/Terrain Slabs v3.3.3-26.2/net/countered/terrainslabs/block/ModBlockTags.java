package net.countered.terrainslabs.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModBlockTags {
   public static final TagKey<Block> DIRT_SLABS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("terrain_slabs", "dirt_slabs"));
   public static final TagKey<Block> TERRACOTTA_SLABS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("terrain_slabs", "terracotta_slabs"));
   public static final TagKey<Block> MOD_BASE_STONE_SLABS_OVERWORLD = TagKey.create(
      Registries.BLOCK, Identifier.fromNamespaceAndPath("terrain_slabs", "mod_base_stone_overworld")
   );
   public static final TagKey<Block> MOD_SAND_SLABS = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("terrain_slabs", "mod_sand_slabs"));
}
