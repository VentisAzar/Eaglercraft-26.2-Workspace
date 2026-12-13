package dev.architectury.registry.client.rendering;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.client.rendering.fabric.BlockEntityRendererRegistryImpl;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class BlockEntityRendererRegistry {
   private BlockEntityRendererRegistry() {
   }

   @ExpectPlatform
   @Transformed
   public static <E extends BlockEntity, S extends BlockEntityRenderState> void register(
      BlockEntityType<E> type, BlockEntityRendererProvider<? super E, ? super S> provider
   ) {
      BlockEntityRendererRegistryImpl.register(type, provider);
   }
}
