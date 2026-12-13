package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.api.item.BOPItems;
import biomesoplenty.api.sound.BOPSounds;
import biomesoplenty.init.ModParticles;
import biomesoplenty.init.ModTags;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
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

public abstract class BloodFluid extends FlowingFluid {
   public Fluid getFlowing() {
      return BOPFluids.FLOWING_BLOOD;
   }

   public Fluid getSource() {
      return BOPFluids.BLOOD;
   }

   public Item getBucket() {
      return BOPItems.BLOOD_BUCKET;
   }

   public void animateTick(Level p_230606_, BlockPos p_230607_, FluidState p_230608_, RandomSource p_230609_) {
      if (p_230609_.nextInt(256) == 0) {
         p_230606_.playLocalSound(
            p_230607_.getX() + 0.5,
            p_230607_.getY() + 0.5,
            p_230607_.getZ() + 0.5,
            BOPSounds.BLOOD_AMBIENT,
            SoundSource.BLOCKS,
            p_230609_.nextFloat() * 0.25F + 0.75F,
            p_230609_.nextFloat() + 0.5F,
            false
         );
      }
   }

   @Nullable
   public ParticleOptions getDripParticle() {
      return ModParticles.DRIPPING_BLOOD;
   }

   protected boolean canConvertToSource(ServerLevel p_256009_) {
      return false;
   }

   protected void beforeDestroyingBlock(LevelAccessor p_76450_, BlockPos p_76451_, BlockState p_76452_) {
      BlockEntity blockentity = p_76452_.hasBlockEntity() ? p_76450_.getBlockEntity(p_76451_) : null;
      Block.dropResources(p_76452_, p_76450_, p_76451_, blockentity);
   }

   public int getSlopeFindDistance(LevelReader p_76464_) {
      return 3;
   }

   public BlockState createLegacyBlock(FluidState p_76466_) {
      return (BlockState)BOPBlocks.BLOOD.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(p_76466_));
   }

   public boolean isSame(Fluid p_76456_) {
      return p_76456_ == BOPFluids.BLOOD || p_76456_ == BOPFluids.FLOWING_BLOOD;
   }

   public int getDropOff(LevelReader p_76469_) {
      return 1;
   }

   public int getTickDelay(LevelReader p_76454_) {
      return 7;
   }

   public boolean canBeReplacedWith(FluidState p_76458_, BlockGetter p_76459_, BlockPos p_76460_, Fluid p_76461_, Direction p_76462_) {
      return p_76462_ == Direction.DOWN && !p_76461_.is(ModTags.Fluids.BLOOD);
   }

   protected float getExplosionResistance() {
      return 100.0F;
   }

   public Optional<SoundEvent> getPickupSound() {
      return Optional.of(SoundEvents.BUCKET_FILL);
   }

   public static class Flowing extends BloodFluid {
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

   public static class Source extends BloodFluid {
      public int getAmount(FluidState p_76485_) {
         return 8;
      }

      public boolean isSource(FluidState p_76483_) {
         return true;
      }
   }
}
