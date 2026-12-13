package dev.architectury.registry.client.rendering;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.client.rendering.fabric.ColorHandlerRegistryImpl;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.Block;

public final class ColorHandlerRegistry {
   private ColorHandlerRegistry() {
   }

   public static void registerBlockColors(BlockTintSource color, Block... blocks) {
      Supplier<Block>[] array = new Supplier[blocks.length];

      for (int i = 0; i < blocks.length; i++) {
         Block block = Objects.requireNonNull(blocks[i], "blocks[i] is null!");
         array[i] = () -> block;
      }

      registerBlockColors(color, array);
   }

   @SafeVarargs
   @ExpectPlatform
   @Transformed
   public static void registerBlockColors(BlockTintSource color, Supplier<? extends Block>... blocks) {
      ColorHandlerRegistryImpl.registerBlockColors(color, blocks);
   }
}
