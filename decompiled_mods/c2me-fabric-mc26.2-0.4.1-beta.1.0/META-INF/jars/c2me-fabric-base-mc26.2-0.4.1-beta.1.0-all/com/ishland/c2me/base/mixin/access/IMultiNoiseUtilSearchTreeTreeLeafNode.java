package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.biome.Climate.RTree.Leaf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Leaf.class)
public interface IMultiNoiseUtilSearchTreeTreeLeafNode<T> {
   @Accessor("value")
   T getValue();
}
