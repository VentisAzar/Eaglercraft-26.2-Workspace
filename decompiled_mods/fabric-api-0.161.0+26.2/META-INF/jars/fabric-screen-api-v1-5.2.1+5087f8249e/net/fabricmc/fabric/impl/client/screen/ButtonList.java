package net.fabricmc.fabric.impl.client.screen;

import java.util.AbstractList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

public final class ButtonList extends AbstractList<AbstractWidget> {
   private final List<Renderable> renderables;
   private final List<NarratableEntry> narratables;
   private final List<GuiEventListener> children;

   public ButtonList(List<Renderable> renderables, List<NarratableEntry> narratables, List<GuiEventListener> children) {
      this.renderables = renderables;
      this.narratables = narratables;
      this.children = children;
   }

   public AbstractWidget get(int index) {
      int remaining = index;

      for (Renderable renderable : this.renderables) {
         if (renderable instanceof AbstractWidget widget) {
            if (remaining == 0) {
               return widget;
            }

            remaining--;
         }
      }

      throw new IndexOutOfBoundsException(String.format("Index: %d, Size: %d", index, this.size()));
   }

   public AbstractWidget set(int index, AbstractWidget element) {
      AbstractWidget existing = this.get(index);
      int i = this.renderables.indexOf(existing);
      if (i >= 0) {
         this.renderables.set(i, element);
      }

      i = this.narratables.indexOf(existing);
      if (i >= 0) {
         this.narratables.set(i, element);
      }

      i = this.children.indexOf(existing);
      if (i >= 0) {
         this.children.set(i, element);
      }

      return existing;
   }

   public void add(int index, AbstractWidget element) {
      int duplicateIndex = this.listIndexOf(element);
      if (duplicateIndex >= 0) {
         this.renderables.remove(element);
         this.narratables.remove(element);
         this.children.remove(element);
         if (duplicateIndex < index) {
            index--;
         }
      }

      if (index > this.size()) {
         throw new IndexOutOfBoundsException(String.format("Index: %d, Size: %d", index, this.size()));
      }

      if (index == this.size()) {
         this.renderables.add(element);
         this.narratables.add(element);
         this.children.add(element);
      } else {
         AbstractWidget anchor = this.get(index);
         int i = this.renderables.indexOf(anchor);
         this.renderables.add(i >= 0 ? i : this.renderables.size(), element);
         i = this.narratables.indexOf(anchor);
         this.narratables.add(i >= 0 ? i : this.narratables.size(), element);
         i = this.children.indexOf(anchor);
         this.children.add(i >= 0 ? i : this.children.size(), element);
      }
   }

   private int listIndexOf(AbstractWidget element) {
      int index = 0;

      for (Renderable renderable : this.renderables) {
         if (renderable instanceof AbstractWidget widget) {
            if (widget == element) {
               return index;
            }

            index++;
         }
      }

      return -1;
   }

   public AbstractWidget remove(int index) {
      AbstractWidget removedButton = this.get(index);
      this.renderables.remove(removedButton);
      this.narratables.remove(removedButton);
      this.children.remove(removedButton);
      return removedButton;
   }

   @Override
   public int size() {
      int size = 0;

      for (Renderable renderable : this.renderables) {
         if (renderable instanceof AbstractWidget) {
            size++;
         }
      }

      return size;
   }
}
