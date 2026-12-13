package com.finndog.moogs_structures.mixins.terrainadaptation;

import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Beardifier.class)
public interface BeardifierAccessor {
   @Accessor
   BoundingBox getAffectedBox();

   @Mutable
   @Accessor("affectedBox")
   void setAffectedBox(BoundingBox var1);
}
