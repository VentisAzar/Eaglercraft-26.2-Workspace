package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class FleshBlock extends Block {
   public FleshBlock(Properties properties) {
      super(properties);
   }

   public void stepOn(Level worldIn, BlockPos pos, BlockState blockState, Entity entityIn) {
      entityIn.setDeltaMovement(entityIn.getDeltaMovement().multiply(0.95, 1.0, 0.95));
   }

   public void randomTick(BlockState state, ServerLevel worldIn, BlockPos pos, RandomSource p_221787_) {
      boolean bloodAdjacent = false;

      for (Direction direction : Direction.values()) {
         if (worldIn.getFluidState(pos.relative(direction)).is(BOPFluids.BLOOD)) {
            bloodAdjacent = true;
         }
      }

      if (bloodAdjacent && p_221787_.nextInt(15) == 0) {
         switch (p_221787_.nextInt(4)) {
            case 0:
            default:
               if (worldIn.isEmptyBlock(pos.above())) {
                  worldIn.setBlock(pos.above(), BOPBlocks.HAIR.defaultBlockState(), 2);
               }
               break;
            case 1:
               if (worldIn.isEmptyBlock(pos.above())) {
                  worldIn.setBlock(pos.above(), BOPBlocks.PUS_BUBBLE.defaultBlockState(), 2);
               }
               break;
            case 2:
               if (worldIn.isEmptyBlock(pos.above()) && worldIn.isEmptyBlock(pos.above(2))) {
                  DoublePlantBlock.placeAt(worldIn, BOPBlocks.EYEBULB.defaultBlockState(), pos.above(), 2);
               }
               break;
            case 3:
               if (worldIn.isEmptyBlock(pos.below())) {
                  worldIn.setBlock(pos.below(), BOPBlocks.FLESH_TENDONS.defaultBlockState(), 2);
               }
         }
      }
   }

   protected InteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (stack.is(ModTags.Items.SHEARS) && state.getBlock() == BOPBlocks.FLESH) {
         if (!level.isClientSide()) {
            Direction direction = hitResult.getDirection();
            Direction direction1 = direction.getAxis() == Axis.Y ? player.getDirection().getOpposite() : direction;
            level.playSound((Player)null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, BOPBlocks.POROUS_FLESH.defaultBlockState(), 11);
            ItemEntity itementity = new ItemEntity(
               level,
               pos.getX() + 0.5 + direction1.getStepX() * 0.65,
               pos.getY() + 0.1,
               pos.getZ() + 0.5 + direction1.getStepZ() * 0.65,
               new ItemStack(Items.ROTTEN_FLESH, 1)
            );
            itementity.setDeltaMovement(
               0.05 * direction1.getStepX() + level.getRandom().nextDouble() * 0.02, 0.05, 0.05 * direction1.getStepZ() + level.getRandom().nextDouble() * 0.02
            );
            level.addFreshEntity(itementity);
            stack.hurtAndBreak(1, player, hand);
            level.gameEvent(player, GameEvent.SHEAR, pos);
            player.awardStat(Stats.ITEM_USED.get(Items.SHEARS));
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
      }
   }
}
