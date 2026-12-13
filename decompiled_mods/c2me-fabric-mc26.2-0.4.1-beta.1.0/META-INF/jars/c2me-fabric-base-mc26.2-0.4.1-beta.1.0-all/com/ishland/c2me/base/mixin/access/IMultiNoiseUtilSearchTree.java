package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.biome.Climate.RTree;
import net.minecraft.world.level.biome.Climate.RTree.Node;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RTree.class)
public interface IMultiNoiseUtilSearchTree<T> {
   @Accessor("root")
   Node<T> getFirstNode();
}
