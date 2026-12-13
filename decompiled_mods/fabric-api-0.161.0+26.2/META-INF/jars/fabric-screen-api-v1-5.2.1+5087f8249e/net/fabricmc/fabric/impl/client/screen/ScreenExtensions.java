package net.fabricmc.fabric.impl.client.screen;

import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

public interface ScreenExtensions {
   static ScreenExtensions getExtensions(Screen screen) {
      return (ScreenExtensions)screen;
   }

   List<AbstractWidget> fabric_getButtons();

   Event<ScreenEvents.Remove> fabric_getRemoveEvent();

   Event<ScreenEvents.BeforeTick> fabric_getBeforeTickEvent();

   Event<ScreenEvents.AfterTick> fabric_getAfterTickEvent();

   Event<ScreenEvents.BeforeExtract> fabric_getBeforeExtractEvent();

   Event<ScreenEvents.AfterBackground> fabric_getAfterBackgroundEvent();

   Event<ScreenEvents.AfterForeground> fabric_getAfterForegroundEvent();

   Event<ScreenEvents.AfterExtract> fabric_getAfterExtractEvent();

   Event<ScreenKeyboardEvents.AllowKeyPress> fabric_getAllowKeyPressEvent();

   Event<ScreenKeyboardEvents.BeforeKeyPress> fabric_getBeforeKeyPressEvent();

   Event<ScreenKeyboardEvents.AfterKeyPress> fabric_getAfterKeyPressEvent();

   Event<ScreenKeyboardEvents.AllowKeyRelease> fabric_getAllowKeyReleaseEvent();

   Event<ScreenKeyboardEvents.BeforeKeyRelease> fabric_getBeforeKeyReleaseEvent();

   Event<ScreenKeyboardEvents.AfterKeyRelease> fabric_getAfterKeyReleaseEvent();

   Event<ScreenKeyboardEvents.AllowCharType> fabric_getAllowCharTypeEvent();

   Event<ScreenKeyboardEvents.BeforeCharType> fabric_getBeforeCharTypeEvent();

   Event<ScreenKeyboardEvents.AfterCharType> fabric_getAfterCharTypeEvent();

   Event<ScreenMouseEvents.AllowMouseClick> fabric_getAllowMouseClickEvent();

   Event<ScreenMouseEvents.BeforeMouseClick> fabric_getBeforeMouseClickEvent();

   Event<ScreenMouseEvents.AfterMouseClick> fabric_getAfterMouseClickEvent();

   Event<ScreenMouseEvents.AllowMouseRelease> fabric_getAllowMouseReleaseEvent();

   Event<ScreenMouseEvents.BeforeMouseRelease> fabric_getBeforeMouseReleaseEvent();

   Event<ScreenMouseEvents.AfterMouseRelease> fabric_getAfterMouseReleaseEvent();

   Event<ScreenMouseEvents.AllowMouseDrag> fabric_getAllowMouseDragEvent();

   Event<ScreenMouseEvents.BeforeMouseDrag> fabric_getBeforeMouseDragEvent();

   Event<ScreenMouseEvents.AfterMouseDrag> fabric_getAfterMouseDragEvent();

   Event<ScreenMouseEvents.AllowMouseScroll> fabric_getAllowMouseScrollEvent();

   Event<ScreenMouseEvents.BeforeMouseScroll> fabric_getBeforeMouseScrollEvent();

   Event<ScreenMouseEvents.AfterMouseScroll> fabric_getAfterMouseScrollEvent();
}
