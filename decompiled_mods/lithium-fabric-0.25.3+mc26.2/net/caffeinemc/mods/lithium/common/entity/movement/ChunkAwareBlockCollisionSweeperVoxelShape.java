package net.caffeinemc.mods.lithium.common.entity.movement;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ChunkAwareBlockCollisionSweeperVoxelShape extends ChunkAwareBlockCollisionSweeper<VoxelShape> {
   private final boolean hideLastCollision;
   private int maxHitX = Integer.MIN_VALUE;
   private int maxHitY = Integer.MIN_VALUE;
   private int maxHitZ = Integer.MIN_VALUE;
   private VoxelShape maxShape = null;

   public ChunkAwareBlockCollisionSweeperVoxelShape(Level world, @Nullable Entity entity, AABB box) {
      this(world, entity, box, false);
   }

   public ChunkAwareBlockCollisionSweeperVoxelShape(Level world, @Nullable Entity entity, AABB box, boolean hideLastCollision) {
      super(world, entity, box, hideLastCollision);
      this.hideLastCollision = hideLastCollision;
   }

   public VoxelShape getLastCollision() {
      return this.maxShape;
   }

   public VoxelShape computeNext() {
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
                     if (z >= this.maxHitZ && (z > this.maxHitZ || y >= this.maxHitY && (y > this.maxHitY || x > this.maxHitX))) {
                        this.maxHitX = x;
                        this.maxHitY = y;
                        this.maxHitZ = z;
                        VoxelShape previousMaxShape = this.maxShape;
                        this.maxShape = collidedShape;
                        if (previousMaxShape == null) {
                           continue;
                        }

                        return previousMaxShape;
                     }

                     return collidedShape;
                  }
               }
            }
         }
      }

      if (!this.hideLastCollision && this.maxShape != null) {
         VoxelShape previousMaxShape = this.maxShape;
         this.maxShape = null;
         return previousMaxShape;
      } else {
         return (VoxelShape)this.endOfData();
      }
   }

   public List<VoxelShape> collectAll() {
      ArrayList<VoxelShape> collisions = new ArrayList<>();

      while (this.hasNext()) {
         collisions.add((VoxelShape)this.next());
      }

      return collisions;
   }
}
