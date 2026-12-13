package net.fabricmc.fabric.api.item.v1;

import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.world.item.Item;

public final class DefaultItemComponentEvents {
   public static final Event<DefaultItemComponentEvents.ModifyCallback> MODIFY = EventFactory.createArrayBacked(
      DefaultItemComponentEvents.ModifyCallback.class, listeners -> context -> {
         for (DefaultItemComponentEvents.ModifyCallback listener : listeners) {
            listener.modify(context);
         }
      }
   );

   private DefaultItemComponentEvents() {
   }

   @FunctionalInterface
   public interface ModifyCallback {
      void modify(DefaultItemComponentEvents.ModifyContext var1);
   }

   @FunctionalInterface
   public interface ModifyConsumer {
      void modify(Builder var1, Provider var2, Item var3);
   }

   public interface ModifyContext {
      void modify(Predicate<Item> var1, DefaultItemComponentEvents.ModifyConsumer var2);

      default void modify(Item item, DefaultItemComponentEvents.ModifyConsumer builderConsumer) {
         this.modify(Predicate.isEqual(item), builderConsumer);
      }

      default void modify(Collection<Item> items, DefaultItemComponentEvents.ModifyConsumer builderConsumer) {
         this.modify(items::contains, builderConsumer);
      }

      default void modify(Predicate<Item> itemPredicate, BiConsumer<Builder, Item> builderConsumer) {
         this.modify(itemPredicate, (builder, _lookupProvider, item) -> builderConsumer.accept(builder, item));
      }

      default void modify(Item item, Consumer<Builder> builderConsumer) {
         this.modify(Predicate.isEqual(item), (builder, _item) -> builderConsumer.accept(builder));
      }

      default void modify(Collection<Item> items, BiConsumer<Builder, Item> builderConsumer) {
         this.modify(items::contains, builderConsumer);
      }
   }
}
