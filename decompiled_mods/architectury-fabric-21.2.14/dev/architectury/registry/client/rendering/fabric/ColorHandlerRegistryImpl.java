package dev.architectury.registry.client.rendering.fabric;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;

public class ColorHandlerRegistryImpl {
   @SafeVarargs
   public static void registerBlockColors(BlockTintSource blockColor, Supplier<? extends Block>... blocks) {
      Objects.requireNonNull(blockColor, "color is null!");
      BlockColorRegistry.register(List.of(blockColor), unpackBlocks(blocks));
   }

   private static Block[] unpackBlocks(Supplier<? extends Block>[] blocks) {
      Block[] array = new Block[blocks.length];

      for (int i = 0; i < blocks.length; i++) {
         array[i] = Objects.requireNonNull(blocks[i].get());
      }

      return array;
   }
}
