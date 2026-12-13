package net.caffeinemc.mods.lithium.common.world.interests;

import java.util.BitSet;
import java.util.Optional;
import java.util.function.Predicate;
import net.caffeinemc.mods.lithium.common.util.functions.FunLongAnd5;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;

public interface RegionBasedStorageSectionExtended<R> {
   <S, T, U> U lithium$getFirstInRangeInChunkColumn(
      int var1,
      int var2,
      long var3,
      BlockPos var5,
      long var6,
      FunLongAnd5<R, BlockPos, Predicate<Holder<S>>, Predicate<BlockPos>, T, U> var8,
      Predicate<Holder<S>> var9,
      Predicate<BlockPos> var10,
      T var11
   );

   Iterable<R> lithium$getInChunkColumn(int var1, int var2);

   BitSet lithium$getNonEmptyPOISections(int var1, int var2);

   int lithium$getChunkYMin();

   int lithium$getChunkYMaxInclusive();

   Optional<R> lithium$getElementAt(long var1);
}
