package net.fabricmc.fabric.api.block.v1;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface FabricBlock {
   default BlockState getAppearance(
      BlockState state, BlockAndLightGetter blockAndLightGetter, BlockPos pos, Direction side, @Nullable BlockState sourceState, @Nullable BlockPos sourcePos
   ) {
      return state;
   }

   default float getProvidedEnchantmentPower(BlockState state, BlockGetter level, BlockPos pos) {
      return 1.0F;
   }

   interface FabricProperties {
      default @Nullable ResourceKey<Block> blockId() {
         throw new AssertionError("Implemented in Mixin");
      }

      default ResourceKey<Block> blockIdOrThrow() {
         return Objects.requireNonNull(this.blockId(), "Block id not set");
      }
   }
}
