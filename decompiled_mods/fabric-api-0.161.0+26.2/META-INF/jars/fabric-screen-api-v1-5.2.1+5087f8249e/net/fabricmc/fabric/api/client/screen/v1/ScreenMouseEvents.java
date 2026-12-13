package net.fabricmc.fabric.api.client.screen.v1;

import java.util.Objects;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.impl.client.screen.ScreenExtensions;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public final class ScreenMouseEvents {
   public static Event<ScreenMouseEvents.AllowMouseClick> allowMouseClick(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAllowMouseClickEvent();
   }

   public static Event<ScreenMouseEvents.BeforeMouseClick> beforeMouseClick(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeMouseClickEvent();
   }

   public static Event<ScreenMouseEvents.AfterMouseClick> afterMouseClick(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterMouseClickEvent();
   }

   public static Event<ScreenMouseEvents.AllowMouseRelease> allowMouseRelease(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAllowMouseReleaseEvent();
   }

   public static Event<ScreenMouseEvents.BeforeMouseRelease> beforeMouseRelease(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeMouseReleaseEvent();
   }

   public static Event<ScreenMouseEvents.AfterMouseRelease> afterMouseRelease(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterMouseReleaseEvent();
   }

   public static Event<ScreenMouseEvents.AllowMouseDrag> allowMouseDrag(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAllowMouseDragEvent();
   }

   public static Event<ScreenMouseEvents.BeforeMouseDrag> beforeMouseDrag(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeMouseDragEvent();
   }

   public static Event<ScreenMouseEvents.AfterMouseDrag> afterMouseDrag(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterMouseDragEvent();
   }

   public static Event<ScreenMouseEvents.AllowMouseScroll> allowMouseScroll(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAllowMouseScrollEvent();
   }

   public static Event<ScreenMouseEvents.BeforeMouseScroll> beforeMouseScroll(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeMouseScrollEvent();
   }

   public static Event<ScreenMouseEvents.AfterMouseScroll> afterMouseScroll(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterMouseScrollEvent();
   }

   private ScreenMouseEvents() {
   }

   @FunctionalInterface
   public interface AfterMouseClick {
      boolean afterMouseClick(Screen var1, MouseButtonEvent var2, boolean var3);
   }

   @FunctionalInterface
   public interface AfterMouseDrag {
      boolean afterMouseDrag(Screen var1, MouseButtonEvent var2, double var3, double var5, boolean var7);
   }

   @FunctionalInterface
   public interface AfterMouseRelease {
      boolean afterMouseRelease(Screen var1, MouseButtonEvent var2, boolean var3);
   }

   @FunctionalInterface
   public interface AfterMouseScroll {
      boolean afterMouseScroll(Screen var1, double var2, double var4, double var6, double var8, boolean var10);
   }

   @FunctionalInterface
   public interface AllowMouseClick {
      boolean allowMouseClick(Screen var1, MouseButtonEvent var2);
   }

   @FunctionalInterface
   public interface AllowMouseDrag {
      boolean allowMouseDrag(Screen var1, MouseButtonEvent var2, double var3, double var5);
   }

   @FunctionalInterface
   public interface AllowMouseRelease {
      boolean allowMouseRelease(Screen var1, MouseButtonEvent var2);
   }

   @FunctionalInterface
   public interface AllowMouseScroll {
      boolean allowMouseScroll(Screen var1, double var2, double var4, double var6, double var8);
   }

   @FunctionalInterface
   public interface BeforeMouseClick {
      void beforeMouseClick(Screen var1, MouseButtonEvent var2);
   }

   @FunctionalInterface
   public interface BeforeMouseDrag {
      void beforeMouseDrag(Screen var1, MouseButtonEvent var2, double var3, double var5);
   }

   @FunctionalInterface
   public interface BeforeMouseRelease {
      void beforeMouseRelease(Screen var1, MouseButtonEvent var2);
   }

   @FunctionalInterface
   public interface BeforeMouseScroll {
      void beforeMouseScroll(Screen var1, double var2, double var4, double var6, double var8);
   }
}
