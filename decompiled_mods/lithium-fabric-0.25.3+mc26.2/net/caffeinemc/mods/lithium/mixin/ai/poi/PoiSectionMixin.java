package net.caffeinemc.mods.lithium.mixin.ai.poi;

import com.google.common.collect.AbstractIterator;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.caffeinemc.mods.lithium.common.util.Distances;
import net.caffeinemc.mods.lithium.common.world.interests.PointOfInterestSetExtended;
import net.caffeinemc.mods.lithium.common.world.interests.iterator.SinglePointOfInterestTypeFilter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PoiSection.class)
public abstract class PoiSectionMixin implements PointOfInterestSetExtended {
   @Mutable
   @Shadow
   @Final
   private Map<Holder<PoiType>, Set<PoiRecord>> byType;

   @Shadow
   protected abstract Optional<PoiRecord> getPoiRecord(BlockPos var1);

   @Override
   public void lithium$collectMatchingPoints(Predicate<Holder<PoiType>> type, Occupancy status, Consumer<PoiRecord> consumer) {
      if (type instanceof SinglePointOfInterestTypeFilter) {
         this.collectWithSingleTypeFilter(((SinglePointOfInterestTypeFilter)type).getType(), status, consumer);
      } else {
         this.collectWithDynamicTypeFilter(type, status, consumer);
      }
   }

   @Override
   public PoiRecord lithium$getL2ClosestMatchingPoint(BlockPos center, Predicate<Holder<PoiType>> typeFilter, Predicate<? super PoiRecord> poiPredicate) {
      return typeFilter instanceof SinglePointOfInterestTypeFilter singleTypeFilter
         ? this.getL2ClosestMatchingPoint(center, singleTypeFilter.getType(), poiPredicate)
         : this.getL2ClosestMatchingPoint(center, typeFilter, poiPredicate);
   }

   @Unique
   private PoiRecord getL2ClosestMatchingPoint(BlockPos center, Holder<PoiType> type, Predicate<? super PoiRecord> poiPredicate) {
      Set<PoiRecord> poiRecords = this.byType.get(type);
      if (poiRecords != null && !poiRecords.isEmpty()) {
         PoiRecord closest = null;
         long closestDistanceSq = Long.MAX_VALUE;

         for (PoiRecord poiRecord : poiRecords) {
            long distanceSq = Distances.distanceSq(center, poiRecord.getPos());
            if (distanceSq < closestDistanceSq && poiPredicate.test(poiRecord)) {
               closestDistanceSq = distanceSq;
               closest = poiRecord;
            }
         }

         return closest;
      } else {
         return null;
      }
   }

   @Unique
   private PoiRecord getL2ClosestMatchingPoint(BlockPos center, Predicate<Holder<PoiType>> typeFilter, Predicate<? super PoiRecord> poiPredicate) {
      PoiRecord closest = null;
      long closestDistanceSq = Long.MAX_VALUE;

      for (Entry<Holder<PoiType>, Set<PoiRecord>> entry : this.byType.entrySet()) {
         if (typeFilter.test(entry.getKey()) && !entry.getValue().isEmpty()) {
            for (PoiRecord poiRecord : entry.getValue()) {
               long distanceSq = Distances.distanceSq(center, poiRecord.getPos());
               if (distanceSq < closestDistanceSq && poiPredicate.test(poiRecord)) {
                  closestDistanceSq = distanceSq;
                  closest = poiRecord;
               }
            }
         }
      }

      return closest;
   }

   @Override
   public void lithium$collectMatchingPointsL2Limited(
      BlockPos center,
      long maxDistanceSq,
      Predicate<Holder<PoiType>> typeFilter,
      Predicate<? super PoiRecord> poiPredicate,
      Consumer<PoiRecord> consumer,
      int limit
   ) {
      if (typeFilter instanceof SinglePointOfInterestTypeFilter singleTypeFilter) {
         this.collectMatchingPointsL2Limited(center, maxDistanceSq, singleTypeFilter.getType(), poiPredicate, consumer, limit);
      } else {
         this.collectMatchingPointsL2Limited(center, maxDistanceSq, typeFilter, poiPredicate, consumer, limit);
      }
   }

   @Unique
   private void collectMatchingPointsL2Limited(
      BlockPos center, long maxDistanceSq, Holder<PoiType> type, Predicate<? super PoiRecord> poiPredicate, Consumer<PoiRecord> consumer, int limit
   ) {
      Set<PoiRecord> poiRecords = this.byType.get(type);
      if (poiRecords != null && !poiRecords.isEmpty()) {
         for (PoiRecord poiRecord : poiRecords) {
            long distanceSq = Distances.distanceSq(center, poiRecord.getPos());
            if (distanceSq <= maxDistanceSq && poiPredicate.test(poiRecord)) {
               consumer.accept(poiRecord);
               if (--limit == 0) {
                  return;
               }
            }
         }
      }
   }

   @Unique
   private void collectMatchingPointsL2Limited(
      BlockPos center,
      long maxDistanceSq,
      Predicate<Holder<PoiType>> typeFilter,
      Predicate<? super PoiRecord> poiPredicate,
      Consumer<PoiRecord> consumer,
      int limit
   ) {
      for (Entry<Holder<PoiType>, Set<PoiRecord>> entry : this.byType.entrySet()) {
         if (typeFilter.test(entry.getKey()) && !entry.getValue().isEmpty()) {
            for (PoiRecord poiRecord : entry.getValue()) {
               long distanceSq = Distances.distanceSq(center, poiRecord.getPos());
               if (distanceSq <= maxDistanceSq && poiPredicate.test(poiRecord)) {
                  consumer.accept(poiRecord);
                  if (--limit == 0) {
                     return;
                  }
               }
            }
         }
      }
   }

   @Override
   public PoiRecord lithium$getFirstMatchingPoint(
      BlockPos pos, long maxDistSq, Predicate<Holder<PoiType>> typeFilter, Predicate<BlockPos> posPredicate, Occupancy status
   ) {
      return typeFilter instanceof SinglePointOfInterestTypeFilter singleTypeFilter
         ? this.getFirstMatchingPoint(pos, maxDistSq, singleTypeFilter.getType(), posPredicate, status)
         : this.getFirstMatchingPoint(pos, maxDistSq, typeFilter, posPredicate, status);
   }

   @Unique
   private PoiRecord getFirstMatchingPoint(BlockPos pos, long maxDistSq, Holder<PoiType> type, Predicate<BlockPos> posPredicate, Occupancy status) {
      Set<PoiRecord> poiRecords = this.byType.get(type);
      if (poiRecords != null && !poiRecords.isEmpty()) {
         Predicate<? super PoiRecord> statusPredicate = status.getTest();

         for (PoiRecord poiRecord : poiRecords) {
            long distanceSq = Distances.distanceSq(pos, poiRecord.getPos());
            if (distanceSq <= maxDistSq && posPredicate.test(poiRecord.getPos()) && statusPredicate.test(poiRecord)) {
               return poiRecord;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Unique
   private PoiRecord getFirstMatchingPoint(
      BlockPos pos, long maxDistSq, Predicate<Holder<PoiType>> typeFilter, Predicate<BlockPos> posPredicate, Occupancy status
   ) {
      Predicate<? super PoiRecord> statusPredicate = status.getTest();

      for (Entry<Holder<PoiType>, Set<PoiRecord>> entry : this.byType.entrySet()) {
         if (typeFilter.test(entry.getKey()) && !entry.getValue().isEmpty()) {
            for (PoiRecord poiRecord : entry.getValue()) {
               long distanceSq = Distances.distanceSq(pos, poiRecord.getPos());
               if (distanceSq <= maxDistSq && posPredicate.test(poiRecord.getPos()) && statusPredicate.test(poiRecord)) {
                  return poiRecord;
               }
            }
         }
      }

      return null;
   }

   @Unique
   private void collectWithDynamicTypeFilter(Predicate<Holder<PoiType>> typeFilter, Occupancy status, Consumer<PoiRecord> consumer) {
      for (Entry<Holder<PoiType>, Set<PoiRecord>> entry : this.byType.entrySet()) {
         if (typeFilter.test(entry.getKey()) && !entry.getValue().isEmpty()) {
            for (PoiRecord poi : entry.getValue()) {
               if (status.getTest().test(poi)) {
                  consumer.accept(poi);
               }
            }
         }
      }
   }

   @Unique
   private void collectWithSingleTypeFilter(Holder<PoiType> type, Occupancy status, Consumer<PoiRecord> consumer) {
      Set<PoiRecord> entries = this.byType.get(type);
      if (entries != null && !entries.isEmpty()) {
         for (PoiRecord poi : entries) {
            if (status.getTest().test(poi)) {
               consumer.accept(poi);
            }
         }
      }
   }

   @Override
   public PoiRecord lithium$getAt(BlockPos pos) {
      return this.getPoiRecord(pos).orElse(null);
   }

   @Override
   public Iterator<PoiRecord> lithium$iterate(Predicate<Holder<PoiType>> typeFilter) {
      return typeFilter instanceof SinglePointOfInterestTypeFilter singleTypeFilter
         ? this.iterateWithSingleTypeFilter(singleTypeFilter.getType())
         : this.iterateWithDynamicTypeFilter(typeFilter);
   }

   @Unique
   private Iterator<PoiRecord> iterateWithSingleTypeFilter(Holder<PoiType> type) {
      Set<PoiRecord> entries = this.byType.get(type);
      return entries != null && !entries.isEmpty() ? entries.iterator() : Collections.emptyIterator();
   }

   @Unique
   private Iterator<PoiRecord> iterateWithDynamicTypeFilter(final Predicate<Holder<PoiType>> typeFilter) {
      final Iterator<Entry<Holder<PoiType>, Set<PoiRecord>>> entryIterator = this.byType.entrySet().iterator();
      return new AbstractIterator<PoiRecord>() {
         private Iterator<PoiRecord> currentSetIterator = Collections.emptyIterator();

         protected PoiRecord computeNext() {
            while (!this.currentSetIterator.hasNext()) {
               if (!entryIterator.hasNext()) {
                  return (PoiRecord)this.endOfData();
               }

               Entry<Holder<PoiType>, Set<PoiRecord>> entry = entryIterator.next();
               if (typeFilter.test(entry.getKey())) {
                  this.currentSetIterator = entry.getValue().iterator();
               }
            }

            return this.currentSetIterator.next();
         }
      };
   }
}
