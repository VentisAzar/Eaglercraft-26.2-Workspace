package net.fabricmc.fabric.api.advancement.v1;

import java.util.Map;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;

public final class AdvancementEvents {
   public static final Event<AdvancementEvents.Replace> REPLACE = EventFactory.createArrayBacked(
      AdvancementEvents.Replace.class, listeners -> (id, original, source, registries) -> {
         for (AdvancementEvents.Replace listener : listeners) {
            Advancement replaced = listener.replaceAdvancement(id, original, source, registries);
            if (replaced != null) {
               return replaced;
            }
         }

         return null;
      }
   );
   public static final Event<AdvancementEvents.Modify> MODIFY = EventFactory.createArrayBacked(
      AdvancementEvents.Modify.class, listeners -> (id, builder, source, registries) -> {
         for (AdvancementEvents.Modify listener : listeners) {
            listener.modifyAdvancement(id, builder, source, registries);
         }
      }
   );
   public static final Event<AdvancementEvents.Loaded> ALL_LOADED = EventFactory.createArrayBacked(
      AdvancementEvents.Loaded.class, listeners -> (resourceManager, advancements, registries) -> {
         for (AdvancementEvents.Loaded listener : listeners) {
            listener.onAdvancementsLoaded(resourceManager, advancements, registries);
         }
      }
   );

   private AdvancementEvents() {
   }

   @FunctionalInterface
   public interface Loaded {
      void onAdvancementsLoaded(ResourceManager var1, Map<Identifier, Advancement> var2, Provider var3);
   }

   @FunctionalInterface
   public interface Modify {
      void modifyAdvancement(Identifier var1, Builder var2, AdvancementSource var3, Provider var4);
   }

   @FunctionalInterface
   public interface Replace {
      @Nullable Advancement replaceAdvancement(Identifier var1, Advancement var2, AdvancementSource var3, Provider var4);
   }
}
