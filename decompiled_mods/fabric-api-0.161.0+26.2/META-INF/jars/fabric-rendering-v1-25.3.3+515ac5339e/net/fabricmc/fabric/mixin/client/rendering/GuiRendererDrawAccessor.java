package net.fabricmc.fabric.mixin.client.rendering;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.StagedVertexBuffer.Draw;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net/minecraft/client/gui/render/GuiRenderer$Draw")
interface GuiRendererDrawAccessor {
   @Accessor("pipeline")
   RenderPipeline fabric$pipeline();

   @Accessor("draw")
   Draw fabric$Draw();
}
