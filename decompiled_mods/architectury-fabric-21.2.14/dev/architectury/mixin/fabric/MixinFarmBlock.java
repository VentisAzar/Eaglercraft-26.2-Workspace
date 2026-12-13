package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.InteractionEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Triple;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
public abstract class MixinFarmBlock {
   @Unique
   private static ThreadLocal<Triple<Long, Double, Entity>> turnToDirtLocal = new ThreadLocal<>();

   @Inject(
      method = "fallOn",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"
      )
   )
   private void fallOn(Level level, BlockState blockState, BlockPos blockPos, Entity entity, double d, CallbackInfo ci) {
      turnToDirtLocal.set(Triple.of(blockPos.asLong(), d, entity));
   }

   @Inject(method = "turnToDirt", at = @At("HEAD"), cancellable = true)
   private static void turnToDirt(@Nullable Entity entity, BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
      Triple<Long, Double, Entity> triple = turnToDirtLocal.get();
      turnToDirtLocal.remove();
      if (triple != null
         && (Long)triple.getLeft() == pos.asLong()
         && triple.getRight() == entity
         && InteractionEvent.FARMLAND_TRAMPLE.invoker().trample(level, pos, state, (Double)triple.getMiddle(), entity).interruptsFurtherEvaluation()) {
         ci.cancel();
      }
   }
}
