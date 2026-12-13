package com.geckolib.animatable.stateless;

import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animation.RawAnimation;
import com.geckolib.network.packet.entity.StatelessEntityPlayAnimPacket;
import com.geckolib.network.packet.entity.StatelessEntityStopAnimPacket;
import net.minecraft.world.entity.Entity;

public non-sealed interface StatelessGeoEntity extends StatelessAnimatable, GeoEntity {
   @Override
   default void playAnimation(RawAnimation animation) {
      if (this instanceof Entity self) {
         if (self.level().isClientSide()) {
            this.handleClientAnimationPlay(this, self.getId(), animation);
         } else {
            GeckoLibServices.NETWORK.sendToAllPlayersTrackingEntity(new StatelessEntityPlayAnimPacket(self.getId(), false, animation), self);
         }
      } else {
         throw new ClassCastException("Cannot use StatelessGeoEntity on a non-entity animatable!");
      }
   }

   @Override
   default void stopAnimation(String animation) {
      if (this instanceof Entity self) {
         if (self.level().isClientSide()) {
            this.handleClientAnimationStop(this, self.getId(), animation);
         } else {
            GeckoLibServices.NETWORK.sendToAllPlayersTrackingEntity(new StatelessEntityStopAnimPacket(self.getId(), false, animation), self);
         }
      } else {
         throw new ClassCastException("Cannot use StatelessGeoEntity on a non-entity animatable!");
      }
   }
}
