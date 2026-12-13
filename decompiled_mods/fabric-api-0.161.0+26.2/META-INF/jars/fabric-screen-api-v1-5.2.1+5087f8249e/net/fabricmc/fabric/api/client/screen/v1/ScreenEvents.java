package net.fabricmc.fabric.api.client.screen.v1;

import java.util.Objects;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.impl.client.screen.ScreenExtensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenEvents {
   public static final Event<ScreenEvents.BeforeInit> BEFORE_INIT = EventFactory.createArrayBacked(
      ScreenEvents.BeforeInit.class, callbacks -> (client, screen, scaledWidth, scaledHeight) -> {
         for (ScreenEvents.BeforeInit callback : callbacks) {
            callback.beforeInit(client, screen, scaledWidth, scaledHeight);
         }
      }
   );
   public static final Event<ScreenEvents.AfterInit> AFTER_INIT = EventFactory.createArrayBacked(
      ScreenEvents.AfterInit.class, callbacks -> (client, screen, scaledWidth, scaledHeight) -> {
         for (ScreenEvents.AfterInit callback : callbacks) {
            callback.afterInit(client, screen, scaledWidth, scaledHeight);
         }
      }
   );

   public static Event<ScreenEvents.Remove> remove(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getRemoveEvent();
   }

   public static Event<ScreenEvents.BeforeExtract> beforeExtract(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeExtractEvent();
   }

   public static Event<ScreenEvents.AfterBackground> afterBackground(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterBackgroundEvent();
   }

   public static Event<ScreenEvents.AfterForeground> afterForeground(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterForegroundEvent();
   }

   public static Event<ScreenEvents.AfterExtract> afterExtract(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterExtractEvent();
   }

   public static Event<ScreenEvents.BeforeTick> beforeTick(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeTickEvent();
   }

   public static Event<ScreenEvents.AfterTick> afterTick(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterTickEvent();
   }

   private ScreenEvents() {
   }

   @FunctionalInterface
   public interface AfterBackground {
      void afterBackground(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   @FunctionalInterface
   public interface AfterExtract {
      void afterExtract(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   @FunctionalInterface
   public interface AfterForeground {
      void afterForeground(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   @FunctionalInterface
   public interface AfterInit {
      void afterInit(Minecraft var1, Screen var2, int var3, int var4);
   }

   @FunctionalInterface
   public interface AfterTick {
      void afterTick(Screen var1);
   }

   @FunctionalInterface
   public interface BeforeExtract {
      void beforeExtract(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   @FunctionalInterface
   public interface BeforeInit {
      void beforeInit(Minecraft var1, Screen var2, int var3, int var4);
   }

   @FunctionalInterface
   public interface BeforeTick {
      void beforeTick(Screen var1);
   }

   @FunctionalInterface
   public interface Remove {
      void onRemove(Screen var1);
   }
}
