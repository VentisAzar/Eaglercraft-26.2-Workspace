package biomesoplenty.init;

import biomesoplenty.api.block.BOPBlockSetTypes;
import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.api.block.BOPWoodTypes;
import biomesoplenty.api.sound.BOPSounds;
import biomesoplenty.block.AlgalEndStoneBlock;
import biomesoplenty.block.AnomalyBlock;
import biomesoplenty.block.BarnaclesBlock;
import biomesoplenty.block.BlackstoneDecorationBlock;
import biomesoplenty.block.BloodBlock;
import biomesoplenty.block.BrambleBlock;
import biomesoplenty.block.BrambleLeavesBlock;
import biomesoplenty.block.CloverBlock;
import biomesoplenty.block.DeadBranchBlock;
import biomesoplenty.block.DoublePlantBlockBOP;
import biomesoplenty.block.DoubleWaterPlantBlock;
import biomesoplenty.block.DoubleWatersidePlantBlock;
import biomesoplenty.block.DriedSaltBlock;
import biomesoplenty.block.EyebulbBlock;
import biomesoplenty.block.FleshBlock;
import biomesoplenty.block.FleshTendonsBlock;
import biomesoplenty.block.FleshTendonsBottomBlock;
import biomesoplenty.block.FlowerBedBlockBOP;
import biomesoplenty.block.FlowerBlockBOP;
import biomesoplenty.block.FlowerBudBlock;
import biomesoplenty.block.FlowerPetalBlock;
import biomesoplenty.block.FoliageBlockBOP;
import biomesoplenty.block.GlowingMossBlock;
import biomesoplenty.block.GlowwormSilkBlock;
import biomesoplenty.block.GlowwormSilkBottomBlock;
import biomesoplenty.block.HairBlock;
import biomesoplenty.block.HangingCobwebBlock;
import biomesoplenty.block.HangingCobwebBottomBlock;
import biomesoplenty.block.HighGrassBlock;
import biomesoplenty.block.HighGrassPlantBlock;
import biomesoplenty.block.HugeCloverPetalBlock;
import biomesoplenty.block.HugeLilyPadBlock;
import biomesoplenty.block.LumaloopBlock;
import biomesoplenty.block.LumaloopPlantBlock;
import biomesoplenty.block.MushroomBlockBOP;
import biomesoplenty.block.NullBlock;
import biomesoplenty.block.NullLeavesBlock;
import biomesoplenty.block.NullPlantBlock;
import biomesoplenty.block.OriginGrassBlock;
import biomesoplenty.block.OrpimentBudBlock;
import biomesoplenty.block.OrpimentClusterBlock;
import biomesoplenty.block.OrpimentFumaroleBlock;
import biomesoplenty.block.OvergrownSandBlock;
import biomesoplenty.block.PotentSphaleriteBlock;
import biomesoplenty.block.PurpleWildflowerBlock;
import biomesoplenty.block.PusBubbleBlock;
import biomesoplenty.block.SandBlockBOP;
import biomesoplenty.block.SaplingBlockBOP;
import biomesoplenty.block.SeaOatsBlock;
import biomesoplenty.block.SpanishMossBlock;
import biomesoplenty.block.SpanishMossBottomBlock;
import biomesoplenty.block.SphaleriteBlock;
import biomesoplenty.block.SpiderEggBlock;
import biomesoplenty.block.StringyCobwebBlock;
import biomesoplenty.block.TallFlowerBlockBOP;
import biomesoplenty.block.TinyCactusBlock;
import biomesoplenty.block.WaterlilyBlockBOP;
import biomesoplenty.block.WebbingBlock;
import biomesoplenty.block.WispjellyBlock;
import biomesoplenty.block.trees.BOPTreeGrowers;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {
   public static void setup(BiConsumer<Identifier, Block> func) {
      registerBlocks(func);
   }

   private static void registerBlocks(BiConsumer<Identifier, Block> func) {
      BOPBlocks.BLOOD = register(
         func,
         "blood",
         p -> new BloodBlock(BOPFluids.FLOWING_BLOOD, p),
         Properties.of()
            .replaceable()
            .pushReaction(PushReaction.DESTROY)
            .liquid()
            .noCollision()
            .randomTicks()
            .noLootTable()
            .mapColor(MapColor.CRIMSON_NYLIUM)
            .sound(SoundType.EMPTY)
            .strength(100.0F)
      );
      BOPBlocks.LIQUID_NULL = register(
         func,
         "liquid_null",
         p -> new BloodBlock(BOPFluids.FLOWING_LIQUID_NULL, p),
         Properties.of()
            .replaceable()
            .pushReaction(PushReaction.DESTROY)
            .liquid()
            .noCollision()
            .randomTicks()
            .noLootTable()
            .sound(SoundType.EMPTY)
            .strength(100.0F)
      );
      BOPBlocks.WHITE_SAND = register(
         func,
         "white_sand",
         p -> new SandBlockBOP(new ColorRGBA(15987172), p),
         Properties.of().instrument(NoteBlockInstrument.SNARE).mapColor(MapColor.QUARTZ).strength(0.5F).sound(SoundType.SAND)
      );
      BOPBlocks.WHITE_SANDSTONE = register(
         func,
         "white_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.WHITE_SANDSTONE_STAIRS = register(
         func,
         "white_sandstone_stairs",
         p -> new StairBlock(BOPBlocks.WHITE_SANDSTONE.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.WHITE_SANDSTONE)
      );
      BOPBlocks.WHITE_SANDSTONE_SLAB = register(func, "white_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.WHITE_SANDSTONE));
      BOPBlocks.WHITE_SANDSTONE_WALL = register(func, "white_sandstone_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.WHITE_SANDSTONE).forceSolidOn());
      BOPBlocks.SMOOTH_WHITE_SANDSTONE = register(
         func,
         "smooth_white_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
      );
      BOPBlocks.SMOOTH_WHITE_SANDSTONE_STAIRS = register(
         func,
         "smooth_white_sandstone_stairs",
         p -> new StairBlock(BOPBlocks.WHITE_SANDSTONE.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.SMOOTH_WHITE_SANDSTONE)
      );
      BOPBlocks.SMOOTH_WHITE_SANDSTONE_SLAB = register(
         func, "smooth_white_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.SMOOTH_WHITE_SANDSTONE)
      );
      BOPBlocks.CUT_WHITE_SANDSTONE = register(
         func,
         "cut_white_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.CUT_WHITE_SANDSTONE_SLAB = register(func, "cut_white_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.CUT_WHITE_SANDSTONE));
      BOPBlocks.CHISELED_WHITE_SANDSTONE = register(
         func,
         "chiseled_white_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.QUARTZ).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.ORANGE_SAND = register(
         func,
         "orange_sand",
         p -> new SandBlockBOP(new ColorRGBA(13408865), p),
         Properties.of().instrument(NoteBlockInstrument.SNARE).mapColor(MapColor.COLOR_ORANGE).strength(0.5F).sound(SoundType.SAND)
      );
      BOPBlocks.ORANGE_SANDSTONE = register(
         func,
         "orange_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.ORANGE_SANDSTONE_STAIRS = register(
         func,
         "orange_sandstone_stairs",
         p -> new StairBlock(BOPBlocks.ORANGE_SANDSTONE.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.ORANGE_SANDSTONE)
      );
      BOPBlocks.ORANGE_SANDSTONE_SLAB = register(func, "orange_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.ORANGE_SANDSTONE));
      BOPBlocks.ORANGE_SANDSTONE_WALL = register(
         func, "orange_sandstone_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.ORANGE_SANDSTONE).forceSolidOn()
      );
      BOPBlocks.SMOOTH_ORANGE_SANDSTONE = register(
         func,
         "smooth_orange_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
      );
      BOPBlocks.SMOOTH_ORANGE_SANDSTONE_STAIRS = register(
         func,
         "smooth_orange_sandstone_stairs",
         p -> new StairBlock(BOPBlocks.ORANGE_SANDSTONE.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.SMOOTH_ORANGE_SANDSTONE)
      );
      BOPBlocks.SMOOTH_ORANGE_SANDSTONE_SLAB = register(
         func, "smooth_orange_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.SMOOTH_ORANGE_SANDSTONE)
      );
      BOPBlocks.CUT_ORANGE_SANDSTONE = register(
         func,
         "cut_orange_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.CUT_ORANGE_SANDSTONE_SLAB = register(func, "cut_orange_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.CUT_ORANGE_SANDSTONE));
      BOPBlocks.CHISELED_ORANGE_SANDSTONE = register(
         func,
         "chiseled_orange_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.MOSSY_BLACK_SAND = register(
         func,
         "mossy_black_sand",
         p -> new OvergrownSandBlock(new ColorRGBA(2960431), p),
         Properties.of().instrument(NoteBlockInstrument.SNARE).mapColor(MapColor.COLOR_GREEN).strength(0.5F).randomTicks().sound(SoundType.MOSS)
      );
      BOPBlocks.BLACK_SAND = register(
         func,
         "black_sand",
         p -> new SandBlockBOP(new ColorRGBA(2960431), p),
         Properties.of().instrument(NoteBlockInstrument.SNARE).mapColor(MapColor.COLOR_BLACK).strength(0.5F).sound(SoundType.SAND)
      );
      BOPBlocks.BLACK_SANDSTONE = register(
         func,
         "black_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.BLACK_SANDSTONE_STAIRS = register(
         func,
         "black_sandstone_stairs",
         p -> new StairBlock(BOPBlocks.BLACK_SANDSTONE.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.BLACK_SANDSTONE)
      );
      BOPBlocks.BLACK_SANDSTONE_SLAB = register(func, "black_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.BLACK_SANDSTONE));
      BOPBlocks.BLACK_SANDSTONE_WALL = register(func, "black_sandstone_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.BLACK_SANDSTONE).forceSolidOn());
      BOPBlocks.SMOOTH_BLACK_SANDSTONE = register(
         func,
         "smooth_black_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
      );
      BOPBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS = register(
         func,
         "smooth_black_sandstone_stairs",
         p -> new StairBlock(BOPBlocks.BLACK_SANDSTONE.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.SMOOTH_BLACK_SANDSTONE)
      );
      BOPBlocks.SMOOTH_BLACK_SANDSTONE_SLAB = register(
         func, "smooth_black_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.SMOOTH_BLACK_SANDSTONE)
      );
      BOPBlocks.CUT_BLACK_SANDSTONE = register(
         func,
         "cut_black_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.CUT_BLACK_SANDSTONE_SLAB = register(func, "cut_black_sandstone_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.CUT_BLACK_SANDSTONE));
      BOPBlocks.CHISELED_BLACK_SANDSTONE = register(
         func,
         "chiseled_black_sandstone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(0.8F)
      );
      BOPBlocks.DRIED_SALT = register(
         func,
         "dried_salt",
         DriedSaltBlock::new,
         Properties.of()
            .mapColor(MapColor.WOOD)
            .strength(1.0F)
            .sound(
               new SoundType(
                  1.0F, 0.5F, SoundEvents.GRAVEL_BREAK, SoundEvents.GRAVEL_STEP, SoundEvents.GRAVEL_PLACE, SoundEvents.GRAVEL_HIT, SoundEvents.GRAVEL_FALL
               )
            )
      );
      BOPBlocks.SPHALERITE = register(
         func,
         "sphalerite",
         SphaleriteBlock::new,
         Properties.of()
            .mapColor(MapColor.GLOW_LICHEN)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.CALCITE)
            .requiresCorrectToolForDrops()
            .strength(0.75F)
      );
      BOPBlocks.SPHALERITE_SLAB = register(func, "sphalerite_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.SPHALERITE));
      BOPBlocks.SPHALERITE_STAIRS = register(
         func, "sphalerite_stairs", p -> new StairBlock(BOPBlocks.SPHALERITE.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.SPHALERITE)
      );
      BOPBlocks.SPHALERITE_WALL = register(func, "sphalerite_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.SPHALERITE).forceSolidOn());
      BOPBlocks.POLISHED_SPHALERITE = register(
         func,
         "polished_sphalerite",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.GLOW_LICHEN).requiresCorrectToolForDrops().strength(1.0F, 3.0F)
      );
      BOPBlocks.POLISHED_SPHALERITE_SLAB = register(func, "polished_sphalerite_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.POLISHED_SPHALERITE));
      BOPBlocks.POLISHED_SPHALERITE_STAIRS = register(
         func,
         "polished_sphalerite_stairs",
         p -> new StairBlock(BOPBlocks.POLISHED_SPHALERITE.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.POLISHED_SPHALERITE)
      );
      BOPBlocks.POLISHED_SPHALERITE_WALL = register(
         func, "polished_sphalerite_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.POLISHED_SPHALERITE).forceSolidOn()
      );
      BOPBlocks.SPHALERITE_BRICKS = register(
         func,
         "sphalerite_bricks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.GLOW_LICHEN).requiresCorrectToolForDrops().strength(1.0F, 3.0F)
      );
      BOPBlocks.SPHALERITE_BRICK_SLAB = register(func, "sphalerite_brick_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.SPHALERITE_BRICKS));
      BOPBlocks.SPHALERITE_BRICK_STAIRS = register(
         func,
         "sphalerite_brick_stairs",
         p -> new StairBlock(BOPBlocks.SPHALERITE_BRICKS.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.SPHALERITE_BRICKS)
      );
      BOPBlocks.SPHALERITE_BRICK_WALL = register(
         func, "sphalerite_brick_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.SPHALERITE_BRICKS).forceSolidOn()
      );
      BOPBlocks.CHISELED_SPHALERITE = register(
         func,
         "chiseled_sphalerite",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.GLOW_LICHEN).requiresCorrectToolForDrops().strength(1.0F, 3.0F)
      );
      BOPBlocks.POTENT_SPHALERITE = register(
         func,
         "potent_sphalerite",
         PotentSphaleriteBlock::new,
         Properties.of()
            .mapColor(MapColor.GLOW_LICHEN)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .sound(SoundType.CALCITE)
            .requiresCorrectToolForDrops()
            .strength(0.75F)
      );
      BOPBlocks.ORPIMENT = register(
         func,
         "orpiment",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.TERRACOTTA_YELLOW).requiresCorrectToolForDrops().strength(0.5F)
      );
      BOPBlocks.ORPIMENT_SLAB = register(func, "orpiment_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.ORPIMENT));
      BOPBlocks.ORPIMENT_STAIRS = register(
         func, "orpiment_stairs", p -> new StairBlock(BOPBlocks.ORPIMENT.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.ORPIMENT)
      );
      BOPBlocks.ORPIMENT_WALL = register(func, "orpiment_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.ORPIMENT).forceSolidOn());
      BOPBlocks.POLISHED_ORPIMENT = register(
         func,
         "polished_orpiment",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.TERRACOTTA_YELLOW).requiresCorrectToolForDrops().strength(1.0F, 3.0F)
      );
      BOPBlocks.POLISHED_ORPIMENT_SLAB = register(func, "polished_orpiment_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.POLISHED_ORPIMENT));
      BOPBlocks.POLISHED_ORPIMENT_STAIRS = register(
         func,
         "polished_orpiment_stairs",
         p -> new StairBlock(BOPBlocks.POLISHED_ORPIMENT.defaultBlockState(), p),
         Properties.ofFullCopy(BOPBlocks.POLISHED_SPHALERITE)
      );
      BOPBlocks.POLISHED_ORPIMENT_WALL = register(
         func, "polished_orpiment_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.POLISHED_ORPIMENT).forceSolidOn()
      );
      BOPBlocks.ORPIMENT_BRICKS = register(
         func,
         "orpiment_bricks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.TERRACOTTA_YELLOW).requiresCorrectToolForDrops().strength(1.0F, 3.0F)
      );
      BOPBlocks.ORPIMENT_BRICK_SLAB = register(func, "orpiment_brick_slab", SlabBlock::new, Properties.ofFullCopy(BOPBlocks.ORPIMENT_BRICKS));
      BOPBlocks.ORPIMENT_BRICK_STAIRS = register(
         func, "orpiment_brick_stairs", p -> new StairBlock(BOPBlocks.ORPIMENT_BRICKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.ORPIMENT_BRICKS)
      );
      BOPBlocks.ORPIMENT_BRICK_WALL = register(func, "orpiment_brick_wall", WallBlock::new, Properties.ofFullCopy(BOPBlocks.ORPIMENT_BRICKS).forceSolidOn());
      BOPBlocks.CHISELED_ORPIMENT = register(
         func,
         "chiseled_orpiment",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.TERRACOTTA_YELLOW).requiresCorrectToolForDrops().strength(1.0F, 3.0F)
      );
      BOPBlocks.ORPIMENT_FUMAROLE = register(func, "orpiment_fumarole", OrpimentFumaroleBlock::new, Properties.ofFullCopy(BOPBlocks.ORPIMENT));
      BOPBlocks.ORPIMENT_CLUSTER = register(
         func,
         "orpiment_cluster",
         OrpimentClusterBlock::new,
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .sound(SoundType.STONE)
            .offsetType(OffsetType.NONE)
      );
      BOPBlocks.ORPIMENT_BUD = register(
         func,
         "orpiment_bud",
         OrpimentBudBlock::new,
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .strength(0.2F)
            .sound(SoundType.STONE)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.FLESH = register(
         func,
         "flesh",
         FleshBlock::new,
         Properties.of()
            .randomTicks()
            .mapColor(MapColor.TERRACOTTA_RED)
            .strength(0.4F)
            .sound(
               new SoundType(
                  1.0F,
                  0.5F,
                  SoundEvents.CORAL_BLOCK_BREAK,
                  SoundEvents.CORAL_BLOCK_STEP,
                  SoundEvents.CORAL_BLOCK_PLACE,
                  SoundEvents.CORAL_BLOCK_HIT,
                  SoundEvents.CORAL_BLOCK_FALL
               )
            )
      );
      BOPBlocks.POROUS_FLESH = register(
         func,
         "porous_flesh",
         FleshBlock::new,
         Properties.of()
            .randomTicks()
            .mapColor(MapColor.TERRACOTTA_RED)
            .strength(0.4F)
            .sound(
               new SoundType(
                  1.0F,
                  0.5F,
                  SoundEvents.CORAL_BLOCK_BREAK,
                  SoundEvents.CORAL_BLOCK_STEP,
                  SoundEvents.CORAL_BLOCK_PLACE,
                  SoundEvents.CORAL_BLOCK_HIT,
                  SoundEvents.CORAL_BLOCK_FALL
               )
            )
      );
      BOPBlocks.FLESH_TENDONS = register(
         func,
         "flesh_tendons",
         FleshTendonsBottomBlock::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_RED)
            .noCollision()
            .strength(0.2F)
            .sound(
               new SoundType(
                  1.0F,
                  0.5F,
                  SoundEvents.CORAL_BLOCK_BREAK,
                  SoundEvents.CORAL_BLOCK_STEP,
                  SoundEvents.CORAL_BLOCK_PLACE,
                  SoundEvents.CORAL_BLOCK_HIT,
                  SoundEvents.CORAL_BLOCK_FALL
               )
            )
      );
      BOPBlocks.FLESH_TENDONS_STRAND = register(
         func,
         "flesh_tendons_strand",
         FleshTendonsBlock::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_RED)
            .noCollision()
            .strength(0.2F)
            .sound(
               new SoundType(
                  1.0F,
                  0.5F,
                  SoundEvents.CORAL_BLOCK_BREAK,
                  SoundEvents.CORAL_BLOCK_STEP,
                  SoundEvents.CORAL_BLOCK_PLACE,
                  SoundEvents.CORAL_BLOCK_HIT,
                  SoundEvents.CORAL_BLOCK_FALL
               )
            )
      );
      BOPBlocks.EYEBULB = register(
         func,
         "eyebulb",
         EyebulbBlock::new,
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_RED)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .strength(0.2F)
            .sound(
               new SoundType(
                  1.0F,
                  0.5F,
                  SoundEvents.CORAL_BLOCK_BREAK,
                  SoundEvents.CORAL_BLOCK_STEP,
                  SoundEvents.CORAL_BLOCK_PLACE,
                  SoundEvents.CORAL_BLOCK_HIT,
                  SoundEvents.CORAL_BLOCK_FALL
               )
            )
            .offsetType(OffsetType.NONE)
      );
      BOPBlocks.HAIR = register(
         func,
         "hair",
         HairBlock::new,
         Properties.of()
            .mapColor(MapColor.RAW_IRON)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.WOOL)
            .offsetType(OffsetType.XYZ)
      );
      BOPBlocks.PUS_BUBBLE = register(
         func,
         "pus_bubble",
         PusBubbleBlock::new,
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_PINK)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(
               new SoundType(
                  1.0F,
                  1.0F,
                  BOPSounds.PUS_BUBBLE_POP,
                  BOPSounds.PUS_BUBBLE_POP,
                  SoundEvents.CORAL_BLOCK_PLACE,
                  BOPSounds.PUS_BUBBLE_POP,
                  BOPSounds.PUS_BUBBLE_POP
               )
            )
      );
      BOPBlocks.BLACKSTONE_SPINES = register(
         func,
         "blackstone_spines",
         BlackstoneDecorationBlock::new,
         Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .strength(0.2F)
            .sound(SoundType.STONE)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.BLACKSTONE_BULB = register(
         func,
         "blackstone_bulb",
         BlackstoneDecorationBlock::new,
         Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .strength(0.2F)
            .sound(SoundType.STONE)
            .offsetType(OffsetType.XZ)
            .lightLevel(state -> 2)
            .emissiveRendering(state -> true)
      );
      BOPBlocks.ROSE_QUARTZ_BLOCK = register(
         func,
         "rose_quartz_block",
         AmethystBlock::new,
         Properties.of().mapColor(MapColor.CRIMSON_STEM).strength(1.5F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops().lightLevel(state -> 10)
      );
      BOPBlocks.ROSE_QUARTZ_CLUSTER = register(
         func,
         "rose_quartz_cluster",
         p -> new AmethystClusterBlock(7.0F, 3.0F, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .forceSolidOn()
            .mapColor(MapColor.CRIMSON_STEM)
            .noOcclusion()
            .randomTicks()
            .sound(SoundType.AMETHYST_CLUSTER)
            .strength(1.5F)
            .lightLevel(state -> 8)
      );
      BOPBlocks.LARGE_ROSE_QUARTZ_BUD = register(
         func,
         "large_rose_quartz_bud",
         p -> new AmethystClusterBlock(5.0F, 3.0F, p),
         Properties.ofFullCopy(BOPBlocks.ROSE_QUARTZ_CLUSTER)
            .pushReaction(PushReaction.DESTROY)
            .forceSolidOn()
            .sound(SoundType.MEDIUM_AMETHYST_BUD)
            .lightLevel(state -> 7)
      );
      BOPBlocks.MEDIUM_ROSE_QUARTZ_BUD = register(
         func,
         "medium_rose_quartz_bud",
         p -> new AmethystClusterBlock(4.0F, 3.0F, p),
         Properties.ofFullCopy(BOPBlocks.ROSE_QUARTZ_CLUSTER)
            .pushReaction(PushReaction.DESTROY)
            .forceSolidOn()
            .sound(SoundType.LARGE_AMETHYST_BUD)
            .lightLevel(state -> 6)
      );
      BOPBlocks.SMALL_ROSE_QUARTZ_BUD = register(
         func,
         "small_rose_quartz_bud",
         p -> new AmethystClusterBlock(3.0F, 4.0F, p),
         Properties.ofFullCopy(BOPBlocks.ROSE_QUARTZ_CLUSTER)
            .pushReaction(PushReaction.DESTROY)
            .forceSolidOn()
            .sound(SoundType.SMALL_AMETHYST_BUD)
            .lightLevel(state -> 5)
      );
      BOPBlocks.BARNACLES = register(
         func,
         "barnacles",
         BarnaclesBlock::new,
         Properties.of().mapColor(MapColor.CLAY).pushReaction(PushReaction.DESTROY).replaceable().noCollision().sound(SoundType.CORAL_BLOCK)
      );
      BOPBlocks.WISPJELLY = register(
         func,
         "wispjelly",
         WispjellyBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .mapColor(MapColor.GLOW_LICHEN)
            .noOcclusion()
            .noCollision()
            .sound(SoundType.CORAL_BLOCK)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .strength(0.2F)
            .lightLevel(state -> 1)
            .emissiveRendering(state -> true)
      );
      BOPBlocks.ALGAL_END_STONE = register(
         func,
         "algal_end_stone",
         AlgalEndStoneBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASEDRUM)
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .randomTicks()
            .requiresCorrectToolForDrops()
            .strength(3.0F, 9.0F)
      );
      BOPBlocks.UNMAPPED_END_STONE = register(
         func,
         "unmapped_end_stone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.SAND).requiresCorrectToolForDrops().strength(3.0F, 9.0F)
      );
      BOPBlocks.NULL_END_STONE = register(
         func,
         "null_end_stone",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.SAND).requiresCorrectToolForDrops().strength(1.5F, 4.5F)
      );
      BOPBlocks.NULL_BLOCK = register(func, "null_block", NullBlock::new, Properties.of());
      BOPBlocks.NULL_LEAVES = register(
         func,
         "null_leaves",
         NullLeavesBlock::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.NULL_PLANT = register(
         func,
         "null_plant",
         NullPlantBlock::new,
         Properties.of().pushReaction(PushReaction.DESTROY).replaceable().noCollision().instabreak().offsetType(OffsetType.XZ)
      );
      BOPBlocks.ANOMALY = register(func, "anomaly", AnomalyBlock::new, Properties.of().lightLevel(state -> 5));
      BOPBlocks.TOADSTOOL = register(
         func,
         "toadstool",
         MushroomBlockBOP::new,
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.COLOR_ORANGE).noCollision().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.TOADSTOOL_BLOCK = register(
         func,
         "toadstool_block",
         HugeMushroomBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_ORANGE).strength(0.2F).sound(SoundType.WOOD)
      );
      BOPBlocks.GLOWSHROOM = register(
         func,
         "glowshroom",
         MushroomBlockBOP::new,
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.DIAMOND).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> 3)
      );
      BOPBlocks.GLOWSHROOM_BLOCK = register(
         func,
         "glowshroom_block",
         HugeMushroomBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.DIAMOND)
            .strength(0.2F)
            .sound(SoundType.WOOD)
            .lightLevel(state -> 10)
            .emissiveRendering(state -> true)
      );
      BOPBlocks.GLOWING_MOSS_BLOCK = register(
         func,
         "glowing_moss_block",
         GlowingMossBlock::new,
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.DIAMOND).strength(0.1F).sound(SoundType.MOSS).lightLevel(state -> 3)
      );
      BOPBlocks.GLOWING_MOSS_CARPET = register(
         func,
         "glowing_moss_carpet",
         CarpetBlock::new,
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.DIAMOND).strength(0.1F).sound(SoundType.MOSS_CARPET).lightLevel(state -> 3)
      );
      BOPBlocks.GLOWWORM_SILK = register(
         func,
         "glowworm_silk",
         GlowwormSilkBottomBlock::new,
         Properties.of()
            .mapColor(MapColor.DIAMOND)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.WOOL)
            .lightLevel(state -> 2)
            .emissiveRendering(state -> true)
      );
      BOPBlocks.GLOWWORM_SILK_STRAND = register(
         func,
         "glowworm_silk_strand",
         GlowwormSilkBlock::new,
         Properties.of()
            .mapColor(MapColor.DIAMOND)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.WOOL)
            .lightLevel(state -> 2)
            .emissiveRendering(state -> true)
      );
      BOPBlocks.SPIDER_EGG = register(
         func,
         "spider_egg",
         SpiderEggBlock::new,
         Properties.of().strength(0.1F).mapColor(MapColor.WOOL).pushReaction(PushReaction.DESTROY).sound(SoundType.COBWEB).lightLevel(state -> 5)
      );
      BOPBlocks.HANGING_COBWEB = register(
         func,
         "hanging_cobweb",
         HangingCobwebBottomBlock::new,
         Properties.of()
            .mapColor(MapColor.WOOL)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.COBWEB)
      );
      BOPBlocks.HANGING_COBWEB_STRAND = register(
         func,
         "hanging_cobweb_strand",
         HangingCobwebBlock::new,
         Properties.of()
            .mapColor(MapColor.WOOL)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.COBWEB)
      );
      BOPBlocks.STRINGY_COBWEB = register(
         func,
         "stringy_cobweb",
         StringyCobwebBlock::new,
         Properties.of()
            .mapColor(MapColor.WOOL)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.COBWEB)
      );
      BOPBlocks.WEBBING = register(
         func,
         "webbing",
         WebbingBlock::new,
         Properties.of()
            .mapColor(MapColor.WOOL)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.COBWEB)
      );
      BOPBlocks.WHITE_FLOWER_PETAL_BLOCK = register(
         func,
         "white_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.WHITE_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.SNOW).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.LIGHT_GRAY_FLOWER_PETAL_BLOCK = register(
         func,
         "light_gray_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.LIGHT_GRAY_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.GRAY_FLOWER_PETAL_BLOCK = register(
         func,
         "gray_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.GRAY_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_GRAY).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.BLACK_FLOWER_PETAL_BLOCK = register(
         func,
         "black_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.BLACK_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLACK).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.BROWN_FLOWER_PETAL_BLOCK = register(
         func,
         "brown_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.BROWN_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BROWN).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.RED_FLOWER_PETAL_BLOCK = register(
         func,
         "red_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.RED_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_RED).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.ORANGE_FLOWER_PETAL_BLOCK = register(
         func,
         "orange_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.ORANGE_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_ORANGE).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.YELLOW_FLOWER_PETAL_BLOCK = register(
         func,
         "yellow_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.YELLOW_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_YELLOW).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.LIME_FLOWER_PETAL_BLOCK = register(
         func,
         "lime_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.LIME_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.GREEN_FLOWER_PETAL_BLOCK = register(
         func,
         "green_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.GREEN_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_GREEN).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.CYAN_FLOWER_PETAL_BLOCK = register(
         func,
         "cyan_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.CYAN_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_CYAN).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.LIGHT_BLUE_FLOWER_PETAL_BLOCK = register(
         func,
         "light_blue_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.LIGHT_BLUE_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.BLUE_FLOWER_PETAL_BLOCK = register(
         func,
         "blue_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.BLUE_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_BLUE).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.PURPLE_FLOWER_PETAL_BLOCK = register(
         func,
         "purple_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.PURPLE_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_PURPLE).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.MAGENTA_FLOWER_PETAL_BLOCK = register(
         func,
         "magenta_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.MAGENTA_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_MAGENTA).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.PINK_FLOWER_PETAL_BLOCK = register(
         func,
         "pink_flower_petal_block",
         p -> new FlowerPetalBlock(0.02F, ModParticles.PINK_FLOWER_PETAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.COLOR_PINK).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.FLOWER_STEM = register(
         func,
         "flower_stem",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASEDRUM).mapColor(MapColor.GRASS).strength(0.2F).sound(SoundType.BIG_DRIPLEAF)
      );
      BOPBlocks.ORIGIN_GRASS_BLOCK = register(
         func,
         "origin_grass_block",
         OriginGrassBlock::new,
         Properties.of().randomTicks().mapColor(MapColor.GRASS).strength(0.6F).randomTicks().sound(SoundType.GRASS)
      );
      BOPBlocks.FLOWERING_OAK_SAPLING = register(
         func,
         "flowering_oak_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.FLOWERING_OAK, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.FLOWERING_OAK_LEAVES = register(
         func,
         "flowering_oak_leaves",
         p -> new TintedParticleLeavesBlock(0.01F, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.CYPRESS_SAPLING = register(
         func,
         "cypress_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.CYPRESS, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.CYPRESS_LEAVES = register(
         func,
         "cypress_leaves",
         p -> new UntintedParticleLeavesBlock(0.005F, ModParticles.CYPRESS_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.PLANT)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.SNOWBLOSSOM_SAPLING = register(
         func,
         "snowblossom_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.SNOWBLOSSOM, p),
         Properties.of().mapColor(MapColor.SNOW).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.CHERRY_SAPLING)
      );
      BOPBlocks.SNOWBLOSSOM_LEAVES = register(
         func,
         "snowblossom_leaves",
         p -> new UntintedParticleLeavesBlock(0.075F, ModParticles.SNOWBLOSSOM_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.SNOW)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.CHERRY_LEAVES)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.ORIGIN_OAK_SAPLING = register(
         func,
         "origin_oak_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.ORIGIN_OAK, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.ORIGIN_OAK_LEAVES = register(
         func,
         "origin_oak_leaves",
         p -> new TintedParticleLeavesBlock(0.0F, p),
         Properties.of()
            .mapColor(MapColor.EMERALD)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.ORIGIN_OAK_LOG = register(func, "origin_oak_log", RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.PODZOL, SoundType.WOOD));
      BOPBlocks.ORIGIN_OAK_WOOD = register(
         func,
         "origin_oak_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.PODZOL).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_ORIGIN_OAK_LOG = register(
         func, "stripped_origin_oak_log", RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.WOOD, SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_ORIGIN_OAK_WOOD = register(
         func,
         "stripped_origin_oak_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.ORIGIN_OAK_PLANKS = register(
         func,
         "origin_oak_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.ORIGIN_OAK_STAIRS = register(
         func, "origin_oak_stairs", p -> new StairBlock(BOPBlocks.ORIGIN_OAK_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.ORIGIN_OAK_PLANKS)
      );
      BOPBlocks.ORIGIN_OAK_SLAB = register(
         func,
         "origin_oak_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.ORIGIN_OAK_FENCE = register(
         func,
         "origin_oak_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.ORIGIN_OAK_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.ORIGIN_OAK_FENCE_GATE = register(
         func,
         "origin_oak_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.ORIGIN_OAK, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.ORIGIN_OAK_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.ORIGIN_OAK_DOOR = register(
         func,
         "origin_oak_door",
         p -> new DoorBlock(BOPBlockSetTypes.ORIGIN_OAK, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.ORIGIN_OAK_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.ORIGIN_OAK_TRAPDOOR = register(
         func,
         "origin_oak_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.ORIGIN_OAK, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.WOOD).strength(3.0F).noOcclusion()
      );
      BOPBlocks.ORIGIN_OAK_PRESSURE_PLATE = register(
         func,
         "origin_oak_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.ORIGIN_OAK, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.ORIGIN_OAK_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.ORIGIN_OAK_BUTTON = register(
         func,
         "origin_oak_button",
         p -> new ButtonBlock(BOPBlockSetTypes.ORIGIN_OAK, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.ORIGIN_OAK_SHELF = register(
         func,
         "origin_oak_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.ORIGIN_OAK_SIGN = register(
         func,
         "origin_oak_sign",
         p -> new StandingSignBlock(BOPWoodTypes.ORIGIN_OAK, p),
         Properties.of()
            .mapColor(BOPBlocks.ORIGIN_OAK_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.ORIGIN_OAK_WALL_SIGN = register(
         func,
         "origin_oak_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.ORIGIN_OAK, p),
         wallVariant(BOPBlocks.ORIGIN_OAK_SIGN, true)
            .mapColor(BOPBlocks.ORIGIN_OAK_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.ORIGIN_OAK_HANGING_SIGN = register(
         func,
         "origin_oak_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.ORIGIN_OAK, p),
         Properties.of()
            .mapColor(BOPBlocks.ORIGIN_OAK_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.ORIGIN_OAK_WALL_HANGING_SIGN = register(
         func,
         "origin_oak_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.ORIGIN_OAK, p),
         wallVariant(BOPBlocks.ORIGIN_OAK_HANGING_SIGN, true)
            .mapColor(BOPBlocks.ORIGIN_OAK_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.FIR_SAPLING = register(
         func,
         "fir_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.FIR, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.FIR_LEAVES = register(
         func,
         "fir_leaves",
         p -> new UntintedParticleLeavesBlock(0.001F, ModParticles.FIR_LEAVES, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.FIR_LOG = register(
         func, "fir_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_WHITE, MapColor.TERRACOTTA_LIGHT_GRAY, SoundType.WOOD)
      );
      BOPBlocks.FIR_WOOD = register(
         func,
         "fir_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_FIR_LOG = register(
         func, "stripped_fir_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_WHITE, MapColor.TERRACOTTA_WHITE, SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_FIR_WOOD = register(
         func,
         "stripped_fir_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.FIR_PLANKS = register(
         func,
         "fir_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.FIR_STAIRS = register(
         func, "fir_stairs", p -> new StairBlock(BOPBlocks.FIR_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.FIR_PLANKS)
      );
      BOPBlocks.FIR_SLAB = register(
         func,
         "fir_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.FIR_FENCE = register(
         func,
         "fir_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.FIR_FENCE_GATE = register(
         func,
         "fir_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.FIR, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.FIR_DOOR = register(
         func,
         "fir_door",
         p -> new DoorBlock(BOPBlockSetTypes.FIR, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.FIR_TRAPDOOR = register(
         func,
         "fir_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.FIR, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_WHITE).strength(3.0F).noOcclusion()
      );
      BOPBlocks.FIR_PRESSURE_PLATE = register(
         func,
         "fir_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.FIR, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.FIR_BUTTON = register(
         func, "fir_button", p -> new ButtonBlock(BOPBlockSetTypes.FIR, 30, p), Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.FIR_SHELF = register(
         func,
         "fir_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.FIR_SIGN = register(
         func,
         "fir_sign",
         p -> new StandingSignBlock(BOPWoodTypes.FIR, p),
         Properties.of()
            .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.FIR_WALL_SIGN = register(
         func,
         "fir_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.FIR, p),
         wallVariant(BOPBlocks.FIR_SIGN, true)
            .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.FIR_HANGING_SIGN = register(
         func,
         "fir_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.FIR, p),
         Properties.of()
            .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.FIR_WALL_HANGING_SIGN = register(
         func,
         "fir_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.FIR, p),
         wallVariant(BOPBlocks.FIR_HANGING_SIGN, true)
            .mapColor(BOPBlocks.FIR_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.PINE_SAPLING = register(
         func,
         "pine_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.PINE, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.PINE_LEAVES = register(
         func,
         "pine_leaves",
         p -> new TintedParticleLeavesBlock(0.0025F, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.PINE_LOG = register(func, "pine_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_LIGHT_GREEN, MapColor.DIRT, SoundType.WOOD));
      BOPBlocks.PINE_WOOD = register(
         func,
         "pine_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_PINE_LOG = register(
         func, "stripped_pine_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_LIGHT_GREEN, MapColor.TERRACOTTA_LIGHT_GREEN, SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_PINE_WOOD = register(
         func,
         "stripped_pine_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.PINE_PLANKS = register(
         func,
         "pine_planks",
         Block::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.PINE_STAIRS = register(
         func, "pine_stairs", p -> new StairBlock(BOPBlocks.PINE_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.PINE_PLANKS)
      );
      BOPBlocks.PINE_SLAB = register(
         func,
         "pine_slab",
         SlabBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.PINE_FENCE = register(
         func,
         "pine_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.PINE_FENCE_GATE = register(
         func,
         "pine_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.PINE, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.PINE_DOOR = register(
         func,
         "pine_door",
         p -> new DoorBlock(BOPBlockSetTypes.PINE, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.PINE_TRAPDOOR = register(
         func,
         "pine_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.PINE, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(3.0F).noOcclusion()
      );
      BOPBlocks.PINE_PRESSURE_PLATE = register(
         func,
         "pine_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.PINE, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.PINE_BUTTON = register(
         func,
         "pine_button",
         p -> new ButtonBlock(BOPBlockSetTypes.PINE, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.PINE_SHELF = register(
         func,
         "pine_shelf",
         ShelfBlock::new,
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.SHELF)
            .ignitedByLava()
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.PINE_SIGN = register(
         func,
         "pine_sign",
         p -> new StandingSignBlock(BOPWoodTypes.PINE, p),
         Properties.of()
            .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.PINE_WALL_SIGN = register(
         func,
         "pine_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.PINE, p),
         wallVariant(BOPBlocks.PINE_SIGN, true)
            .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.PINE_HANGING_SIGN = register(
         func,
         "pine_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.PINE, p),
         Properties.of()
            .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.PINE_WALL_HANGING_SIGN = register(
         func,
         "pine_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.PINE, p),
         wallVariant(BOPBlocks.PINE_HANGING_SIGN, true)
            .mapColor(BOPBlocks.PINE_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.RED_MAPLE_SAPLING = register(
         func,
         "red_maple_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.RED_MAPLE, p),
         Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .randomTicks()
            .instabreak()
            .sound(SoundType.CHERRY_SAPLING)
      );
      BOPBlocks.RED_MAPLE_LEAF_LITTER = register(
         func,
         "red_maple_leaf_litter",
         LeafLitterBlock::new,
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).mapColor(MapColor.COLOR_RED).replaceable().noCollision().sound(SoundType.LEAF_LITTER)
      );
      BOPBlocks.RED_MAPLE_LEAVES = register(
         func,
         "red_maple_leaves",
         p -> new UntintedParticleLeavesBlock(0.005F, ModParticles.RED_MAPLE_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.COLOR_RED)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.CHERRY_LEAVES)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.ORANGE_MAPLE_SAPLING = register(
         func,
         "orange_maple_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.ORANGE_MAPLE, p),
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .randomTicks()
            .instabreak()
            .sound(SoundType.CHERRY_SAPLING)
      );
      BOPBlocks.ORANGE_MAPLE_LEAF_LITTER = register(
         func,
         "orange_maple_leaf_litter",
         LeafLitterBlock::new,
         Properties.of()
            .noOcclusion()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .replaceable()
            .noCollision()
            .sound(SoundType.LEAF_LITTER)
      );
      BOPBlocks.ORANGE_MAPLE_LEAVES = register(
         func,
         "orange_maple_leaves",
         p -> new UntintedParticleLeavesBlock(0.01F, ModParticles.ORANGE_MAPLE_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.CHERRY_LEAVES)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.YELLOW_MAPLE_SAPLING = register(
         func,
         "yellow_maple_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.YELLOW_MAPLE, p),
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .randomTicks()
            .instabreak()
            .sound(SoundType.CHERRY_SAPLING)
      );
      BOPBlocks.YELLOW_MAPLE_LEAF_LITTER = register(
         func,
         "yellow_maple_leaf_litter",
         LeafLitterBlock::new,
         Properties.of()
            .noOcclusion()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .replaceable()
            .noCollision()
            .sound(SoundType.LEAF_LITTER)
      );
      BOPBlocks.YELLOW_MAPLE_LEAVES = register(
         func,
         "yellow_maple_leaves",
         p -> new UntintedParticleLeavesBlock(0.05F, ModParticles.YELLOW_MAPLE_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.CHERRY_LEAVES)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.MAPLE_LOG = register(func, "maple_log", RotatedPillarBlock::new, logProperties(MapColor.DIRT, MapColor.TERRACOTTA_BROWN, SoundType.CHERRY_WOOD));
      BOPBlocks.MAPLE_WOOD = register(
         func,
         "maple_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_BROWN).strength(2.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.STRIPPED_MAPLE_LOG = register(
         func, "stripped_maple_log", RotatedPillarBlock::new, logProperties(MapColor.DIRT, MapColor.DIRT, SoundType.CHERRY_WOOD)
      );
      BOPBlocks.STRIPPED_MAPLE_WOOD = register(
         func,
         "stripped_maple_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAPLE_PLANKS = register(
         func,
         "maple_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAPLE_STAIRS = register(
         func, "maple_stairs", p -> new StairBlock(BOPBlocks.MAPLE_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.MAPLE_PLANKS)
      );
      BOPBlocks.MAPLE_SLAB = register(
         func,
         "maple_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAPLE_FENCE = register(
         func,
         "maple_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAPLE_FENCE_GATE = register(
         func,
         "maple_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.MAPLE, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.MAPLE_DOOR = register(
         func,
         "maple_door",
         p -> new DoorBlock(BOPBlockSetTypes.MAPLE, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.MAPLE_TRAPDOOR = register(
         func,
         "maple_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.MAPLE, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(3.0F).noOcclusion()
      );
      BOPBlocks.MAPLE_PRESSURE_PLATE = register(
         func,
         "maple_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.MAPLE, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.MAPLE_BUTTON = register(
         func,
         "maple_button",
         p -> new ButtonBlock(BOPBlockSetTypes.MAPLE, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.MAPLE_SHELF = register(
         func,
         "maple_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.MAPLE_SIGN = register(
         func,
         "maple_sign",
         p -> new StandingSignBlock(BOPWoodTypes.MAPLE, p),
         Properties.of()
            .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAPLE_WALL_SIGN = register(
         func,
         "maple_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.MAPLE, p),
         wallVariant(BOPBlocks.MAPLE_SIGN, true)
            .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAPLE_HANGING_SIGN = register(
         func,
         "maple_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.MAPLE, p),
         Properties.of()
            .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAPLE_WALL_HANGING_SIGN = register(
         func,
         "maple_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.MAPLE, p),
         wallVariant(BOPBlocks.MAPLE_HANGING_SIGN, true)
            .mapColor(BOPBlocks.MAPLE_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.REDWOOD_SAPLING = register(
         func,
         "redwood_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.REDWOOD, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.REDWOOD_LEAVES = register(
         func,
         "redwood_leaves",
         p -> new UntintedParticleLeavesBlock(0.001F, ModParticles.REDWOOD_LEAVES, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.REDWOOD_LOG = register(
         func, "redwood_log", RotatedPillarBlock::new, logProperties(MapColor.CRIMSON_NYLIUM, MapColor.TERRACOTTA_ORANGE, SoundType.WOOD)
      );
      BOPBlocks.REDWOOD_WOOD = register(
         func,
         "redwood_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_ORANGE).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_REDWOOD_LOG = register(
         func, "stripped_redwood_log", RotatedPillarBlock::new, logProperties(MapColor.CRIMSON_NYLIUM, MapColor.CRIMSON_NYLIUM, SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_REDWOOD_WOOD = register(
         func,
         "stripped_redwood_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.CRIMSON_NYLIUM).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.REDWOOD_PLANKS = register(
         func,
         "redwood_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.CRIMSON_NYLIUM).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.REDWOOD_STAIRS = register(
         func, "redwood_stairs", p -> new StairBlock(BOPBlocks.REDWOOD_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.REDWOOD_PLANKS)
      );
      BOPBlocks.REDWOOD_SLAB = register(
         func,
         "redwood_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.CRIMSON_NYLIUM).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.REDWOOD_FENCE = register(
         func,
         "redwood_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.REDWOOD_FENCE_GATE = register(
         func,
         "redwood_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.REDWOOD, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.REDWOOD_DOOR = register(
         func,
         "redwood_door",
         p -> new DoorBlock(BOPBlockSetTypes.REDWOOD, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.REDWOOD_TRAPDOOR = register(
         func,
         "redwood_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.REDWOOD, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.CRIMSON_NYLIUM).strength(3.0F).noOcclusion()
      );
      BOPBlocks.REDWOOD_PRESSURE_PLATE = register(
         func,
         "redwood_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.REDWOOD, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.REDWOOD_BUTTON = register(
         func,
         "redwood_button",
         p -> new ButtonBlock(BOPBlockSetTypes.REDWOOD, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.REDWOOD_SHELF = register(
         func,
         "redwood_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.CRIMSON_NYLIUM).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.REDWOOD_SIGN = register(
         func,
         "redwood_sign",
         p -> new StandingSignBlock(BOPWoodTypes.REDWOOD, p),
         Properties.of()
            .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.REDWOOD_WALL_SIGN = register(
         func,
         "redwood_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.REDWOOD, p),
         wallVariant(BOPBlocks.REDWOOD_SIGN, true)
            .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.REDWOOD_HANGING_SIGN = register(
         func,
         "redwood_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.REDWOOD, p),
         Properties.of()
            .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.REDWOOD_WALL_HANGING_SIGN = register(
         func,
         "redwood_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.REDWOOD, p),
         wallVariant(BOPBlocks.REDWOOD_HANGING_SIGN, true)
            .mapColor(BOPBlocks.REDWOOD_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAHOGANY_SAPLING = register(
         func,
         "mahogany_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.MAHOGANY, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.MAHOGANY_LEAVES = register(
         func,
         "mahogany_leaves",
         p -> new TintedParticleLeavesBlock(0.01F, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.MAHOGANY_LOG = register(
         func, "mahogany_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_MAGENTA, MapColor.DIRT, SoundType.WOOD)
      );
      BOPBlocks.MAHOGANY_WOOD = register(
         func,
         "mahogany_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.DIRT).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_MAHOGANY_LOG = register(
         func, "stripped_mahogany_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_MAGENTA, MapColor.TERRACOTTA_MAGENTA, SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_MAHOGANY_WOOD = register(
         func,
         "stripped_mahogany_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_MAGENTA).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.MAHOGANY_PLANKS = register(
         func,
         "mahogany_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_MAGENTA).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.MAHOGANY_STAIRS = register(
         func, "mahogany_stairs", p -> new StairBlock(BOPBlocks.MAHOGANY_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.MAHOGANY_PLANKS)
      );
      BOPBlocks.MAHOGANY_SLAB = register(
         func,
         "mahogany_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_MAGENTA).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.MAHOGANY_FENCE = register(
         func,
         "mahogany_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.MAHOGANY_FENCE_GATE = register(
         func,
         "mahogany_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.MAHOGANY, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.MAHOGANY_DOOR = register(
         func,
         "mahogany_door",
         p -> new DoorBlock(BOPBlockSetTypes.MAHOGANY, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.MAHOGANY_TRAPDOOR = register(
         func,
         "mahogany_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.MAHOGANY, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_MAGENTA).strength(3.0F).noOcclusion()
      );
      BOPBlocks.MAHOGANY_PRESSURE_PLATE = register(
         func,
         "mahogany_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.MAHOGANY, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.MAHOGANY_BUTTON = register(
         func,
         "mahogany_button",
         p -> new ButtonBlock(BOPBlockSetTypes.MAHOGANY, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.MAHOGANY_SHELF = register(
         func,
         "mahogany_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.TERRACOTTA_MAGENTA).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.MAHOGANY_SIGN = register(
         func,
         "mahogany_sign",
         p -> new StandingSignBlock(BOPWoodTypes.MAHOGANY, p),
         Properties.of()
            .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAHOGANY_WALL_SIGN = register(
         func,
         "mahogany_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.MAHOGANY, p),
         wallVariant(BOPBlocks.MAHOGANY_SIGN, true)
            .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAHOGANY_HANGING_SIGN = register(
         func,
         "mahogany_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.MAHOGANY, p),
         Properties.of()
            .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAHOGANY_WALL_HANGING_SIGN = register(
         func,
         "mahogany_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.MAHOGANY, p),
         wallVariant(BOPBlocks.MAHOGANY_HANGING_SIGN, true)
            .mapColor(BOPBlocks.MAHOGANY_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.JACARANDA_SAPLING = register(
         func,
         "jacaranda_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.JACARANDA, p),
         Properties.of()
            .mapColor(MapColor.COLOR_PURPLE)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .randomTicks()
            .instabreak()
            .sound(SoundType.CHERRY_SAPLING)
      );
      BOPBlocks.JACARANDA_LEAVES = register(
         func,
         "jacaranda_leaves",
         p -> new UntintedParticleLeavesBlock(0.05F, ModParticles.JACARANDA_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.COLOR_PURPLE)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.CHERRY_LEAVES)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.JACARANDA_LOG = register(
         func, "jacaranda_log", RotatedPillarBlock::new, logProperties(MapColor.QUARTZ, MapColor.TERRACOTTA_LIGHT_GRAY, SoundType.CHERRY_WOOD)
      );
      BOPBlocks.JACARANDA_WOOD = register(
         func,
         "jacaranda_wood",
         RotatedPillarBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
            .strength(2.0F)
            .sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.STRIPPED_JACARANDA_LOG = register(
         func, "stripped_jacaranda_log", RotatedPillarBlock::new, logProperties(MapColor.QUARTZ, MapColor.QUARTZ, SoundType.CHERRY_WOOD)
      );
      BOPBlocks.STRIPPED_JACARANDA_WOOD = register(
         func,
         "stripped_jacaranda_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(2.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.JACARANDA_PLANKS = register(
         func,
         "jacaranda_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.JACARANDA_STAIRS = register(
         func, "jacaranda_stairs", p -> new StairBlock(BOPBlocks.JACARANDA_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.JACARANDA_PLANKS)
      );
      BOPBlocks.JACARANDA_SLAB = register(
         func,
         "jacaranda_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.JACARANDA_FENCE = register(
         func,
         "jacaranda_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.JACARANDA_FENCE_GATE = register(
         func,
         "jacaranda_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.JACARANDA, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.JACARANDA_DOOR = register(
         func,
         "jacaranda_door",
         p -> new DoorBlock(BOPBlockSetTypes.JACARANDA, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.JACARANDA_TRAPDOOR = register(
         func,
         "jacaranda_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.JACARANDA, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(3.0F).noOcclusion()
      );
      BOPBlocks.JACARANDA_PRESSURE_PLATE = register(
         func,
         "jacaranda_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.JACARANDA, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.JACARANDA_BUTTON = register(
         func,
         "jacaranda_button",
         p -> new ButtonBlock(BOPBlockSetTypes.JACARANDA, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.JACARANDA_SHELF = register(
         func,
         "jacaranda_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.JACARANDA_SIGN = register(
         func,
         "jacaranda_sign",
         p -> new StandingSignBlock(BOPWoodTypes.JACARANDA, p),
         Properties.of()
            .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.JACARANDA_WALL_SIGN = register(
         func,
         "jacaranda_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.JACARANDA, p),
         wallVariant(BOPBlocks.JACARANDA_SIGN, true)
            .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.JACARANDA_HANGING_SIGN = register(
         func,
         "jacaranda_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.JACARANDA, p),
         Properties.of()
            .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.JACARANDA_WALL_HANGING_SIGN = register(
         func,
         "jacaranda_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.JACARANDA, p),
         wallVariant(BOPBlocks.JACARANDA_HANGING_SIGN, true)
            .mapColor(BOPBlocks.JACARANDA_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.PALM_SAPLING = register(
         func,
         "palm_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.PALM, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.PALM_LEAVES = register(
         func,
         "palm_leaves",
         p -> new TintedParticleLeavesBlock(0.0075F, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.PALM_LOG = register(func, "palm_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_YELLOW, MapColor.PODZOL, SoundType.WOOD));
      BOPBlocks.PALM_WOOD = register(
         func,
         "palm_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.PODZOL).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_PALM_LOG = register(
         func, "stripped_palm_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_YELLOW, MapColor.TERRACOTTA_YELLOW, SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_PALM_WOOD = register(
         func,
         "stripped_palm_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_YELLOW).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.PALM_PLANKS = register(
         func,
         "palm_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_YELLOW).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.PALM_STAIRS = register(
         func, "palm_stairs", p -> new StairBlock(BOPBlocks.PALM_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.PALM_PLANKS)
      );
      BOPBlocks.PALM_SLAB = register(
         func,
         "palm_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_YELLOW).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.PALM_FENCE = register(
         func,
         "palm_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.PALM_FENCE_GATE = register(
         func,
         "palm_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.PALM, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.PALM_DOOR = register(
         func,
         "palm_door",
         p -> new DoorBlock(BOPBlockSetTypes.PALM, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.PALM_TRAPDOOR = register(
         func,
         "palm_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.PALM, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_YELLOW).strength(3.0F).noOcclusion()
      );
      BOPBlocks.PALM_PRESSURE_PLATE = register(
         func,
         "palm_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.PALM, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.PALM_BUTTON = register(
         func,
         "palm_button",
         p -> new ButtonBlock(BOPBlockSetTypes.PALM, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.PALM_SHELF = register(
         func,
         "palm_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.PALM_SIGN = register(
         func,
         "palm_sign",
         p -> new StandingSignBlock(BOPWoodTypes.PALM, p),
         Properties.of()
            .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.PALM_WALL_SIGN = register(
         func,
         "palm_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.PALM, p),
         wallVariant(BOPBlocks.PALM_SIGN, true)
            .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.PALM_HANGING_SIGN = register(
         func,
         "palm_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.PALM, p),
         Properties.of()
            .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.PALM_WALL_HANGING_SIGN = register(
         func,
         "palm_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.PALM, p),
         wallVariant(BOPBlocks.PALM_HANGING_SIGN, true)
            .mapColor(BOPBlocks.PALM_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.WILLOW_SAPLING = register(
         func,
         "willow_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.WILLOW, p),
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.WILLOW_VINE = register(
         func,
         "willow_vine",
         VineBlock::new,
         Properties.of()
            .randomTicks()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .strength(0.2F)
            .sound(SoundType.GRASS)
      );
      BOPBlocks.SPANISH_MOSS = register(
         func,
         "spanish_moss",
         SpanishMossBottomBlock::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .randomTicks()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
      );
      BOPBlocks.SPANISH_MOSS_PLANT = register(
         func,
         "spanish_moss_plant",
         SpanishMossBlock::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
      );
      BOPBlocks.WILLOW_LEAVES = register(
         func,
         "willow_leaves",
         p -> new TintedParticleLeavesBlock(0.0075F, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.WILLOW_LOG = register(
         func, "willow_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_LIGHT_GREEN, MapColor.TERRACOTTA_LIGHT_GREEN, SoundType.WOOD)
      );
      BOPBlocks.WILLOW_WOOD = register(
         func,
         "willow_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_WILLOW_LOG = register(
         func, "stripped_willow_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_LIGHT_GREEN, MapColor.TERRACOTTA_LIGHT_GREEN, SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_WILLOW_WOOD = register(
         func,
         "stripped_willow_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.WILLOW_PLANKS = register(
         func,
         "willow_planks",
         Block::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.WILLOW_STAIRS = register(
         func, "willow_stairs", p -> new StairBlock(BOPBlocks.WILLOW_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.WILLOW_PLANKS)
      );
      BOPBlocks.WILLOW_SLAB = register(
         func,
         "willow_slab",
         SlabBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.WILLOW_FENCE = register(
         func,
         "willow_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.WILLOW_FENCE_GATE = register(
         func,
         "willow_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.WILLOW, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.WILLOW_DOOR = register(
         func,
         "willow_door",
         p -> new DoorBlock(BOPBlockSetTypes.WILLOW, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.WILLOW_TRAPDOOR = register(
         func,
         "willow_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.WILLOW, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_LIGHT_GREEN).strength(3.0F).noOcclusion()
      );
      BOPBlocks.WILLOW_PRESSURE_PLATE = register(
         func,
         "willow_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.WILLOW, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.WILLOW_BUTTON = register(
         func,
         "willow_button",
         p -> new ButtonBlock(BOPBlockSetTypes.WILLOW, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.WILLOW_SHELF = register(
         func,
         "willow_shelf",
         ShelfBlock::new,
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
            .instrument(NoteBlockInstrument.BASS)
            .sound(SoundType.SHELF)
            .ignitedByLava()
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.WILLOW_SIGN = register(
         func,
         "willow_sign",
         p -> new StandingSignBlock(BOPWoodTypes.WILLOW, p),
         Properties.of()
            .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.WILLOW_WALL_SIGN = register(
         func,
         "willow_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.WILLOW, p),
         wallVariant(BOPBlocks.WILLOW_SIGN, true)
            .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.WILLOW_HANGING_SIGN = register(
         func,
         "willow_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.WILLOW, p),
         Properties.of()
            .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.WILLOW_WALL_HANGING_SIGN = register(
         func,
         "willow_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.WILLOW, p),
         wallVariant(BOPBlocks.WILLOW_HANGING_SIGN, true)
            .mapColor(BOPBlocks.WILLOW_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.DEAD_SAPLING = register(
         func,
         "dead_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.DEAD, p),
         Properties.of().mapColor(MapColor.WOOD).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.DEAD_BRANCH = register(
         func,
         "dead_branch",
         DeadBranchBlock::new,
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.COLOR_GRAY).ignitedByLava().noCollision().instabreak().sound(SoundType.WOOD)
      );
      BOPBlocks.DEAD_LEAVES = register(
         func,
         "dead_leaves",
         p -> new TintedParticleLeavesBlock(0.01F, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.WOOD)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.DEAD_LOG = register(func, "dead_log", RotatedPillarBlock::new, logProperties(MapColor.STONE, MapColor.COLOR_GRAY, SoundType.WOOD));
      BOPBlocks.DEAD_WOOD = register(
         func,
         "dead_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_GRAY).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.STRIPPED_DEAD_LOG = register(func, "stripped_dead_log", RotatedPillarBlock::new, logProperties(MapColor.STONE, MapColor.STONE, SoundType.WOOD));
      BOPBlocks.STRIPPED_DEAD_WOOD = register(
         func,
         "stripped_dead_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.STONE).strength(2.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.DEAD_PLANKS = register(
         func,
         "dead_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.STONE).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.DEAD_STAIRS = register(
         func, "dead_stairs", p -> new StairBlock(BOPBlocks.DEAD_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.DEAD_PLANKS)
      );
      BOPBlocks.DEAD_SLAB = register(
         func,
         "dead_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.STONE).strength(2.0F, 3.0F).sound(SoundType.WOOD)
      );
      BOPBlocks.DEAD_FENCE = register(
         func,
         "dead_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
      );
      BOPBlocks.DEAD_FENCE_GATE = register(
         func,
         "dead_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.DEAD, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.DEAD_DOOR = register(
         func,
         "dead_door",
         p -> new DoorBlock(BOPBlockSetTypes.DEAD, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.DEAD_TRAPDOOR = register(
         func,
         "dead_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.DEAD, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.STONE).strength(3.0F).noOcclusion()
      );
      BOPBlocks.DEAD_PRESSURE_PLATE = register(
         func,
         "dead_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.DEAD, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.DEAD_BUTTON = register(
         func,
         "dead_button",
         p -> new ButtonBlock(BOPBlockSetTypes.DEAD, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.DEAD_SHELF = register(
         func,
         "dead_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.DEAD_SIGN = register(
         func,
         "dead_sign",
         p -> new StandingSignBlock(BOPWoodTypes.DEAD, p),
         Properties.of()
            .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.DEAD_WALL_SIGN = register(
         func,
         "dead_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.DEAD, p),
         wallVariant(BOPBlocks.DEAD_SIGN, true)
            .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.DEAD_HANGING_SIGN = register(
         func,
         "dead_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.DEAD, p),
         Properties.of()
            .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.DEAD_WALL_HANGING_SIGN = register(
         func,
         "dead_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.DEAD, p),
         wallVariant(BOPBlocks.DEAD_HANGING_SIGN, true)
            .mapColor(BOPBlocks.DEAD_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAGIC_SAPLING = register(
         func,
         "magic_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.MAGIC, p),
         Properties.of()
            .mapColor(MapColor.COLOR_CYAN)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .randomTicks()
            .instabreak()
            .sound(SoundType.CHERRY_SAPLING)
      );
      BOPBlocks.MAGIC_LEAVES = register(
         func,
         "magic_leaves",
         p -> new UntintedParticleLeavesBlock(0.01F, ModParticles.MAGIC_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.COLOR_CYAN)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.CHERRY_LEAVES)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.MAGIC_LOG = register(
         func, "magic_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_BLUE, MapColor.TERRACOTTA_LIGHT_BLUE, SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAGIC_WOOD = register(
         func,
         "magic_wood",
         RotatedPillarBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.TERRACOTTA_LIGHT_BLUE)
            .strength(2.0F)
            .sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.STRIPPED_MAGIC_LOG = register(
         func, "stripped_magic_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_BLUE, MapColor.COLOR_BLUE, SoundType.CHERRY_WOOD)
      );
      BOPBlocks.STRIPPED_MAGIC_WOOD = register(
         func,
         "stripped_magic_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_BLUE).strength(2.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAGIC_PLANKS = register(
         func,
         "magic_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_BLUE).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAGIC_STAIRS = register(
         func, "magic_stairs", p -> new StairBlock(BOPBlocks.MAGIC_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.MAGIC_PLANKS)
      );
      BOPBlocks.MAGIC_SLAB = register(
         func,
         "magic_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_BLUE).strength(2.0F, 3.0F).sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAGIC_FENCE = register(
         func,
         "magic_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.CHERRY_WOOD)
      );
      BOPBlocks.MAGIC_FENCE_GATE = register(
         func,
         "magic_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.MAGIC, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.MAGIC_DOOR = register(
         func,
         "magic_door",
         p -> new DoorBlock(BOPBlockSetTypes.MAGIC, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.MAGIC_TRAPDOOR = register(
         func,
         "magic_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.MAGIC, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_BLUE).strength(3.0F).noOcclusion()
      );
      BOPBlocks.MAGIC_PRESSURE_PLATE = register(
         func,
         "magic_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.MAGIC, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.MAGIC_BUTTON = register(
         func,
         "magic_button",
         p -> new ButtonBlock(BOPBlockSetTypes.MAGIC, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.MAGIC_SHELF = register(
         func,
         "magic_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.COLOR_BLUE).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.MAGIC_SIGN = register(
         func,
         "magic_sign",
         p -> new StandingSignBlock(BOPWoodTypes.MAGIC, p),
         Properties.of()
            .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .noCollision()
            .forceSolidOn()
            .strength(1.0F)
      );
      BOPBlocks.MAGIC_WALL_SIGN = register(
         func,
         "magic_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.MAGIC, p),
         wallVariant(BOPBlocks.MAGIC_SIGN, true)
            .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .noCollision()
            .forceSolidOn()
            .strength(1.0F)
      );
      BOPBlocks.MAGIC_HANGING_SIGN = register(
         func,
         "magic_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.MAGIC, p),
         Properties.of()
            .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.MAGIC_WALL_HANGING_SIGN = register(
         func,
         "magic_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.MAGIC, p),
         wallVariant(BOPBlocks.MAGIC_HANGING_SIGN, true)
            .mapColor(BOPBlocks.MAGIC_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.UMBRAN_SAPLING = register(
         func,
         "umbran_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.UMBRAN, p),
         Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.UMBRAN_LEAVES = register(
         func,
         "umbran_leaves",
         p -> new UntintedParticleLeavesBlock(0.0025F, ModParticles.UMBRAN_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_BLUE)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.UMBRAN_LOG = register(
         func, "umbran_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_BLUE, MapColor.TERRACOTTA_BLUE, SoundType.NETHER_WOOD)
      );
      BOPBlocks.UMBRAN_WOOD = register(
         func,
         "umbran_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_BLUE).strength(2.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.STRIPPED_UMBRAN_LOG = register(
         func, "stripped_umbran_log", RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_BLUE, MapColor.TERRACOTTA_BLUE, SoundType.NETHER_WOOD)
      );
      BOPBlocks.STRIPPED_UMBRAN_WOOD = register(
         func,
         "stripped_umbran_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_BLUE).strength(2.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.UMBRAN_PLANKS = register(
         func,
         "umbran_planks",
         Block::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.TERRACOTTA_BLUE)
            .strength(2.0F, 3.0F)
            .sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.UMBRAN_STAIRS = register(
         func, "umbran_stairs", p -> new StairBlock(BOPBlocks.UMBRAN_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.UMBRAN_PLANKS)
      );
      BOPBlocks.UMBRAN_SLAB = register(
         func,
         "umbran_slab",
         SlabBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(MapColor.TERRACOTTA_BLUE)
            .strength(2.0F, 3.0F)
            .sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.UMBRAN_FENCE = register(
         func,
         "umbran_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.UMBRAN_FENCE_GATE = register(
         func,
         "umbran_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.UMBRAN, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.UMBRAN_DOOR = register(
         func,
         "umbran_door",
         p -> new DoorBlock(BOPBlockSetTypes.UMBRAN, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.UMBRAN_TRAPDOOR = register(
         func,
         "umbran_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.UMBRAN, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.TERRACOTTA_BLUE).strength(3.0F).noOcclusion()
      );
      BOPBlocks.UMBRAN_PRESSURE_PLATE = register(
         func,
         "umbran_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.UMBRAN, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.UMBRAN_BUTTON = register(
         func,
         "umbran_button",
         p -> new ButtonBlock(BOPBlockSetTypes.UMBRAN, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.UMBRAN_SHELF = register(
         func,
         "umbran_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.UMBRAN_SIGN = register(
         func,
         "umbran_sign",
         p -> new StandingSignBlock(BOPWoodTypes.UMBRAN, p),
         Properties.of()
            .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.UMBRAN_WALL_SIGN = register(
         func,
         "umbran_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.UMBRAN, p),
         wallVariant(BOPBlocks.UMBRAN_SIGN, true)
            .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.UMBRAN_HANGING_SIGN = register(
         func,
         "umbran_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.UMBRAN, p),
         Properties.of()
            .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.UMBRAN_WALL_HANGING_SIGN = register(
         func,
         "umbran_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.UMBRAN, p),
         wallVariant(BOPBlocks.UMBRAN_HANGING_SIGN, true)
            .mapColor(BOPBlocks.UMBRAN_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.HELLBARK_SAPLING = register(
         func,
         "hellbark_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.HELLBARK, p),
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_PURPLE)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
      );
      BOPBlocks.HELLBARK_LEAVES = register(
         func,
         "hellbark_leaves",
         p -> new UntintedParticleLeavesBlock(0.001F, ModParticles.HELLBARK_LEAVES, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_PURPLE)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.HELLBARK_LOG = register(
         func, "hellbark_log", RotatedPillarBlock::new, logNonIgnitingProperties(MapColor.TERRACOTTA_GRAY, MapColor.COLOR_LIGHT_GRAY, SoundType.NETHER_WOOD)
      );
      BOPBlocks.HELLBARK_WOOD = register(
         func,
         "hellbark_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.COLOR_LIGHT_GRAY).strength(2.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.STRIPPED_HELLBARK_LOG = register(
         func,
         "stripped_hellbark_log",
         RotatedPillarBlock::new,
         logNonIgnitingProperties(MapColor.TERRACOTTA_GRAY, MapColor.TERRACOTTA_GRAY, SoundType.NETHER_WOOD)
      );
      BOPBlocks.STRIPPED_HELLBARK_WOOD = register(
         func,
         "stripped_hellbark_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.TERRACOTTA_GRAY).strength(2.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.HELLBARK_PLANKS = register(
         func,
         "hellbark_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.TERRACOTTA_GRAY).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.HELLBARK_STAIRS = register(
         func, "hellbark_stairs", p -> new StairBlock(BOPBlocks.HELLBARK_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.HELLBARK_PLANKS)
      );
      BOPBlocks.HELLBARK_SLAB = register(
         func,
         "hellbark_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.TERRACOTTA_GRAY).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.HELLBARK_FENCE = register(
         func,
         "hellbark_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .forceSolidOn()
            .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.HELLBARK_FENCE_GATE = register(
         func,
         "hellbark_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.HELLBARK, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).forceSolidOn().mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor()).strength(2.0F, 3.0F)
      );
      BOPBlocks.HELLBARK_DOOR = register(
         func,
         "hellbark_door",
         p -> new DoorBlock(BOPBlockSetTypes.HELLBARK, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.HELLBARK_TRAPDOOR = register(
         func,
         "hellbark_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.HELLBARK, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).mapColor(MapColor.TERRACOTTA_GRAY).strength(3.0F).noOcclusion()
      );
      BOPBlocks.HELLBARK_PRESSURE_PLATE = register(
         func,
         "hellbark_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.HELLBARK, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .forceSolidOn()
            .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.HELLBARK_BUTTON = register(
         func,
         "hellbark_button",
         p -> new ButtonBlock(BOPBlockSetTypes.HELLBARK, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.HELLBARK_SHELF = register(
         func,
         "hellbark_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.HELLBARK_SIGN = register(
         func,
         "hellbark_sign",
         p -> new StandingSignBlock(BOPWoodTypes.HELLBARK, p),
         Properties.of().mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).forceSolidOn().noCollision().strength(1.0F)
      );
      BOPBlocks.HELLBARK_WALL_SIGN = register(
         func,
         "hellbark_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.HELLBARK, p),
         wallVariant(BOPBlocks.HELLBARK_SIGN, true)
            .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.HELLBARK_HANGING_SIGN = register(
         func,
         "hellbark_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.HELLBARK, p),
         Properties.of().mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).forceSolidOn().noCollision().strength(1.0F)
      );
      BOPBlocks.HELLBARK_WALL_HANGING_SIGN = register(
         func,
         "hellbark_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.HELLBARK, p),
         wallVariant(BOPBlocks.HELLBARK_HANGING_SIGN, true)
            .mapColor(BOPBlocks.HELLBARK_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.EMPYREAL_SAPLING = register(
         func,
         "empyreal_sapling",
         p -> new SaplingBlockBOP(BOPTreeGrowers.EMPYREAL, p),
         Properties.of().mapColor(MapColor.SAND).pushReaction(PushReaction.DESTROY).noCollision().randomTicks().instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.EMPYREAL_LEAVES = register(
         func,
         "empyreal_leaves",
         p -> new UntintedParticleLeavesBlock(0.0025F, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, -5962), p),
         Properties.of()
            .mapColor(MapColor.SAND)
            .pushReaction(PushReaction.DESTROY)
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn(ModBlocks::ocelotOrParrot)
            .isSuffocating(ModBlocks::never)
            .isViewBlocking(ModBlocks::never)
            .ignitedByLava()
            .isRedstoneConductor(ModBlocks::never)
      );
      BOPBlocks.EMPYREAL_LOG = register(
         func, "empyreal_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_PURPLE, MapColor.QUARTZ, SoundType.NETHER_WOOD)
      );
      BOPBlocks.EMPYREAL_WOOD = register(
         func,
         "empyreal_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.QUARTZ).strength(2.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.STRIPPED_EMPYREAL_LOG = register(
         func, "stripped_empyreal_log", RotatedPillarBlock::new, logProperties(MapColor.COLOR_PURPLE, MapColor.COLOR_PURPLE, SoundType.NETHER_WOOD)
      );
      BOPBlocks.STRIPPED_EMPYREAL_WOOD = register(
         func,
         "stripped_empyreal_wood",
         RotatedPillarBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_PURPLE).strength(2.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.EMPYREAL_PLANKS = register(
         func,
         "empyreal_planks",
         Block::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_PURPLE).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.EMPYREAL_STAIRS = register(
         func, "empyreal_stairs", p -> new StairBlock(BOPBlocks.EMPYREAL_PLANKS.defaultBlockState(), p), Properties.ofFullCopy(BOPBlocks.EMPYREAL_PLANKS)
      );
      BOPBlocks.EMPYREAL_SLAB = register(
         func,
         "empyreal_slab",
         SlabBlock::new,
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_PURPLE).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.EMPYREAL_FENCE = register(
         func,
         "empyreal_fence",
         FenceBlock::new,
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
            .sound(SoundType.NETHER_WOOD)
      );
      BOPBlocks.EMPYREAL_FENCE_GATE = register(
         func,
         "empyreal_fence_gate",
         p -> new FenceGateBlock(BOPWoodTypes.EMPYREAL, p),
         Properties.of()
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
            .strength(2.0F, 3.0F)
      );
      BOPBlocks.EMPYREAL_DOOR = register(
         func,
         "empyreal_door",
         p -> new DoorBlock(BOPBlockSetTypes.EMPYREAL, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
            .strength(3.0F)
            .noOcclusion()
      );
      BOPBlocks.EMPYREAL_TRAPDOOR = register(
         func,
         "empyreal_trapdoor",
         p -> new TrapDoorBlock(BOPBlockSetTypes.EMPYREAL, p),
         Properties.of().instrument(NoteBlockInstrument.BASS).ignitedByLava().mapColor(MapColor.COLOR_PURPLE).strength(3.0F).noOcclusion()
      );
      BOPBlocks.EMPYREAL_PRESSURE_PLATE = register(
         func,
         "empyreal_pressure_plate",
         p -> new PressurePlateBlock(BOPBlockSetTypes.EMPYREAL, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
            .noCollision()
            .strength(0.5F)
      );
      BOPBlocks.EMPYREAL_BUTTON = register(
         func,
         "empyreal_button",
         p -> new ButtonBlock(BOPBlockSetTypes.EMPYREAL, 30, p),
         Properties.of().pushReaction(PushReaction.DESTROY).noCollision().strength(0.5F)
      );
      BOPBlocks.EMPYREAL_SHELF = register(
         func,
         "empyreal_shelf",
         ShelfBlock::new,
         Properties.of().mapColor(MapColor.COLOR_PURPLE).instrument(NoteBlockInstrument.BASS).sound(SoundType.SHELF).ignitedByLava().strength(2.0F, 3.0F)
      );
      BOPBlocks.EMPYREAL_SIGN = register(
         func,
         "empyreal_sign",
         p -> new StandingSignBlock(BOPWoodTypes.EMPYREAL, p),
         Properties.of()
            .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.EMPYREAL_WALL_SIGN = register(
         func,
         "empyreal_wall_sign",
         p -> new WallSignBlock(BOPWoodTypes.EMPYREAL, p),
         wallVariant(BOPBlocks.EMPYREAL_SIGN, true)
            .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.EMPYREAL_HANGING_SIGN = register(
         func,
         "empyreal_hanging_sign",
         p -> new CeilingHangingSignBlock(BOPWoodTypes.EMPYREAL, p),
         Properties.of()
            .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.EMPYREAL_WALL_HANGING_SIGN = register(
         func,
         "empyreal_wall_hanging_sign",
         p -> new WallHangingSignBlock(BOPWoodTypes.EMPYREAL, p),
         wallVariant(BOPBlocks.EMPYREAL_HANGING_SIGN, true)
            .mapColor(BOPBlocks.EMPYREAL_PLANKS.defaultMapColor())
            .instrument(NoteBlockInstrument.BASS)
            .ignitedByLava()
            .forceSolidOn()
            .noCollision()
            .strength(1.0F)
      );
      BOPBlocks.FLOWER_BUD = register(
         func,
         "flower_bud",
         FlowerBudBlock::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.ORIGIN_DANDELION = register(
         func,
         "origin_dandelion",
         p -> new FlowerBlockBOP(MobEffects.SLOWNESS, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.ORIGIN_ROSE = register(
         func,
         "origin_rose",
         p -> new FlowerBlockBOP(MobEffects.SLOWNESS, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.MARIGOLD = register(
         func,
         "marigold",
         p -> new FlowerBlockBOP(MobEffects.SPEED, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.VIOLET = register(
         func,
         "violet",
         p -> new FlowerBlockBOP(MobEffects.NAUSEA, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.LAVENDER = register(
         func,
         "lavender",
         p -> new FlowerBlockBOP(MobEffects.HEALTH_BOOST, p),
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.COLOR_MAGENTA)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.TALL_LAVENDER = register(
         func,
         "tall_lavender",
         TallFlowerBlockBOP::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.WHITE_LAVENDER = register(
         func,
         "white_lavender",
         p -> new FlowerBlockBOP(MobEffects.HEALTH_BOOST, p),
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.SNOW).noCollision().instabreak().sound(SoundType.GRASS).offsetType(OffsetType.XZ)
      );
      BOPBlocks.TALL_WHITE_LAVENDER = register(
         func,
         "tall_white_lavender",
         TallFlowerBlockBOP::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.BLUE_HYDRANGEA = register(
         func,
         "blue_hydrangea",
         TallFlowerBlockBOP::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.GOLDENROD = register(
         func,
         "goldenrod",
         TallFlowerBlockBOP::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.ORANGE_COSMOS = register(
         func,
         "orange_cosmos",
         p -> new FlowerBlockBOP(MobEffects.ABSORPTION, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.PINK_DAFFODIL = register(
         func,
         "pink_daffodil",
         p -> new FlowerBlockBOP(MobEffects.INVISIBILITY, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.PINK_HIBISCUS = register(
         func,
         "pink_hibiscus",
         p -> new FlowerBlockBOP(MobEffects.REGENERATION, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.PURPLE_WILDFLOWERS = register(
         func,
         "purple_wildflowers",
         PurpleWildflowerBlock::new,
         Properties.of().mapColor(MapColor.PLANT).noCollision().sound(SoundType.PINK_PETALS).pushReaction(PushReaction.DESTROY)
      );
      BOPBlocks.WHITE_PETALS = register(
         func,
         "white_petals",
         FlowerBedBlockBOP::new,
         Properties.of().mapColor(MapColor.PLANT).noCollision().sound(SoundType.PINK_PETALS).pushReaction(PushReaction.DESTROY)
      );
      BOPBlocks.ICY_IRIS = register(
         func,
         "icy_iris",
         TallFlowerBlockBOP::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.GLOWFLOWER = register(
         func,
         "glowflower",
         p -> new FlowerBlockBOP(MobEffects.GLOWING, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
            .lightLevel(state -> 9)
      );
      BOPBlocks.WILTED_LILY = register(
         func,
         "wilted_lily",
         p -> new FlowerBlockBOP(MobEffects.UNLUCK, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.BURNING_BLOSSOM = register(
         func,
         "burning_blossom",
         p -> new FlowerBlockBOP(MobEffects.FIRE_RESISTANCE, p),
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
            .lightLevel(state -> 7)
      );
      BOPBlocks.ENDBLOOM = register(
         func,
         "endbloom",
         p -> new FlowerBlockBOP(MobEffects.WATER_BREATHING, p),
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .pushReaction(PushReaction.DESTROY)
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.SPROUT = register(
         func,
         "sprout",
         FoliageBlockBOP::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XYZ)
      );
      BOPBlocks.HIGH_GRASS = register(
         func,
         "high_grass",
         HighGrassBlock::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .randomTicks()
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.HIGH_GRASS_PLANT = register(
         func,
         "high_grass_plant",
         HighGrassPlantBlock::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.CLOVER = register(
         func,
         "clover",
         CloverBlock::new,
         Properties.of()
            .mapColor(MapColor.PLANT)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .sound(SoundType.PINK_PETALS)
            .pushReaction(PushReaction.DESTROY)
      );
      BOPBlocks.HUGE_CLOVER_PETAL = register(
         func,
         "huge_clover_petal",
         HugeCloverPetalBlock::new,
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).ignitedByLava().instabreak().sound(SoundType.PINK_PETALS)
      );
      BOPBlocks.HUGE_LILY_PAD = register(
         func,
         "huge_lily_pad",
         HugeLilyPadBlock::new,
         Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY).instabreak().sound(SoundType.LILY_PAD).noOcclusion()
      );
      BOPBlocks.WATERLILY = register(
         func,
         "waterlily",
         WaterlilyBlockBOP::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.COLOR_PINK)
            .noOcclusion()
            .noCollision()
            .instabreak()
            .sound(SoundType.LILY_PAD)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.DUNE_GRASS = register(
         func,
         "dune_grass",
         FoliageBlockBOP::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_LIGHT_GREEN)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XYZ)
      );
      BOPBlocks.DESERT_GRASS = register(
         func,
         "desert_grass",
         FoliageBlockBOP::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XYZ)
      );
      BOPBlocks.DEAD_GRASS = register(
         func,
         "dead_grass",
         FoliageBlockBOP::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.WOOD)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XYZ)
      );
      BOPBlocks.TUNDRA_SHRUB = register(
         func,
         "tundra_shrub",
         FoliageBlockBOP::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.PLANT)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.ENDERPHYTE = register(
         func,
         "enderphyte",
         FoliageBlockBOP::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XYZ)
      );
      BOPBlocks.LUMALOOP = register(
         func,
         "lumaloop",
         LumaloopBlock::new,
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .pushReaction(PushReaction.DESTROY)
            .randomTicks()
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .lightLevel(LumaloopBlock.lightLevel(10))
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.LUMALOOP_PLANT = register(
         func,
         "lumaloop_plant",
         LumaloopPlantBlock::new,
         Properties.of()
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .pushReaction(PushReaction.DESTROY)
            .replaceable()
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .lightLevel(LumaloopPlantBlock.lightLevel(10))
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.BARLEY = register(
         func,
         "barley",
         DoublePlantBlockBOP::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.TERRACOTTA_YELLOW)
            .ignitedByLava()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.SEA_OATS = register(
         func,
         "sea_oats",
         SeaOatsBlock::new,
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.SAND).noCollision().instabreak().sound(SoundType.GRASS).offsetType(OffsetType.XZ)
      );
      BOPBlocks.CATTAIL = register(
         func,
         "cattail",
         DoubleWatersidePlantBlock::new,
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.DIRT).noCollision().instabreak().sound(SoundType.GRASS).offsetType(OffsetType.XZ)
      );
      BOPBlocks.REED = register(
         func,
         "reed",
         DoubleWaterPlantBlock::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.DIRT)
            .replaceable()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.WATERGRASS = register(
         func,
         "watergrass",
         DoubleWaterPlantBlock::new,
         Properties.of()
            .pushReaction(PushReaction.DESTROY)
            .mapColor(MapColor.PLANT)
            .replaceable()
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(OffsetType.XZ)
      );
      BOPBlocks.TINY_CACTUS = register(
         func,
         "tiny_cactus",
         TinyCactusBlock::new,
         Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.PLANT).noCollision().instabreak().sound(SoundType.WOOL).offsetType(OffsetType.XZ)
      );
      BOPBlocks.BRAMBLE = register(
         func, "bramble", BrambleBlock::new, Properties.of().pushReaction(PushReaction.DESTROY).mapColor(MapColor.NETHER).strength(0.4F).sound(SoundType.WOOD)
      );
      BOPBlocks.BRAMBLE_LEAVES = register(
         func,
         "bramble_leaves",
         BrambleLeavesBlock::new,
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).mapColor(MapColor.PLANT).instabreak().sound(SoundType.GRASS)
      );
      BOPBlocks.POTTED_FLOWERING_OAK_SAPLING = register(
         func,
         "potted_flowering_oak_sapling",
         p -> new FlowerPotBlock(BOPBlocks.FLOWERING_OAK_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_CYPRESS_SAPLING = register(
         func,
         "potted_cypress_sapling",
         p -> new FlowerPotBlock(BOPBlocks.CYPRESS_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_SNOWBLOSSOM_SAPLING = register(
         func,
         "potted_snowblossom_sapling",
         p -> new FlowerPotBlock(BOPBlocks.SNOWBLOSSOM_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_ORIGIN_OAK_SAPLING = register(
         func,
         "potted_origin_oak_sapling",
         p -> new FlowerPotBlock(BOPBlocks.ORIGIN_OAK_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_FIR_SAPLING = register(
         func,
         "potted_fir_sapling",
         p -> new FlowerPotBlock(BOPBlocks.FIR_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_PINE_SAPLING = register(
         func,
         "potted_pine_sapling",
         p -> new FlowerPotBlock(BOPBlocks.PINE_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_RED_MAPLE_SAPLING = register(
         func,
         "potted_red_maple_sapling",
         p -> new FlowerPotBlock(BOPBlocks.RED_MAPLE_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_ORANGE_MAPLE_SAPLING = register(
         func,
         "potted_orange_maple_sapling",
         p -> new FlowerPotBlock(BOPBlocks.ORANGE_MAPLE_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_YELLOW_MAPLE_SAPLING = register(
         func,
         "potted_yellow_maple_sapling",
         p -> new FlowerPotBlock(BOPBlocks.YELLOW_MAPLE_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_REDWOOD_SAPLING = register(
         func,
         "potted_redwood_sapling",
         p -> new FlowerPotBlock(BOPBlocks.REDWOOD_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_MAHOGANY_SAPLING = register(
         func,
         "potted_mahogany_sapling",
         p -> new FlowerPotBlock(BOPBlocks.MAHOGANY_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_JACARANDA_SAPLING = register(
         func,
         "potted_jacaranda_sapling",
         p -> new FlowerPotBlock(BOPBlocks.JACARANDA_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_PALM_SAPLING = register(
         func,
         "potted_palm_sapling",
         p -> new FlowerPotBlock(BOPBlocks.PALM_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_WILLOW_SAPLING = register(
         func,
         "potted_willow_sapling",
         p -> new FlowerPotBlock(BOPBlocks.WILLOW_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_DEAD_SAPLING = register(
         func,
         "potted_dead_sapling",
         p -> new FlowerPotBlock(BOPBlocks.DEAD_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_MAGIC_SAPLING = register(
         func,
         "potted_magic_sapling",
         p -> new FlowerPotBlock(BOPBlocks.MAGIC_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_UMBRAN_SAPLING = register(
         func,
         "potted_umbran_sapling",
         p -> new FlowerPotBlock(BOPBlocks.UMBRAN_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_HELLBARK_SAPLING = register(
         func,
         "potted_hellbark_sapling",
         p -> new FlowerPotBlock(BOPBlocks.HELLBARK_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_EMPYREAL_SAPLING = register(
         func,
         "potted_empyreal_sapling",
         p -> new FlowerPotBlock(BOPBlocks.EMPYREAL_SAPLING, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_FLOWER_BUD = register(
         func,
         "potted_flower_bud",
         p -> new FlowerPotBlock(BOPBlocks.FLOWER_BUD, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_ORIGIN_DANDELION = register(
         func,
         "potted_origin_dandelion",
         p -> new FlowerPotBlock(BOPBlocks.ORIGIN_DANDELION, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_ORIGIN_ROSE = register(
         func,
         "potted_origin_rose",
         p -> new FlowerPotBlock(BOPBlocks.ORIGIN_ROSE, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_MARIGOLD = register(
         func, "potted_marigold", p -> new FlowerPotBlock(BOPBlocks.MARIGOLD, p), Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_VIOLET = register(
         func, "potted_violet", p -> new FlowerPotBlock(BOPBlocks.VIOLET, p), Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_LAVENDER = register(
         func, "potted_lavender", p -> new FlowerPotBlock(BOPBlocks.LAVENDER, p), Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_WHITE_LAVENDER = register(
         func,
         "potted_white_lavender",
         p -> new FlowerPotBlock(BOPBlocks.WHITE_LAVENDER, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_ORANGE_COSMOS = register(
         func,
         "potted_orange_cosmos",
         p -> new FlowerPotBlock(BOPBlocks.ORANGE_COSMOS, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_PINK_DAFFODIL = register(
         func,
         "potted_pink_daffodil",
         p -> new FlowerPotBlock(BOPBlocks.PINK_DAFFODIL, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_PINK_HIBISCUS = register(
         func,
         "potted_pink_hibiscus",
         p -> new FlowerPotBlock(BOPBlocks.PINK_HIBISCUS, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_GLOWFLOWER = register(
         func,
         "potted_glowflower",
         p -> new FlowerPotBlock(BOPBlocks.GLOWFLOWER, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak().lightLevel(state -> 9)
      );
      BOPBlocks.POTTED_WILTED_LILY = register(
         func,
         "potted_wilted_lily",
         p -> new FlowerPotBlock(BOPBlocks.WILTED_LILY, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_BURNING_BLOSSOM = register(
         func,
         "potted_burning_blossom",
         p -> new FlowerPotBlock(BOPBlocks.BURNING_BLOSSOM, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak().lightLevel(state -> 7)
      );
      BOPBlocks.POTTED_ENDBLOOM = register(
         func, "potted_endbloom", p -> new FlowerPotBlock(BOPBlocks.ENDBLOOM, p), Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_SPROUT = register(
         func, "potted_sprout", p -> new FlowerPotBlock(BOPBlocks.SPROUT, p), Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_TINY_CACTUS = register(
         func,
         "potted_tiny_cactus",
         p -> new FlowerPotBlock(BOPBlocks.TINY_CACTUS, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_TOADSTOOL = register(
         func,
         "potted_toadstool",
         p -> new FlowerPotBlock(BOPBlocks.TOADSTOOL, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak()
      );
      BOPBlocks.POTTED_GLOWSHROOM = register(
         func,
         "potted_glowshroom",
         p -> new FlowerPotBlock(BOPBlocks.GLOWSHROOM, p),
         Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).instabreak().lightLevel(state -> 3)
      );
      ModLegacy.setupBlocks();
   }

   private static Properties logProperties(MapColor MapColor, MapColor MapColor2, SoundType soundType) {
      return Properties.of()
         .instrument(NoteBlockInstrument.BASS)
         .ignitedByLava()
         .mapColor(blockState -> blockState.getValue(RotatedPillarBlock.AXIS) == Axis.Y ? MapColor : MapColor2)
         .strength(2.0F)
         .sound(soundType);
   }

   private static Properties logNonIgnitingProperties(MapColor MapColor, MapColor MapColor2, SoundType soundType) {
      return Properties.of()
         .instrument(NoteBlockInstrument.BASS)
         .mapColor(blockState -> blockState.getValue(RotatedPillarBlock.AXIS) == Axis.Y ? MapColor : MapColor2)
         .strength(2.0F)
         .sound(soundType);
   }

   private static Properties wallVariant(Block block, boolean p_368625_) {
      Properties blockbehaviour$properties = block.properties();
      Properties blockbehaviour$properties1 = Properties.of().overrideLootTable(block.getLootTable());
      if (p_368625_) {
         blockbehaviour$properties1 = blockbehaviour$properties1.overrideDescription(block.getDescriptionId());
      }

      return blockbehaviour$properties1;
   }

   private static Block register(BiConsumer<Identifier, Block> func, ResourceKey<Block> key, Function<Properties, Block> factory, Properties properties) {
      Block block = factory.apply(properties.setId(key));
      func.accept(key.identifier(), block);
      return block;
   }

   private static Block register(BiConsumer<Identifier, Block> func, String name, Function<Properties, Block> factory, Properties properties) {
      return register(func, blockId(name), factory, properties);
   }

   private static ResourceKey<Block> blockId(String name) {
      return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("biomesoplenty", name));
   }

   private static Boolean never(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
      return false;
   }

   private static Boolean ocelotOrParrot(BlockState p_50822_, BlockGetter p_50823_, BlockPos p_50824_, EntityType<?> p_50825_) {
      return p_50825_ == EntityTypes.OCELOT || p_50825_ == EntityTypes.PARROT;
   }
}
