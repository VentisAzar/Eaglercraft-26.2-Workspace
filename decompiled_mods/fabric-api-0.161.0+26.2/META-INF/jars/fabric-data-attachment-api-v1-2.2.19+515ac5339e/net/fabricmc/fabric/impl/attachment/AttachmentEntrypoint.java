package net.fabricmc.fabric.impl.attachment;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents.AfterEntityChange;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.MobConversion;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AfterRespawn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AttachmentEntrypoint implements ModInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("fabric-data-attachment-api-v1");

   public void onInitialize() {
      ServerPlayerEvents.AFTER_RESPAWN.register((AfterRespawn)(oldPlayer, newPlayer, alive) -> AttachmentTargetImpl.transfer(oldPlayer, newPlayer, !alive));
      ServerEntityLevelChangeEvents.AFTER_ENTITY_CHANGE_LEVEL
         .register((AfterEntityChange)(originalEntity, newEntity, origin, destination) -> AttachmentTargetImpl.transfer(originalEntity, newEntity, false));
      ServerLivingEntityEvents.MOB_CONVERSION
         .register((MobConversion)(previous, converted, keepEquipment) -> AttachmentTargetImpl.transfer(previous, converted, true));
   }
}
