package net.choicetheorem.ctov.worldgen.processor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.choicetheorem.ctov.utils.PlatformHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class ModularCompatProcessor implements StructureProcessor {
   private static final String CODEC_FIELD_MOD_ID = "modid";
   private static final String CODEC_FIELD_REFERENCE = "reference";
   public static final MapCodec<ModularCompatProcessor> CODEC = RecordCodecBuilder.mapCodec(
      inst -> inst.group(Codec.STRING.fieldOf("modid").forGetter(p -> p.modId), Identifier.CODEC.fieldOf("reference").forGetter(p -> p.compatProcessorListId))
         .apply(inst, ModularCompatProcessor::new)
   );
   private final String modId;
   private final Identifier compatProcessorListId;

   public ModularCompatProcessor(String modid, Identifier compatList) {
      this.modId = modid;
      this.compatProcessorListId = compatList;
   }

   public StructureBlockInfo processBlock(
      LevelReader level, BlockPos offset, BlockPos pos, BlockPos pivot, StructureBlockInfo blockInfo, StructurePlaceSettings settings
   ) {
      return !PlatformHelper.isModLoaded(this.modId) ? blockInfo : this.applyCompatProcessorList(level, offset, pos, pivot, blockInfo, settings);
   }

   private StructureBlockInfo applyCompatProcessorList(
      LevelReader level, BlockPos offset, BlockPos pos, BlockPos pivot, StructureBlockInfo originalBlockInfo, StructurePlaceSettings settings
   ) {
      ResourceKey<StructureProcessorList> processorListKey = ResourceKey.create(Registries.PROCESSOR_LIST, this.compatProcessorListId);
      return level.registryAccess().lookup(Registries.PROCESSOR_LIST).flatMap(registry -> registry.get(processorListKey)).map(holder -> {
         StructureBlockInfo current = originalBlockInfo;

         for (StructureProcessor processor : ((StructureProcessorList)holder.value()).list()) {
            current = processor.processBlock(level, offset, pos, pivot, current, settings);
            if (current == null) {
               break;
            }
         }

         return current;
      }).orElse(originalBlockInfo);
   }

   public MapCodec<? extends StructureProcessor> codec() {
      return CODEC;
   }
}
