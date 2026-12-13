package net.fabricmc.fabric.mixin.client.rendering;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net/minecraft/client/renderer/StagedVertexBuffer$Draw")
interface StagedVertexBufferDrawAccessor {
   @Accessor("indexCount")
   int fabric$indexCount();
}
