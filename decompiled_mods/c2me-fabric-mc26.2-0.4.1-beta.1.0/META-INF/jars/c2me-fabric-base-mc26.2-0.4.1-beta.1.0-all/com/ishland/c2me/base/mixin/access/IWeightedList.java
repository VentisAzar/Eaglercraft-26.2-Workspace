package com.ishland.c2me.base.mixin.access;

import java.util.List;
import net.minecraft.world.entity.ai.behavior.ShufflingList;
import net.minecraft.world.entity.ai.behavior.ShufflingList.WeightedEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ShufflingList.class)
public interface IWeightedList<U> {
   @Accessor("entries")
   List<WeightedEntry<U>> getEntries();
}
