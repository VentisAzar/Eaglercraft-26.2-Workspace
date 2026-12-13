package net.fabricmc.fabric.api.client.model.loading.v1.wrapper;

import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.UnbakedModel.GuiLight;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots.Data;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public abstract class WrapperUnbakedModel implements UnbakedModel {
   protected UnbakedModel wrapped;

   protected WrapperUnbakedModel() {
   }

   protected WrapperUnbakedModel(UnbakedModel wrapped) {
      this.wrapped = wrapped;
   }

   public @Nullable Boolean ambientOcclusion() {
      return this.wrapped.ambientOcclusion();
   }

   public @Nullable GuiLight guiLight() {
      return this.wrapped.guiLight();
   }

   public @Nullable ItemTransforms transforms() {
      return this.wrapped.transforms();
   }

   public Data textureSlots() {
      return this.wrapped.textureSlots();
   }

   public @Nullable UnbakedGeometry geometry() {
      return this.wrapped.geometry();
   }

   public @Nullable Identifier parent() {
      return this.wrapped.parent();
   }
}
