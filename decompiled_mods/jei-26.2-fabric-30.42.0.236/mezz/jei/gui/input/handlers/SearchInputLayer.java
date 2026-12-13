package mezz.jei.gui.input.handlers;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import mezz.jei.common.input.IGuiInputLayer;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.ConsumedInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.common.util.TextHistory;
import mezz.jei.gui.input.GuiTextFieldFilter;
import mezz.jei.gui.input.ITextInputHandler;
import mezz.jei.gui.input.InputArea;
import mezz.jei.gui.input.InputCommands;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;

public class SearchInputLayer implements IGuiInputLayer, ITextInputHandler {
   private final GuiTextFieldFilter textFieldFilter;
   private final BooleanSupplier active;

   public SearchInputLayer(GuiTextFieldFilter textFieldFilter, BooleanSupplier active) {
      this.textFieldFilter = textFieldFilter;
      this.active = active;
   }

   @Override
   public void update(double mouseX, double mouseY) {
      if (this.active.getAsBoolean()) {
         this.textFieldFilter.updateCompletion((int)mouseX, (int)mouseY);
      } else {
         this.textFieldFilter.hideCompletion();
         this.clearFocus();
      }
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.active.getAsBoolean()) {
         this.textFieldFilter.drawCompletion(guiGraphics);
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.active.getAsBoolean() && (this.textFieldFilter.isMouseOver(mouseX, mouseY) || this.textFieldFilter.isCompletionMouseOver(mouseX, mouseY));
   }

   public InputArea createInputArea(IInternalKeyMappings keys) {
      InputCommands commands = new InputCommands();
      commands.add("Focus Search", keys.getFocusSearch(), this.active, () -> this.textFieldFilter.setFocused(true));
      return InputArea.builder("Search", this).blockUnhandledMouseInput().controls(this).commands(commands).build();
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keys) {
      if (!this.active.getAsBoolean()) {
         return Optional.empty();
      }

      if (this.textFieldFilter.isCompletionVisible()) {
         if (input.is(keys.getEnterKey()) || input.is(keys.getTabKey())) {
            return Optional.of(InputAction.run(this.textFieldFilter::acceptCompletion));
         }

         if (input.is(keys.getPreviousSearch())) {
            return Optional.of(InputAction.run(() -> this.textFieldFilter.moveCompletion(-1)));
         }

         if (input.is(keys.getNextSearch())) {
            return Optional.of(InputAction.run(() -> this.textFieldFilter.moveCompletion(1)));
         }

         if (input.is(keys.getEscapeKey())) {
            return Optional.of(InputAction.run(this.textFieldFilter::closeCompletion));
         }

         if (input.isMouseInput() && this.textFieldFilter.isCompletionMouseOver(input.getMouseX(), input.getMouseY())) {
            return Optional.of(
               new InputAction(release -> this.textFieldFilter.handleCompletionClick(release.getMouseX(), release.getMouseY()))
                  .within(this.textFieldFilter::isCompletionMouseOver)
            );
         }
      }

      if (this.hasKeyboardFocus() && (input.is(keys.getEnterKey()) || input.is(keys.getEscapeKey()))) {
         return Optional.of(InputAction.run(this::clearFocus));
      } else if (input.is(keys.getHoveredClearSearchBar()) && this.textFieldFilter.isMouseOver(input.getMouseX(), input.getMouseY())) {
         return Optional.of(InputAction.run(() -> {
            this.textFieldFilter.setValue("");
            this.textFieldFilter.setFocused(true);
         }).within(this.textFieldFilter::isMouseOver));
      } else {
         boolean searchFieldClick = input.ifMouseEvent(
            (event, ignoredDoubleClick) -> this.textFieldFilter.isActive() && this.textFieldFilter.isMouseOver(event.x(), event.y()) && event.button() == 0
         );
         if (searchFieldClick) {
            return Optional.of(new InputAction(release -> {
               UserInput click = input.withMousePosition(release.getMouseX(), release.getMouseY());
               if (click.ifMouseEvent(this.textFieldFilter::mouseClicked)) {
                  this.textFieldFilter.setFocused(true);
               }
            }).within(this.textFieldFilter::isMouseOver).when(this.active));
         } else if (!this.hasKeyboardFocus()) {
            return Optional.empty();
         } else if (input.ifKeyboardEvent(this.textFieldFilter::keyPressed)) {
            return Optional.of(ConsumedInput.INSTANCE);
         } else if (input.is(keys.getPreviousSearch())) {
            return this.prepareSearchHistoryAction(TextHistory.Direction.PREVIOUS);
         } else if (input.is(keys.getNextSearch())) {
            return this.prepareSearchHistoryAction(TextHistory.Direction.NEXT);
         } else {
            return this.textFieldFilter.canConsumeInput() && input.isAllowedChatCharacter() ? Optional.of(ConsumedInput.INSTANCE) : Optional.empty();
         }
      }
   }

   private Optional<IInputInteraction> prepareSearchHistoryAction(TextHistory.Direction direction) {
      return this.textFieldFilter.getHistory(direction).map(text -> InputAction.run(() -> this.textFieldFilter.setValue(text)));
   }

   @Override
   public void clearFocus() {
      this.textFieldFilter.setFocused(false);
   }

   @Override
   public void resetInput() {
      this.clearFocus();
   }

   @Override
   public boolean scroll(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
      if (this.active.getAsBoolean() && this.textFieldFilter.isCompletionMouseOver(mouseX, mouseY)) {
         if (scrollDeltaY < 0.0) {
            this.textFieldFilter.scrollCompletion(1);
         } else if (scrollDeltaY > 0.0) {
            this.textFieldFilter.scrollCompletion(-1);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean hasKeyboardFocus() {
      return this.active.getAsBoolean() && this.textFieldFilter.isFocused();
   }

   @Override
   public boolean onCharTyped(CharacterEvent event) {
      return this.textFieldFilter.charTyped(event);
   }
}
