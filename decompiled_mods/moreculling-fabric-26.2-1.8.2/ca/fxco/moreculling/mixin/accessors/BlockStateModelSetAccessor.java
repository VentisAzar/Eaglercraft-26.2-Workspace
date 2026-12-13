package ca.fxco.moreculling.mixin.accessors;

import java.util.Map;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockStateModelSet.class)
public interface BlockStateModelSetAccessor {
   @Accessor("modelByState")
   Map<BlockState, BlockStateModel> getModels();
}
