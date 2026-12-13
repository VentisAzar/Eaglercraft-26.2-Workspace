package com.lion.nyctophobia.world.surfacerules;

import com.lion.nyctophobia.init.NBiomes;
import com.lion.nyctophobia.world.noise.NNoiseParameters;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.SurfaceRules.ConditionSource;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;

public class NSurfaceRules {
   private static final RuleSource MOSS_BLOCK = block(Blocks.MOSS_BLOCK);
   private static final RuleSource ROOTED_DIRT = block(Blocks.ROOTED_DIRT);
   private static final RuleSource COARSE_DIRT = block(Blocks.COARSE_DIRT);
   private static final RuleSource MUD = block(Blocks.MUD);
   private static final RuleSource GRAVEL = block(Blocks.GRAVEL);
   private static final RuleSource BASALT = block(Blocks.BASALT);
   private static final RuleSource BLACKSTONE = block(Blocks.BLACKSTONE);
   private static final RuleSource SOUL_SAND = block(Blocks.SOUL_SAND);
   private static final RuleSource SOUL_SOIL = block(Blocks.SOUL_SOIL);
   private static final RuleSource GRASS_BLOCK = block(Blocks.GRASS_BLOCK);
   private static final RuleSource WATER = block(Blocks.WATER);
   private static final RuleSource CALCITE = block(Blocks.CALCITE);
   private static final RuleSource TUFF = block(Blocks.TUFF);
   private static final RuleSource SAND = block(Blocks.SAND);
   private static final RuleSource SANDSTONE = block(Blocks.SANDSTONE);
   private static final RuleSource BONE_BLOCK = block(((BlockState)Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Axis.Y)).getBlock());
   private static final RuleSource NETHER_WART = block(Blocks.NETHER_WART_BLOCK);
   private static final RuleSource MOSSY_COBBLESTONE = block(Blocks.MOSSY_COBBLESTONE);
   private static final RuleSource GREEN_TERRACOTTA = block((Block)Blocks.DYED_TERRACOTTA.green());
   private static final RuleSource DIRT = block(Blocks.DIRT);
   private static final RuleSource AIR = block(Blocks.AIR);
   private static final RuleSource STONE = block(Blocks.STONE);
   private static final RuleSource DEEPSLATE = block(Blocks.DEEPSLATE);

   public static RuleSource makeRules(HolderGetter<Biome> biomes) {
      RuleSource noiseGrass = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, -0.2, 0.0), GRASS_BLOCK)
                     )
                  }
               )
            )
         }
      );
      RuleSource noiseGrass93 = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(93), 3),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, -0.2, 0.0), GRASS_BLOCK)
                     )
                  }
               )
            )
         }
      );
      RuleSource noiseCoarseDirt = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.2, 0.4), COARSE_DIRT)
                     )
                  }
               )
            )
         }
      );
      RuleSource noiseMossCobble = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0),
                        SurfaceRules.sequence(
                           new RuleSource[]{
                              SurfaceRules.sequence(
                                 new RuleSource[]{
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, -0.4, 0.2), MOSS_BLOCK),
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.PATCH, 0.5, 0.6), MOSSY_COBBLESTONE)
                                 }
                              ),
                              SurfaceRules.sequence(
                                 new RuleSource[]{
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, -0.4, 0.3), GRASS_BLOCK),
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, -0.5, 0.5), COARSE_DIRT),
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.NETHER_WART, -1.0, 1.0), ROOTED_DIRT),
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.CLAY_BANDS_OFFSET, -0.3, 0.4), MOSSY_COBBLESTONE),
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.PATCH, -0.3, 0.3), MOSSY_COBBLESTONE)
                                 }
                              ),
                              SurfaceRules.sequence(
                                 new RuleSource[]{
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.2, 0.5), GRASS_BLOCK),
                                    SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.PATCH, -0.8, 0.8), ROOTED_DIRT)
                                 }
                              )
                           }
                        )
                     ),
                     SurfaceRules.sequence(
                        new RuleSource[]{
                           SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(61), 0), DIRT),
                           SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(0), 0), STONE),
                           SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(-64), 0), DEEPSLATE)
                        }
                     )
                  }
               )
            )
         }
      );
      RuleSource noiseErosion = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(93), 0),
                        SurfaceRules.ifTrue(
                           SurfaceRules.noiseCondition2d(Noises.SURFACE, -0.1, 1.15),
                           SurfaceRules.sequence(
                              new RuleSource[]{
                                 SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, -0.1, 0.15), COARSE_DIRT),
                                 SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.15, 0.5), SOUL_SAND),
                                 SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.5, 0.75), SOUL_SOIL),
                                 SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.75, 0.9), SOUL_SAND),
                                 SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.9, 1.15), COARSE_DIRT)
                              }
                           )
                        )
                     )
                  }
               )
            )
         }
      );
      RuleSource noiseMoss = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(NNoiseParameters.HAUNTED_FOREST_NOISE, -0.2, 2.0), MOSS_BLOCK)
                     )
                  }
               )
            )
         }
      );
      RuleSource noiseMoss93 = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(93), 2),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(NNoiseParameters.HAUNTED_FOREST_NOISE, -0.2, 2.0), MOSS_BLOCK)
                     )
                  }
               )
            )
         }
      );
      ConditionSource above62 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0);
      ConditionSource above63_0 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(63), 0);
      RuleSource waterErosionRule = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.ON_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.HAUNTED_LAKES_KEY}),
                        SurfaceRules.ifTrue(
                           above62,
                           SurfaceRules.ifTrue(SurfaceRules.not(above63_0), SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, 1.0), WATER))
                        )
                     )
                  }
               )
            )
         }
      );
      ConditionSource above68_0 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(68), 0);
      RuleSource erodedHauntedForestRule = SurfaceRules.ifTrue(
         SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.ERODED_HAUNTED_FOREST_KEY}),
         SurfaceRules.sequence(new RuleSource[]{noiseGrass93, noiseErosion, noiseMoss93})
      );
      RuleSource deepDarkForestRule = SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.DEEP_DARK_FOREST}), noiseMossCobble);
      RuleSource hauntedForestRule = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.HAUNTED_FOREST_KEY, NBiomes.HAUNTED_LAKES_KEY}),
               SurfaceRules.sequence(new RuleSource[]{noiseGrass, noiseCoarseDirt, noiseMoss})
            ),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.HAUNTED_LAKES_KEY}), waterErosionRule)
         }
      );
      RuleSource ancientReefRule = SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(
               SurfaceRules.UNDER_FLOOR,
               SurfaceRules.sequence(
                  new RuleSource[]{
                     SurfaceRules.ifTrue(
                        SurfaceRules.yBlockCheck(VerticalAnchor.absolute(53), 2),
                        SurfaceRules.sequence(
                           new RuleSource[]{
                              SurfaceRules.ifTrue(
                                 above63_0,
                                 SurfaceRules.ifTrue(
                                    SurfaceRules.not(above68_0), SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, -1.0, -0.55), WATER)
                                 )
                              ),
                              SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, -0.1, 0.2), CALCITE),
                              SurfaceRules.ifTrue(SurfaceRules.steep(), TUFF),
                              SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.2, 0.5), SANDSTONE),
                              SAND
                           }
                        )
                     )
                  }
               )
            )
         }
      );
      ConditionSource above60 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(60), 0);
      ConditionSource dryAbove = SurfaceRules.waterBlockCheck(-1, 0);
      RuleSource marshlandsRule = SurfaceRules.ifTrue(
         SurfaceRules.ON_FLOOR,
         SurfaceRules.sequence(
            new RuleSource[]{
               SurfaceRules.ifTrue(
                  dryAbove,
                  SurfaceRules.ifTrue(
                     above60,
                     SurfaceRules.ifTrue(
                        SurfaceRules.not(above63_0),
                        SurfaceRules.sequence(
                           new RuleSource[]{
                              SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, -0.45), WATER),
                              SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, -0.7, -0.45), MUD)
                           }
                        )
                     )
                  )
               ),
               SurfaceRules.ifTrue(SurfaceRules.not(dryAbove), MUD),
               SurfaceRules.ifTrue(
                  SurfaceRules.yBlockCheck(VerticalAnchor.absolute(61), 0),
                  SurfaceRules.sequence(
                     new RuleSource[]{
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, -0.6, -0.2), MUD),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.3, 0.7), MOSS_BLOCK),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.PATCH, 0.4, 0.8), COARSE_DIRT),
                        GRASS_BLOCK
                     }
                  )
               ),
               SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(0), 0), DIRT)
            }
         )
      );
      RuleSource burntForestRule = SurfaceRules.ifTrue(
         SurfaceRules.ON_FLOOR,
         SurfaceRules.sequence(
            new RuleSource[]{
               SurfaceRules.ifTrue(
                  above62,
                  SurfaceRules.sequence(
                     new RuleSource[]{
                        SurfaceRules.ifTrue(SurfaceRules.steep(), BASALT),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.1, 0.6), BLACKSTONE),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SURFACE, 0.6, 1.0), SOUL_SOIL),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.PATCH, 0.2, 0.6), BASALT),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.PATCH, -0.6, -0.2), GRAVEL),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(Noises.SWAMP, -0.8, -0.3), SOUL_SAND),
                        COARSE_DIRT
                     }
                  )
               ),
               SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(0), 0), DIRT)
            }
         )
      );
      return SurfaceRules.sequence(
         new RuleSource[]{
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.BURNT_FOREST_KEY}), burntForestRule),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.MARSHLANDS_KEY}), marshlandsRule),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.ERODED_HAUNTED_FOREST_KEY}), erodedHauntedForestRule),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.HAUNTED_LAKES_KEY}), hauntedForestRule),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.HAUNTED_FOREST_KEY}), hauntedForestRule),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.ANCIENT_DEAD_CORAL_REEF_KEY}), ancientReefRule),
            SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, new ResourceKey[]{NBiomes.DEEP_DARK_FOREST}), deepDarkForestRule)
         }
      );
   }

   private static RuleSource block(Block block) {
      return SurfaceRules.state(block.defaultBlockState());
   }
}
