package mezz.jei.gui.input.handlers;

import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IBookmarkManager;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.api.runtime.IScreenHelper;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.gui.input.InputArea;
import mezz.jei.gui.input.InputCommands;
import mezz.jei.gui.overlay.elements.IngredientElement;
import mezz.jei.gui.util.FocusUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;

public class ChatCommands {
   private final IRecipesGui recipesGui;
   private final FocusUtil focusUtil;
   private final IScreenHelper screenHelper;
   private final IBookmarkManager bookmarkManager;

   public ChatCommands(IRecipesGui recipesGui, FocusUtil focusUtil, IScreenHelper screenHelper, IBookmarkManager bookmarkManager) {
      this.recipesGui = recipesGui;
      this.focusUtil = focusUtil;
      this.screenHelper = screenHelper;
      this.bookmarkManager = bookmarkManager;
   }

   public InputArea createInputArea(IInternalKeyMappings keys) {
      InputCommands commands = new InputCommands();
      this.registerInputCommands(commands, keys);
      return InputArea.builder("Chat links", (x, y) -> Minecraft.getInstance().gui.screen() instanceof ChatScreen).commands(commands).build();
   }

   private void registerInputCommands(InputCommands commands, IInternalKeyMappings keys) {
      commands.add(
         "Chat recipe", input -> input.is(keys.getShowRecipe()), (screen, input) -> this.prepareChatLinkAction(screen, input, ChatCommands.Action.SHOW_RECIPE)
      );
      commands.add(
         "Chat uses", input -> input.is(keys.getShowUses()), (screen, input) -> this.prepareChatLinkAction(screen, input, ChatCommands.Action.SHOW_USES)
      );
      commands.add(
         "Chat bookmark", input -> input.is(keys.getBookmark()), (screen, input) -> this.prepareChatLinkAction(screen, input, ChatCommands.Action.BOOKMARK)
      );
   }

   private Optional<IInputInteraction> prepareChatLinkAction(Screen screen, UserInput input, ChatCommands.Action action) {
      return screen instanceof ChatScreen chat
         ? this.getHoveredIngredient(chat, input.getMouseX(), input.getMouseY())
            .map(
               ingredient -> new InputAction(
                  release -> this.executeChatLinkAction(ingredient, action),
                  release -> this.getHoveredIngredient(chat, release.getMouseX(), release.getMouseY()).orElse(null) == ingredient
               )
            )
         : Optional.empty();
   }

   private Optional<ITypedIngredient<?>> getHoveredIngredient(ChatScreen chatScreen, double mouseX, double mouseY) {
      return this.screenHelper.getClickableIngredientUnderMouse(chatScreen, mouseX, mouseY).map(ChatCommands::getTypedIngredient).findFirst();
   }

   private static ITypedIngredient<?> getTypedIngredient(IClickableIngredient<?> clickableIngredient) {
      return clickableIngredient.getTypedIngredient();
   }

   private void executeChatLinkAction(ITypedIngredient<?> typedIngredient, ChatCommands.Action action) {
      switch (action) {
         case SHOW_RECIPE:
            this.showIngredientRecipes(typedIngredient, List.of(RecipeIngredientRole.OUTPUT));
            break;
         case SHOW_USES:
            this.showIngredientRecipes(typedIngredient, List.of(RecipeIngredientRole.INPUT, RecipeIngredientRole.CRAFTING_STATION));
            break;
         case BOOKMARK:
            this.bookmarkManager.add(typedIngredient);
      }
   }

   private void showIngredientRecipes(ITypedIngredient<?> typedIngredient, List<RecipeIngredientRole> roles) {
      IngredientElement<?> element = new IngredientElement<>(typedIngredient);
      element.show(this.recipesGui, this.focusUtil, roles);
   }

   private enum Action {
      SHOW_RECIPE,
      SHOW_USES,
      BOOKMARK;
   }
}
