package mezz.jei.fabric.events;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.input.CharacterEvent;

public class JeiCharTypedEvents {
   public static final Event<JeiCharTypedEvents.BeforeCharTyped> BEFORE_CHAR_TYPED = createBeforeCharTypedEvent();
   public static final Event<JeiCharTypedEvents.AfterCharTyped> AFTER_CHAR_TYPED = createAfterCharTypedEvent();

   private static Event<JeiCharTypedEvents.BeforeCharTyped> createBeforeCharTypedEvent() {
      return EventFactory.createArrayBacked(JeiCharTypedEvents.BeforeCharTyped.class, JeiCharTypedEvents::createBeforeCharTypedInvoker);
   }

   private static JeiCharTypedEvents.BeforeCharTyped createBeforeCharTypedInvoker(JeiCharTypedEvents.BeforeCharTyped[] callbacks) {
      return (windowHandle, event) -> {
         for (JeiCharTypedEvents.BeforeCharTyped callback : callbacks) {
            if (callback.beforeCharTyped(windowHandle, event)) {
               return true;
            }
         }

         return false;
      };
   }

   private static Event<JeiCharTypedEvents.AfterCharTyped> createAfterCharTypedEvent() {
      return EventFactory.createArrayBacked(JeiCharTypedEvents.AfterCharTyped.class, JeiCharTypedEvents::createAfterCharTypedInvoker);
   }

   private static JeiCharTypedEvents.AfterCharTyped createAfterCharTypedInvoker(JeiCharTypedEvents.AfterCharTyped[] callbacks) {
      return (windowHandle, event) -> {
         for (JeiCharTypedEvents.AfterCharTyped callback : callbacks) {
            if (callback.afterCharTyped(windowHandle, event)) {
               return true;
            }
         }

         return false;
      };
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface AfterCharTyped {
      boolean afterCharTyped(long var1, CharacterEvent var3);
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface BeforeCharTyped {
      boolean beforeCharTyped(long var1, CharacterEvent var3);
   }
}
