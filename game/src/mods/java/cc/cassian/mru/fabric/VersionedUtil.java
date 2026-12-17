package cc.cassian.mru.fabric;

import net.fabricmc.fabric.api.registry.CompostableRegistry;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class VersionedUtil {
   public static void registerCompostable(ItemLike itemLike, float f) {
      CompostableRegistry.INSTANCE.add(itemLike, f);
   }

   public static void registerStrippable(Block input, Block output) {
      StrippableBlockRegistry.register(input, output);
   }

   public static void registerWaxable(Block input, Block output) {
      OxidizableBlocksRegistry.registerWaxable(input, output);
   }

   public static void registerOxidizable(Block input, Block output) {
      OxidizableBlocksRegistry.registerNextStage(input, output);
   }
}
