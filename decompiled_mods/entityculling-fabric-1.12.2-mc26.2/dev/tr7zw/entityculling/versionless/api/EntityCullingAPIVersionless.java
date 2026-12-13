package dev.tr7zw.entityculling.versionless.api;

import dev.tr7zw.transition.event.Event;
import dev.tr7zw.transition.event.EventFactory;
import lombok.Generated;

public final class EntityCullingAPIVersionless {
   private static final Event<CullingProvider> CULLING_EVENT = EventFactory.createEvent();

   @Generated
   private EntityCullingAPIVersionless() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   @Generated
   public static Event<CullingProvider> getCULLING_EVENT() {
      return CULLING_EVENT;
   }
}
