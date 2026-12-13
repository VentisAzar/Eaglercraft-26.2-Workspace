package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.api.item.BOPItems;
import biomesoplenty.init.ModTags;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public abstract class LiquidNullFluid extends FlowingFluid {
   public Fluid getFlowing() {
      return BOPFluids.FLOWING_LIQUID_NULL;
   }

   public Fluid getSource() {
      return BOPFluids.LIQUID_NULL;
   }

   public Item getBucket() {
      return BOPItems.LIQUID_NULL_BUCKET;
   }

   @Nullable
   public ParticleOptions getDripParticle() {
      return null;
   }

   protected boolean canConvertToSource(ServerLevel p_256009_) {
      return true;
   }

   protected void beforeDestroyingBlock(LevelAccessor p_76450_, BlockPos p_76451_, BlockState p_76452_) {
      BlockEntity blockentity = p_76452_.hasBlockEntity() ? p_76450_.getBlockEntity(p_76451_) : null;
      Block.dropResources(p_76452_, p_76450_, p_76451_, blockentity);
   }

   public int getSlopeFindDistance(LevelReader p_76464_) {
      return 3;
   }

   public BlockState createLegacyBlock(FluidState p_76466_) {
      return (BlockState)BOPBlocks.LIQUID_NULL.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(p_76466_));
   }

   public boolean isSame(Fluid p_76456_) {
      return p_76456_ == BOPFluids.LIQUID_NULL || p_76456_ == BOPFluids.FLOWING_LIQUID_NULL;
   }

   public int getDropOff(LevelReader p_76469_) {
      return 1;
   }

   public int getTickDelay(LevelReader p_76454_) {
      return 7;
   }

   public boolean canBeReplacedWith(FluidState p_76458_, BlockGetter p_76459_, BlockPos p_76460_, Fluid p_76461_, Direction p_76462_) {
      return p_76462_ == Direction.DOWN && !p_76461_.is(ModTags.Fluids.NULL);
   }

   protected float getExplosionResistance() {
      return 100.0F;
   }

   public Optional<SoundEvent> getPickupSound() {
      return Optional.of(SoundEvents.BUCKET_FILL);
   }

   public static class Flowing extends LiquidNullFluid {
      protected void createFluidStateDefinition(Builder<Fluid, FluidState> p_76476_) {
         super.createFluidStateDefinition(p_76476_);
         p_76476_.add(new Property[]{LEVEL});
      }

      public int getAmount(FluidState p_76480_) {
         return (Integer)p_76480_.getValue(LEVEL);
      }

      public boolean isSource(FluidState p_76478_) {
         return false;
      }
   }

   public static class Source extends LiquidNullFluid {
      public int getAmount(FluidState p_76485_) {
         return 8;
      }

      public boolean isSource(FluidState p_76483_) {
         return true;
      }
   }
}
