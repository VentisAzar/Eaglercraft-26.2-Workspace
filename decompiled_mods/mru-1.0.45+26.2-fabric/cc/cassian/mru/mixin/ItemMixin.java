package cc.cassian.mru.mixin;

import cc.cassian.mru.util.Identifiable;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Item.class)
public class ItemMixin implements Identifiable {
   @Shadow
   @Final
   private Reference<Item> builtInRegistryHolder;

   @Override
   public Identifier mru$identifier() {
      return this.builtInRegistryHolder.key().identifier();
   }
}
