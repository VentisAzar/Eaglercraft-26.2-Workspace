package com.terraformersmc.cinderscapes.surface.builders;

import com.terraformersmc.biolith.api.surface.BiolithSurfaceBuilder;
import com.terraformersmc.cinderscapes.block.AshLayerBlock;
import com.terraformersmc.cinderscapes.init.CinderscapesBiomes;
import com.terraformersmc.cinderscapes.init.CinderscapesBlocks;
import java.util.HashMap;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CinderscapesSurfaceBuilders {
   private static final HashMap<Identifier, BiolithSurfaceBuilder> builders = new HashMap<>(8);

   public static void init() {
      builders.put(
         Identifier.fromNamespaceAndPath("cinderscapes", "surface/ashy_shoals"),
         new AshyShoalsSurfaceBuilder(
               (BlockState)CinderscapesBlocks.ASH.defaultBlockState().setValue(AshLayerBlock.LAYERS, 1),
               Blocks.MAGMA_BLOCK.defaultBlockState(),
               Blocks.LAVA.defaultBlockState()
            )
            .setBiomeTag(BiomeTags.IS_NETHER)
      );
      builders.put(
         Identifier.fromNamespaceAndPath("cinderscapes", "surface/luminous_grove"),
         new LuminousGroveSurfaceBuilder(
               CinderscapesBlocks.UMBRAL_NYLIUM.defaultBlockState(),
               CinderscapesBlocks.UMBRAL_WART_BLOCK.defaultBlockState(),
               Blocks.NETHERRACK.defaultBlockState()
            )
            .setBiomeKey(CinderscapesBiomes.LUMINOUS_GROVE)
      );
   }

   public static HashMap<Identifier, BiolithSurfaceBuilder> getBuilders() {
      return builders;
   }
}
