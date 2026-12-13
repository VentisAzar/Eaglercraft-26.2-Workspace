package mezz.jei.fabric.startup;

import com.mojang.blaze3d.platform.Window;
import mezz.jei.common.Internal;
import mezz.jei.common.input.InputPhase;
import mezz.jei.common.input.UserInput;
import mezz.jei.fabric.events.JeiCharTypedEvents;
import mezz.jei.fabric.events.JeiScreenEvents;
import mezz.jei.fabric.input.KeyboardHandlerExtension;
import mezz.jei.gui.events.GuiEventHandler;
import mezz.jei.gui.input.ClientInputHandler;
import mezz.jei.gui.input.PinnedTooltipManager;
import mezz.jei.gui.startup.JeiEventHandlers;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.BeforeInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.Remove;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.Nullable;

public class EventRegistration {
   private @Nullable ClientInputHandler clientInputHandler;
   private @Nullable GuiEventHandler guiEventHandler;
   private boolean registered;

   public void setEventHandlers(JeiEventHandlers eventHandlers) {
      this.clear();
      this.clientInputHandler = eventHandlers.clientInputHandler();
      this.guiEventHandler = eventHandlers.guiEventHandler();
      if (!this.registered) {
         this.registerEvents();
         this.registered = true;
      }
   }

   private void registerEvents() {
      ScreenEvents.BEFORE_INIT.register((BeforeInit)(client, screen, scaledWidth, scaledHeight) -> this.registerScreenEvents(screen));
      JeiCharTypedEvents.BEFORE_CHAR_TYPED.register(this::beforeCharTyped);
      ScreenEvents.AFTER_INIT.register(this::afterInit);
      JeiScreenEvents.DRAW_FOREGROUND.register(this::drawForeground);
      JeiScreenEvents.DRAW_BACKGROUND.register(this::drawBackground);
      JeiScreenEvents.ALLOW_DEFERRED_TOOLTIP.register(this::allowDeferredTooltip);
   }

   private void registerScreenEvents(Screen screen) {
      if (this.guiEventHandler != null) {
         ScreenKeyboardEvents.allowKeyPress(screen).register(this::allowKeyPress);
         ScreenMouseEvents.allowMouseClick(screen).register(this::allowMouseClick);
         ScreenMouseEvents.allowMouseRelease(screen).register(this::allowMouseRelease);
         ScreenMouseEvents.allowMouseDrag(screen).register(this::allowMouseDrag);
         ScreenMouseEvents.allowMouseScroll(screen).register(this::allowMouseScroll);
         ScreenEvents.afterTick(screen).register(this::afterTick);
         ScreenEvents.remove(screen).register((Remove)removed -> {
            if (this.clientInputHandler != null) {
               this.clientInputHandler.onGuiChanged();
            }
         });
         ScreenEvents.beforeExtract(screen).register(this::beforeExtract);
      }
   }

   private void beforeExtract(Screen screen, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      if (this.guiEventHandler != null) {
         this.guiEventHandler.updateForScreenRender(screen, mouseX, mouseY);
      }
   }

   private boolean allowDeferredTooltip(GuiGraphicsExtractor guiGraphics) {
      return this.guiEventHandler == null || !PinnedTooltipManager.shouldSuppressExternalTooltip();
   }

   private boolean allowMouseClick(Screen screen, MouseButtonEvent event) {
      return this.clientInputHandler == null
         ? true
         : UserInput.fromVanilla(event, false, InputPhase.PRESS).map(input -> !this.clientInputHandler.onGuiMouseClicked(screen, input)).orElse(true);
   }

   private boolean allowMouseRelease(Screen screen, MouseButtonEvent event) {
      return this.clientInputHandler == null
         ? true
         : UserInput.fromVanilla(event, false, InputPhase.RELEASE).map(input -> !this.clientInputHandler.onGuiMouseReleased(screen, input)).orElse(true);
   }

   private boolean allowKeyPress(Screen screen, KeyEvent keyEvent) {
      if (this.clientInputHandler == null) {
         getKeyboardHandlerExtension().jei$setConsumeNextCharTyped(false);
         return true;
      } else {
         boolean hadKeyboardFocus = hasJeiKeyboardFocus();
         UserInput userInput = UserInput.fromVanilla(keyEvent);
         boolean consumed = this.clientInputHandler.onKeyboardKeyPressedPre(screen, userInput);
         boolean acquiredKeyboardFocus = !hadKeyboardFocus && hasJeiKeyboardFocus();
         boolean consumeNextCharTyped = consumed && acquiredKeyboardFocus;
         getKeyboardHandlerExtension().jei$setConsumeNextCharTyped(consumeNextCharTyped);
         return !consumed;
      }
   }

   private boolean allowMouseScroll(Screen screen, double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      return this.clientInputHandler == null ? true : !this.clientInputHandler.onGuiMouseScroll(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   private boolean allowMouseDrag(Screen screen, MouseButtonEvent event, double horizontalAmount, double verticalAmount) {
      return this.clientInputHandler == null ? true : !this.clientInputHandler.onGuiMouseDragged(screen, event, horizontalAmount, verticalAmount);
   }

   private void afterTick(Screen screen) {
      if (this.guiEventHandler != null) {
         this.guiEventHandler.onClientTick();
      }
   }

   private boolean beforeCharTyped(long windowHandle, CharacterEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      Window window = minecraft.getWindow();
      return window.handle() == windowHandle
            && this.clientInputHandler != null
            && minecraft.gui.screen() instanceof Screen screen
            && minecraft.gui.overlay() == null
         ? this.clientInputHandler.onKeyboardCharTypedPre(screen, event)
         : false;
   }

   private void afterInit(Minecraft client, Screen screen, int scaledWidth, int scaledHeight) {
      if (this.clientInputHandler != null) {
         this.clientInputHandler.onGuiChanged();
      }

      if (this.guiEventHandler != null) {
         this.guiEventHandler.onGuiInit(screen);
         this.guiEventHandler.onGuiOpen(screen);
      }
   }

   private void drawForeground(Screen screen, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.guiEventHandler != null) {
         this.guiEventHandler.drawForScreenForeground(screen, guiGraphics, mouseX, mouseY);
      }
   }

   private void drawBackground(Screen screen, GuiGraphicsExtractor guiGraphics) {
      if (this.guiEventHandler != null) {
         this.guiEventHandler.drawForScreenBackground(screen, guiGraphics);
      }
   }

   public void clear() {
      if (this.clientInputHandler != null) {
         this.clientInputHandler.onGuiChanged();
      }

      this.clientInputHandler = null;
      this.guiEventHandler = null;
      getKeyboardHandlerExtension().jei$setConsumeNextCharTyped(false);
   }

   private static KeyboardHandlerExtension getKeyboardHandlerExtension() {
      return (KeyboardHandlerExtension)Minecraft.getInstance().keyboardHandler;
   }

   private static boolean hasJeiKeyboardFocus() {
      return Internal.getOptionalJeiRuntime().map(runtime -> runtime.getIngredientListOverlay().hasKeyboardFocus()).orElse(false);
   }
}
