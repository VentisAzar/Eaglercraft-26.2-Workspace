package net.caffeinemc.mods.lithium.common.world.interests;

import java.util.Iterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;

public interface PointOfInterestSetExtended {
   void lithium$collectMatchingPoints(Predicate<Holder<PoiType>> var1, Occupancy var2, Consumer<PoiRecord> var3);

   default PoiRecord lithium$getL2ClosestMatchingPoint(BlockPos center, Predicate<Holder<PoiType>> typeFilter, Occupancy status) {
      return this.lithium$getL2ClosestMatchingPoint(center, typeFilter, status.getTest());
   }

   PoiRecord lithium$getL2ClosestMatchingPoint(BlockPos var1, Predicate<Holder<PoiType>> var2, Predicate<? super PoiRecord> var3);

   default void lithium$collectMatchingPointsL2Limited(
      BlockPos center, long maxDistanceSq, Predicate<Holder<PoiType>> typeFilter, Occupancy status, Consumer<PoiRecord> consumer, int limit
   ) {
      this.lithium$collectMatchingPointsL2Limited(center, maxDistanceSq, typeFilter, status.getTest(), consumer, limit);
   }

   void lithium$collectMatchingPointsL2Limited(
      BlockPos var1, long var2, Predicate<Holder<PoiType>> var4, Predicate<? super PoiRecord> var5, Consumer<PoiRecord> var6, int var7
   );

   PoiRecord lithium$getFirstMatchingPoint(BlockPos var1, long var2, Predicate<Holder<PoiType>> var4, Predicate<BlockPos> var5, Occupancy var6);

   PoiRecord lithium$getAt(BlockPos var1);

   Iterator<PoiRecord> lithium$iterate(Predicate<Holder<PoiType>> var1);
}
