package ca.fxco.moreculling.utils;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.blockstate.StateCullingShapeCache;
import ca.fxco.moreculling.api.model.BakedOpacity;
import ca.fxco.moreculling.mixin.accessors.BlockStateModelSetAccessor;
import java.util.Map;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;

public class CacheUtils {
   public static void resetAllCache() {
      if (!CompatUtils.IS_MODERNFIX_LOADED || !ModernFixMixinPlugin.instance.isOptionEnabled("perf.dynamic_resources")) {
         Block.BLOCK_STATE_REGISTRY.forEach(state -> ((StateCullingShapeCache)state).moreculling$initCustomCullingShape());
         if (MoreCulling.bakedModelManager != null) {
            Map<BlockState, BlockStateModel> allModels = ((BlockStateModelSetAccessor)MoreCulling.bakedModelManager.getBlockStateModelSet()).getModels();
            allModels.forEach((state, model) -> {
               if (!state.canOcclude()) {
                  ((BakedOpacity)model).moreculling$resetTranslucencyCache(state);
               }
            });
            MoreCulling.LOGGER.info(allModels.size() + " cache(s) were cleared!");
         }
      }
   }
}
