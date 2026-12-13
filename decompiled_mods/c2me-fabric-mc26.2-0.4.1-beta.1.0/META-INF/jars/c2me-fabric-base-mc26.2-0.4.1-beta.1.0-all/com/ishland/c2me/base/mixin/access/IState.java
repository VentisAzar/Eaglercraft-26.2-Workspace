package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.block.state.StateHolder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(StateHolder.class)
public interface IState<S> {
}
