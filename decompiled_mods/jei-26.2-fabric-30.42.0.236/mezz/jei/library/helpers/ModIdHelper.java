package mezz.jei.library.helpers;

import com.google.common.collect.ImmutableSetMultimap;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IModIdHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.ingredients.TypedIngredientUtil;
import mezz.jei.common.platform.IPlatformModHelper;
import mezz.jei.common.platform.Services;
import mezz.jei.library.config.IModIdFormatConfig;
import mezz.jei.library.config.ModIdFormatConfig;
import mezz.jei.library.config.StyledTextHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class ModIdHelper implements IModIdHelper {
   private final IModIdFormatConfig modIdFormattingConfig;
   private final IIngredientManager ingredientManager;
   private final Function<ITypedIngredient<?>, String> getDisplayModId;
   private final ImmutableSetMultimap<String, String> modAliases;

   public ModIdHelper(
      IModIdFormatConfig modIdFormattingConfig,
      IIngredientManager ingredientManager,
      Function<ITypedIngredient<?>, String> getDisplayModId,
      ImmutableSetMultimap<String, String> modAliases
   ) {
      this.modIdFormattingConfig = modIdFormattingConfig;
      this.ingredientManager = ingredientManager;
      this.getDisplayModId = getDisplayModId;
      this.modAliases = modAliases;
   }

   @Override
   public boolean isDisplayingModNameEnabled() {
      Component modNameFormat = this.modIdFormattingConfig.getModNameFormat();
      return !modNameFormat.getString().isEmpty();
   }

   @Override
   public <T> Optional<Component> getModNameForTooltip(ITypedIngredient<T> typedIngredient) {
      ITypedIngredient<T> checkedIngredient = TypedIngredientUtil.checkTypedIngredientFromApi(this.ingredientManager, typedIngredient);
      if (!this.isDisplayingModNameEnabled()) {
         return Optional.empty();
      }

      IIngredientType<T> type = checkedIngredient.getType();
      if (this.modIdFormattingConfig.isModNameFormatOverrideActive() && type == VanillaTypes.ITEM_STACK) {
         return Optional.empty();
      }

      String modId = this.getDisplayModId.apply(checkedIngredient);
      return Optional.of(this.getFormattedModNameComponentForModId(modId));
   }

   @Deprecated(since = "30.4.0", forRemoval = true)
   @Override
   public String getFormattedModNameForModId(String modId) {
      Component modName = this.getFormattedModNameComponentForModId(modId);
      return StyledTextHelper.toLegacyString(modName);
   }

   @Override
   public Component getFormattedModNameComponentForModId(String modId) {
      String modName = this.getModNameForModId(modId);
      modName = ChatFormatting.stripFormatting(modName);
      Component modNameFormat = this.modIdFormattingConfig.getModNameFormat();
      return (Component)(!modNameFormat.getString().isEmpty() ? ModIdFormatConfig.replaceModNameFormatCode(modNameFormat, modName) : Component.literal(modName));
   }

   @Override
   public Set<String> getModAliases(String modId) {
      return this.modAliases.get(modId);
   }

   @Override
   public String getModNameForModId(String modId) {
      IPlatformModHelper modHelper = Services.PLATFORM.getModHelper();
      return modHelper.getModNameForModId(modId);
   }
}
