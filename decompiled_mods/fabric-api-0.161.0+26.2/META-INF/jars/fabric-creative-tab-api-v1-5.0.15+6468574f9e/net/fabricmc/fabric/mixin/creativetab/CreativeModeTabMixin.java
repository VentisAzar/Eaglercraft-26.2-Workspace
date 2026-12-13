package net.fabricmc.fabric.mixin.creativetab;

import java.util.Collection;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.impl.creativetab.CreativeModeTabEventsImpl;
import net.fabricmc.fabric.impl.creativetab.FabricCreativeModeTabImpl;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeTab.class)
abstract class CreativeModeTabMixin implements FabricCreativeModeTabImpl {
   @Shadow
   private Collection<ItemStack> displayItems;
   @Shadow
   private Set<ItemStack> displayItemsSearchTab;
   @Unique
   private int page = -1;

   @Inject(method = "buildContents", at = @At("TAIL"))
   public void getStacks(ItemDisplayParameters context, CallbackInfo ci) {
      CreativeModeTab self = (CreativeModeTab)this;
      ResourceKey<CreativeModeTab> resourceKey = (ResourceKey<CreativeModeTab>)BuiltInRegistries.CREATIVE_MODE_TAB
         .getResourceKey(self)
         .orElseThrow(() -> new IllegalStateException("Unregistered creative mode tab : " + self));
      if (!self.isAlignedRight() || resourceKey == CreativeModeTabs.OP_BLOCKS) {
         Objects.requireNonNull(this.displayItems, "displayStacks");
         Objects.requireNonNull(this.displayItemsSearchTab, "searchTabStacks");
         LinkedList<ItemStack> mutableDisplayStacks = new LinkedList<>(this.displayItems);
         LinkedList<ItemStack> mutableSearchTabStacks = new LinkedList<>(this.displayItemsSearchTab);
         FabricCreativeModeTabOutput entries = new FabricCreativeModeTabOutput(context, mutableDisplayStacks, mutableSearchTabStacks);
         if (resourceKey != CreativeModeTabs.OP_BLOCKS || context.hasPermissions()) {
            Event<CreativeModeTabEvents.ModifyOutput> modifyEntriesEvent = CreativeModeTabEventsImpl.getModifyOutputEvent(resourceKey);
            if (modifyEntriesEvent != null) {
               ((CreativeModeTabEvents.ModifyOutput)modifyEntriesEvent.invoker()).modifyOutput(entries);
            }

            ((CreativeModeTabEvents.ModifyOutputAll)CreativeModeTabEvents.MODIFY_OUTPUT_ALL.invoker()).modifyOutput(self, entries);
         }

         this.displayItems.clear();
         this.displayItems.addAll(mutableDisplayStacks);
         this.displayItemsSearchTab.clear();
         this.displayItemsSearchTab.addAll(mutableSearchTabStacks);
      }
   }

   @Override
   public int fabric_getPage() {
      if (this.page < 0) {
         throw new IllegalStateException("Creative mode tab has no page");
      } else {
         return this.page;
      }
   }

   @Override
   public void fabric_setPage(int page) {
      this.page = page;
   }
}
