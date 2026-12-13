package net.countered.terrainslabs.block.customslabs.nonfullslabs;

import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class NonFullSlab extends CustomSlab {
   public NonFullSlab(Properties properties) {
      super(properties);
   }

   protected abstract VoxelShape bottomCollisionShape();

   protected abstract VoxelShape topCollisionShape();

   protected abstract VoxelShape doubleCollisionShape();

   protected abstract VoxelShape bottomOutlineShape();

   protected abstract VoxelShape topOutlineShape();

   protected abstract VoxelShape doubleOutlineShape();

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      SlabType slabType = (SlabType)state.getValue(TYPE);

      return switch (slabType) {
         case DOUBLE -> this.doubleCollisionShape();
         case TOP -> this.topCollisionShape();
         default -> this.bottomCollisionShape();
      };
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      SlabType slabType = (SlabType)state.getValue(TYPE);

      return switch (slabType) {
         case DOUBLE -> this.doubleOutlineShape();
         case TOP -> this.topOutlineShape();
         default -> this.bottomOutlineShape();
      };
   }

   protected VoxelShape getOcclusionShape(BlockState state) {
      SlabType slabType = (SlabType)state.getValue(TYPE);

      return switch (slabType) {
         case DOUBLE -> this.doubleOutlineShape();
         case TOP -> this.topOutlineShape();
         default -> this.bottomOutlineShape();
      };
   }

   public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
      SlabType slabType = (SlabType)state.getValue(TYPE);
      return slabType == SlabType.DOUBLE ? 0.2F : 1.0F;
   }
}
