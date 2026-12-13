package com.crispytwig.naturalist.world.level.block;

import com.crispytwig.naturalist.registry.NaturalistBlockEntities;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.world.entity.animal.ant.Ant;
import com.crispytwig.naturalist.world.level.block.entity.AntHillBlockEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AntHillBlock extends Block implements EntityBlock {
   public static final int MAX_WORKERS = 3;
   public static final BooleanProperty OPEN = BooleanProperty.create("open");
   public static final IntegerProperty WORKERS = IntegerProperty.create("workers", 0, 3);
   public static final BooleanProperty HAS_QUEEN = BooleanProperty.create("has_queen");

   public AntHillBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(OPEN, false)).setValue(WORKERS, 0)).setValue(HAS_QUEEN, false)
      );
   }

   protected void createBlockStateDefinition(@NotNull Builder<Block, BlockState> builder) {
      builder.add(new Property[]{OPEN, WORKERS, HAS_QUEEN});
   }

   public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
      return new AntHillBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
      return !level.isClientSide() && state.getValue(OPEN) && type == NaturalistBlockEntities.ANT_HILL.get() ? AntHillBlockEntity::serverTick : null;
   }

   public boolean isRandomlyTicking(@NotNull BlockState state) {
      return (Boolean)state.getValue(OPEN) && (Integer)state.getValue(WORKERS) > 0;
   }

   public void randomTick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
      if (!(random.nextFloat() >= 0.07F)) {
         BlockPos releasePos = findReleasePos(level, pos, random);
         if (releasePos != null) {
            level.setBlock(pos, (BlockState)state.setValue(WORKERS, (Integer)state.getValue(WORKERS) - 1), 3);
            playEnterLeaveEffects(level, pos, random);
            releaseAnt(level, releasePos, random, getOwner(level, pos));
         }
      }
   }

   @NotNull
   public BlockState playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Player player) {
      if (level instanceof ServerLevel serverLevel) {
         int workers = (Integer)state.getValue(WORKERS);
         UUID owner = getOwner(serverLevel, pos);
         serverLevel.playSound(null, pos, SoundType.AZALEA.getBreakSound(), SoundSource.BLOCKS, 0.9F, 1.0F);
         if (workers > 0 || (Boolean)state.getValue(HAS_QUEEN)) {
            spawnPoofParticles(serverLevel, pos);
         }

         for (int i = 0; i < workers; i++) {
            Ant ant = releaseAnt(serverLevel, pos, serverLevel.getRandom(), owner);
            if (ant != null && !ant.isOwnedBy(player)) {
               ant.lookAt(player, 360.0F, 360.0F);
               ant.setPersistentAngerTarget(EntityReference.of(player));
               ant.startPersistentAngerTimer();
               ant.setTarget(player);
            }
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public static boolean canAntEnter(LevelReader level, BlockPos pos, @Nullable UUID antOwner) {
      return canAntStore(level, pos, antOwner) && (Integer)level.getBlockState(pos).getValue(WORKERS) < 3;
   }

   public static boolean canAntStore(LevelReader level, BlockPos pos, @Nullable UUID antOwner) {
      BlockState state = level.getBlockState(pos);
      return state.getBlock() instanceof AntHillBlock
         && (Boolean)state.getValue(OPEN)
         && level.getBlockEntity(pos) instanceof AntHillBlockEntity hill
         && Objects.equals(hill.getOwner(), antOwner);
   }

   public static void storeFood(ServerLevel level, BlockPos pos, Ant ant) {
      ItemEntity carried = ant.getCarriedFood();
      if (carried != null && canAntStore(level, pos, ant.getOwnerUUID()) && level.getBlockEntity(pos) instanceof AntHillBlockEntity hill) {
         ItemStack var6 = hill.storeFood(carried.getItem().copy());
         ant.consumeCarriedFood();
         if (!var6.isEmpty()) {
            popResource(level, pos, var6);
         }

         playEnterLeaveEffects(level, pos, ant.getRandom());
      }
   }

   public static boolean tryEnter(ServerLevel level, BlockPos pos, Ant ant) {
      if (!canAntEnter(level, pos, ant.getOwnerUUID())) {
         return false;
      }

      BlockState state = level.getBlockState(pos);
      level.setBlock(pos, (BlockState)state.setValue(WORKERS, (Integer)state.getValue(WORKERS) + 1), 3);
      playEnterLeaveEffects(level, pos, ant.getRandom());
      ant.discard();
      return true;
   }

   @Nullable
   private static UUID getOwner(Level level, BlockPos pos) {
      return level.getBlockEntity(pos) instanceof AntHillBlockEntity hill ? hill.getOwner() : null;
   }

   @Nullable
   public static BlockPos findReleasePos(ServerLevel level, BlockPos pos, RandomSource random) {
      List<BlockPos> validPositions = new ArrayList<>();

      for (Direction direction : Direction.values()) {
         BlockPos neighbor = pos.relative(direction);
         if (level.getBlockState(neighbor).isAir() && !level.getBlockState(neighbor.below()).isAir()) {
            validPositions.add(neighbor);
         }
      }

      return validPositions.isEmpty() ? null : validPositions.get(random.nextInt(validPositions.size()));
   }

   @Nullable
   public static Ant releaseAnt(ServerLevel level, BlockPos pos, RandomSource random, @Nullable UUID owner) {
      Ant ant = (Ant)NaturalistEntityTypes.ANT.get().create(level, EntitySpawnReason.TRIGGERED);
      if (ant == null) {
         return null;
      }

      ant.snapTo(pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY(), pos.getZ() + 0.25 + random.nextDouble() * 0.5, random.nextFloat() * 360.0F, 0.0F);
      ant.startHillCooldown();
      if (owner != null) {
         ant.setTame(true, false);
         ant.setOwnerUUID(owner);
      }

      level.addFreshEntity(ant);
      return ant;
   }

   public static void playEnterLeaveEffects(ServerLevel level, BlockPos pos, RandomSource random) {
      level.playSound(null, pos, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 0.9F, 0.9F + random.nextFloat() * 0.2F);
      spawnPoofParticles(level, pos);
   }

   private static void spawnPoofParticles(ServerLevel level, BlockPos pos) {
      level.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.25, 0.25, 0.25, 0.0);
   }
}
