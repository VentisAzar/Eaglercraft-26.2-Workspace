package net.fabricmc.fabric.api.client.rendering.v1;

import java.util.List;
import net.fabricmc.fabric.impl.client.rendering.BlockColorRegistryImpl;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class BlockColorRegistry {
   private BlockColorRegistry() {
   }

   public static void register(List<BlockTintSource> layers, Block... blocks) {
      BlockColorRegistryImpl.register(layers, blocks);
   }

   public static void register(BlockTintsFactory factory, Block... blocks) {
      BlockColorRegistryImpl.register(factory, blocks);
   }

   public static @Nullable BlockTintsFactory getFactory(BlockState blockState) {
      return BlockColorRegistryImpl.getFactory(blockState);
   }
}
