package biomesoplenty.worldgen;

import biomesoplenty.api.biome.BOPBiomes;
import biomesoplenty.api.block.BOPBlocks;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.SurfaceRules.ConditionSource;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

public class BOPSurfaceRuleData {
   private static final RuleSource AIR = makeStateRule(Blocks.AIR);
   private static final RuleSource BEDROCK = makeStateRule(Blocks.BEDROCK);
   private static final RuleSource LIGHT_BLUE_TERRACOTTA = makeStateRule((Block)Blocks.DYED_TERRACOTTA.lightBlue());
   private static final RuleSource CYAN_TERRACOTTA = makeStateRule((Block)Blocks.DYED_TERRACOTTA.cyan());
   private static final RuleSource LIGHT_GRAY_TERRACOTTA = makeStateRule((Block)Blocks.DYED_TERRACOTTA.lightGray());
   private static final RuleSource TERRACOTTA = makeStateRule(Blocks.TERRACOTTA);
   private static final RuleSource STONE = makeStateRule(Blocks.STONE);
   private static final RuleSource DIRT = makeStateRule(Blocks.DIRT);
   private static final RuleSource PODZOL = makeStateRule(Blocks.PODZOL);
   private static final RuleSource MYCELIUM = makeStateRule(Blocks.MYCELIUM);
   private static final RuleSource COARSE_DIRT = makeStateRule(Blocks.COARSE_DIRT);
   private static final RuleSource GRAVEL = makeStateRule(Blocks.GRAVEL);
   private static final RuleSource SAND = makeStateRule(Blocks.SAND);
   private static final RuleSource SANDSTONE = makeStateRule(Blocks.SANDSTONE);
   private static final RuleSource SNOW_BLOCK = makeStateRule(Blocks.SNOW_BLOCK);
   private static final RuleSource POWDER_SNOW = makeStateRule(Blocks.POWDER_SNOW);
   private static final RuleSource WATER = makeStateRule(Blocks.WATER);
   private static final RuleSource LAVA = makeStateRule(Blocks.LAVA);
   private static final RuleSource MAGMA = makeStateRule(Blocks.MAGMA_BLOCK);
   private static final RuleSource OBSIDIAN = makeStateRule(Blocks.OBSIDIAN);
   private static final RuleSource TUFF = makeStateRule(Blocks.TUFF);
   private static final RuleSource SMOOTH_BASALT = makeStateRule(Blocks.SMOOTH_BASALT);
   private static final RuleSource NETHERRACK = makeStateRule(Blocks.NETHERRACK);
   private static final RuleSource BASALT = makeStateRule(Blocks.BASALT);
   private static final RuleSource BLACKSTONE = makeStateRule(Blocks.BLACKSTONE);
   private static final RuleSource ALGAL_END_STONE = makeStateRule(BOPBlocks.ALGAL_END_STONE);
   private static final RuleSource UNMAPPED_END_STONE = makeStateRule(BOPBlocks.UNMAPPED_END_STONE);
   private static final RuleSource DRIED_SALT = makeStateRule(BOPBlocks.DRIED_SALT);
   private static final RuleSource WHITE_SAND = makeStateRule(BOPBlocks.WHITE_SAND);
   private static final RuleSource WHITE_SANDSTONE = makeStateRule(BOPBlocks.WHITE_SANDSTONE);
   private static final RuleSource ORANGE_SAND = makeStateRule(BOPBlocks.ORANGE_SAND);
   private static final RuleSource ORANGE_SANDSTONE = makeStateRule(BOPBlocks.ORANGE_SANDSTONE);
   private static final RuleSource BLACK_SAND = makeStateRule(BOPBlocks.BLACK_SAND);
   private static final RuleSource BLACK_SANDSTONE = makeStateRule(BOPBlocks.BLACK_SANDSTONE);
   private static final RuleSource ORIGIN_GRASS = makeStateRule(BOPBlocks.ORIGIN_GRASS_BLOCK);
   private static final RuleSource FLESH = makeStateRule(BOPBlocks.FLESH);
   private static final RuleSource ORPIMENT = makeStateRule(BOPBlocks.ORPIMENT);

   private static RuleSource makeStateRule(Block p_194811_) {
      return SurfaceRules.state(p_194811_.defaultBlockState());
   }

   public static RuleSource overworld(HolderGetter<Biome> biomes) {
      RuleSource surfaceRules = SurfaceRules.sequence(new RuleSource[]{makeBOPOverworldRules(biomes)});
      Builder<RuleSource> builder = ImmutableList.builder();
      RuleSource surfacerules$rulesource9 = SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), surfaceRules);
      builder.add(surfacerules$rulesource9);
      return SurfaceRules.sequence((RuleSource[])builder.build().toArray(RuleSource[]::new));
   }

   public static RuleSource nether(HolderGetter<Biome> biomes) {
      ConditionSource surfacerules$conditionsource1 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(32), 0);
      ConditionSource isTop5Blocks = SurfaceRules.yBlockCheck(VerticalAnchor.belowTop(5), 0);
      ConditionSource isHole = SurfaceRules.hole();
      return SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)), BEDROCK),
            SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.verticalGradient("bedrock_roof", VerticalAnchor.belowTop(5), VerticalAnchor.top())), BEDROCK),
            SurfaceRules.ifTrue(isTop5Blocks, NETHERRACK),
            makeBOPNetherRules(biomes),
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.not(surfacerules$conditionsource1), SurfaceRules.ifTrue(isHole, LAVA))})
            ),
            NETHERRACK
         }
      );
   }

   private static RuleSource makeBOPOverworldRules(HolderGetter<Biome> biomes) {
      ConditionSource isAtOrAboveWaterLevel = SurfaceRules.waterBlockCheck(-1, 0);
      ConditionSource sixBelowWater = SurfaceRules.waterStartCheck(-6, -1);
      ConditionSource isAbove62 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0);
      ConditionSource isAbove63 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(63), 0);
      RuleSource powderedSnowSurface = SurfaceRules.sequence(
         new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, POWDER_SNOW), SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, POWDER_SNOW)}
      );
      RuleSource snowSurface = SurfaceRules.sequence(
         new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SNOW_BLOCK), SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SNOW_BLOCK)}
      );
      RuleSource gravelStoneSurface = SurfaceRules.sequence(
         new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, GRAVEL), SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, STONE)}
      );
      RuleSource gravelBeachSurface = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{SurfaceRules.ifTrue(isAbove63, AIR), SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(isAbove62, WATER), GRAVEL})}
               )
            ),
            SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, GRAVEL)
         }
      );
      RuleSource originBeach = SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(surfaceNoiseAbove(1.5), GRAVEL), SAND});
      RuleSource mixedLushDesertSurface = SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(surfaceNoiseAbove(1.9), ORANGE_SANDSTONE), ORANGE_SAND});
      RuleSource mixedColdDesertSurface = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(surfaceNoiseAbove(3.4), powderedSnowSurface),
            SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(surfaceNoiseAbove(2.6), snowSurface), gravelStoneSurface})
         }
      );
      RuleSource volcanoSurface = SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, BASALT), SMOOTH_BASALT});
      RuleSource sandstoneLinedSand = SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, SANDSTONE), SAND});
      RuleSource lushDesertSandstoneLinedOrangeSand = SurfaceRules.sequence(
         new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, ORANGE_SANDSTONE), mixedLushDesertSurface}
      );
      RuleSource blackSandstoneLining = SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, BLACK_SANDSTONE), BLACK_SAND});
      RuleSource coldDesertStoneLinedGravelSnow = SurfaceRules.sequence(
         new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, STONE), mixedColdDesertSurface}
      );
      return SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.CRAG}), SurfaceRules.ifTrue(surfaceNoiseAbove(1.9), STONE)),
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.ROCKY_RAINFOREST}),
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(surfaceNoiseAbove(4.0), LIGHT_BLUE_TERRACOTTA),
                     SurfaceRules.sequence(
                        new RuleSource[]{
                           SurfaceRules.ifTrue(surfaceNoiseAbove(3.0), CYAN_TERRACOTTA),
                           SurfaceRules.sequence(
                              new RuleSource[]{
                                 SurfaceRules.ifTrue(surfaceNoiseAbove(2.0), LIGHT_GRAY_TERRACOTTA), SurfaceRules.ifTrue(surfaceNoiseAbove(1.0), TERRACOTTA)
                              }
                           )
                        }
                     )
                  }
               )
            ),
            SurfaceRules.ifTrue(
               sixBelowWater,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.UNDER_FLOOR,
                        SurfaceRules.sequence(
                           new RuleSource[]{
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.DRYLAND}),
                                 SurfaceRules.ifTrue(surfaceNoiseAbove(1.75), sandstoneLinedSand)
                              ),
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.DUNE_BEACH}), sandstoneLinedSand),
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.COLD_DESERT}), coldDesertStoneLinedGravelSnow),
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.LUSH_DESERT}), lushDesertSandstoneLinedOrangeSand),
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.VOLCANIC_PLAINS}), blackSandstoneLining)
                           }
                        )
                     ),
                     SurfaceRules.ifTrue(
                        SurfaceRules.DEEP_UNDER_FLOOR,
                        SurfaceRules.sequence(
                           new RuleSource[]{
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.DRYLAND}), SurfaceRules.ifTrue(surfaceNoiseAbove(1.75), SANDSTONE)
                              ),
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.COLD_DESERT}), STONE),
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.LUSH_DESERT}), ORANGE_SANDSTONE),
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.VOLCANIC_PLAINS}), BLACK_SANDSTONE)
                           }
                        )
                     )
                  }
               )
            ),
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.MARSH, BOPBiomes.FLOODPLAIN}),
                        SurfaceRules.ifTrue(
                           isAbove62,
                           SurfaceRules.ifTrue(SurfaceRules.not(isAbove63), SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, 0.0), WATER))
                        )
                     ),
                     SurfaceRules.ifTrue(
                        isAtOrAboveWaterLevel,
                        SurfaceRules.sequence(
                           new RuleSource[]{
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.LUSH_SAVANNA}),
                                 SurfaceRules.ifTrue(surfaceNoiseAbove(2.0), ORANGE_SAND)
                              ),
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.OVERGROWN_GREENS}),
                                 SurfaceRules.ifTrue(surfaceNoiseAbove(1.7), COARSE_DIRT)
                              ),
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.HOT_SPRINGS}),
                                 SurfaceRules.ifTrue(surfaceNoiseAbove(2.0), COARSE_DIRT)
                              ),
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.FUNGAL_JUNGLE}),
                                 SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.PATCH, 0.05, 0.2), MYCELIUM)
                              ),
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.OLD_GROWTH_WOODLAND}),
                                 SurfaceRules.ifTrue(surfaceNoiseAbove(2.6), COARSE_DIRT)
                              ),
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.OLD_GROWTH_DEAD_FOREST}),
                                 SurfaceRules.ifTrue(surfaceNoiseAbove(2.3), PODZOL)
                              ),
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.MEDITERRANEAN_FOREST}),
                                 SurfaceRules.ifTrue(surfaceNoiseAbove(1.9), PODZOL)
                              ),
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.ORIGIN_VALLEY, BOPBiomes.WINTRY_ORIGIN_VALLEY}),
                                 SurfaceRules.sequence(
                                    new RuleSource[]{
                                       SurfaceRules.ifTrue(SurfaceRules.yStartCheck(VerticalAnchor.absolute(66), 0), ORIGIN_GRASS),
                                       SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(65), 0), originBeach)
                                    }
                                 )
                              ),
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.REDWOOD_FOREST}), PODZOL)
                           }
                        )
                     ),
                     SurfaceRules.ifTrue(
                        SurfaceRules.not(isAtOrAboveWaterLevel),
                        SurfaceRules.sequence(
                           new RuleSource[]{
                              SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.CRAG, BOPBiomes.ROCKY_RAINFOREST}), GRAVEL),
                              SurfaceRules.ifTrue(
                                 SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.VOLCANO}), SurfaceRules.ifTrue(surfaceNoiseAbove(2.7), SMOOTH_BASALT)
                              )
                           }
                        )
                     )
                  }
               )
            ),
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.COLD_DESERT}),
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(surfaceNoiseAbove(3.4), powderedSnowSurface),
                     SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(surfaceNoiseAbove(2.6), snowSurface), gravelStoneSurface})
                  }
               )
            ),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.CRAG}), STONE),
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.VOLCANO}),
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(surfaceNoiseAbove(3.7), MAGMA),
                     SurfaceRules.sequence(
                        new RuleSource[]{
                           SurfaceRules.ifTrue(surfaceNoiseAbove(2.6), BLACK_SANDSTONE),
                           SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(surfaceNoiseAbove(1.5), SMOOTH_BASALT), volcanoSurface})
                        }
                     )
                  }
               )
            ),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.GRAVEL_BEACH}), gravelBeachSurface),
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.ORIGIN_VALLEY, BOPBiomes.WINTRY_ORIGIN_VALLEY}),
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yStartCheck(VerticalAnchor.absolute(66), 0),
                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, true, 0, CaveSurface.FLOOR), DIRT)
                     ),
                     SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, true, 0, CaveSurface.FLOOR), originBeach)
                  }
               )
            ),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.ROCKY_SHRUBLAND}), SurfaceRules.ifTrue(surfaceNoiseAbove(1.4), STONE)),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.WASTELAND}), DRIED_SALT)
         }
      );
   }

   private static RuleSource makeBOPNetherRules(HolderGetter<Biome> biomes) {
      ConditionSource isAbove30 = SurfaceRules.yStartCheck(VerticalAnchor.absolute(30), 0);
      ConditionSource isBelow35 = SurfaceRules.not(SurfaceRules.yStartCheck(VerticalAnchor.absolute(35), 0));
      ConditionSource isSuitablePatchNoise = SurfaceRules.noiseCondition2d(Noises.PATCH, -0.012);
      ConditionSource isStateSelectorNoiseSuitable = SurfaceRules.noiseCondition2d(Noises.NETHER_STATE_SELECTOR, 0.2);
      RuleSource obsidianPatchRules = SurfaceRules.ifTrue(isSuitablePatchNoise, SurfaceRules.ifTrue(isAbove30, SurfaceRules.ifTrue(isBelow35, OBSIDIAN)));
      RuleSource tuffPatchRules = SurfaceRules.ifTrue(isSuitablePatchNoise, SurfaceRules.ifTrue(isAbove30, SurfaceRules.ifTrue(isBelow35, TUFF)));
      return SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.ERUPTING_INFERNO}),
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(SurfaceRules.UNDER_CEILING, NETHERRACK),
                     SurfaceRules.ifTrue(
                        SurfaceRules.UNDER_FLOOR,
                        SurfaceRules.sequence(new RuleSource[]{tuffPatchRules, SurfaceRules.ifTrue(isStateSelectorNoiseSuitable, NETHERRACK), ORPIMENT})
                     )
                  }
               )
            ),
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.VISCERAL_HEAP}),
               SurfaceRules.sequence(
                  new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.UNDER_CEILING, FLESH), SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, FLESH)}
               )
            ),
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.WITHERED_ABYSS}),
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(SurfaceRules.UNDER_CEILING, BLACKSTONE),
                     SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(new RuleSource[]{obsidianPatchRules, BLACKSTONE}))
                  }
               )
            )
         }
      );
   }

   public static RuleSource end(HolderGetter<Biome> biomes) {
      RuleSource whiteSandstoneLining = SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, WHITE_SANDSTONE), WHITE_SAND});
      return SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.END_WILDS}),
               SurfaceRules.sequence(new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(new RuleSource[]{ALGAL_END_STONE}))})
            ),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.END_CORRUPTION}), UNMAPPED_END_STONE),
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{BOPBiomes.END_REEF}),
               SurfaceRules.sequence(
                  new RuleSource[]{SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(new RuleSource[]{whiteSandstoneLining}))}
               )
            )
         }
      );
   }

   private static ConditionSource surfaceNoiseAbove(double p_194809_) {
      return SurfaceRules.noiseCondition2d(Noises.SURFACE, p_194809_ / 8.25, Double.MAX_VALUE);
   }
}
