package net.caffeinemc.mods.lithium.mixin.entity.collisions.intersection;

import java.util.Optional;
import net.caffeinemc.mods.lithium.common.entity.LithiumEntityCollisions;
import net.caffeinemc.mods.lithium.common.entity.movement.ChunkAwareBlockCollisionSweeperBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelAccessor {
   public boolean noCollision(@Nullable Entity entity, @NonNull AABB box) {
      boolean ret = !LithiumEntityCollisions.doesBoxCollideWithBlocks((Level)this, entity, box);
      if (ret) {
         ret = !LithiumEntityCollisions.doesBoxCollideWithHardEntities(this, entity, box);
      }

      if (ret && entity != null) {
         ret = !LithiumEntityCollisions.doesBoxCollideWithWorldBorder(this, entity, box);
      }

      return ret;
   }

   @NotNull
   public Optional<BlockPos> findSupportingBlock(@NotNull Entity entity, @NotNull AABB aABB) {
      BlockPos blockPos = null;
      double d = Double.MAX_VALUE;
      ChunkAwareBlockCollisionSweeperBlockPos blockCollisions = new ChunkAwareBlockCollisionSweeperBlockPos((Level)this, entity, aABB);

      while (blockCollisions.hasNext()) {
         BlockPos blockPos2 = (BlockPos)blockCollisions.next();
         double e = blockPos2.distToCenterSqr(entity.position());
         if (e < d || e == d && (blockPos == null || blockPos.compareTo(blockPos2) < 0)) {
            blockPos = blockPos2.immutable();
            d = e;
         }
      }

      return Optional.ofNullable(blockPos);
   }
}
