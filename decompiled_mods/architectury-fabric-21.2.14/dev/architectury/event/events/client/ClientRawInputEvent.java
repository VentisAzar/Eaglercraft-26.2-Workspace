package dev.architectury.event.events.client;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;

public interface ClientRawInputEvent {
   Event<ClientRawInputEvent.MouseScrolled> MOUSE_SCROLLED = EventFactory.createEventResult();
   Event<ClientRawInputEvent.MouseClicked> MOUSE_CLICKED_PRE = EventFactory.createEventResult();
   Event<ClientRawInputEvent.MouseClicked> MOUSE_CLICKED_POST = EventFactory.createEventResult();
   Event<ClientRawInputEvent.KeyPressed> KEY_PRESSED = EventFactory.createEventResult();

   interface KeyPressed {
      EventResult keyPressed(Minecraft var1, int var2, KeyEvent var3);
   }

   interface MouseClicked {
      EventResult mouseClicked(Minecraft var1, MouseButtonInfo var2, int var3);
   }

   interface MouseScrolled {
      EventResult mouseScrolled(Minecraft var1, double var2, double var4);
   }
}
