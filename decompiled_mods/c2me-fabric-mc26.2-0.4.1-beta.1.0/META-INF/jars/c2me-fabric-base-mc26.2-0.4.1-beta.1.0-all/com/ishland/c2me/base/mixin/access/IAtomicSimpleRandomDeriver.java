package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.levelgen.LegacyRandomSource.LegacyPositionalRandomFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LegacyPositionalRandomFactory.class)
public interface IAtomicSimpleRandomDeriver {
   @Accessor("seed")
   long getSeed();
}
