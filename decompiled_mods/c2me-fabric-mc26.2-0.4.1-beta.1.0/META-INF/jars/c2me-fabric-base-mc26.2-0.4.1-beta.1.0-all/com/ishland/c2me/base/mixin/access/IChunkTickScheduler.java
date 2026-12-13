package com.ishland.c2me.base.mixin.access;

import java.util.List;
import java.util.Queue;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.SavedTick;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.SerializableTickContainer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelChunkTicks.class)
public interface IChunkTickScheduler<T> extends SerializableTickContainer<T> {
   @Accessor("pendingTicks")
   @Nullable
   List<SavedTick<T>> getTicks();

   @Accessor("tickQueue")
   Queue<ScheduledTick<T>> getTickQueue();
}
