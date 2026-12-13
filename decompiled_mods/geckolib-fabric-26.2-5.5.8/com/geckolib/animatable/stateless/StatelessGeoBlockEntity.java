package com.geckolib.animatable.stateless;

import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animation.RawAnimation;
import com.geckolib.network.packet.blockentity.StatelessBlockEntityPlayAnimPacket;
import com.geckolib.network.packet.blockentity.StatelessBlockEntityStopAnimPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

public non-sealed interface StatelessGeoBlockEntity extends StatelessAnimatable, GeoBlockEntity {
   @Override
   default void playAnimation(RawAnimation animation) {
      if (this instanceof BlockEntity self) {
         if (self.getLevel() instanceof ServerLevel level) {
            GeckoLibServices.NETWORK
               .sendToAllPlayersTrackingBlock(new StatelessBlockEntityPlayAnimPacket(self.getBlockPos(), animation), level, self.getBlockPos());
         } else {
            this.handleClientAnimationPlay(this, 0L, animation);
         }
      } else {
         throw new ClassCastException("Cannot use StatelessGeoBlockEntity on a non-BlockEntity animatable!");
      }
   }

   @Override
   default void stopAnimation(String animation) {
      if (this instanceof BlockEntity self) {
         if (self.getLevel() instanceof ServerLevel level) {
            GeckoLibServices.NETWORK
               .sendToAllPlayersTrackingBlock(new StatelessBlockEntityStopAnimPacket(self.getBlockPos(), animation), level, self.getBlockPos());
         } else {
            this.handleClientAnimationStop(this, 0L, animation);
         }
      } else {
         throw new ClassCastException("Cannot use StatelessGeoBlockEntity on a non-BlockEntity animatable!");
      }
   }
}
