package net.fabricmc.fabric.api.client.model.loading.v1;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel.UnbakedRoot;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@FunctionalInterface
public interface BlockStateResolver {
   void resolveBlockStates(BlockStateResolver.Context var1);

   @NonExtendable
   interface Context {
      Block block();

      void setModel(BlockState var1, UnbakedRoot var2);
   }
}
