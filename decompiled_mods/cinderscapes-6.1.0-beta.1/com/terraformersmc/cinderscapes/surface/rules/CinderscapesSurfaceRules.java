package com.terraformersmc.cinderscapes.surface.rules;

import com.terraformersmc.cinderscapes.init.CinderscapesBiomes;
import com.terraformersmc.cinderscapes.init.CinderscapesBlocks;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;

public class CinderscapesSurfaceRules {
   public static RuleSource bootstrap(HolderGetter<Biome> biomeGetter) {
      return SurfaceRules.ifTrue(
         SurfaceRules.ON_FLOOR,
         SurfaceRules.ifTrue(
            SurfaceRules.isBiome(biomeGetter, new ResourceKey[]{CinderscapesBiomes.LUMINOUS_GROVE}),
            SurfaceRules.ifTrue(
               SurfaceRules.not(SurfaceRules.noiseCondition2d(Noises.NETHERRACK, 0.54)),
               SurfaceRules.ifTrue(
                  SurfaceRules.yBlockCheck(VerticalAnchor.absolute(31), 0),
                  SurfaceRules.ifTrue(
                     SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(127), 0)),
                     SurfaceRules.sequence(
                        new RuleSource[]{
                           SurfaceRules.ifTrue(
                              SurfaceRules.noiseCondition2d(Noises.NETHER_WART, 0.385, 0.405),
                              SurfaceRules.state(CinderscapesBlocks.UMBRAL_WART_BLOCK.defaultBlockState())
                           ),
                           SurfaceRules.state(CinderscapesBlocks.UMBRAL_NYLIUM.defaultBlockState())
                        }
                     )
                  )
               )
            )
         )
      );
   }
}
