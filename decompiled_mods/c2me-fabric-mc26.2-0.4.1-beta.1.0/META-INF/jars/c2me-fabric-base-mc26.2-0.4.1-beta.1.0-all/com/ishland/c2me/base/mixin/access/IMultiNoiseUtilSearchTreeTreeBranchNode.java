package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.biome.Climate.RTree.Node;
import net.minecraft.world.level.biome.Climate.RTree.SubTree;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SubTree.class)
public interface IMultiNoiseUtilSearchTreeTreeBranchNode<T> {
   @Accessor("children")
   Node<T>[] getSubTree();
}
