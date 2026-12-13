package com.terraformersmc.cinderscapes.block;

import com.terraformersmc.cinderscapes.init.CinderscapesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class BrambleBerryBushBlock extends SweetBerryBushBlock {
   private static final VoxelShape SMALL_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 8.0, 13.0);
   private static final VoxelShape MEDIUM_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 13.0, 13.0);
   private static final VoxelShape LARGE_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);

   public BrambleBerryBushBlock(Properties settings) {
      super(settings);
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
      return new ItemStack(CinderscapesItems.BRAMBLE_BERRIES);
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier handler, boolean initial) {
      if (entity instanceof LivingEntity && entity.getType() != EntityTypes.HOGLIN && entity.getType() != EntityTypes.ZOGLIN) {
         entity.makeStuckInBlock(state, new Vec3(0.8F, 0.75, 0.8F));
         if (!level.isClientSide() && (Integer)state.getValue(AGE) > 0 && (entity.xOld != entity.getX() || entity.zOld != entity.getZ())) {
            double d = Math.abs(entity.getX() - entity.xOld);
            double e = Math.abs(entity.getZ() - entity.zOld);
            if (level instanceof ServerLevel serverLevel && (d >= 0.003F || e >= 0.003F)) {
               entity.hurtServer(serverLevel, level.damageSources().sweetBerryBush(), 1.0F);
            }
         }
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return switch (state.getValue(AGE)) {
         case 0 -> SMALL_SHAPE;
         case 1 -> MEDIUM_SHAPE;
         default -> LARGE_SHAPE;
      };
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      int age = (Integer)state.getValue(AGE);
      if (age > 1) {
         int count = age - 1 + level.getRandom().nextInt(2);
         popResource(level, pos, new ItemStack(CinderscapesItems.BRAMBLE_BERRIES, count));
         level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
         BlockState newState = (BlockState)state.setValue(AGE, 1);
         level.setBlock(pos, newState, 2);
         level.gameEvent(GameEvent.BLOCK_CHANGE, pos, Context.of(player, newState));
         return InteractionResult.SUCCESS;
      } else {
         return super.useWithoutItem(state, level, pos, player, hit);
      }
   }

   protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
      return floor.is(Blocks.NETHERRACK) || floor.is(Blocks.SOUL_SOIL) || floor.is(Blocks.SOUL_SAND) || floor.is(Blocks.GRAVEL);
   }

   public BlockState getGenerationState() {
      return (BlockState)this.defaultBlockState().setValue(AGE, (Integer)AGE.getPossibleValues().stream().max(Integer::compare).orElse(0));
   }
}
