package com.finndog.moogs_structures.world.processors;

import com.finndog.moogs_structures.utils.GeneralUtils;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureEntityInfo;

public class EquipArmorStandProcessor extends StructureEntityProcessor {
   public static final MapCodec<EquipArmorStandProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.mapPair(EquipArmorStandProcessor.ArmorSet.CODEC.fieldOf("armor"), Codec.intRange(1, Integer.MAX_VALUE).fieldOf("weight"))
               .codec()
               .listOf()
               .fieldOf("armor_sets")
               .forGetter(p -> p.weightedSets)
         )
         .apply(instance, instance.stable(EquipArmorStandProcessor::new))
   );
   public final List<Pair<EquipArmorStandProcessor.ArmorSet, Integer>> weightedSets;

   private EquipArmorStandProcessor(List<Pair<EquipArmorStandProcessor.ArmorSet, Integer>> weightedSets) {
      this.weightedSets = weightedSets;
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
      if (nbt == null || !nbt.getString("id").map("minecraft:armor_stand"::equals).orElse(false)) {
         return globalEntityInfo;
      }

      if (this.weightedSets.isEmpty()) {
         return globalEntityInfo;
      }

      RandomSource random = structurePlaceSettings.getRandom(globalEntityInfo.blockPos);
      EquipArmorStandProcessor.ArmorSet set = GeneralUtils.getRandomEntry(this.weightedSets, random);
      if (set == null) {
         return globalEntityInfo;
      }

      CompoundTag newNbt = nbt.copy();
      CompoundTag equipment = new CompoundTag();
      set.feet().ifPresent(tag -> equipment.put("feet", tag));
      set.legs().ifPresent(tag -> equipment.put("legs", tag));
      set.chest().ifPresent(tag -> equipment.put("chest", tag));
      set.head().ifPresent(tag -> equipment.put("head", tag));
      newNbt.put("equipment", equipment);
      return new StructureEntityInfo(globalEntityInfo.pos, globalEntityInfo.blockPos, newNbt);
   }

   public MapCodec<EquipArmorStandProcessor> codec() {
      return MAP_CODEC;
   }

   public record ArmorSet(Optional<CompoundTag> head, Optional<CompoundTag> chest, Optional<CompoundTag> legs, Optional<CompoundTag> feet) {
      private static final Codec<CompoundTag> ITEM_CODEC = EnchantmentsSchemaCompatCodec.wrap(CompoundTag.CODEC);
      public static final Codec<EquipArmorStandProcessor.ArmorSet> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               ITEM_CODEC.optionalFieldOf("head").forGetter(EquipArmorStandProcessor.ArmorSet::head),
               ITEM_CODEC.optionalFieldOf("chest").forGetter(EquipArmorStandProcessor.ArmorSet::chest),
               ITEM_CODEC.optionalFieldOf("legs").forGetter(EquipArmorStandProcessor.ArmorSet::legs),
               ITEM_CODEC.optionalFieldOf("feet").forGetter(EquipArmorStandProcessor.ArmorSet::feet)
            )
            .apply(instance, EquipArmorStandProcessor.ArmorSet::new)
      );
   }
}
