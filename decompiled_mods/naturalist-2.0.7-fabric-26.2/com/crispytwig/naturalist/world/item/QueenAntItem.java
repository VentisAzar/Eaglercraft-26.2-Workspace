package com.crispytwig.naturalist.world.item;

import com.crispytwig.naturalist.world.level.levelgen.feature.AntHillFeature;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class QueenAntItem extends Item {
   private static final int BLOCKED_PARTICLE_COLOR = 16724787;

   public QueenAntItem(Properties properties) {
      super(properties);
   }

   @NotNull
   public InteractionResult useOn(@NotNull UseOnContext context) {
      Level level = context.getLevel();
      Player player = context.getPlayer();
      BlockPos clicked = context.getClickedPos();
      BlockPos base = AntHillFeature.isReplaceable(level.getBlockState(clicked)) ? clicked : clicked.above();
      List<BlockPos> blockingBlocks = AntHillFeature.findSmallHillBlockers(level, base);
      if (!blockingBlocks.isEmpty()) {
         if (level instanceof ServerLevel serverLevel) {
            for (BlockPos pos : blockingBlocks) {
               serverLevel.sendParticles(
                  new DustParticleOptions(16724787, 1.0F), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.25, 0.25, 0.25, 0.0
               );
            }
         }

         return InteractionResult.FAIL;
      } else if (level instanceof ServerLevel serverLevel) {
         AntHillFeature.placeSmallHill(serverLevel, base, serverLevel.getRandom(), player != null ? player.getUUID() : null);
         serverLevel.playSound(null, base, SoundEvents.ROOTED_DIRT_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
         if (player == null || !player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
         }

         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.SUCCESS;
      }
   }
}
