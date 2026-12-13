package dev.architectury.registry.client.rendering.fabric;

import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BlockEntityRendererRegistryImpl {
   public static <E extends BlockEntity, S extends BlockEntityRenderState> void register(
      BlockEntityType<E> type, BlockEntityRendererProvider<? super E, ? super S> provider
   ) {
      BlockEntityRendererRegistry.register(type, provider);
   }
}
