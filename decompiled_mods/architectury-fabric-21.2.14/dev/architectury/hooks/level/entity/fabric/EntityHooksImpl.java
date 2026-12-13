package dev.architectury.hooks.level.entity.fabric;

import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.entity.EntityInLevelCallback;

public class EntityHooksImpl {
   public static EntityInLevelCallback wrapEntityInLevelCallback(final Entity entity, final EntityInLevelCallback callback) {
      if (callback == EntityInLevelCallback.NULL) {
         return callback;
      } else {
         return callback == null
            ? callback
            : new EntityInLevelCallback() {
               private long lastSectionKey = SectionPos.asLong(entity.blockPosition());

               public void onMove() {
                  callback.onMove();
                  long currentSectionKey = SectionPos.asLong(entity.blockPosition());
                  if (currentSectionKey != this.lastSectionKey) {
                     EntityEvent.ENTER_SECTION
                        .invoker()
                        .enterSection(
                           entity,
                           SectionPos.x(this.lastSectionKey),
                           SectionPos.y(this.lastSectionKey),
                           SectionPos.z(this.lastSectionKey),
                           SectionPos.x(currentSectionKey),
                           SectionPos.y(currentSectionKey),
                           SectionPos.z(currentSectionKey)
                        );
                     this.lastSectionKey = currentSectionKey;
                  }
               }

               public void onRemove(RemovalReason removalReason) {
                  callback.onRemove(removalReason);
               }
            };
      }
   }
}
