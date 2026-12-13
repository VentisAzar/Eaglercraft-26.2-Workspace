package net.fabricmc.fabric.mixin.creativetab;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Row;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreativeModeTab.class)
public interface CreativeModeTabAccessor {
   @Accessor
   @Mutable
   @Final
   void setRow(Row var1);

   @Accessor
   @Mutable
   @Final
   void setColumn(int var1);
}
