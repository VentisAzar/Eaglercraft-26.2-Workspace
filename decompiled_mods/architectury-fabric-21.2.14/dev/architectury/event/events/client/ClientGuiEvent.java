package dev.architectury.event.events.client;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import dev.architectury.hooks.client.screen.ScreenAccess;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public interface ClientGuiEvent {
   Event<ClientGuiEvent.RenderHud> RENDER_HUD = EventFactory.createLoop();
   Event<ClientGuiEvent.ScreenInitPre> INIT_PRE = EventFactory.createEventResult();
   Event<ClientGuiEvent.ScreenInitPost> INIT_POST = EventFactory.createLoop();
   Event<ClientGuiEvent.ScreenRenderPre> RENDER_PRE = EventFactory.createEventResult();
   Event<ClientGuiEvent.ScreenRenderPost> RENDER_POST = EventFactory.createLoop();
   Event<ClientGuiEvent.ContainerScreenRenderBackground> RENDER_CONTAINER_BACKGROUND = EventFactory.createLoop();
   Event<ClientGuiEvent.ContainerScreenRenderForeground> RENDER_CONTAINER_FOREGROUND = EventFactory.createLoop();
   Event<ClientGuiEvent.ScreenRenderBackground> RENDER_BACKGROUND = EventFactory.createLoop();
   Event<ClientGuiEvent.SetScreen> SET_SCREEN = EventFactory.createCompoundEventResult();
   Event<ClientGuiEvent.ScreenClosing> SCREEN_CLOSING = EventFactory.createLoop();

   interface ContainerScreenRenderBackground {
      void render(AbstractContainerScreen<?> var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   interface ContainerScreenRenderForeground {
      void render(AbstractContainerScreen<?> var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   interface RenderHud {
      void renderHud(GuiGraphicsExtractor var1, DeltaTracker var2);
   }

   interface ScreenClosing {
      void closing(Screen var1);
   }

   interface ScreenInitPost {
      void init(Screen var1, ScreenAccess var2);
   }

   interface ScreenInitPre {
      EventResult init(Screen var1, ScreenAccess var2);
   }

   interface ScreenRenderBackground {
      void render(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   interface ScreenRenderPost {
      void render(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   interface ScreenRenderPre {
      EventResult render(Screen var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);
   }

   interface SetScreen {
      CompoundEventResult<Screen> modifyScreen(Screen var1);
   }
}
