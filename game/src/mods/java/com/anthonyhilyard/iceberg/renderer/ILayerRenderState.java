package com.anthonyhilyard.iceberg.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemDisplayContext;

public interface ILayerRenderState {
   void renderWithoutTransform(PoseStack var1, ItemDisplayContext var2, SubmitNodeCollector var3, int var4, int var5, int var6);
}
