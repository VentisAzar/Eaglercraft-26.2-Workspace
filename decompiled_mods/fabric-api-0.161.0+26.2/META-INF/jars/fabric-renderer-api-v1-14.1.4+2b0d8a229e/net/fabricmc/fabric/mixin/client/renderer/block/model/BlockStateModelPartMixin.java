package net.fabricmc.fabric.mixin.client.renderer.block.model;

import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockStateModelPart.class)
interface BlockStateModelPartMixin extends FabricBlockStateModelPart {
}
