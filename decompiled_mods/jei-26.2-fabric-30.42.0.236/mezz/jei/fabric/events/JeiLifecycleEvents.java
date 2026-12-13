package mezz.jei.fabric.events;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ReloadableResourceManager;

public class JeiLifecycleEvents {
   public static final Event<Runnable> GAME_STOP = createRunnableEvent();
   public static final Event<Runnable> AFTER_RECIPES_UPDATED = createRunnableEvent();
   public static final Event<JeiLifecycleEvents.RegisterResourceReloadListener> REGISTER_RESOURCE_RELOAD_LISTENER = createResourceReloadListenerEvent();

   private static Event<Runnable> createRunnableEvent() {
      return EventFactory.createArrayBacked(Runnable.class, JeiLifecycleEvents::createRunnableInvoker);
   }

   private static Runnable createRunnableInvoker(Runnable[] callbacks) {
      return () -> {
         for (Runnable callback : callbacks) {
            callback.run();
         }
      };
   }

   private static Event<JeiLifecycleEvents.RegisterResourceReloadListener> createResourceReloadListenerEvent() {
      return EventFactory.createArrayBacked(JeiLifecycleEvents.RegisterResourceReloadListener.class, JeiLifecycleEvents::createResourceReloadListenerInvoker);
   }

   private static JeiLifecycleEvents.RegisterResourceReloadListener createResourceReloadListenerInvoker(
      JeiLifecycleEvents.RegisterResourceReloadListener[] callbacks
   ) {
      return (resourceManager, textureManager) -> {
         for (JeiLifecycleEvents.RegisterResourceReloadListener callback : callbacks) {
            callback.registerResourceReloadListener(resourceManager, textureManager);
         }
      };
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface RegisterResourceReloadListener {
      void registerResourceReloadListener(ReloadableResourceManager var1, TextureManager var2);
   }
}
