package com.ishland.c2me.opts.allocs.mixin.predicates;

import com.ishland.c2me.opts.allocs.common.ducks.CombinedBlockPredicateExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.blockpredicates.AnyOfPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(AnyOfPredicate.class)
public abstract class MixinAnyOfBlockPredicate implements CombinedBlockPredicateExtension {
   @Overwrite
   public boolean test(WorldGenLevel structureWorldAccess, BlockPos blockPos) {
      for (BlockPredicate blockPredicate : this.c2me$getPredicatesArray()) {
         if (blockPredicate.test(structureWorldAccess, blockPos)) {
            return true;
         }
      }

      return false;
   }
}
