package mezz.jei.gui.config;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.keys.IJeiKeyMappingCategoryBuilder;
import mezz.jei.common.input.keys.IJeiKeyMappingInternal;
import mezz.jei.common.input.keys.IJeiKeyMappingWithExtraModifiers;
import mezz.jei.common.input.keys.JeiKeyConflictContext;
import mezz.jei.common.input.keys.JeiKeyModifier;
import mezz.jei.common.input.keys.JeiMultiKeyMapping;
import mezz.jei.common.platform.IPlatformInputHelper;
import mezz.jei.common.platform.Services;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;

public final class InternalKeyMappings implements IInternalKeyMappings {
   private final IJeiKeyMappingInternal toggleOverlay;
   private final IJeiKeyMappingInternal focusSearch;
   private final IJeiKeyMappingInternal toggleCheatMode;
   private final IJeiKeyMappingInternal toggleEditMode;
   private final IJeiKeyMappingInternal toggleCheatModeConfigButton;
   private final IJeiKeyMappingInternal recipeBack;
   private final IJeiKeyMappingInternal recipeForward;
   private final IJeiKeyMappingInternal previousCategory;
   private final IJeiKeyMappingInternal nextCategory;
   private final IJeiKeyMappingInternal previousRecipePage;
   private final IJeiKeyMappingInternal nextRecipePage;
   private final IJeiKeyMappingInternal pauseRecipeCycling;
   private final IJeiKeyMappingInternal previousPage;
   private final IJeiKeyMappingInternal nextPage;
   private final IJeiKeyMappingInternal bookmark;
   private final IJeiKeyMappingInternal toggleBookmarkOverlay;
   private final IJeiKeyMappingInternal transferRecipeBookmark;
   private final IJeiKeyMappingInternal maxTransferRecipeBookmark;
   private final IJeiKeyMappingInternal transferRecipeGui;
   private final IJeiKeyMappingInternal maxTransferRecipeGui;
   private final IJeiKeyMappingInternal quickMove;
   private final IJeiKeyMappingInternal shareToChat;
   private final IJeiKeyMappingWithExtraModifiers showRecipe;
   private final IJeiKeyMappingWithExtraModifiers showUses;
   private final IJeiKeyMapping cheatOneItem;
   private final IJeiKeyMapping cheatItemStack;
   private final IJeiKeyMappingInternal toggleHideIngredient;
   private final IJeiKeyMappingInternal toggleWildcardHideIngredient;
   private final IJeiKeyMappingInternal hoveredClearSearchBar;
   private final IJeiKeyMappingInternal previousSearch;
   private final IJeiKeyMappingInternal nextSearch;
   private final IJeiKeyMappingInternal copyRecipeId;
   private final IJeiKeyMappingInternal closeRecipeGui;
   private final IJeiKeyMapping escapeKey;
   private final IJeiKeyMapping leftClick;
   private final IJeiKeyMapping rightClick;
   private final IJeiKeyMapping enterKey;
   private final IJeiKeyMapping tabKey;
   private final List<KeyMapping> configKeyMappings;

   private static Category createUnregisteredCategory(String name) {
      Identifier id = Identifier.fromNamespaceAndPath("jei", name);
      return new Category(id);
   }

   public InternalKeyMappings(Consumer<KeyMapping> registerMethod, Function<Identifier, Category> createCategoryMethod) {
      IPlatformInputHelper inputHelper = Services.PLATFORM.getInputHelper();
      InternalKeyMappings.CategoryBuilderFactory categoryBuilderFactory = new InternalKeyMappings.CategoryBuilderFactory(inputHelper, createCategoryMethod);
      IJeiKeyMappingCategoryBuilder overlay = categoryBuilderFactory.create("overlays");
      IJeiKeyMappingCategoryBuilder mouseHover = categoryBuilderFactory.create("mouse.hover");
      IJeiKeyMappingCategoryBuilder search = categoryBuilderFactory.create("search");
      IJeiKeyMappingCategoryBuilder cheat = categoryBuilderFactory.create("cheat.mode");
      IJeiKeyMappingCategoryBuilder hoverConfig = categoryBuilderFactory.create("hover.config.button");
      IJeiKeyMappingCategoryBuilder editMode = categoryBuilderFactory.create("edit.mode");
      IJeiKeyMappingCategoryBuilder recipeGui = categoryBuilderFactory.create("recipe.gui");
      IJeiKeyMappingCategoryBuilder devTools = categoryBuilderFactory.create("dev.tools");
      this.toggleOverlay = overlay.createMapping("key.jei.toggleOverlay")
         .setContext(JeiKeyConflictContext.GUI)
         .setModifier(JeiKeyModifier.CONTROL_OR_COMMAND)
         .buildKeyboardKey(79)
         .register(registerMethod);
      this.focusSearch = overlay.createMapping("key.jei.focusSearch")
         .setContext(JeiKeyConflictContext.GUI)
         .setModifier(JeiKeyModifier.CONTROL_OR_COMMAND)
         .buildKeyboardKey(70)
         .register(registerMethod);
      this.previousPage = overlay.createMapping("key.jei.previousPage").setContext(JeiKeyConflictContext.GUI).buildUnbound().register(registerMethod);
      this.nextPage = overlay.createMapping("key.jei.nextPage").setContext(JeiKeyConflictContext.GUI).buildUnbound().register(registerMethod);
      this.toggleBookmarkOverlay = overlay.createMapping("key.jei.toggleBookmarkOverlay")
         .setContext(JeiKeyConflictContext.GUI)
         .buildUnbound()
         .register(registerMethod);
      this.bookmark = mouseHover.createMapping("key.jei.bookmark")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER)
         .buildKeyboardKey(65)
         .register(registerMethod);
      IJeiKeyMappingInternal showRecipe1 = mouseHover.createMapping("key.jei.showRecipe")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER)
         .buildKeyboardKey(82)
         .register(registerMethod);
      IJeiKeyMappingInternal showRecipe2 = mouseHover.createMapping("key.jei.showRecipe2")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER)
         .buildMouseLeft()
         .register(registerMethod);
      IJeiKeyMappingInternal showUses1 = mouseHover.createMapping("key.jei.showUses")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER)
         .buildKeyboardKey(85)
         .register(registerMethod);
      IJeiKeyMappingInternal showUses2 = mouseHover.createMapping("key.jei.showUses2")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER)
         .buildMouseRight()
         .register(registerMethod);
      this.transferRecipeBookmark = mouseHover.createMapping("key.jei.transferRecipeBookmark")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_BOOKMARK)
         .setModifier(JeiKeyModifier.SHIFT)
         .buildMouseLeft()
         .register(registerMethod);
      this.maxTransferRecipeBookmark = mouseHover.createMapping("key.jei.maxTransferRecipeBookmark")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_BOOKMARK)
         .setModifier(JeiKeyModifier.CONTROL_OR_COMMAND)
         .buildMouseLeft()
         .register(registerMethod);
      this.transferRecipeGui = recipeGui.createMapping("key.jei.transferRecipeGui")
         .setContext(JeiKeyConflictContext.GUI)
         .buildUnbound()
         .register(registerMethod);
      this.maxTransferRecipeGui = recipeGui.createMapping("key.jei.maxTransferRecipeGui")
         .setContext(JeiKeyConflictContext.GUI)
         .buildUnbound()
         .register(registerMethod);
      this.quickMove = mouseHover.createMapping("key.jei.quickMove")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER)
         .setModifier(JeiKeyModifier.SHIFT)
         .buildMouseLeft()
         .register(registerMethod);
      this.shareToChat = mouseHover.createMapping("key.jei.shareToChat")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER)
         .buildUnbound()
         .register(registerMethod);
      this.hoveredClearSearchBar = search.createMapping("key.jei.clearSearchBar")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_SEARCH)
         .buildMouseRight()
         .register(registerMethod);
      this.previousSearch = search.createMapping("key.jei.previousSearch")
         .setContext(JeiKeyConflictContext.JEI_GUI_FOCUSED_SEARCH)
         .buildKeyboardKey(265)
         .register(registerMethod);
      this.nextSearch = search.createMapping("key.jei.nextSearch")
         .setContext(JeiKeyConflictContext.JEI_GUI_FOCUSED_SEARCH)
         .buildKeyboardKey(264)
         .register(registerMethod);
      this.toggleCheatMode = cheat.createMapping("key.jei.toggleCheatMode").setContext(JeiKeyConflictContext.GUI).buildUnbound().register(registerMethod);
      IJeiKeyMappingInternal cheatOneItem1 = cheat.createMapping("key.jei.cheatOneItem")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_CHEAT_MODE)
         .buildMouseLeft()
         .register(registerMethod);
      IJeiKeyMappingInternal cheatOneItem2 = cheat.createMapping("key.jei.cheatOneItem2")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_CHEAT_MODE)
         .buildMouseRight()
         .register(registerMethod);
      IJeiKeyMappingInternal cheatItemStack1 = cheat.createMapping("key.jei.cheatItemStack")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_CHEAT_MODE)
         .setModifier(JeiKeyModifier.SHIFT)
         .buildMouseLeft()
         .register(registerMethod);
      IJeiKeyMappingInternal cheatItemStack2 = cheat.createMapping("key.jei.cheatItemStack2")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_CHEAT_MODE)
         .buildMouseMiddle()
         .register(registerMethod);
      this.toggleCheatModeConfigButton = hoverConfig.createMapping("key.jei.toggleCheatModeConfigButton")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_CONFIG_BUTTON)
         .setModifier(JeiKeyModifier.CONTROL_OR_COMMAND)
         .buildMouseLeft()
         .register(registerMethod);
      this.toggleEditMode = editMode.createMapping("key.jei.toggleEditMode").setContext(JeiKeyConflictContext.GUI).buildUnbound().register(registerMethod);
      this.toggleHideIngredient = editMode.createMapping("key.jei.toggleHideIngredient")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_INGREDIENT)
         .setModifier(JeiKeyModifier.CONTROL_OR_COMMAND)
         .buildMouseLeft()
         .register(registerMethod);
      this.toggleWildcardHideIngredient = editMode.createMapping("key.jei.toggleWildcardHideIngredient")
         .setContext(JeiKeyConflictContext.JEI_GUI_HOVER_INGREDIENT)
         .setModifier(JeiKeyModifier.CONTROL_OR_COMMAND)
         .buildMouseRight()
         .register(registerMethod);
      this.recipeBack = recipeGui.createMapping("key.jei.recipeBack").setContext(JeiKeyConflictContext.GUI).buildKeyboardKey(259).register(registerMethod);
      this.recipeForward = recipeGui.createMapping("key.jei.recipeForward").setContext(JeiKeyConflictContext.GUI).buildUnbound().register(registerMethod);
      this.previousRecipePage = recipeGui.createMapping("key.jei.previousRecipePage")
         .setContext(JeiKeyConflictContext.GUI)
         .buildKeyboardKey(266)
         .register(registerMethod);
      this.nextRecipePage = recipeGui.createMapping("key.jei.nextRecipePage")
         .setContext(JeiKeyConflictContext.GUI)
         .buildKeyboardKey(267)
         .register(registerMethod);
      this.pauseRecipeCycling = recipeGui.createMapping("key.jei.pauseRecipeCycling")
         .setContext(JeiKeyConflictContext.GUI)
         .buildKeyboardKey(340)
         .register(registerMethod);
      this.previousCategory = recipeGui.createMapping("key.jei.previousCategory")
         .setContext(JeiKeyConflictContext.GUI)
         .setModifier(JeiKeyModifier.SHIFT)
         .buildKeyboardKey(266)
         .register(registerMethod);
      this.nextCategory = recipeGui.createMapping("key.jei.nextCategory")
         .setContext(JeiKeyConflictContext.GUI)
         .setModifier(JeiKeyModifier.SHIFT)
         .buildKeyboardKey(267)
         .register(registerMethod);
      this.closeRecipeGui = recipeGui.createMapping("key.jei.closeRecipeGui")
         .setContext(JeiKeyConflictContext.GUI)
         .buildKeyboardKey(256)
         .register(registerMethod);
      this.copyRecipeId = devTools.createMapping("key.jei.copy.recipe.id").setContext(JeiKeyConflictContext.GUI).buildUnbound().register(registerMethod);
      this.configKeyMappings = Stream.of(
            this.focusSearch,
            this.hoveredClearSearchBar,
            this.previousSearch,
            this.nextSearch,
            showRecipe1,
            showRecipe2,
            showUses1,
            showUses2,
            this.bookmark,
            this.transferRecipeBookmark,
            this.maxTransferRecipeBookmark,
            this.transferRecipeGui,
            this.maxTransferRecipeGui,
            this.quickMove,
            this.shareToChat,
            this.toggleOverlay,
            this.toggleBookmarkOverlay,
            this.previousPage,
            this.nextPage,
            this.recipeBack,
            this.recipeForward,
            this.previousRecipePage,
            this.nextRecipePage,
            this.pauseRecipeCycling,
            this.previousCategory,
            this.nextCategory,
            this.closeRecipeGui,
            this.toggleCheatMode,
            this.toggleCheatModeConfigButton,
            cheatOneItem1,
            cheatOneItem2,
            cheatItemStack1,
            cheatItemStack2,
            this.toggleEditMode,
            this.toggleHideIngredient,
            this.toggleWildcardHideIngredient,
            this.copyRecipeId
         )
         .map(IJeiKeyMappingInternal::getKeyMapping)
         .toList();
      this.showRecipe = new JeiMultiKeyMapping(showRecipe1, showRecipe2);
      this.showUses = new JeiMultiKeyMapping(showUses1, showUses2);
      this.cheatOneItem = new JeiMultiKeyMapping(cheatOneItem1, cheatOneItem2);
      this.cheatItemStack = new JeiMultiKeyMapping(cheatItemStack1, cheatItemStack2);
      Category jeiHiddenInternalCategory = createUnregisteredCategory("hidden.internal");
      IJeiKeyMappingCategoryBuilder jeiHidden = inputHelper.createKeyMappingCategoryBuilder(jeiHiddenInternalCategory);
      this.escapeKey = jeiHidden.createMapping("key.jei.internal.escape.key").setContext(JeiKeyConflictContext.GUI).buildKeyboardKey(256);
      this.leftClick = jeiHidden.createMapping("key.jei.internal.left.click").setContext(JeiKeyConflictContext.GUI).buildMouseLeft();
      this.rightClick = jeiHidden.createMapping("key.jei.internal.right.click").setContext(JeiKeyConflictContext.GUI).buildMouseRight();
      this.enterKey = new JeiMultiKeyMapping(
         jeiHidden.createMapping("key.jei.internal.enter.key").setContext(JeiKeyConflictContext.GUI).buildKeyboardKey(257),
         jeiHidden.createMapping("key.jei.internal.enter.key2").setContext(JeiKeyConflictContext.GUI).buildKeyboardKey(335)
      );
      this.tabKey = jeiHidden.createMapping("key.jei.internal.tab.key").setContext(JeiKeyConflictContext.GUI).buildKeyboardKey(258);
   }

   @Override
   public IJeiKeyMapping getToggleOverlay() {
      return this.toggleOverlay;
   }

   @Override
   public IJeiKeyMapping getFocusSearch() {
      return this.focusSearch;
   }

   @Override
   public IJeiKeyMapping getToggleCheatMode() {
      return this.toggleCheatMode;
   }

   @Override
   public IJeiKeyMapping getToggleEditMode() {
      return this.toggleEditMode;
   }

   @Override
   public IJeiKeyMapping getToggleCheatModeConfigButton() {
      return this.toggleCheatModeConfigButton;
   }

   @Override
   public IJeiKeyMapping getRecipeBack() {
      return this.recipeBack;
   }

   @Override
   public IJeiKeyMapping getRecipeForward() {
      return this.recipeForward;
   }

   @Override
   public IJeiKeyMapping getPreviousCategory() {
      return this.previousCategory;
   }

   @Override
   public IJeiKeyMapping getNextCategory() {
      return this.nextCategory;
   }

   @Override
   public IJeiKeyMapping getPreviousRecipePage() {
      return this.previousRecipePage;
   }

   @Override
   public IJeiKeyMapping getNextRecipePage() {
      return this.nextRecipePage;
   }

   @Override
   public IJeiKeyMappingInternal getPauseRecipeCycling() {
      return this.pauseRecipeCycling;
   }

   @Override
   public IJeiKeyMapping getPreviousPage() {
      return this.previousPage;
   }

   @Override
   public IJeiKeyMapping getNextPage() {
      return this.nextPage;
   }

   @Override
   public IJeiKeyMapping getCloseRecipeGui() {
      return this.closeRecipeGui;
   }

   @Override
   public IJeiKeyMappingWithExtraModifiers getBookmark() {
      return this.bookmark;
   }

   @Override
   public IJeiKeyMapping getToggleBookmarkOverlay() {
      return this.toggleBookmarkOverlay;
   }

   @Override
   public IJeiKeyMappingWithExtraModifiers getShowRecipe() {
      return this.showRecipe;
   }

   @Override
   public IJeiKeyMappingWithExtraModifiers getShowUses() {
      return this.showUses;
   }

   @Override
   public IJeiKeyMapping getTransferRecipeBookmark() {
      return this.transferRecipeBookmark;
   }

   @Override
   public IJeiKeyMapping getMaxTransferRecipeBookmark() {
      return this.maxTransferRecipeBookmark;
   }

   @Override
   public IJeiKeyMapping getTransferRecipeGui() {
      return this.transferRecipeGui;
   }

   @Override
   public IJeiKeyMapping getMaxTransferRecipeGui() {
      return this.maxTransferRecipeGui;
   }

   @Override
   public IJeiKeyMapping getQuickMove() {
      return this.quickMove;
   }

   @Override
   public IJeiKeyMapping getShareToChat() {
      return this.shareToChat;
   }

   @Override
   public IJeiKeyMapping getCheatOneItem() {
      return this.cheatOneItem;
   }

   @Override
   public IJeiKeyMapping getCheatItemStack() {
      return this.cheatItemStack;
   }

   @Override
   public IJeiKeyMapping getToggleHideIngredient() {
      return this.toggleHideIngredient;
   }

   @Override
   public IJeiKeyMapping getToggleWildcardHideIngredient() {
      return this.toggleWildcardHideIngredient;
   }

   @Override
   public IJeiKeyMapping getHoveredClearSearchBar() {
      return this.hoveredClearSearchBar;
   }

   @Override
   public IJeiKeyMapping getPreviousSearch() {
      return this.previousSearch;
   }

   @Override
   public IJeiKeyMapping getNextSearch() {
      return this.nextSearch;
   }

   @Override
   public IJeiKeyMapping getCopyRecipeId() {
      return this.copyRecipeId;
   }

   @Override
   public List<KeyMapping> getConfigKeyMappings() {
      return this.configKeyMappings;
   }

   @Override
   public IJeiKeyMapping getEscapeKey() {
      return this.escapeKey;
   }

   @Override
   public IJeiKeyMapping getLeftClick() {
      return this.leftClick;
   }

   @Override
   public IJeiKeyMapping getRightClick() {
      return this.rightClick;
   }

   @Override
   public IJeiKeyMapping getEnterKey() {
      return this.enterKey;
   }

   @Override
   public IJeiKeyMapping getTabKey() {
      return this.tabKey;
   }

   private record CategoryBuilderFactory(IPlatformInputHelper inputHelper, Function<Identifier, Category> createCategoryMethod) {
      public IJeiKeyMappingCategoryBuilder create(String name) {
         Identifier id = Identifier.fromNamespaceAndPath("jei", name);
         Category category = this.createCategoryMethod.apply(id);
         return this.inputHelper.createKeyMappingCategoryBuilder(category);
      }
   }
}
