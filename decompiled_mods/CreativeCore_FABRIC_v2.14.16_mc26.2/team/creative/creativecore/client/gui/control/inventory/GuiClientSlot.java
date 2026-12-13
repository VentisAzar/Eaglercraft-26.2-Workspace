package team.creative.creativecore.client.gui.control.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import team.creative.creativecore.CreativeCoreGuiRegistry;
import team.creative.creativecore.client.gui.manager.GuiClientManagerItem;
import team.creative.creativecore.common.gui.control.inventory.GuiSlot;
import team.creative.creativecore.common.gui.control.inventory.IGuiInventory;

public class GuiClientSlot<T extends GuiSlot> extends GuiClientSlotBase<T> implements GuiSlot.GuiSlotDist {
   public int draggedIndex = -1;

   public GuiClientSlot(T control) {
      super(control);
   }

   public GuiClientManagerItem itemManager() {
      return (GuiClientManagerItem)this.control.itemManager().dist;
   }

   public IGuiInventory inventory() {
      return this.control.inventory();
   }

   @Override
   public void changed() {
      if (this.draggedIndex != -1) {
         this.itemManager().modifyDrag(this);
      }
   }

   @Override
   protected ItemStack getStackToRender() {
      if (this.draggedIndex != -1) {
         ItemStack stack = this.itemManager().getHand().copy();
         int toAdd = Math.min(
            this.itemManager().additionalDragCount(this.draggedIndex), this.control.slot.getMaxStackSize(stack) - this.control.slot.getItem().getCount()
         );
         stack.setCount(toAdd + this.control.slot.getItem().getCount());
         return stack;
      } else {
         return this.control.getStack();
      }
   }

   @Override
   public boolean keyPressed(KeyEvent key) {
      if (Minecraft.getInstance().options.keyDrop.matches(key) && this.isHovered()) {
         CreativeCoreGuiRegistry.DROP.sendAndExecute(this.control, (T)ByteTag.valueOf(key.hasControlDown()));
         return true;
      } else {
         return super.keyPressed(key);
      }
   }

   @Override
   public boolean mouseScrolled(double x, double y, double delta) {
      if (!Minecraft.getInstance().hasShiftDown()) {
         return false;
      }

      if (delta > 0.0) {
         CreativeCoreGuiRegistry.INSERT.sendAndExecute(this.control, (T)IntTag.valueOf((int)delta));
      } else {
         CreativeCoreGuiRegistry.EXTRACT.sendAndExecute(this.control, (T)IntTag.valueOf((int)(-delta)));
      }

      return true;
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      if (this.itemManager().isDragged()) {
         return true;
      }

      if (info.hasShiftDown()) {
         if (this.control.slot.mayPickup(this.control.getPlayer())) {
            CreativeCoreGuiRegistry.INSERT.sendAndExecute(this.control, (T)IntTag.valueOf(this.control.slot.getMaxStackSize()));
         }

         return true;
      } else {
         ItemStack hand = this.itemManager().getHand();
         if (!hand.isEmpty() && info.button() < 2) {
            int stackSize = GuiClientManagerItem.freeSpace(this.control.slot, hand);
            if (stackSize > 0) {
               this.itemManager().startDrag(this, info.button() == 1, stackSize);
            }

            if (stackSize != -1) {
               return true;
            }
         }

         if (info.button() == 2) {
            CreativeCoreGuiRegistry.DUPLICATE.sendAndExecute(this.control, (T)EndTag.INSTANCE);
         } else if (this.control.slot.mayPickup(this.control.getPlayer()) && (hand.isEmpty() || this.control.slot.mayPlace(hand))) {
            CreativeCoreGuiRegistry.SWAP.sendAndExecute(this.control, (T)ByteTag.valueOf(info.button() == 1));
         }

         return true;
      }
   }

   @Override
   public void mouseMoved(double x, double y) {
      if (this.draggedIndex == -1 && this.itemManager().isDragged() && this.rect.inside(x + this.rect.getX(), y + this.rect.getY())) {
         this.itemManager().addToDrag(this);
      }
   }

   public Slot slot() {
      return this.control.slot;
   }
}
