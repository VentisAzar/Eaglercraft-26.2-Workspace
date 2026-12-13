package com.geckolib.animatable;

import com.geckolib.GeckoLibConstants;
import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.manager.AnimatableManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

public interface GeoBlockEntity extends GeoAnimatable {
   @NonExtendable
   default void triggerAnim(@Nullable String controllerName, String animName) {
      BlockEntity blockEntity = (BlockEntity)this;
      Level level = blockEntity.getLevel();
      if (level == null) {
         GeckoLibConstants.LOGGER
            .error(
               "Attempting to trigger an animation for a BlockEntity too early! Must wait until after the BlockEntity has been set in the world. ({})",
               blockEntity.getClass()
            );
      } else {
         if (level.isClientSide()) {
            AnimatableManager<?> manager = this.getAnimatableInstanceCache().getManagerForId(0L);
            if (controllerName == null) {
               manager.tryTriggerAnimation(animName);
            } else {
               manager.tryTriggerAnimation(controllerName, animName);
            }
         } else {
            GeckoLibServices.NETWORK.triggerBlockEntityAnim(blockEntity.getBlockPos(), (ServerLevel)level, controllerName, animName);
         }
      }
   }

   @NonExtendable
   default void stopTriggeredAnim(@Nullable String controllerName, @Nullable String animName) {
      BlockEntity blockEntity = (BlockEntity)this;
      Level level = blockEntity.getLevel();
      if (level == null) {
         GeckoLibConstants.LOGGER
            .error(
               "Attempting to stop a triggered animation for a BlockEntity too early! Must wait until after the BlockEntity has been set in the world. ({})",
               blockEntity.getClass()
            );
      } else {
         if (level.isClientSide()) {
            AnimatableManager<GeoAnimatable> animatableManager = this.getAnimatableInstanceCache().getManagerForId(0L);
            if (controllerName != null) {
               animatableManager.stopTriggeredAnimation(controllerName, animName);
            } else {
               animatableManager.stopTriggeredAnimation(animName);
            }
         } else {
            GeckoLibServices.NETWORK.stopTriggeredBlockEntityAnim(blockEntity.getBlockPos(), (ServerLevel)level, controllerName, animName);
         }
      }
   }
}
