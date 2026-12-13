package dev.worldgen.lithostitched.impl.worldgen.processor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.lithostitched.api.util.WeightedHolderSet;
import dev.worldgen.lithostitched.api.worldgen.processor.RandomSettings;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public record ApplyRandomStructureProcessor(WeightedHolderSet<StructureProcessorList> processorLists, RandomSettings randomSettings)
   implements StructureProcessor {
   private static final Codec<HolderSet<StructureProcessorList>> SET_CODEC = RegistryCodecs.homogeneousList(
      Registries.PROCESSOR_LIST, StructureProcessorType.DIRECT_CODEC
   );
   public static final MapCodec<ApplyRandomStructureProcessor> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            WeightedHolderSet.codec(SET_CODEC, StructureProcessorType.LIST_CODEC)
               .fieldOf("processor_lists")
               .forGetter(ApplyRandomStructureProcessor::processorLists),
            RandomSettings.CODEC.fieldOf("mode").forGetter(ApplyRandomStructureProcessor::randomSettings)
         )
         .apply(instance, ApplyRandomStructureProcessor::new)
   );

   public StructureBlockInfo processBlock(
      LevelReader levelReader, BlockPos pos, BlockPos pivot, BlockPos relative, StructureBlockInfo absolute, StructurePlaceSettings settings
   ) {
      if (levelReader instanceof WorldGenLevel level) {
         RandomSource random = this.randomSettings.create(level, pos, pivot, absolute);
         Optional<Holder<StructureProcessorList>> processorList = this.processorLists.getRandom(random);
         if (processorList.isPresent()) {
            StructureBlockInfo processedBlock = absolute;

            for (StructureProcessor processor : ((StructureProcessorList)processorList.get().value()).list()) {
               processedBlock = processor.processBlock(levelReader, pos, pivot, relative, processedBlock, settings);
               if (processedBlock == null) {
                  break;
               }
            }

            return processedBlock;
         }
      }

      return absolute;
   }

   public MapCodec<? extends StructureProcessor> codec() {
      return CODEC;
   }
}
