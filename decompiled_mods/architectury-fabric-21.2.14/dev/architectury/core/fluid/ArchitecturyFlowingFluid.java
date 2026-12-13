package dev.architectury.core.fluid;

import dev.architectury.core.fluid.fabric.ArchitecturyFlowingFluidImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.platform.Platform;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;

public abstract class ArchitecturyFlowingFluid extends FlowingFluid {
   private final ArchitecturyFluidAttributes attributes;

   ArchitecturyFlowingFluid(ArchitecturyFluidAttributes attributes) {
      checkPlatform(null);
      this.attributes = attributes;
      if (Platform.isFabric()) {
         addFabricFluidAttributes(this, attributes);
      }
   }

   private static <T> T checkPlatform(T obj) {
      if (Platform.isNeoForge()) {
         throw new IllegalStateException("This class should've been replaced on NeoForge!");
      } else {
         return obj;
      }
   }

   @ExpectPlatform
   @Transformed
   private static void addFabricFluidAttributes(FlowingFluid fluid, ArchitecturyFluidAttributes properties) {
      ArchitecturyFlowingFluidImpl.addFabricFluidAttributes(fluid, properties);
   }

   public Fluid getFlowing() {
      return this.attributes.getFlowingFluid();
   }

   public Fluid getSource() {
      return this.attributes.getSourceFluid();
   }

   protected boolean canConvertToSource(ServerLevel level) {
      return this.attributes.canConvertToSource();
   }

   protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
      BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
      Block.dropResources(state, level, pos, blockEntity);
   }

   protected int getSlopeFindDistance(LevelReader level) {
      return this.attributes.getSlopeFindDistance(level);
   }

   protected int getDropOff(LevelReader level) {
      return this.attributes.getDropOff(level);
   }

   public Item getBucket() {
      Item item = this.attributes.getBucketItem();
      return item == null ? Items.AIR : item;
   }

   protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
      return direction == Direction.DOWN && !this.isSame(fluid);
   }

   public int getTickDelay(LevelReader level) {
      return this.attributes.getTickDelay(level);
   }

   protected float getExplosionResistance() {
      return this.attributes.getExplosionResistance();
   }

   protected BlockState createLegacyBlock(FluidState state) {
      LiquidBlock block = this.attributes.getBlock();
      return block == null ? Blocks.AIR.defaultBlockState() : (BlockState)block.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
   }

   @NotNull
   public Optional<SoundEvent> getPickupSound() {
      return Optional.ofNullable(this.attributes.getFillSound());
   }

   public boolean isSame(Fluid fluid) {
      return fluid == this.getSource() || fluid == this.getFlowing();
   }

   public static class Flowing extends ArchitecturyFlowingFluid {
      public Flowing(ArchitecturyFluidAttributes attributes) {
         super(attributes);
         this.registerDefaultState((FluidState)((FluidState)this.getStateDefinition().any()).setValue(LEVEL, 7));
      }

      protected void createFluidStateDefinition(Builder<Fluid, FluidState> builder) {
         super.createFluidStateDefinition(builder);
         builder.add(new Property[]{LEVEL});
      }

      public int getAmount(FluidState state) {
         return (Integer)state.getValue(LEVEL);
      }

      public boolean isSource(FluidState state) {
         return false;
      }
   }

   public static class Source extends ArchitecturyFlowingFluid {
      public Source(ArchitecturyFluidAttributes attributes) {
         super(attributes);
      }

      public int getAmount(FluidState state) {
         return 8;
      }

      public boolean isSource(FluidState state) {
         return true;
      }
   }
}
