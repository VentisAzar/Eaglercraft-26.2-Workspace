package com.geckolib.renderer.base;

import com.geckolib.cache.model.GeoBone;
import net.minecraft.client.renderer.SubmitNodeCollector;

@FunctionalInterface
public interface PerBoneRender<R extends GeoRenderState> {
   void submitRenderTask(RenderPassInfo<R> var1, GeoBone var2, SubmitNodeCollector var3);
}
