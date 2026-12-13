package com.ishland.c2me.opts.allocs.mixin.predicates;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.StateTestingPredicate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(StateTestingPredicate.class)
public abstract class MixinOffsetPredicate {
   @Shadow
   @Final
   protected Vec3i offset;

   @Shadow
   protected abstract boolean test(BlockState var1);

   @Overwrite
   public final boolean test(WorldGenLevel structureWorldAccess, BlockPos blockPos) {
      if (blockPos instanceof MutableBlockPos mutable) {
         int savedX = mutable.getX();
         int savedY = mutable.getY();
         int savedZ = mutable.getZ();
         boolean res = this.test(
            structureWorldAccess.getBlockState(mutable.set(savedX + this.offset.getX(), savedY + this.offset.getY(), savedZ + this.offset.getZ()))
         );
         mutable.set(savedX, savedY, savedZ);
         return res;
      } else {
         return this.test(structureWorldAccess.getBlockState(blockPos.offset(this.offset)));
      }
   }
}
