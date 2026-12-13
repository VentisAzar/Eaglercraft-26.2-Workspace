package mezz.jei.fabric.events;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public class JeiScreenEvents {
   public static final Event<JeiScreenEvents.AllowDeferredTooltip> ALLOW_DEFERRED_TOOLTIP = EventFactory.createArrayBacked(
      JeiScreenEvents.AllowDeferredTooltip.class, callbacks -> guiGraphics -> {
         for (JeiScreenEvents.AllowDeferredTooltip callback : callbacks) {
            if (!callback.allow(guiGraphics)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<JeiScreenEvents.DrawForeground> DRAW_FOREGROUND = createDrawForegroundEvent();
   public static final Event<JeiScreenEvents.DrawBackground> DRAW_BACKGROUND = createDrawBackgroundEvent();

   private static Event<JeiScreenEvents.DrawForeground> createDrawForegroundEvent() {
      return EventFactory.createArrayBacked(JeiScreenEvents.DrawForeground.class, JeiScreenEvents::createDrawForegroundInvoker);
   }

   private static JeiScreenEvents.DrawForeground createDrawForegroundInvoker(JeiScreenEvents.DrawForeground[] callbacks) {
      return (screen, guiGraphics, mouseX, mouseY) -> {
         for (JeiScreenEvents.DrawForeground callback : callbacks) {
            callback.drawForeground(screen, guiGraphics, mouseX, mouseY);
         }
      };
   }

   private static Event<JeiScreenEvents.DrawBackground> createDrawBackgroundEvent() {
      return EventFactory.createArrayBacked(JeiScreenEvents.DrawBackground.class, JeiScreenEvents::createDrawBackgroundInvoker);
   }

   private static JeiScreenEvents.DrawBackground createDrawBackgroundInvoker(JeiScreenEvents.DrawBackground[] callbacks) {
      return (screen, guiGraphics) -> {
         for (JeiScreenEvents.DrawBackground callback : callbacks) {
            callback.drawBackground(screen, guiGraphics);
         }
      };
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface AllowDeferredTooltip {
      boolean allow(GuiGraphicsExtractor var1);
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface DrawBackground {
      void drawBackground(Screen var1, GuiGraphicsExtractor var2);
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface DrawForeground {
      void drawForeground(Screen var1, GuiGraphicsExtractor var2, int var3, int var4);
   }
}
