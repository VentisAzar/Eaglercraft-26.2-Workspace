package com.geckolib.network.packet.entity;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.GeoReplacedEntity;
import com.geckolib.network.packet.MultiloaderPacket;
import com.geckolib.util.ClientUtil;
import com.geckolib.util.RenderUtil;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public record StopTriggeredEntityAnimPacket(int entityId, boolean isReplacedEntity, Optional<String> controllerName, Optional<String> animName)
   implements MultiloaderPacket {
   public static final Type<StopTriggeredEntityAnimPacket> TYPE = new Type(GeckoLibConstants.id("stop_triggered_entity_anim"));
   public static final StreamCodec<FriendlyByteBuf, StopTriggeredEntityAnimPacket> CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      StopTriggeredEntityAnimPacket::entityId,
      ByteBufCodecs.BOOL,
      StopTriggeredEntityAnimPacket::isReplacedEntity,
      ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional),
      StopTriggeredEntityAnimPacket::controllerName,
      ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional),
      StopTriggeredEntityAnimPacket::animName,
      StopTriggeredEntityAnimPacket::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   @Override
   public void receiveMessage(@Nullable Player sender, Consumer<Runnable> workQueue) {
      workQueue.accept(() -> {
         Level level = ClientUtil.getLevel();
         Entity entity;
         if (level != null && (entity = level.getEntity(this.entityId)) != null) {
            if (!this.isReplacedEntity) {
               if (entity instanceof GeoEntity geoEntity) {
                  geoEntity.stopTriggeredAnim(this.controllerName.orElse(null), this.animName.orElse(null));
               }
            } else {
               if (RenderUtil.getReplacedAnimatable(entity.getType()) instanceof GeoReplacedEntity replacedEntity) {
                  replacedEntity.stopTriggeredAnim(entity, this.controllerName.orElse(null), this.animName.orElse(null));
               }
            }
         }
      });
   }
}
