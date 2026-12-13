package cc.cassian.mru.mixin;

import cc.cassian.mru.util.Identifiable;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Block.class)
public class BlockMixin implements Identifiable {
   @Shadow
   @Final
   private Reference<Block> builtInRegistryHolder;

   @Override
   public Identifier mru$identifier() {
      return this.builtInRegistryHolder.key().identifier();
   }
}
