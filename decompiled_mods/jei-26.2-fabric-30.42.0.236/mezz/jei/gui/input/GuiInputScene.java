package mezz.jei.gui.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import mezz.jei.common.input.IGuiInputLayer;
import mezz.jei.common.input.IMouseOverable;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

public final class GuiInputScene {
   private final List<InputArea> inputAreas;
   private GuiInputScene.@Nullable HitTest dispatchTarget;

   public GuiInputScene(InputArea... inputAreas) {
      this.inputAreas = List.of(inputAreas);
   }

   public List<InputArea> getInputAreas() {
      return this.inputAreas;
   }

   public <T> T dispatch(double mouseX, double mouseY, Supplier<T> action) {
      GuiInputScene.HitTest previousTarget = this.dispatchTarget;
      this.dispatchTarget = new GuiInputScene.HitTest(this.findTarget(mouseX, mouseY).orElse(null));

      try {
         return action.get();
      } finally {
         this.dispatchTarget = previousTarget;
      }
   }

   public Optional<InputArea> getTarget(double mouseX, double mouseY) {
      return this.dispatchTarget != null ? Optional.ofNullable(this.dispatchTarget.inputArea()) : this.findTarget(mouseX, mouseY);
   }

   private Optional<InputArea> findTarget(double mouseX, double mouseY) {
      return this.inputAreas.stream().filter(inputArea -> inputArea.area().isMouseOver(mouseX, mouseY)).findFirst();
   }

   public boolean isTarget(IMouseOverable area, double mouseX, double mouseY) {
      return this.getTarget(mouseX, mouseY).map(inputArea -> inputArea.area() == area).orElse(false);
   }

   Stream<IRecipeFocusSource> getFocusSources(double mouseX, double mouseY) {
      return this.getTarget(mouseX, mouseY).stream().map(InputArea::area).filter(IRecipeFocusSource.class::isInstance).map(IRecipeFocusSource.class::cast);
   }

   public List<IGuiInputLayer> getForegroundLayers() {
      return this.inputAreas.stream().map(InputArea::area).filter(IGuiInputLayer.class::isInstance).map(IGuiInputLayer.class::cast).toList();
   }

   Optional<IInputInteraction> startDrag(Screen screen, UserInput input) {
      InputArea target = this.getTarget(input.getMouseX(), input.getMouseY()).orElse(null);
      if (target != null) {
         for (DragSource source : target.dragSources()) {
            Optional<IInputInteraction> drag = source.begin(screen, input);
            if (drag.isPresent()) {
               return drag;
            }
         }
      }

      return Optional.empty();
   }

   boolean dragApiHandlers(double mouseX, double mouseY, Key button, double dragX, double dragY) {
      return this.dispatch(
         mouseX,
         mouseY,
         () -> {
            InputArea target = this.getTarget(mouseX, mouseY).orElse(null);
            return target == null
               ? false
               : target.apiDragHandler() != null && target.apiDragHandler().handleMouseDragged(mouseX, mouseY, button, dragX, dragY)
                  || target.blocksUnhandledMouseInput();
         }
      );
   }

   void resetInput() {
      this.inputAreas.forEach(inputArea -> inputArea.controls().resetInput());
   }

   private record HitTest(@Nullable InputArea inputArea) {
   }
}
