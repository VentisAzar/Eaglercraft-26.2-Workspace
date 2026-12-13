package dev.architectury.impl.fabric;

import dev.architectury.event.events.common.ChatEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class ChatComponentImpl implements ChatEvent.ChatComponent {
   private Component component;

   public ChatComponentImpl(Component component) {
      this.component = component;
   }

   @Override
   public Component get() {
      return this.component;
   }

   @Override
   public void set(Component component) {
      this.component = component;
   }
}
