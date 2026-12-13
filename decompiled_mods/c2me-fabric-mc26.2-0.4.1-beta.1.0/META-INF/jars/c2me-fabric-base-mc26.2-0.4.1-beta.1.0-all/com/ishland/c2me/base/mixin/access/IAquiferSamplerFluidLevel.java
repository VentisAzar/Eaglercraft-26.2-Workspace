package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.levelgen.Aquifer.FluidStatus;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidStatus.class)
public interface IAquiferSamplerFluidLevel {
}
