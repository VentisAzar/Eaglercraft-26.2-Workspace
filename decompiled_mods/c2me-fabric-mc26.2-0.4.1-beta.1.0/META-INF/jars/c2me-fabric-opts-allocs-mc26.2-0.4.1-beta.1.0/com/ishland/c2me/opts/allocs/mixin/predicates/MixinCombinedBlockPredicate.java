package com.ishland.c2me.opts.allocs.mixin.predicates;

import com.ishland.c2me.opts.allocs.common.ducks.CombinedBlockPredicateExtension;
import java.util.List;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.CombiningPredicate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CombiningPredicate.class)
public class MixinCombinedBlockPredicate implements CombinedBlockPredicateExtension {
   @Shadow
   @Final
   protected List<BlockPredicate> predicates;
   @Unique
   private BlockPredicate[] c2me$predicatesArray;

   @Override
   public BlockPredicate[] c2me$getPredicatesArray() {
      BlockPredicate[] predicateArray = this.c2me$predicatesArray;
      if (predicateArray == null) {
         this.c2me$predicatesArray = predicateArray = this.predicates.toArray(BlockPredicate[]::new);
      }

      return predicateArray;
   }
}
