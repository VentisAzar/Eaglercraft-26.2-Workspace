package dev.worldgen.lithostitched.impl.worldgen.processor;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public record ReferenceStructureProcessor(HolderSet<StructureProcessorList> processorLists) implements StructureProcessor {
   public static final MapCodec<ReferenceStructureProcessor> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            RegistryCodecs.homogeneousList(Registries.PROCESSOR_LIST, StructureProcessorType.DIRECT_CODEC)
               .fieldOf("processor_lists")
               .forGetter(ReferenceStructureProcessor::processorLists)
         )
         .apply(instance, ReferenceStructureProcessor::new)
   );

   public StructureBlockInfo processBlock(
      LevelReader levelReader, BlockPos pos, BlockPos pivot, BlockPos relative, StructureBlockInfo absolute, StructurePlaceSettings settings
   ) {
      StructureBlockInfo processedBlock = absolute;

      for (Holder<StructureProcessorList> processorList : this.processorLists) {
         for (StructureProcessor processor : ((StructureProcessorList)processorList.value()).list()) {
            processedBlock = processor.processBlock(levelReader, pos, pivot, relative, processedBlock, settings);
            if (processedBlock == null) {
               return null;
            }
         }
      }

      return processedBlock;
   }

   public MapCodec<? extends StructureProcessor> codec() {
      return CODEC;
   }
}
