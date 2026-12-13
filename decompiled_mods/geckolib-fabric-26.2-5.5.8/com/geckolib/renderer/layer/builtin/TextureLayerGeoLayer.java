package com.geckolib.renderer.layer.builtin;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import java.util.function.Function;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class TextureLayerGeoLayer<T extends GeoAnimatable, O, R extends GeoRenderState> extends GeoRenderLayer<T, O, R> {
   protected final Identifier texture;
   protected final @Nullable Function<Identifier, RenderType> renderType;

   TextureLayerGeoLayer(GeoRenderer<T, O, R> renderer) {
      this(renderer, MissingTextureAtlasSprite.getLocation(), null);
   }

   public TextureLayerGeoLayer(GeoRenderer<T, O, R> renderer, Identifier texture) {
      this(renderer, texture, null);
   }

   public TextureLayerGeoLayer(GeoRenderer<T, O, R> renderer, Identifier texture, @Nullable Function<Identifier, RenderType> renderTypeFunction) {
      super(renderer);
      this.texture = texture;
      this.renderType = renderTypeFunction;
   }

   @Override
   protected Identifier getTextureResource(R renderState) {
      return this.texture;
   }

   protected @Nullable RenderType getRenderType(R renderState) {
      Identifier texture = this.getTextureResource(renderState);
      return this.renderType == null ? this.renderer.getRenderType(renderState, texture) : this.renderType.apply(texture);
   }

   @Override
   public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      if (renderPassInfo.willRender()) {
         RenderType renderType = this.getRenderType(renderPassInfo.renderState());
         if (renderType != null) {
            this.renderer.submitRenderTasks(renderPassInfo, renderTasks.order(1), renderType);
         }
      }
   }
}
