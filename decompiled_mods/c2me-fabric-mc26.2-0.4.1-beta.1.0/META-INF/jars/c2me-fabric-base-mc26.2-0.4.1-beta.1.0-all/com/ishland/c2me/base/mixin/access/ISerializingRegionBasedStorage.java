package com.ishland.c2me.base.mixin.access;

import net.minecraft.world.level.chunk.storage.SectionStorage;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SectionStorage.class)
public interface ISerializingRegionBasedStorage {
}
