package com.finndog.moogs_structures.world.processors;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.finndog.moogs_structures.utils.GeneralUtils;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class RandomReplaceWithPropertiesProcessor implements StructureProcessor {
   public static final MapCodec<RandomReplaceWithPropertiesProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("input_block").forGetter(config -> config.inputBlock),
            BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("output_block").forGetter(config -> config.outputBlock),
            BuiltInRegistries.BLOCK.byNameCodec().listOf().optionalFieldOf("output_blocks", ImmutableList.of()).forGetter(config -> config.outputBlocks),
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(config -> config.probability)
         )
         .apply(instance, instance.stable(RandomReplaceWithPropertiesProcessor::new))
   );
   private final Block inputBlock;
   private final Optional<Block> outputBlock;
   private final List<Block> outputBlocks;
   private final float probability;

   public RandomReplaceWithPropertiesProcessor(Block inputBlock, Optional<Block> outputBlock, List<Block> outputBlocks, float probability) {
      this.inputBlock = inputBlock;
      this.outputBlock = outputBlock;
      this.outputBlocks = outputBlocks;
      this.probability = probability;
   }

   public StructureBlockInfo processBlock(
      LevelReader worldReader,
      BlockPos targetPosition,
      BlockPos referencePos,
      BlockPos templateRelativePos,
      StructureBlockInfo processedBlockInfo,
      StructurePlaceSettings settings
   ) {
      if (processedBlockInfo.state().getBlock() == this.inputBlock) {
         BlockPos worldPos = processedBlockInfo.pos();
         RandomSource random = RandomSource.create();
         int offSet = settings.getProcessors().indexOf(this) + 1;
         random.setSeed(worldPos.asLong() * worldPos.asLong() * offSet);
         if (random.nextFloat() < this.probability) {
            if (this.outputBlock.isPresent()) {
               BlockState newBlockState = this.outputBlock.get().defaultBlockState();
               newBlockState = GeneralUtils.copyBlockProperties(processedBlockInfo.state(), newBlockState);
               return new StructureBlockInfo(processedBlockInfo.pos(), newBlockState, processedBlockInfo.nbt());
            }

            if (!this.outputBlocks.isEmpty()) {
               BlockState newBlockState = this.outputBlocks.get(random.nextInt(this.outputBlocks.size())).defaultBlockState();
               newBlockState = GeneralUtils.copyBlockProperties(processedBlockInfo.state(), newBlockState);
               return new StructureBlockInfo(processedBlockInfo.pos(), newBlockState, processedBlockInfo.nbt());
            }

            MoogsStructuresCommon.LOGGER
               .warn("Moogs Structures: moogs_structures:random_replace_with_properties_processor in a processor file has no replacement block of any kind.");
         }
      }

      return processedBlockInfo;
   }

   public MapCodec<RandomReplaceWithPropertiesProcessor> codec() {
      return MAP_CODEC;
   }
}
