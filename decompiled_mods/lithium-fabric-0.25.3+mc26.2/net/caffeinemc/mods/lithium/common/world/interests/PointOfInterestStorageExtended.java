package net.caffeinemc.mods.lithium.common.world.interests;

import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.level.border.WorldBorder;

public interface PointOfInterestStorageExtended {
   Optional<PoiRecord> lithium$findNearestForPortalLogic(
      BlockPos var1, int var2, Holder<PoiType> var3, Occupancy var4, Predicate<PoiRecord> var5, WorldBorder var6
   );

   Optional<BlockPos> lithium$takeAt(Predicate<Holder<PoiType>> var1, BiPredicate<Holder<PoiType>, BlockPos> var2, BlockPos var3);

   Collection<Pair<Holder<PoiType>, BlockPos>> lithium$getNClosestFirstWithType(
      Predicate<Holder<PoiType>> var1, Predicate<BlockPos> var2, BlockPos var3, int var4, Occupancy var5, long var6
   );
}
