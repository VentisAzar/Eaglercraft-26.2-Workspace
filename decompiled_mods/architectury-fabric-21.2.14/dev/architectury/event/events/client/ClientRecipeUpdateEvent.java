package dev.architectury.event.events.client;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket.Entry;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.jetbrains.annotations.ApiStatus.Experimental;

public interface ClientRecipeUpdateEvent {
   Event<ClientRecipeUpdateEvent> EVENT = EventFactory.createLoop();
   @Experimental
   Event<ClientRecipeUpdateEvent.Add> ADD = EventFactory.createLoop();
   @Experimental
   Event<ClientRecipeUpdateEvent.Remove> REMOVE = EventFactory.createLoop();

   void update(RecipeAccess var1);

   @Experimental
   interface Add {
      void add(RecipeAccess var1, List<Entry> var2);
   }

   @Experimental
   interface Remove {
      void remove(RecipeAccess var1, List<RecipeDisplayId> var2);
   }
}
