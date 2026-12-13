package net.fabricmc.fabric.api.client.model.loading.v1;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.impl.client.model.loading.CustomUnbakedBlockStateModelRegistry;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel.Unbaked;
import net.minecraft.resources.Identifier;

public interface CustomUnbakedBlockStateModel extends Unbaked {
   static void register(Identifier id, MapCodec<? extends CustomUnbakedBlockStateModel> codec) {
      CustomUnbakedBlockStateModelRegistry.register(id, codec);
   }

   MapCodec<? extends CustomUnbakedBlockStateModel> codec();
}
