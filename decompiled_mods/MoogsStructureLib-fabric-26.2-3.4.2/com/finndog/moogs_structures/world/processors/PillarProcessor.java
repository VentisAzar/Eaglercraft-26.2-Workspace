package com.finndog.moogs_structures.world.processors;

import com.finndog.moogs_structures.utils.GeneralUtils;
import com.finndog.moogs_structures.world.randomize.BlockStateRandomizer;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class PillarProcessor implements StructureProcessor {
   private static final Identifier EMPTY_RL = Identifier.fromNamespaceAndPath("minecraft", "empty");
   private static final Codec<BlockState> BLOCK_STATE_CODEC = BlockAliasCompatCodec.wrap(BlockState.CODEC);
   public static final MapCodec<PillarProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.mapPair(BLOCK_STATE_CODEC.fieldOf("trigger"), BLOCK_STATE_CODEC.fieldOf("replacement"))
               .codec()
               .listOf()
               .xmap(
                  list -> list.stream().collect(Collectors.toMap(Pair::getFirst, Pair::getSecond)),
                  map -> map.entrySet().stream().map(entry -> Pair.of((BlockState)entry.getKey(), (BlockState)entry.getValue())).collect(Collectors.toList())
               )
               .fieldOf("pillar_trigger_and_replacements")
               .forGetter(processor -> processor.pillarTriggerAndReplacementBlocks),
            Identifier.CODEC.optionalFieldOf("pillar_processor_list", EMPTY_RL).forGetter(processor -> processor.processorList),
            Direction.CODEC.optionalFieldOf("direction", Direction.DOWN).forGetter(processor -> processor.direction),
            BLOCK_STATE_CODEC.optionalFieldOf("original_replaced_block").forGetter(processor -> processor.originalReplacedBlock),
            Codec.INT.optionalFieldOf("pillar_length", 1000).forGetter(config -> config.pillarLength),
            Codec.BOOL.optionalFieldOf("forced_placement", false).forGetter(config -> config.forcePlacement),
            BlockStateRandomizer.CODEC.optionalFieldOf("pillar_state_randomizer").forGetter(config -> config.pillarRandomizer)
         )
         .apply(instance, instance.stable(PillarProcessor::new))
   );
   public final Map<BlockState, BlockState> pillarTriggerAndReplacementBlocks;
   public final Optional<BlockState> originalReplacedBlock;
   public final Identifier processorList;
   public final Direction direction;
   public final int pillarLength;
   public final boolean forcePlacement;
   public final Optional<BlockStateRandomizer> pillarRandomizer;

   private PillarProcessor(
      Map<BlockState, BlockState> pillarTriggerAndReplacementBlocks,
      Identifier processorList,
      Direction direction,
      Optional<BlockState> originalReplacedBlock,
      int pillarLength,
      boolean forcePlacement,
      Optional<BlockStateRandomizer> pillarRandomizer
   ) {
      this.pillarTriggerAndReplacementBlocks = pillarTriggerAndReplacementBlocks;
      this.processorList = processorList;
      this.direction = direction;
      this.originalReplacedBlock = originalReplacedBlock;
      this.pillarLength = pillarLength;
      this.forcePlacement = forcePlacement;
      this.pillarRandomizer = pillarRandomizer;
   }

   public StructureBlockInfo processBlock(
      LevelReader levelReader,
      BlockPos targetPosition,
      BlockPos referencePos,
      BlockPos templateRelativePos,
      StructureBlockInfo processedBlockInfo,
      StructurePlaceSettings structurePlacementData
   ) {
      BlockState blockState = processedBlockInfo.state();
      if (!this.pillarTriggerAndReplacementBlocks.containsKey(blockState)) {
         return processedBlockInfo;
      }

      BlockPos worldPos = processedBlockInfo.pos();
      BlockState replacementState = this.pillarTriggerAndReplacementBlocks.get(blockState);
      BlockState originalReplacementState = this.originalReplacedBlock.orElse(replacementState);
      MutableBlockPos currentPos = new MutableBlockPos().set(worldPos);
      StructureProcessorList structureProcessorList = null;
      if (this.processorList != null && !this.processorList.equals(EMPTY_RL)) {
         structureProcessorList = levelReader.registryAccess()
            .lookupOrThrow(Registries.PROCESSOR_LIST)
            .get(ResourceKey.create(Registries.PROCESSOR_LIST, this.processorList))
            .<StructureProcessorList>map(Holder::value)
            .orElse(null);
      }

      if (levelReader instanceof WorldGenRegion worldGenRegion
         && !worldGenRegion.getCenter().equals(new ChunkPos(currentPos.getX() >> 4, currentPos.getZ() >> 4))) {
         return getReturnBlock(worldPos, originalReplacementState);
      } else {
         int terrainY = Integer.MIN_VALUE;
         if (this.direction == Direction.DOWN && !this.forcePlacement) {
            terrainY = GeneralUtils.getFirstLandYFromPos(levelReader, worldPos);
            if (terrainY <= levelReader.getMinY() && this.pillarLength + 2 >= worldPos.getY() - levelReader.getMinY()) {
               return getReturnBlock(worldPos, originalReplacementState);
            }
         }

         for (BlockState currentBlock = levelReader.getBlockState(worldPos.relative(this.direction));
            this.forcePlacement && currentBlock.getBlock().defaultDestroyTime() >= 0.0F || !currentBlock.canOcclude();
            currentBlock = levelReader.getBlockState(currentPos)
         ) {
            if (!this.forcePlacement && currentPos.getY() < terrainY
               || levelReader.isOutsideBuildHeight(currentPos.getY())
               || !currentPos.closerThan(worldPos, this.pillarLength)) {
               break;
            }

            BlockState fillState = this.pillarRandomizer.isPresent()
               ? this.pillarRandomizer.get().get(structurePlacementData.getRandom(currentPos), currentPos.getY())
               : replacementState;
            BlockPos pillarTemplateRelativePos = currentPos.subtract(worldPos).offset(targetPosition);
            StructureBlockInfo newPillarState = new StructureBlockInfo(currentPos.immutable(), fillState, null);
            if (structureProcessorList != null) {
               for (StructureProcessor processor : structureProcessorList.list()) {
                  if (newPillarState == null) {
                     break;
                  }

                  newPillarState = processor.processBlock(
                     levelReader, targetPosition, referencePos, pillarTemplateRelativePos, newPillarState, structurePlacementData
                  );
               }
            }

            if (newPillarState != null) {
               levelReader.getChunk(currentPos).setBlockState(currentPos, newPillarState.state(), 2);
            }

            currentPos.move(this.direction);
         }

         return getReturnBlock(worldPos, originalReplacementState);
      }
   }

   private static StructureBlockInfo getReturnBlock(BlockPos worldPos, BlockState originalReplacementState) {
      return originalReplacementState != null && !originalReplacementState.is(Blocks.STRUCTURE_VOID)
         ? new StructureBlockInfo(worldPos, originalReplacementState, null)
         : null;
   }

   public MapCodec<PillarProcessor> codec() {
      return MAP_CODEC;
   }
}
