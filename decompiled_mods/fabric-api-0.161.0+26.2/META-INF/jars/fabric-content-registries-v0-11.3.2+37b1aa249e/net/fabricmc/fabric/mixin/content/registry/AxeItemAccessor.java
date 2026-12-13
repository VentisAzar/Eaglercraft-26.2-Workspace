package net.fabricmc.fabric.mixin.content.registry;

import java.util.Map;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AxeItem.class)
public interface AxeItemAccessor {
   @Accessor("STRIPPABLES")
   static Map<Block, Block> getStrippables() {
      throw new AssertionError("Untransformed @Accessor");
   }

   @Accessor("STRIPPABLES")
   @Mutable
   static void setStrippables(Map<Block, Block> strippedBlocks) {
      throw new AssertionError("Untransformed @Accessor");
   }
}
