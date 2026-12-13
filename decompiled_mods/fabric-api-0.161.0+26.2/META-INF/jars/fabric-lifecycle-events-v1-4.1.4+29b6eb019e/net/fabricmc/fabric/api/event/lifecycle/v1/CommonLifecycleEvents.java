package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.RegistryAccess;

public final class CommonLifecycleEvents {
   public static final Event<CommonLifecycleEvents.TagsLoaded> TAGS_LOADED = EventFactory.createArrayBacked(
      CommonLifecycleEvents.TagsLoaded.class, callbacks -> (registries, client) -> {
         for (CommonLifecycleEvents.TagsLoaded callback : callbacks) {
            callback.onTagsLoaded(registries, client);
         }
      }
   );

   private CommonLifecycleEvents() {
   }

   public interface TagsLoaded {
      void onTagsLoaded(RegistryAccess var1, boolean var2);
   }
}
