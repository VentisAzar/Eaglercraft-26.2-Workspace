package net.fabricmc.fabric.mixin.transfer;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemContainerContents.class)
public interface ItemContainerContentsAccessor {
   @Accessor("items")
   List<Optional<ItemStackTemplate>> fabric_getItems();
}
