package dev.worldgen.lithostitched.impl.worldgen.processor;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.lithostitched.Lithostitched;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class UnboundReferenceProcessor implements StructureProcessor {
   public static final MapCodec<UnboundReferenceProcessor> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ResourceKey.codec(Registries.PROCESSOR_LIST).fieldOf("name").forGetter(UnboundReferenceProcessor::name))
         .apply(instance, UnboundReferenceProcessor::new)
   );
   private final ResourceKey<StructureProcessorList> name;

   private UnboundReferenceProcessor(ResourceKey<StructureProcessorList> name) {
      this.name = name;
   }

   public static UnboundReferenceProcessor of(String name) {
      return new UnboundReferenceProcessor(key(Lithostitched.id(name)));
   }

   private static ResourceKey<StructureProcessorList> key(Identifier identifier) {
      return ResourceKey.create(Registries.PROCESSOR_LIST, identifier);
   }

   public ResourceKey<StructureProcessorList> name() {
      return this.name;
   }

   public StructureBlockInfo processBlock(
      LevelReader levelReader, BlockPos pos, BlockPos pivot, BlockPos relative, StructureBlockInfo absolute, StructurePlaceSettings settings
   ) {
      StructureBlockInfo processedBlock = absolute;
      Registry<StructureProcessorList> registry = Lithostitched.registry(levelReader.registryAccess(), Registries.PROCESSOR_LIST);
      Optional<StructureProcessorList> list = registry.getOptional(this.name);
      if (list.isPresent()) {
         for (StructureProcessor processor : list.get().list()) {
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
