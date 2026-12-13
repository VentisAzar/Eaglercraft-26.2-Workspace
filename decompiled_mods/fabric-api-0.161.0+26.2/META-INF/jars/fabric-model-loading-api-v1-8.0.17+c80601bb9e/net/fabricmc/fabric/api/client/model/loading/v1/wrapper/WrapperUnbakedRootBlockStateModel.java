package net.fabricmc.fabric.api.client.model.loading.v1.wrapper;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel.Resolver;
import net.minecraft.world.level.block.state.BlockState;

public abstract class WrapperUnbakedRootBlockStateModel implements UnbakedRoot {
   protected UnbakedRoot wrapped;

   protected WrapperUnbakedRootBlockStateModel() {
   }

   protected WrapperUnbakedRootBlockStateModel(UnbakedRoot wrapped) {
      this.wrapped = wrapped;
   }

   public BlockStateModel bake(BlockState state, ModelBaker baker) {
      return this.wrapped.bake(state, baker);
   }

   public Object visualEqualityGroup(BlockState state) {
      return this.wrapped.visualEqualityGroup(state);
   }

   public void resolveDependencies(Resolver resolver) {
      this.wrapped.resolveDependencies(resolver);
   }
}
