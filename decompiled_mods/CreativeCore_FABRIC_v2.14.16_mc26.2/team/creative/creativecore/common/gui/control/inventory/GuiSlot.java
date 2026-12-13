package team.creative.creativecore.common.gui.control.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.manager.GuiManagerItem;

public class GuiSlot extends GuiSlotBase {
   public final Slot slot;
   private ItemStack lastSend = null;
   private boolean changed = false;

   public GuiSlot(IGuiParent parent, Container container, int index) {
      this(parent, "", container, index);
   }

   public GuiSlot(IGuiParent parent, String name, Container container, int index) {
      this(parent, name + index, new Slot(container, index, 0, 0));
   }

   public GuiSlot(IGuiParent parent, Slot slot) {
      this(parent, slot.getContainerSlot() + "", slot);
   }

   public GuiSlot(IGuiParent parent, String name, Slot slot) {
      super(parent, name);
      this.slot = slot;
   }

   public GuiSlot.GuiSlotDist dist() {
      return (GuiSlot.GuiSlotDist)super.dist();
   }

   @Override
   public ItemStack getStack() {
      return this.slot.getItem();
   }

   public GuiManagerItem itemManager() {
      return this.getLayer().itemManager();
   }

   public IGuiInventory inventory() {
      IGuiParent parent;
      for (parent = this.getParent(); !(parent instanceof IGuiInventory); parent = ((GuiParent)parent).getParent()) {
         if (!(parent instanceof GuiParent)) {
            throw new RuntimeException("Slot needs inventory parent");
         }
      }

      return (IGuiInventory)parent;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.changed && (this.lastSend == null || !ItemStack.matches(this.slot.getItem(), this.lastSend))) {
         this.changed();
      }
   }

   public void onSendUpdate() {
      this.changed = false;
      this.lastSend = this.slot.getItem().copy();
   }

   public void changed() {
      this.changed = true;
      this.inventory().setChanged(this.slot.getContainerSlot());
      if (this.dist() != null) {
         this.dist().changed();
      }
   }

   public ItemStack insert(ItemStack stack) {
      boolean canStack = AbstractContainerMenu.canItemQuickReplace(this.slot, stack, true);
      int availableStackSize = this.slot.getMaxStackSize(stack);
      if (canStack && this.slot.mayPlace(stack)) {
         int neededStackSize = stack.getCount();
         if (this.slot.hasItem()) {
            availableStackSize -= this.slot.getItem().getCount();
         }

         int additionalStackSize = Math.min(availableStackSize, neededStackSize);
         if (additionalStackSize > 0) {
            ItemStack inSlot = stack.copy();
            inSlot.setCount(additionalStackSize);
            if (this.slot.hasItem()) {
               inSlot.grow(this.slot.getItem().getCount());
            }

            this.slot.set(inSlot);
            stack.shrink(additionalStackSize);
            this.changed();
         }
      }

      return stack;
   }

   public interface GuiSlotDist extends GuiControlDistHandler {
      void changed();
   }
}
