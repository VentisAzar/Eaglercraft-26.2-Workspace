package net.fabricmc.fabric.mixin.client.renderer.block.particle;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
   @Unique
   private static @Nullable BlockPos pos;

   @WrapOperation(
      method = "submit",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;getParticleMaterial(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/resources/model/sprite/Material$Baked;"
      )
   )
   private static Baked getParticleMaterialProxy(BlockStateModelSet models, BlockState state, Operation<Baked> original, @Local(name = "player") Player player) {
      if (pos != null && player.level() instanceof BlockAndTintGetter level) {
         Baked material = models.getParticleMaterial(state, level, pos);
         pos = null;
         return material;
      } else {
         return (Baked)original.call(new Object[]{models, state});
      }
   }

   @Inject(method = "getViewBlockingState", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definition(id = "blockState", local = @Local(type = BlockState.class, name = "blockState"))
   @Expression("return blockState")
   private static void onReturnGetInWallBlockState(CallbackInfoReturnable<@Nullable BlockState> cir, @Local(name = "testPos") MutableBlockPos testPos) {
      pos = testPos.immutable();
   }
}
