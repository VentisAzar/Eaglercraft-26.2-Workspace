package com.ishland.c2me.base.mixin.access;

import net.minecraft.nbt.ListTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ListTag.class)
public interface INbtList {
   @Invoker("identifyRawElementType")
   byte invokeGetSerializedType();
}
