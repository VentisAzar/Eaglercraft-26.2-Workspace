package net.caffeinemc.mods.lithium.common.entity.movement;

import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ChunkAwareBlockCollisionSweeperBlockPos extends ChunkAwareBlockCollisionSweeper<MutableBlockPos> {
   public ChunkAwareBlockCollisionSweeperBlockPos(Level world, @Nullable Entity entity, AABB box) {
      super(world, entity, box, false);
   }

   public MutableBlockPos computeNext() {
      while (this.cIterated < this.cTotalSize || this.nextSection()) {
         this.cIterated++;
         int x = this.cX;
         int y = this.cY;
         int z = this.cZ;
         if (this.cX < this.cEndX) {
            this.cX++;
         } else if (this.cZ < this.cEndZ) {
            this.cX = this.cStartX;
            this.cZ++;
         } else {
            this.cX = this.cStartX;
            this.cZ = this.cStartZ;
            this.cY++;
         }

         int edgesHit = this.sectionOversizedBlocks
            ? (x >= this.minX && x <= this.maxX ? 0 : 1) + (y >= this.minY && y <= this.maxY ? 0 : 1) + (z >= this.minZ && z <= this.maxZ ? 0 : 1)
            : 0;
         if (edgesHit != 3) {
            BlockState state = this.cachedChunkSection.getBlockState(x & 15, y & 15, z & 15);
            if (canInteractWithBlock(state, edgesHit)) {
               this.pos.set(x, y, z);
               VoxelShape collisionShape = this.context.getCollisionShape(state, this.world, this.pos);
               if (collisionShape != null && collisionShape != Shapes.empty()) {
                  VoxelShape collidedShape = getCollidedShape(this.box, this.shape, collisionShape, x, y, z);
                  if (collidedShape != null) {
                     return this.pos;
                  }
               }
            }
         }
      }

      return (MutableBlockPos)this.endOfData();
   }
}
