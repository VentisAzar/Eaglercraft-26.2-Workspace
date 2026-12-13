package net.fabricmc.fabric.impl.client.rendering;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class BlockColorRegistryImpl {
   private static @Nullable BlockColors blockColors;
   private static @Nullable Map<Block, List<BlockTintSource>> map = new IdentityHashMap<>();
   private static Map<Block, BlockTintsFactory> factories = new IdentityHashMap<>();

   public static void initialize(BlockColors blockColors) {
      if (BlockColorRegistryImpl.blockColors == null) {
         BlockColorRegistryImpl.blockColors = blockColors;
         map.forEach((block, color) -> blockColors.register(color, new Block[]{block}));
         map = null;
      }
   }

   public static void register(List<BlockTintSource> layers, Block... blocks) {
      for (Block block : blocks) {
         if (factories.containsKey(block)) {
            throw new IllegalStateException(
               "A dynamic block color factory for the block %s has already been registered and as such no static usage is allowed!".formatted(block)
            );
         }
      }

      if (blockColors != null) {
         blockColors.register(layers, blocks);
      } else {
         for (Block block : blocks) {
            map.put(block, layers);
         }
      }
   }

   public static void register(BlockTintsFactory factory, Block[] blocks) {
      for (Block block : blocks) {
         if (map != null && map.containsKey(block)) {
            throw new IllegalStateException(
               "A static block color provider for the block: %s has already been registered and as such no dynamic usage is allowed!".formatted(block)
            );
         }

         if (blockColors != null && !blockColors.getTintSources(block.defaultBlockState()).isEmpty()) {
            throw new IllegalStateException(
               "A static block color provider for the block: %s has already been registered and as such no dynamic usage is allowed!".formatted(block)
            );
         }

         factories.put(block, factory);
      }
   }

   public static @Nullable BlockTintsFactory getFactory(BlockState blockState) {
      return factories.get(blockState.getBlock());
   }
}
