package dev.isxander.controlify.gui.layout;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import org.joml.Vector2ic;
import org.jspecify.annotations.NonNull;

public class PositionedComponent<T extends RenderComponent> implements Renderable, GuiEventListener, NarratableEntry {
   private final T component;
   private int x;
   private int y;
   private final AnchorPoint windowAnchor;
   private final int offsetX;
   private final int offsetY;
   private final AnchorPoint origin;

   public PositionedComponent(T component, AnchorPoint windowAnchor, int offsetX, int offsetY, AnchorPoint origin) {
      this.component = component;
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.windowAnchor = windowAnchor;
      this.origin = origin;
   }

   public void updatePosition(int windowWidth, int windowHeight) {
      Vector2ic componentSize = this.component.size();
      Vector2ic windowPosition = this.windowAnchor.getAnchorPosition(windowWidth, windowHeight);
      Vector2ic anchoredPosition = this.origin.getAnchorPosition(componentSize.x(), componentSize.y());
      this.x = windowPosition.x() + this.offsetX - anchoredPosition.x();
      this.y = windowPosition.y() + this.offsetY - anchoredPosition.y();
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      this.extractComponentRenderState(graphics, a);
   }

   public void extractComponentRenderState(GuiGraphicsExtractor graphics, float deltaTime) {
      this.component.extractRenderState(graphics, this.x, this.y, deltaTime);
   }

   public int x() {
      return this.x;
   }

   public int y() {
      return this.y;
   }

   public T getComponent() {
      return this.component;
   }

   public void setFocused(boolean focused) {
   }

   public boolean isFocused() {
      return false;
   }

   public @NonNull NarrationPriority narrationPriority() {
      return NarrationPriority.NONE;
   }

   public void updateNarration(@NonNull NarrationElementOutput builder) {
   }
}
