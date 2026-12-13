package com.geckolib.animation.keyframehandler;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.KeyFrameEvent;
import com.geckolib.cache.animation.keyframeevent.SoundKeyframeData;
import com.geckolib.constant.DataTickets;
import com.geckolib.util.ClientUtil;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class AutoPlayingSoundKeyframeHandler<A extends GeoAnimatable> implements AnimationController.KeyframeEventHandler<A, SoundKeyframeData> {
   @Override
   public void handle(KeyFrameEvent<A, SoundKeyframeData> event) {
      Level level = ClientUtil.getLevel();
      if (level != null) {
         String[] segments = event.keyframeData().getSound().split("\\|");
         BuiltInRegistries.SOUND_EVENT
            .get((Identifier)Identifier.read(segments[0]).getOrThrow())
            .ifPresent(
               sound -> {
                  Vec3 position = event.renderState()
                     .getOrDefaultGeckolibData(
                        DataTickets.POSITION,
                        event.renderState() instanceof EntityRenderState entityState ? new Vec3(entityState.x, entityState.y, entityState.z) : null
                     );
                  Class<? extends GeoAnimatable> animatableClass = event.renderState()
                     .getOrDefaultGeckolibData(DataTickets.ANIMATABLE_CLASS, GeoAnimatable.class);
                  if (position != null) {
                     float volume = segments.length > 1 ? Float.parseFloat(segments[1]) : 1.0F;
                     float pitch = segments.length > 2 ? Float.parseFloat(segments[2]) : 1.0F;
                     SoundSource source = animatableClass.isAssignableFrom(BlockEntity.class)
                        ? SoundSource.BLOCKS
                        : (animatableClass.isAssignableFrom(Enemy.class) ? SoundSource.HOSTILE : SoundSource.NEUTRAL);
                     level.playLocalSound(position.x, position.y, position.z, (SoundEvent)sound.value(), source, volume, pitch, false);
                  } else {
                     GeckoLibConstants.LOGGER
                        .warn("Found sound keyframe handler, but AnimationState had no position data for animatable: {}", animatableClass.getName());
                  }
               }
            );
      }
   }
}
