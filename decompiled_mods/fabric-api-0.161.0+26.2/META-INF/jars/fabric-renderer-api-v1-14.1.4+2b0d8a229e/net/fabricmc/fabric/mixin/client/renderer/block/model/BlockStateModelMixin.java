package net.fabricmc.fabric.mixin.client.renderer.block.model;

import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockStateModel.class)
interface BlockStateModelMixin extends FabricBlockStateModel {
}
