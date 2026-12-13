package net.caffeinemc.mods.lithium.common.entity.movement;

import com.google.common.collect.AbstractIterator;
import net.caffeinemc.mods.lithium.common.block.BlockCountingSection;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlags;
import net.caffeinemc.mods.lithium.common.shapes.VoxelShapeCaster;
import net.caffeinemc.mods.lithium.common.util.Pos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class ChunkAwareBlockCollisionSweeper<T> extends AbstractIterator<T> {
   protected final MutableBlockPos pos = new MutableBlockPos();
   protected final AABB box;
   protected final VoxelShape shape;
   protected final Level world;
   protected final CollisionContext context;
   protected final int minX;
   protected final int minY;
   protected final int minZ;
   protected final int maxX;
   protected final int maxY;
   protected final int maxZ;
   private int chunkX;
   private int chunkYIndex;
   private int chunkZ;
   protected int cStartX;
   protected int cStartZ;
   protected int cEndX;
   protected int cEndZ;
   protected int cX;
   protected int cY;
   protected int cZ;
   protected int cTotalSize;
   protected int cIterated;
   protected boolean sectionOversizedBlocks;
   private ChunkAccess cachedChunk;
   protected LevelChunkSection cachedChunkSection;

   public ChunkAwareBlockCollisionSweeper(Level world, @Nullable Entity entity, AABB box, boolean hideLastCollision) {
      this.box = box;
      this.shape = Shapes.create(box);
      this.context = entity == null ? CollisionContext.empty() : CollisionContext.of(entity);
      this.world = world;
      this.minX = Mth.floor(box.minX - 1.0E-7);
      this.maxX = Mth.floor(box.maxX + 1.0E-7);
      this.minY = Mth.clamp(Mth.floor(box.minY - 1.0E-7), Pos.BlockCoord.getMinY(this.world), Pos.BlockCoord.getMaxYInclusive(this.world));
      this.maxY = Mth.clamp(Mth.floor(box.maxY + 1.0E-7), Pos.BlockCoord.getMinY(this.world), Pos.BlockCoord.getMaxYInclusive(this.world));
      this.minZ = Mth.floor(box.minZ - 1.0E-7);
      this.maxZ = Mth.floor(box.maxZ + 1.0E-7);
      this.chunkX = Pos.ChunkCoord.fromBlockCoord(expandMin(this.minX));
      this.chunkZ = Pos.ChunkCoord.fromBlockCoord(expandMin(this.minZ));
      this.cIterated = 0;
      this.cTotalSize = 0;
      this.chunkX--;
   }

   protected final boolean nextSection() {
      while (true) {
         if (this.cachedChunk != null
            && this.chunkYIndex < Pos.SectionYIndex.getMaxYSectionIndexInclusive(this.world)
            && this.chunkYIndex < Pos.SectionYIndex.fromBlockCoord(this.world, expandMax(this.maxY))) {
            this.chunkYIndex++;
            this.cachedChunkSection = this.cachedChunk.getSections()[this.chunkYIndex];
         } else {
            if (this.chunkX < Pos.ChunkCoord.fromBlockCoord(expandMax(this.maxX))) {
               this.chunkX++;
            } else {
               if (this.chunkZ >= Pos.ChunkCoord.fromBlockCoord(expandMax(this.maxZ))) {
                  return false;
               }

               this.chunkX = Pos.ChunkCoord.fromBlockCoord(expandMin(this.minX));
               this.chunkZ++;
            }

            this.cachedChunk = this.world.getChunk(this.chunkX, this.chunkZ, ChunkStatus.FULL, false);
            if (this.cachedChunk != null) {
               this.chunkYIndex = Mth.clamp(
                  Pos.SectionYIndex.fromBlockCoord(this.world, expandMin(this.minY)),
                  Pos.SectionYIndex.getMinYSectionIndex(this.world),
                  Pos.SectionYIndex.getMaxYSectionIndexInclusive(this.world)
               );
               this.cachedChunkSection = this.cachedChunk.getSections()[this.chunkYIndex];
            }
         }

         if (this.cachedChunk != null && this.cachedChunkSection != null && !this.cachedChunkSection.hasOnlyAir()) {
            this.sectionOversizedBlocks = hasChunkSectionOversizedBlocks(this.cachedChunk, this.chunkYIndex);
            int sizeExtension = this.sectionOversizedBlocks ? 1 : 0;
            this.cEndX = Math.min(this.maxX + sizeExtension, Pos.BlockCoord.getMaxInSectionCoord(this.chunkX));
            int cEndY = Math.min(this.maxY + sizeExtension, Pos.BlockCoord.getMaxYInSectionIndex(this.world, this.chunkYIndex));
            this.cEndZ = Math.min(this.maxZ + sizeExtension, Pos.BlockCoord.getMaxInSectionCoord(this.chunkZ));
            this.cStartX = Math.max(this.minX - sizeExtension, Pos.BlockCoord.getMinInSectionCoord(this.chunkX));
            int cStartY = Math.max(this.minY - sizeExtension, Pos.BlockCoord.getMinYInSectionIndex(this.world, this.chunkYIndex));
            this.cStartZ = Math.max(this.minZ - sizeExtension, Pos.BlockCoord.getMinInSectionCoord(this.chunkZ));
            this.cX = this.cStartX;
            this.cY = cStartY;
            this.cZ = this.cStartZ;
            this.cTotalSize = (this.cEndX - this.cStartX + 1) * (cEndY - cStartY + 1) * (this.cEndZ - this.cStartZ + 1);
            if (this.cTotalSize != 0) {
               this.cIterated = 0;
               return true;
            }
         }
      }
   }

   protected static boolean canInteractWithBlock(BlockState state, int edgesHit) {
      return (edgesHit != 1 || state.hasLargeCollisionShape()) && (edgesHit != 2 || state.getBlock() == Blocks.MOVING_PISTON);
   }

   public static VoxelShape getCollidedShape(AABB entityBox, VoxelShape entityShape, VoxelShape shape, int x, int y, int z) {
      if (shape == Shapes.block()) {
         return entityBox.intersects(x, y, z, x + 1.0, y + 1.0, z + 1.0) ? shape.move(x, y, z) : null;
      }

      if (shape instanceof VoxelShapeCaster) {
         return ((VoxelShapeCaster)shape).intersectsJNE(entityBox, x, y, z) ? shape.move(x, y, z) : null;
      }

      shape = shape.move(x, y, z);
      return Shapes.joinIsNotEmpty(shape, entityShape, BooleanOp.AND) ? shape : null;
   }

   private static int expandMin(int coord) {
      return coord - 1;
   }

   private static int expandMax(int coord) {
      return coord + 1;
   }

   private static boolean hasChunkSectionOversizedBlocks(ChunkAccess chunk, int chunkY) {
      if (!BlockStateFlags.ENABLED) {
         return true;
      }

      LevelChunkSection section = chunk.getSections()[chunkY];
      return section != null && ((BlockCountingSection)section).lithium$mayContainAny(BlockStateFlags.OVERSIZED_SHAPE);
   }
}
