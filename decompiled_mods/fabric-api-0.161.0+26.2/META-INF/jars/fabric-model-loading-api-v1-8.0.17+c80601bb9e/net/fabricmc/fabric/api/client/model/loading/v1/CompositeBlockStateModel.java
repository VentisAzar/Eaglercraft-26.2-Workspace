package net.fabricmc.fabric.api.client.model.loading.v1;

import java.util.List;
import net.fabricmc.fabric.impl.client.model.loading.CompositeBlockStateModelImpl;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface CompositeBlockStateModel extends BlockStateModel {
   static CompositeBlockStateModel of(List<BlockStateModel> models) {
      return CompositeBlockStateModelImpl.of(models);
   }

   @Unmodifiable List<BlockStateModel> models();

   @NonExtendable
   interface Unbaked extends CustomUnbakedBlockStateModel {
      static CompositeBlockStateModel.Unbaked of(List<net.minecraft.client.renderer.block.dispatch.BlockStateModel.Unbaked> models) {
         return CompositeBlockStateModelImpl.Unbaked.of(models);
      }

      @Unmodifiable List<Unbaked> models();
   }
}
