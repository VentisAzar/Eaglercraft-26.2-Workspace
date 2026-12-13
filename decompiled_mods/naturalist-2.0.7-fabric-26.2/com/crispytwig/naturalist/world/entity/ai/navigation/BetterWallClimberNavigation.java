package com.crispytwig.naturalist.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BetterWallClimberNavigation extends GroundPathNavigation {
   @Nullable
   private BlockPos pathToPosition;

   public BetterWallClimberNavigation(@NotNull Mob mob, Level level) {
      super(mob, level);
   }

   @NotNull
   public Path createPath(@NotNull BlockPos pos, int accuracy) {
      this.pathToPosition = pos;
      return super.createPath(pos, accuracy);
   }

   @NotNull
   public Path createPath(Entity entity, int i) {
      this.pathToPosition = entity.blockPosition();
      return super.createPath(entity, i);
   }

   public boolean moveTo(@NotNull Entity entity, double speed) {
      return this.moveTo(this.createPath(entity, 0), speed);
   }

   public void tick() {
      if (!this.isDone()) {
         super.tick();
      } else if (this.pathToPosition != null) {
         if (this.pathToPosition.closerToCenterThan(this.mob.position(), Math.max(this.mob.getBbWidth(), 1.0))
            || this.mob.getY() > this.pathToPosition.getY()
               && new BlockPos(this.pathToPosition.getX(), (int)this.mob.getY(), this.pathToPosition.getZ())
                  .closerToCenterThan(this.mob.position(), Math.max(this.mob.getBbWidth(), 1.0))) {
            this.pathToPosition = null;
         } else {
            this.mob.getMoveControl().setWantedPosition(this.pathToPosition.getX(), this.pathToPosition.getY(), this.pathToPosition.getZ(), this.speedModifier);
         }
      }
   }
}
