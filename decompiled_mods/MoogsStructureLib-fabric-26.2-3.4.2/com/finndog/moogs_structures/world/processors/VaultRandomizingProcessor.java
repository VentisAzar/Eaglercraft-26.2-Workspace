package com.finndog.moogs_structures.world.processors;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class VaultRandomizingProcessor implements StructureProcessor {
   private static final Identifier DEFAULT_KEY = Identifier.parse("minecraft:trial_key");
   private static final Identifier DEFAULT_OMINOUS_KEY = Identifier.parse("minecraft:ominous_trial_key");
   public static final MapCodec<VaultRandomizingProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Identifier.CODEC.fieldOf("loot_table").forGetter(p -> p.lootTable),
            Identifier.CODEC.optionalFieldOf("ominous_loot_table").forGetter(p -> p.ominousLootTable),
            Identifier.CODEC.optionalFieldOf("key_item", DEFAULT_KEY).forGetter(p -> p.keyItem),
            Identifier.CODEC.optionalFieldOf("ominous_key_item", DEFAULT_OMINOUS_KEY).forGetter(p -> p.ominousKeyItem)
         )
         .apply(instance, instance.stable(VaultRandomizingProcessor::new))
   );
   public final Identifier lootTable;
   public final Optional<Identifier> ominousLootTable;
   public final Identifier keyItem;
   public final Identifier ominousKeyItem;

   private VaultRandomizingProcessor(Identifier lootTable, Optional<Identifier> ominousLootTable, Identifier keyItem, Identifier ominousKeyItem) {
      this.lootTable = lootTable;
      this.ominousLootTable = ominousLootTable;
      this.keyItem = keyItem;
      this.ominousKeyItem = ominousKeyItem;
   }

   public StructureBlockInfo processBlock(
      LevelReader worldView,
      BlockPos targetPosition,
      BlockPos referencePos,
      BlockPos templateRelativePos,
      StructureBlockInfo processedBlockInfo,
      StructurePlaceSettings structurePlacementData
   ) {
      BlockState state = processedBlockInfo.state();
      if (!(state.getBlock() instanceof VaultBlock)) {
         return processedBlockInfo;
      }

      boolean ominous = (Boolean)state.getValue(BlockStateProperties.OMINOUS);
      Identifier chosenLoot = ominous ? this.ominousLootTable.orElse(this.lootTable) : this.lootTable;
      Identifier chosenKey = ominous ? this.ominousKeyItem : this.keyItem;
      CompoundTag existing = processedBlockInfo.nbt();
      CompoundTag newNbt = existing != null ? existing.copy() : new CompoundTag();
      newNbt.remove("server_data");
      newNbt.remove("shared_data");
      CompoundTag config = newNbt.getCompoundOrEmpty("config").copy();
      config.putString("loot_table", chosenLoot.toString());
      CompoundTag keyItemTag = new CompoundTag();
      keyItemTag.putString("id", chosenKey.toString());
      keyItemTag.putInt("count", 1);
      config.put("key_item", keyItemTag);
      newNbt.put("config", config);
      return new StructureBlockInfo(processedBlockInfo.pos(), state, newNbt);
   }

   public MapCodec<VaultRandomizingProcessor> codec() {
      return MAP_CODEC;
   }
}
