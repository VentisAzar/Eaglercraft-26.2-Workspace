package net.fabricmc.fabric.impl.item;

import java.util.function.Predicate;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public class DefaultItemComponentImpl {
   public static final ScopedValue<Provider> LOOKUP_PROVIDER_SCOPED_VALUE = ScopedValue.newInstance();

   public static void modifyItemComponents(Provider registries) {
      ((DefaultItemComponentEvents.ModifyCallback)DefaultItemComponentEvents.MODIFY.invoker())
         .modify(new DefaultItemComponentImpl.ModifyContextImpl(registries));
   }

   static class ModifyContextImpl implements DefaultItemComponentEvents.ModifyContext {
      private final Provider registryLookup;

      private ModifyContextImpl(Provider registries) {
         this.registryLookup = registries;
      }

      @Override
      public void modify(Predicate<Item> itemPredicate, DefaultItemComponentEvents.ModifyConsumer builderConsumer) {
         for (Item item : BuiltInRegistries.ITEM) {
            if (itemPredicate.test(item)) {
               Builder builder = DataComponentMap.builder().addAll(item.components());
               builderConsumer.modify(builder, this.registryLookup, item);
               item.builtInRegistryHolder().bindComponents(builder.build());
            }
         }
      }
   }
}
