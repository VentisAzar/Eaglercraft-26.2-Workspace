package net.fabricmc.fabric.mixin.transfer;

import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CompoundContainer.class)
public interface CompoundContainerAccessor {
   @Accessor("container1")
   Container fabric_getContainer1();

   @Accessor("container2")
   Container fabric_getContainer2();
}
