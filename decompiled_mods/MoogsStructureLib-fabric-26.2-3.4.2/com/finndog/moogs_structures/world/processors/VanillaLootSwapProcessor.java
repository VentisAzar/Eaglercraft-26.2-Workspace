package com.finndog.moogs_structures.world.processors;

import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureEntityInfo;

public class VanillaLootSwapProcessor extends StructureEntityProcessor {
   public static final MapCodec<VanillaLootSwapProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.STRING.fieldOf("modid").forGetter(p -> p.modid),
            Codec.STRING.fieldOf("vanilla_key").forGetter(p -> p.vanillaKey),
            Codec.unboundedMap(Identifier.CODEC, Identifier.CODEC).fieldOf("loot_table_mapping").forGetter(p -> p.lootTableMapping),
            Codec.STRING.optionalFieldOf("seed_strategy", "preserve").forGetter(p -> p.seedStrategy)
         )
         .apply(instance, instance.stable(VanillaLootSwapProcessor::new))
   );
   private final String modid;
   private final String vanillaKey;
   private final Map<Identifier, Identifier> lootTableMapping;
   private final String seedStrategy;

   private VanillaLootSwapProcessor(String modid, String vanillaKey, Map<Identifier, Identifier> lootTableMapping, String seedStrategy) {
      this.modid = modid;
      this.vanillaKey = vanillaKey;
      this.lootTableMapping = lootTableMapping;
      this.seedStrategy = seedStrategy;
   }

   public StructureBlockInfo processBlock(
      LevelReader worldReader,
      BlockPos targetPosition,
      BlockPos referencePos,
      BlockPos templateRelativePos,
      StructureBlockInfo processedBlockInfo,
      StructurePlaceSettings settings
   ) {
      CompoundTag nbt = processedBlockInfo.nbt();
      if (nbt == null) {
         return processedBlockInfo;
      }

      Optional<String> lootTable = nbt.getString("LootTable");
      if (lootTable.isEmpty()) {
         return processedBlockInfo;
      }

      Identifier current = Identifier.tryParse(lootTable.get());
      Identifier target = current == null ? null : this.lootTableMapping.get(current);
      if (target != null && ReplaceVanillaManager.isEnabled(this.modid, this.vanillaKey)) {
         CompoundTag newNbt = nbt.copy();
         newNbt.putString("LootTable", target.toString());
         switch (this.seedStrategy) {
            case "randomize":
               newNbt.putLong("LootTableSeed", settings.getRandom(processedBlockInfo.pos()).nextLong());
               break;
            case "clear":
               newNbt.remove("LootTableSeed");
         }

         return new StructureBlockInfo(processedBlockInfo.pos(), processedBlockInfo.state(), newNbt);
      } else {
         return processedBlockInfo;
      }
   }

   @Override
   public StructureEntityInfo processEntity(
      ServerLevelAccessor serverLevelAccessor,
      BlockPos structurePiecePos,
      BlockPos structurePieceBottomCenterPos,
      StructureEntityInfo localEntityInfo,
      StructureEntityInfo globalEntityInfo,
      StructurePlaceSettings structurePlaceSettings
   ) {
      if (globalEntityInfo.nbt == null) {
         return globalEntityInfo;
      }

      StructureBlockInfo asBlock = new StructureBlockInfo(globalEntityInfo.blockPos, Blocks.AIR.defaultBlockState(), globalEntityInfo.nbt);
      StructureBlockInfo swapped = this.processBlock(
         serverLevelAccessor, structurePiecePos, structurePieceBottomCenterPos, globalEntityInfo.blockPos, asBlock, structurePlaceSettings
      );
      return swapped != asBlock && swapped != null ? new StructureEntityInfo(globalEntityInfo.pos, globalEntityInfo.blockPos, swapped.nbt()) : globalEntityInfo;
   }

   public MapCodec<VanillaLootSwapProcessor> codec() {
      return MAP_CODEC;
   }
}
