package net.caffeinemc.mods.sodium.client.gui.widgets;

import java.util.ArrayList;
import java.util.List;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public abstract class AbstractParentWidget extends AbstractWidget implements ContainerEventHandler {
   private final List<GuiEventListener> children = new ArrayList<>();
   private final List<Renderable> renderableChildren = new ArrayList<>();
   private GuiEventListener focusedElement;
   private boolean dragging;

   protected AbstractParentWidget(Dim2i dim) {
      super(dim);
   }

   protected <T extends GuiEventListener> T addChild(T element) {
      this.children.add(element);
      return element;
   }

   protected <T extends GuiEventListener & Renderable> T addRenderableChild(T element) {
      this.children.add(element);
      this.renderableChildren.add(element);
      return element;
   }

   protected void clearChildren() {
      this.children.clear();
      this.renderableChildren.clear();
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      for (Renderable element : this.renderableChildren) {
         element.extractRenderState(graphics, mouseX, mouseY, delta);
      }
   }

   public @NonNull List<? extends GuiEventListener> children() {
      return this.children;
   }

   public boolean isDragging() {
      return this.dragging;
   }

   public void setDragging(boolean dragging) {
      this.dragging = dragging;
   }

   public @Nullable GuiEventListener getFocused() {
      return this.focusedElement;
   }

   public void setFocused(@Nullable GuiEventListener guiEventListener) {
      if (this.focusedElement != null) {
         this.focusedElement.setFocused(false);
      }

      if (guiEventListener != null) {
         guiEventListener.setFocused(true);
      }

      this.focusedElement = guiEventListener;
   }

   @Override
   public @Nullable ComponentPath nextFocusPath(@NonNull FocusNavigationEvent event) {
      return super.nextFocusPath(event);
   }
}
