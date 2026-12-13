package com.crispytwig.naturalist.world.inventory;

import com.crispytwig.naturalist.registry.NaturalistMenus;
import com.crispytwig.naturalist.world.entity.animal.elephant.Elephant;
import java.util.function.Predicate;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class ElephantInventoryMenu extends AbstractContainerMenu {
   public static final int CONTAINER_SIZE = 27;
   public static final int CHEST_SIZE = 25;
   public static final int SADDLE_SLOT = 25;
   public static final int BANNER_SLOT = 26;
   public static int clientOpenEntityId = -1;
   private final Container container;
   @Nullable
   private final Elephant elephant;

   public ElephantInventoryMenu(int id, Inventory playerInventory) {
      this(id, playerInventory, new SimpleContainer(27), resolveClientElephant(playerInventory));
   }

   public ElephantInventoryMenu(int id, Inventory playerInventory, Container container, @Nullable Elephant elephant) {
      super(NaturalistMenus.ELEPHANT.get(), id);
      checkContainerSize(container, 27);
      this.container = container;
      this.elephant = elephant;
      container.startOpen(playerInventory.player);
      int chestIndex = 0;

      for (int row = 0; row < 5; row++) {
         for (int col = 0; col < 5; col++) {
            this.addSlot(new ElephantInventoryMenu.ChestSlot(container, chestIndex++, 80 + col * 18, 18 + row * 18));
         }
      }

      this.addSlot(new ElephantInventoryMenu.RestrictedSlot(container, 25, 8, stack -> stack.is(Items.SADDLE)));
      this.addSlot(new ElephantInventoryMenu.RestrictedSlot(container, 26, 26, stack -> stack.is(ItemTags.BANNERS)));

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, 9 + col + row * 9, 8 + col * 18, 122 + row * 18));
         }
      }

      for (int col = 0; col < 9; col++) {
         this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 180));
      }
   }

   @Nullable
   private static Elephant resolveClientElephant(Inventory playerInventory) {
      return playerInventory.player.level().getEntity(clientOpenEntityId) instanceof Elephant value ? value : null;
   }

   @Nullable
   public Elephant getElephant() {
      return this.elephant;
   }

   public boolean isChested() {
      return this.elephant != null && this.elephant.isChested();
   }

   public boolean stillValid(Player player) {
      return this.elephant == null
         ? this.container.stillValid(player)
         : this.elephant.isAlive() && this.elephant.isOwnedBy(player) && this.elephant.distanceTo(player) < 8.0F;
   }

   public @NonNull ItemStack quickMoveStack(Player player, int index) {
      ItemStack result = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot.hasItem()) {
         ItemStack stack = slot.getItem();
         result = stack.copy();
         if (index < 27) {
            if (!this.moveItemStackTo(stack, 27, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (stack.is(Items.SADDLE) && !((Slot)this.slots.get(25)).hasItem()) {
            if (!this.moveItemStackTo(stack, 25, 26, false)) {
               return ItemStack.EMPTY;
            }
         } else if (stack.is(ItemTags.BANNERS) && !((Slot)this.slots.get(26)).hasItem()) {
            if (!this.moveItemStackTo(stack, 26, 27, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.isChested() || !this.moveItemStackTo(stack, 0, 25, false)) {
            return ItemStack.EMPTY;
         }

         if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
      }

      return result;
   }

   public void removed(Player player) {
      super.removed(player);
      this.container.stopOpen(player);
   }

   private class ChestSlot extends Slot {
      ChestSlot(Container container, int index, int x, int y) {
         super(container, index, x, y);
      }

      public boolean mayPlace(ItemStack stack) {
         return ElephantInventoryMenu.this.isChested();
      }

      public boolean isActive() {
         return ElephantInventoryMenu.this.isChested();
      }
   }

   private static class RestrictedSlot extends Slot {
      private final Predicate<ItemStack> filter;

      RestrictedSlot(Container container, int index, int x, Predicate<ItemStack> filter) {
         super(container, index, x, 90);
         this.filter = filter;
      }

      public boolean mayPlace(ItemStack stack) {
         return this.filter.test(stack);
      }

      public int getMaxStackSize() {
         return 1;
      }
   }
}
