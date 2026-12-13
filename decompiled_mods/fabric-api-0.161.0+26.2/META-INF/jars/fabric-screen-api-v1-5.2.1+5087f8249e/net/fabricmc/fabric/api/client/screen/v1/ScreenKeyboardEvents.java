package net.fabricmc.fabric.api.client.screen.v1;

import java.util.Objects;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.impl.client.screen.ScreenExtensions;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class ScreenKeyboardEvents {
   public static Event<ScreenKeyboardEvents.AllowKeyPress> allowKeyPress(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAllowKeyPressEvent();
   }

   public static Event<ScreenKeyboardEvents.BeforeKeyPress> beforeKeyPress(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeKeyPressEvent();
   }

   public static Event<ScreenKeyboardEvents.AfterKeyPress> afterKeyPress(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterKeyPressEvent();
   }

   public static Event<ScreenKeyboardEvents.AllowKeyRelease> allowKeyRelease(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAllowKeyReleaseEvent();
   }

   public static Event<ScreenKeyboardEvents.BeforeKeyRelease> beforeKeyRelease(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeKeyReleaseEvent();
   }

   public static Event<ScreenKeyboardEvents.AfterKeyRelease> afterKeyRelease(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterKeyReleaseEvent();
   }

   public static Event<ScreenKeyboardEvents.AllowCharType> allowCharType(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAllowCharTypeEvent();
   }

   public static Event<ScreenKeyboardEvents.BeforeCharType> beforeCharType(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getBeforeCharTypeEvent();
   }

   public static Event<ScreenKeyboardEvents.AfterCharType> afterCharType(Screen screen) {
      Objects.requireNonNull(screen, "Screen cannot be null");
      return ScreenExtensions.getExtensions(screen).fabric_getAfterCharTypeEvent();
   }

   private ScreenKeyboardEvents() {
   }

   @FunctionalInterface
   public interface AfterCharType {
      void afterCharType(Screen var1, CharacterEvent var2);
   }

   @FunctionalInterface
   public interface AfterKeyPress {
      void afterKeyPress(Screen var1, KeyEvent var2);
   }

   @FunctionalInterface
   public interface AfterKeyRelease {
      void afterKeyRelease(Screen var1, KeyEvent var2);
   }

   @FunctionalInterface
   public interface AllowCharType {
      boolean allowCharType(Screen var1, CharacterEvent var2);
   }

   @FunctionalInterface
   public interface AllowKeyPress {
      boolean allowKeyPress(Screen var1, KeyEvent var2);
   }

   @FunctionalInterface
   public interface AllowKeyRelease {
      boolean allowKeyRelease(Screen var1, KeyEvent var2);
   }

   @FunctionalInterface
   public interface BeforeCharType {
      void beforeCharType(Screen var1, CharacterEvent var2);
   }

   @FunctionalInterface
   public interface BeforeKeyPress {
      void beforeKeyPress(Screen var1, KeyEvent var2);
   }

   @FunctionalInterface
   public interface BeforeKeyRelease {
      void beforeKeyRelease(Screen var1, KeyEvent var2);
   }
}
