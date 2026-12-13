package bl4ckscor3.mod.sit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;

public class SitHandler {
   private SitHandler() {
   }

   public static InteractionResult onRightClickBlock(Player player, Level level, Direction clickedFace, BlockPos pos) {
      if (!level.isClientSide() && clickedFace == Direction.UP && !SitUtil.isPlayerSitting(player) && !player.isShiftKeyDown()) {
         BlockState state = level.getBlockState(pos);
         Block block = level.getBlockState(pos).getBlock();
         if (isValidBlock(level, pos, state, block)
            && isPlayerInRange(player, pos)
            && !SitUtil.isOccupied(level, pos)
            && player.getMainHandItem().isEmpty()
            && level.getBlockState(pos.above()).isAir()) {
            if (block instanceof SlabBlock && (!state.hasProperty(SlabBlock.TYPE) || state.getValue(SlabBlock.TYPE) != SlabType.BOTTOM)) {
               return InteractionResult.PASS;
            }

            if (block instanceof StairBlock && (!state.hasProperty(StairBlock.HALF) || state.getValue(StairBlock.HALF) != Half.BOTTOM)) {
               return InteractionResult.PASS;
            }

            SitEntity sit = new SitEntity(level, pos);
            if (SitUtil.addSitEntity(level, pos, sit, player.position())) {
               level.addFreshEntity(sit);
               player.startRiding(sit);
               return InteractionResult.SUCCESS;
            }
         }
      }

      return InteractionResult.PASS;
   }

   public static void onBreak(Level level, BlockPos pos) {
      if (!level.isClientSide()) {
         SitEntity entity = SitUtil.getSitEntity(level, pos);
         if (entity != null) {
            SitUtil.removeSitEntity(level, pos);
            entity.ejectPassengers();
         }
      }
   }

   private static boolean isValidBlock(Level level, BlockPos pos, BlockState state, Block block) {
      boolean isValid = block instanceof SlabBlock || block instanceof StairBlock || isModBlock(block);
      if (!isValid && block instanceof BedBlock) {
         state = level.getBlockState(
            pos.relative(
               state.getValue(BedBlock.PART) == BedPart.HEAD
                  ? ((Direction)state.getValue(HorizontalDirectionalBlock.FACING)).getOpposite()
                  : (Direction)state.getValue(HorizontalDirectionalBlock.FACING)
            )
         );
         if (!(state.getBlock() instanceof BedBlock)) {
            isValid = true;
         }
      }

      return isValid;
   }

   private static boolean isModBlock(Block block) {
      return false;
   }

   private static boolean isPlayerInRange(Player player, BlockPos pos) {
      BlockPos playerPos = player.blockPosition();
      int blockReachDistance = (Integer)Configuration.CONFIG.blockReachDistance.get();
      if (blockReachDistance == 0) {
         return playerPos.getY() - pos.getY() <= 1 && playerPos.getX() - pos.getX() == 0 && playerPos.getZ() - pos.getZ() == 0;
      }

      pos = BlockPos.containing(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
      AABB range = new AABB(
         pos.getX() + blockReachDistance,
         pos.getY() + blockReachDistance,
         pos.getZ() + blockReachDistance,
         pos.getX() - blockReachDistance,
         pos.getY() - blockReachDistance,
         pos.getZ() - blockReachDistance
      );
      playerPos = BlockPos.containing(playerPos.getX() + 0.5, playerPos.getY() + 0.5, playerPos.getZ() + 0.5);
      return range.minX <= playerPos.getX()
         && range.minY <= playerPos.getY()
         && range.minZ <= playerPos.getZ()
         && range.maxX >= playerPos.getX()
         && range.maxY >= playerPos.getY()
         && range.maxZ >= playerPos.getZ();
   }
}
