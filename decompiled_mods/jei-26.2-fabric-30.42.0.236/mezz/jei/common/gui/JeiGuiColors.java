package mezz.jei.common.gui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.Reader;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class JeiGuiColors {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Identifier COLORS_RESOURCE = Identifier.fromNamespaceAndPath("jei", "gui/colors.json");
   private static final long MAX_COLOR = 4294967295L;
   private static volatile Map<JeiGuiColors.GuiColor, Integer> colors = createDefaultColors();

   private JeiGuiColors() {
   }

   public static void onResourceManagerReload(ResourceManager resourceManager) {
      Map<JeiGuiColors.GuiColor, Integer> loadedColors = createDefaultColors();

      for (Resource resource : resourceManager.getResourceStack(COLORS_RESOURCE)) {
         try (Reader reader = resource.openAsReader()) {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            loadColors(jsonElement, loadedColors);
         } catch (IOException | RuntimeException e) {
            LOGGER.error("Failed to load JEI GUI colors from resource: {}", COLORS_RESOURCE, e);
         }
      }

      colors = Map.copyOf(loadedColors);
   }

   public static int getColor(JeiGuiColors.GuiColor color) {
      return colors.getOrDefault(color, color.defaultColor);
   }

   private static Map<JeiGuiColors.GuiColor, Integer> createDefaultColors() {
      Map<JeiGuiColors.GuiColor, Integer> defaults = new EnumMap<>(JeiGuiColors.GuiColor.class);

      for (JeiGuiColors.GuiColor color : JeiGuiColors.GuiColor.values()) {
         defaults.put(color, color.defaultColor);
      }

      return defaults;
   }

   private static void loadColors(JsonElement jsonElement, Map<JeiGuiColors.GuiColor, Integer> loadedColors) {
      if (!jsonElement.isJsonObject()) {
         LOGGER.error("JEI GUI colors resource must be a JSON object: {}", COLORS_RESOURCE);
      } else {
         JsonObject jsonObject = jsonElement.getAsJsonObject();

         for (JeiGuiColors.GuiColor color : JeiGuiColors.GuiColor.values()) {
            JsonElement colorJson = jsonObject.get(color.key);
            if (colorJson != null) {
               OptionalInt colorValue = parseColor(colorJson);
               if (colorValue.isPresent()) {
                  loadedColors.put(color, colorValue.getAsInt());
               } else {
                  LOGGER.error("Invalid JEI GUI color '{}' in resource '{}': {}", color.key, COLORS_RESOURCE, colorJson);
               }
            }
         }
      }
   }

   static OptionalInt parseColor(JsonElement colorJson) {
      if (!colorJson.isJsonPrimitive()) {
         return OptionalInt.empty();
      }

      JsonPrimitive primitive = colorJson.getAsJsonPrimitive();
      return !primitive.isString() ? OptionalInt.empty() : parseColorString(primitive.getAsString());
   }

   static OptionalInt parseColorString(String string) {
      string = string.trim();
      if (!string.toLowerCase(Locale.ROOT).startsWith("0x")) {
         return OptionalInt.empty();
      }

      string = string.substring(2);
      if (string.length() == 6) {
         string = "FF" + string;
      }

      if (string.length() != 8) {
         return OptionalInt.empty();
      }

      try {
         long value = Long.parseUnsignedLong(string, 16);
         if (value <= 4294967295L) {
            return OptionalInt.of((int)value);
         }
      } catch (NumberFormatException var3) {
      }

      return OptionalInt.empty();
   }

   public enum GuiColor {
      RECIPE_TEXT_WIDGET_TEXT("recipeTextWidgetText", -16777216),
      RECIPE_SCROLL_BOX_TEXT("recipeScrollBoxText", -16777216),
      ANVIL_EXPERIENCE_COST_TEXT("anvilExperienceCostText", -8323296),
      ANVIL_EXPERIENCE_COST_ERROR_TEXT("anvilExperienceCostErrorText", -40864),
      GRINDSTONE_EXPERIENCE_REWARD_TEXT("grindstoneExperienceRewardText", -8323296),
      RECIPE_BREWING_STEPS_TEXT("recipeBrewingStepsText", -8355712),
      RECIPE_COMPOSTING_CHANCE_TEXT("recipeCompostingChanceText", -8355712),
      RECIPE_COOKING_EXPERIENCE_TEXT("recipeCookingExperienceText", -8355712),
      RECIPE_COOKING_TIME_TEXT("recipeCookingTimeText", -8355712),
      RECIPE_FUEL_SMELT_COUNT_TEXT("recipeFuelSmeltCountText", -8355712),
      TAG_INFORMATION_TEXT("tagInformationText", -11513776),
      TAG_INFORMATION_IDENTIFIER_TEXT("tagInformationIdentifierText", -5592406),
      RECIPE_CATEGORY_ICON_TEXT("recipeCategoryIconText", -2039584),
      RECIPE_CATEGORY_TITLE_TEXT("recipeCategoryTitleText", -1),
      SEARCH_FIELD_TEXT("searchFieldText", -1),
      SEARCH_FIELD_ERROR_TEXT("searchFieldErrorText", -65536),
      LOOKUP_HISTORY_LINE("lookupHistoryLine", -6974059),
      PAGE_NAVIGATION_BACKGROUND("pageNavigationBackground", 805306368),
      PAGE_NAVIGATION_TEXT("pageNavigationText", -1),
      INTERACTIVE_INGREDIENT_TOOLTIP_SCREEN_DIM("interactiveIngredientTooltipScreenDim", 1073741824),
      BOOKMARKED_RECIPE_OVERLAY("bookmarkedRecipeOverlay", 285277952),
      EDIT_MODE_HIDDEN_INGREDIENT_OVERLAY("editModeHiddenIngredientOverlay", -570490880),
      EDIT_MODE_HIDDEN_WILDCARD_OVERLAY("editModeHiddenWildcardOverlay", -570448640),
      GHOST_INGREDIENT_DRAG_TARGET_HIGHLIGHT("ghostIngredientDragTargetHighlight", 1075038474),
      GHOST_INGREDIENT_DRAG_HOVER_HIGHLIGHT("ghostIngredientDragHoverHighlight", -2142451431),
      BOOKMARK_DRAG_PAGE_FLIP_HINT("bookmarkDragPageFlipHint", 1075038474),
      BOOKMARK_DRAG_PAGE_FLIP_HIGHLIGHT("bookmarkDragPageFlipHighlight", -2142451431),
      TAG_CONTENT_TOOLTIP_COUNT_TEXT("tagContentTooltipCountText", -5592406),
      INGREDIENT_RENDER_ERROR_TEXT("ingredientRenderErrorText", -65536),
      RECIPE_TRANSFER_MISSING_SLOT_HIGHLIGHT("recipeTransferMissingSlotHighlight", 1727987712),
      RECIPE_TRANSFER_BUTTON_HIGHLIGHT("recipeTransferButtonHighlight", -2130729728),
      DEBUG_WIDGET_AREA("debugWidgetArea", -1431655936),
      DEBUG_GUI_EXCLUSION_AREA("debugGuiExclusionArea", 1157562368),
      DEBUG_GUI_AREA("debugGuiArea", 583846912),
      DEBUG_RECIPE_GUI_IDEAL_AREA("debugRecipeGuiIdealArea", 1140915968),
      DEBUG_RECIPE_GUI_AREA("debugRecipeGuiArea", 1150877764),
      DEBUG_RECIPE_LAYOUTS_AREA("debugRecipeLayoutsArea", 1143113796);

      private final String key;
      private final int defaultColor;

      GuiColor(String key, int defaultColor) {
         this.key = key;
         this.defaultColor = defaultColor;
      }

      String getKey() {
         return this.key;
      }

      String getDefaultColorString() {
         return "0x%08X".formatted(this.defaultColor);
      }

      public int getDefaultColor() {
         return this.defaultColor;
      }
   }
}
