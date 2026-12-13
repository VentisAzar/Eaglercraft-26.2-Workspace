package com.finndog.moogs_structures.world.processors;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class TrialSpawnerRandomizingProcessor implements StructureProcessor {
   public static final MapCodec<TrialSpawnerRandomizingProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Identifier.CODEC.fieldOf("normal_config").forGetter(p -> p.normalConfig),
            Identifier.CODEC.optionalFieldOf("ominous_config").forGetter(p -> p.ominousConfig)
         )
         .apply(instance, instance.stable(TrialSpawnerRandomizingProcessor::new))
   );
   public final Identifier normalConfig;
   public final Optional<Identifier> ominousConfig;

   private TrialSpawnerRandomizingProcessor(Identifier normalConfig, Optional<Identifier> ominousConfig) {
      this.normalConfig = normalConfig;
      this.ominousConfig = ominousConfig;
   }

   public StructureBlockInfo processBlock(
      LevelReader worldView,
      BlockPos targetPosition,
      BlockPos referencePos,
      BlockPos templateRelativePos,
      StructureBlockInfo processedBlockInfo,
      StructurePlaceSettings structurePlacementData
   ) {
      if (!(processedBlockInfo.state().getBlock() instanceof TrialSpawnerBlock)) {
         return processedBlockInfo;
      }

      CompoundTag existing = processedBlockInfo.nbt();
      CompoundTag newNbt = existing != null ? existing.copy() : new CompoundTag();
      newNbt.remove("server_data");
      newNbt.remove("shared_data");
      newNbt.remove("spawn_data");
      newNbt.remove("cooldown_end_at_tick");
      newNbt.remove("next_mob_spawns_at");
      newNbt.putString("normal_config", this.normalConfig.toString());
      if (this.ominousConfig.isPresent()) {
         newNbt.putString("ominous_config", this.ominousConfig.get().toString());
      }

      return new StructureBlockInfo(processedBlockInfo.pos(), processedBlockInfo.state(), newNbt);
   }

   public MapCodec<TrialSpawnerRandomizingProcessor> codec() {
      return MAP_CODEC;
   }
}
