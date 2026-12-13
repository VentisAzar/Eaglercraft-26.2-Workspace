package ca.fxco.moreculling.platform.services;

import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public interface IPlatformHelper {
   String getPlatformName();

   boolean isModLoaded(String var1);

   boolean isDevelopmentEnvironment();

   String getModName(String var1);

   List<BakedQuad> getQuads(BlockStateModel var1, BlockState var2, Direction var3, RandomSource var4, BlockAndTintGetter var5, BlockPos var6);
}
