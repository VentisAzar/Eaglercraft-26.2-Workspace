package dev.architectury.event.events.client;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public interface ClientScreenInputEvent {
   Event<ClientScreenInputEvent.MouseScrolled> MOUSE_SCROLLED_PRE = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.MouseScrolled> MOUSE_SCROLLED_POST = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.MouseClicked> MOUSE_CLICKED_PRE = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.MouseClicked> MOUSE_CLICKED_POST = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.MouseReleased> MOUSE_RELEASED_PRE = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.MouseReleased> MOUSE_RELEASED_POST = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.MouseDragged> MOUSE_DRAGGED_PRE = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.MouseDragged> MOUSE_DRAGGED_POST = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.KeyTyped> CHAR_TYPED_PRE = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.KeyTyped> CHAR_TYPED_POST = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.KeyPressed> KEY_PRESSED_PRE = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.KeyPressed> KEY_PRESSED_POST = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.KeyReleased> KEY_RELEASED_PRE = EventFactory.createEventResult();
   Event<ClientScreenInputEvent.KeyReleased> KEY_RELEASED_POST = EventFactory.createEventResult();

   interface KeyPressed {
      EventResult keyPressed(Minecraft var1, Screen var2, KeyEvent var3);
   }

   interface KeyReleased {
      EventResult keyReleased(Minecraft var1, Screen var2, KeyEvent var3);
   }

   interface KeyTyped {
      EventResult charTyped(Minecraft var1, Screen var2, CharacterEvent var3);
   }

   interface MouseClicked {
      EventResult mouseClicked(Minecraft var1, Screen var2, MouseButtonEvent var3, boolean var4);
   }

   interface MouseDragged {
      EventResult mouseDragged(Minecraft var1, Screen var2, MouseButtonEvent var3, double var4, double var6);
   }

   interface MouseReleased {
      EventResult mouseReleased(Minecraft var1, Screen var2, MouseButtonEvent var3);
   }

   interface MouseScrolled {
      EventResult mouseScrolled(Minecraft var1, Screen var2, double var3, double var5, double var7, double var9);
   }
}
