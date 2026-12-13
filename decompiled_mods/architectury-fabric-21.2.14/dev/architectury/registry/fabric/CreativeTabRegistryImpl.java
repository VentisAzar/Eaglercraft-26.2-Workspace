package dev.architectury.registry.fabric;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import dev.architectury.registry.CreativeTabOutput;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredSupplier;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.ModifyOutput;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.ModifyOutputAll;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Experimental;

public class CreativeTabRegistryImpl {
   private static final Multimap<Identifier, Supplier<ItemStack>> APPENDS = MultimapBuilder.hashKeys().arrayListValues().build();

   @Experimental
   public static CreativeModeTab create(Consumer<Builder> callback) {
      Builder builder = FabricCreativeModeTab.builder();
      callback.accept(builder);
      return builder.build();
   }

   @Experimental
   public static DeferredSupplier<CreativeModeTab> ofBuiltin(final CreativeModeTab tab) {
      Identifier key = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
      if (key == null) {
         throw new IllegalArgumentException("Builtin tab %s is not registered!".formatted(tab));
      } else {
         return new DeferredSupplier<CreativeModeTab>() {
            @Override
            public Identifier getRegistryId() {
               return Registries.CREATIVE_MODE_TAB.identifier();
            }

            @Override
            public Identifier getId() {
               return BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
            }

            @Override
            public boolean isPresent() {
               return true;
            }

            public CreativeModeTab get() {
               return tab;
            }
         };
      }
   }

   @Experimental
   public static DeferredSupplier<CreativeModeTab> defer(final Identifier name) {
      return new DeferredSupplier<CreativeModeTab>() {
         @Nullable
         private CreativeModeTab tab;

         @Override
         public Identifier getRegistryId() {
            return Registries.CREATIVE_MODE_TAB.identifier();
         }

         @Override
         public Identifier getId() {
            return name;
         }

         public CreativeModeTab get() {
            this.resolve();
            if (this.tab == null) {
               throw new IllegalStateException("Creative tab %s was not registered yet!".formatted(name));
            } else {
               return this.tab;
            }
         }

         @Override
         public boolean isPresent() {
            this.resolve();
            return this.tab != null;
         }

         private void resolve() {
            if (this.tab == null) {
               this.tab = (CreativeModeTab)BuiltInRegistries.CREATIVE_MODE_TAB.getValue(name);
            }
         }
      };
   }

   public static void modify(DeferredSupplier<CreativeModeTab> tab, CreativeTabRegistry.ModifyTabCallback filler) {
      CreativeModeTabEvents.modifyOutputEvent(tab.getKey())
         .register((ModifyOutput)entries -> filler.accept(entries.getEnabledFeatures(), new CreativeTabOutput() {
            @Override
            public void acceptAfter(ItemStack after, ItemStack stack, TabVisibility visibility) {
               if (after.isEmpty()) {
                  entries.accept(stack, visibility);
               } else {
                  entries.insertAfter(after, List.of(stack), visibility);
               }
            }

            @Override
            public void acceptBefore(ItemStack before, ItemStack stack, TabVisibility visibility) {
               if (before.isEmpty()) {
                  entries.accept(stack, visibility);
               } else {
                  entries.insertBefore(before, List.of(stack), visibility);
               }
            }
         }, entries.shouldShowOpRestrictedItems()));
   }

   @Experimental
   public static void appendStack(DeferredSupplier<CreativeModeTab> tab, Supplier<ItemStack> item) {
      APPENDS.put(tab.getId(), item);
   }

   static {
      CreativeModeTabEvents.MODIFY_OUTPUT_ALL
         .register(
            (ModifyOutputAll)(tab, output) -> APPENDS.get(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab)).forEach(s -> output.accept((ItemStack)s.get()))
         );
   }
}
