package mezz.jei.gui.input.handlers;

import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IEditModeConfig;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.chat.JeiChatItemLinks;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.common.network.IConnectionToServer;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.input.IngredientFocusSource;
import mezz.jei.gui.input.InputCommands;
import mezz.jei.gui.input.PinnedTooltipManager;
import mezz.jei.gui.recipes.RecipesGui;
import mezz.jei.gui.util.CommandUtil;
import mezz.jei.gui.util.FocusUtil;
import mezz.jei.gui.util.GiveAmount;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;

public final class IngredientCommands {
   private final IngredientFocusSource focusSource;
   private final IInternalKeyMappings keys;
   private final RecipesGui recipes;
   private final FocusUtil focusUtil;
   private final IIngredientManager ingredients;
   private final IClientToggleState toggles;
   private final IEditModeConfig editMode;
   private final CommandUtil commandUtil;

   public IngredientCommands(
      IngredientFocusSource focusSource,
      IInternalKeyMappings keys,
      RecipesGui recipes,
      FocusUtil focusUtil,
      IIngredientManager ingredients,
      IClientToggleState toggles,
      IEditModeConfig editMode,
      IClientConfig config,
      IConnectionToServer connection
   ) {
      this.focusSource = focusSource;
      this.keys = keys;
      this.recipes = recipes;
      this.focusUtil = focusUtil;
      this.ingredients = ingredients;
      this.toggles = toggles;
      this.editMode = editMode;
      this.commandUtil = new CommandUtil(config, connection);
   }

   public void registerInputCommands(InputCommands commands) {
      commands.add(
         "Hide ingredient",
         input -> input.is(this.keys.getToggleHideIngredient()),
         (screen, input) -> this.prepareToggleIngredientVisibilityAction(input, IEditModeConfig.HideMode.SINGLE)
      );
      commands.add(
         "Hide ingredient variants",
         input -> input.is(this.keys.getToggleWildcardHideIngredient()),
         (screen, input) -> this.prepareToggleIngredientVisibilityAction(input, IEditModeConfig.HideMode.WILDCARD)
      );
      commands.add(
         "Give stack", input -> input.is(this.keys.getCheatItemStack()), (screen, input) -> this.prepareGiveIngredientAction(screen, input, GiveAmount.MAX)
      );
      commands.add(
         "Give item", input -> input.is(this.keys.getCheatOneItem()), (screen, input) -> this.prepareGiveIngredientAction(screen, input, GiveAmount.ONE)
      );
      commands.add("Ingredient action", ignored -> true, (ignoredScreen, input) -> this.prepareElementAction(input));
      commands.add(
         "Show recipes",
         input -> PinnedTooltipManager.matchesInput(input.getKey(), this.keys.getShowRecipe(), this.keys.getPauseRecipeCycling()),
         (screen, input) -> this.prepareRecipeLookupAction(input, List.of(RecipeIngredientRole.OUTPUT))
      );
      commands.add("Share ingredient", input -> input.is(this.keys.getShareToChat()), (screen, input) -> this.prepareShareIngredientAction(input));
      commands.add(
         "Show uses",
         input -> PinnedTooltipManager.matchesInput(input.getKey(), this.keys.getShowUses(), this.keys.getPauseRecipeCycling()),
         (screen, input) -> this.prepareRecipeLookupAction(input, List.of(RecipeIngredientRole.INPUT, RecipeIngredientRole.CRAFTING_STATION))
      );
   }

   private Optional<IInputInteraction> prepareElementAction(UserInput input) {
      for (IClickableIngredientInternal<?> clicked : this.focusSource.getIngredientUnderMouse(input, this.keys).toList()) {
         Optional<InputAction> action = clicked.getElement().prepareAction(input, this.keys);
         if (action.isPresent()) {
            return Optional.of(action.get().within(clicked::isMouseOver).when(clicked.getElement()::isVisible));
         }
      }

      return Optional.empty();
   }

   private Optional<IInputInteraction> prepareToggleIngredientVisibilityAction(UserInput input, IEditModeConfig.HideMode mode) {
      return !this.toggles.isEditModeEnabled()
         ? Optional.empty()
         : this.focusSource
            .getIngredientUnderMouse(input, this.keys)
            .findFirst()
            .map(
               clicked -> createIngredientAction(
                     (IClickableIngredientInternal<?>)clicked, () -> this.toggleIngredientVisibility(clicked.getTypedIngredient(), mode)
                  )
                  .when(this.toggles::isEditModeEnabled)
            );
   }

   private void toggleIngredientVisibility(ITypedIngredient<?> ingredient, IEditModeConfig.HideMode mode) {
      if (this.editMode.getIngredientHiddenUsingConfigFile(ingredient).contains(mode)) {
         this.editMode.showIngredientUsingConfigFile(ingredient, mode);
      } else {
         this.editMode.hideIngredientUsingConfigFile(ingredient, mode);
      }
   }

   private Optional<IInputInteraction> prepareGiveIngredientAction(Screen screen, UserInput input, GiveAmount amount) {
      if (this.toggles.isCheatItemsEnabled() && screen instanceof AbstractContainerScreen) {
         for (IClickableIngredientInternal<?> clicked : this.focusSource.getIngredientUnderMouse(input, this.keys).toList()) {
            ItemStack stack = clicked.getCheatItemStack(this.ingredients);
            if (!stack.isEmpty()) {
               InputAction action = createIngredientAction(clicked, () -> this.commandUtil.giveStack(stack, amount)).when(this.toggles::isCheatItemsEnabled);
               return Optional.of(action);
            }
         }

         return Optional.empty();
      } else {
         return Optional.empty();
      }
   }

   private Optional<IInputInteraction> prepareRecipeLookupAction(UserInput input, List<RecipeIngredientRole> roles) {
      return this.focusSource
         .getIngredientUnderMouse(input, this.keys)
         .filter(clicked -> clicked.getElement().isVisible())
         .findFirst()
         .map(clicked -> createIngredientAction((IClickableIngredientInternal<?>)clicked, () -> clicked.show(this.recipes, this.focusUtil, roles)));
   }

   private Optional<IInputInteraction> prepareShareIngredientAction(UserInput input) {
      return this.focusSource
         .getIngredientUnderMouse(input, this.keys)
         .filter(clicked -> clicked.getElement().isVisible())
         .findFirst()
         .map(clicked -> createIngredientAction((IClickableIngredientInternal<?>)clicked, () -> this.shareIngredientToChat(clicked.getTypedIngredient())));
   }

   private void shareIngredientToChat(ITypedIngredient<?> ingredient) {
      String text = JeiChatItemLinks.createLinkMarker(ingredient, this.ingredients);
      Minecraft minecraft = Minecraft.getInstance();
      minecraft.schedule(() -> minecraft.setScreenAndShow(new ChatScreen(text, false)));
   }

   private static InputAction createIngredientAction(IClickableIngredientInternal<?> clicked, Runnable action) {
      return InputAction.run(action).within(clicked::isMouseOver).when(clicked.getElement()::isVisible);
   }
}
