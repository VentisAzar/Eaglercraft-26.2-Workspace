package com.ishland.c2me.base.mixin.access;

import java.util.BitSet;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BelowZeroRetrogen.class)
public interface IBelowZeroRetrogen {
   @Accessor("missingBedrock")
   BitSet getMissingBedrock();

   @Invoker("targetStatus")
   ChunkStatus invokeGetTargetStatus();
}
