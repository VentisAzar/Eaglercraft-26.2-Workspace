package mezz.jei.gui.input;

import java.util.List;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IMouseOverable;
import mezz.jei.common.input.handlers.InputGroup;
import mezz.jei.common.input.interaction.ApiInputAdapter;
import org.jspecify.annotations.Nullable;

public record InputArea(
   String name,
   IMouseOverable area,
   boolean blocksUnhandledMouseInput,
   IInputTarget controls,
   InputCommands commands,
   List<DragSource> dragSources,
   ApiInputAdapter.@Nullable IMouseDragHandler apiDragHandler
) {
   public InputArea {
      dragSources = List.copyOf(dragSources);
   }

   public static InputArea.Builder builder(String name, IMouseOverable area) {
      return new InputArea.Builder(name, area);
   }

   public static final class Builder {
      private final String name;
      private final IMouseOverable area;
      private boolean blocksUnhandledMouseInput;
      private IInputTarget controls;
      private InputCommands commands = new InputCommands();
      private List<DragSource> dragSources = List.of();
      private ApiInputAdapter.@Nullable IMouseDragHandler apiDragHandler;

      private Builder(String name, IMouseOverable area) {
         this.name = name;
         this.area = area;
         this.controls = new InputGroup(name);
      }

      public InputArea.Builder blockUnhandledMouseInput() {
         this.blocksUnhandledMouseInput = true;
         return this;
      }

      public InputArea.Builder controls(IInputTarget controls) {
         this.controls = controls;
         return this;
      }

      public InputArea.Builder commands(InputCommands commands) {
         this.commands = commands;
         return this;
      }

      public InputArea.Builder dragSources(List<DragSource> dragSources) {
         this.dragSources = dragSources;
         return this;
      }

      public InputArea.Builder apiDragHandler(ApiInputAdapter.IMouseDragHandler apiDragHandler) {
         this.apiDragHandler = apiDragHandler;
         return this;
      }

      public InputArea build() {
         return new InputArea(this.name, this.area, this.blocksUnhandledMouseInput, this.controls, this.commands, this.dragSources, this.apiDragHandler);
      }
   }
}
