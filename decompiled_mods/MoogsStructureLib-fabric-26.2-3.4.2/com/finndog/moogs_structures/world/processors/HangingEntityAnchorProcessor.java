package com.finndog.moogs_structures.world.processors;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureEntityInfo;

public class HangingEntityAnchorProcessor extends StructureEntityProcessor {
   public static final HangingEntityAnchorProcessor INSTANCE = new HangingEntityAnchorProcessor();
   public static final MapCodec<HangingEntityAnchorProcessor> MAP_CODEC = MapCodec.unit(() -> INSTANCE);
   private static final Set<String> ANCHORED_ENTITY_IDS = Set.of(
      "minecraft:item_frame", "minecraft:glow_item_frame", "minecraft:painting", "minecraft:leash_knot"
   );
   private static final String ANCHOR_KEY = "block_pos";

   private HangingEntityAnchorProcessor() {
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
      CompoundTag nbt = globalEntityInfo.nbt;
      if (nbt == null) {
         return globalEntityInfo;
      }

      String id = nbt.getString("id").orElse("");
      if (!ANCHORED_ENTITY_IDS.contains(id) && !nbt.contains("block_pos")) {
         return globalEntityInfo;
      }

      BlockPos anchor = globalEntityInfo.blockPos;
      CompoundTag newNbt = nbt.copy();
      BlockPos.CODEC.encodeStart(NbtOps.INSTANCE, anchor).result().ifPresent(encoded -> newNbt.put("block_pos", encoded));
      return new StructureEntityInfo(globalEntityInfo.pos, globalEntityInfo.blockPos, newNbt);
   }

   public MapCodec<HangingEntityAnchorProcessor> codec() {
      return MAP_CODEC;
   }
}
