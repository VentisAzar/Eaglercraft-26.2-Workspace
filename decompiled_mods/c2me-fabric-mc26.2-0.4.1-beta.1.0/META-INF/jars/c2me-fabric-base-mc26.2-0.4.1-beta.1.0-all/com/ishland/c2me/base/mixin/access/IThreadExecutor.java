package com.ishland.c2me.base.mixin.access;

import net.minecraft.util.thread.BlockableEventLoop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BlockableEventLoop.class)
public interface IThreadExecutor {
   @Invoker("pollTask")
   boolean invokeRunTask();
}
