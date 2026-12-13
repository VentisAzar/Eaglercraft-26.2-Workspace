package net.fabricmc.fabric.mixin.client.renderer.block.model;

import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.Selector;
import net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel.SharedBakedState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SharedBakedState.class)
public interface MultiPartModelSharedBakedStateAccessor {
   @Accessor("selectors")
   List<Selector<BlockStateModel>> getSelectors();
}
