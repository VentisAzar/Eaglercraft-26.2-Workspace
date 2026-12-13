package net.fabricmc.fabric.api.client.model.loading.v1.wrapper;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModel.BakingContext;
import net.minecraft.client.renderer.item.ItemModel.Unbaked;
import net.minecraft.client.resources.model.ResolvableModel.Resolver;
import org.joml.Matrix4fc;

public abstract class WrapperUnbakedItemModel implements Unbaked {
   protected Unbaked wrapped;

   protected WrapperUnbakedItemModel() {
   }

   protected WrapperUnbakedItemModel(Unbaked wrapped) {
      this.wrapped = wrapped;
   }

   public void resolveDependencies(Resolver resolver) {
      this.wrapped.resolveDependencies(resolver);
   }

   public MapCodec<? extends Unbaked> type() {
      return this.wrapped.type();
   }

   public ItemModel bake(BakingContext context, Matrix4fc transformation) {
      return this.wrapped.bake(context, transformation);
   }
}
