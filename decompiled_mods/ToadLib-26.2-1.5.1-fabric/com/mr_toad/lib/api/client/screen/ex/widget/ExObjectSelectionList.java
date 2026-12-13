package com.mr_toad.lib.api.client.screen.ex.widget;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.NonNull;

public class ExObjectSelectionList<E extends Entry<E>> extends ObjectSelectionList<E> {
   public ExObjectSelectionList(Minecraft minecraftClient, int w, int h, int y, int ih) {
      super(minecraftClient, w, h, y, ih);
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean bl) {
      double mx = event.x();
      double my = event.y();
      this.updateScrolling(event);
      return !this.isMouseOver(mx, my) ? false : this.getEntryAt(mx, my).map(e -> {
         if (e.mouseClicked(event, bl)) {
            E e1 = (E)this.getFocused();
            this.setFocused(e);
            if (e1 != e && e1 instanceof ContainerEventHandler h) {
               h.setFocused(null);
            }

            this.setDragging(true);
            return true;
         } else {
            return this.scrolling;
         }
      }).orElseGet(() -> this.scrolling);
   }

   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      double mx = event.x();
      double my = event.y();
      return this.getEntryAt(mx, my).map(e -> e.mouseDragged(event, dragX, dragY)).orElse(super.mouseDragged(event, dragX, dragY));
   }

   public boolean mouseScrolled(double mx, double my, double deltaX, double deltaY) {
      return this.getEntryAt(mx, my).map(e -> e.mouseScrolled(mx, my, deltaX, deltaY)).orElse(super.mouseScrolled(mx, my, deltaX, deltaY));
   }

   public boolean mouseReleased(MouseButtonEvent event) {
      double mx = event.x();
      double my = event.y();
      this.setDragging(false);
      return !this.isMouseOver(mx, my) ? false : this.getEntryAt(mx, my).map(e -> e.mouseReleased(event)).orElse(false);
   }

   public int addEntry(@NonNull E e, int h) {
      return super.addEntry(e, h);
   }

   public void removeEntry(@NonNull E e) {
      super.removeEntry(e);
   }

   public void clearEntries() {
      super.clearEntries();
   }

   public void addAll(Collection<E> entries) {
      entries.forEach(x$0 -> this.addEntry(x$0));
   }

   public Optional<E> getEntryAt(double mx, double my) {
      return Optional.ofNullable((E)this.getEntryAtPosition(mx, my));
   }
}
