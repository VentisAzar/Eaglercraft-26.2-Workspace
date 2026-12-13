package dev.worldgen.lithostitched.impl.worldgen.processor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class DiscardInputProcessor implements StructureProcessor {
   public static final DiscardInputProcessor INSTANCE = new DiscardInputProcessor();
   public static final MapCodec<DiscardInputProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

   public StructureBlockInfo processBlock(
      LevelReader levelReader, BlockPos pos, BlockPos pivot, BlockPos relative, StructureBlockInfo absolute, StructurePlaceSettings settings
   ) {
      return null;
   }

   public MapCodec<? extends StructureProcessor> codec() {
      return CODEC;
   }
}
