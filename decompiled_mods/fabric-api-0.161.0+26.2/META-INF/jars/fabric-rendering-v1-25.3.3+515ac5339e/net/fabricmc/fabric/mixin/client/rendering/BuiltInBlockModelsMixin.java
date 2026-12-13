package net.fabricmc.fabric.mixin.client.rendering;

import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltInBlockModelsCallback;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.block.BuiltInBlockModels.Builder;
import net.minecraft.client.renderer.block.model.BlockModel.Unbaked;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BuiltInBlockModels.class)
abstract class BuiltInBlockModelsMixin {
   @Inject(
      method = "createBlockModels",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BuiltInBlockModels$Builder;build()Ljava/util/Map;")
   )
   private static void createBlockModels(CallbackInfoReturnable<Map<BlockState, Unbaked>> callback, @Local Builder builder) {
      ((BuiltInBlockModelsCallback)BuiltInBlockModelsCallback.EVENT.invoker()).createBlockModels(builder);
   }
}
