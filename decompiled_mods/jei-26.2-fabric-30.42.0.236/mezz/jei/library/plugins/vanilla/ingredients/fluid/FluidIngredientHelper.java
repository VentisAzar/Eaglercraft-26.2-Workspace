package mezz.jei.library.plugins.vanilla.ingredients.fluid;

import com.google.common.base.MoreObjects;
import com.google.common.base.MoreObjects.ToStringHelper;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import mezz.jei.api.constants.Tags;
import mezz.jei.api.helpers.IColorHelper;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeManager;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.common.platform.IPlatformFluidHelperInternal;
import mezz.jei.common.util.RegistryUtil;
import mezz.jei.common.util.TagUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public class FluidIngredientHelper<T> implements IIngredientHelper<T> {
   private final ISubtypeManager subtypeManager;
   private final IColorHelper colorHelper;
   private final IPlatformFluidHelperInternal<T> platformFluidHelper;
   private final Registry<Fluid> registry;
   private final IIngredientTypeWithSubtypes<Fluid, T> fluidType;
   private final TagKey<Fluid> hiddenFromRecipeViewers;

   public FluidIngredientHelper(ISubtypeManager subtypeManager, IColorHelper colorHelper, IPlatformFluidHelperInternal<T> platformFluidHelper) {
      this.subtypeManager = subtypeManager;
      this.colorHelper = colorHelper;
      this.platformFluidHelper = platformFluidHelper;
      this.registry = RegistryUtil.getRegistry(Registries.FLUID);
      this.fluidType = platformFluidHelper.getFluidIngredientType();
      this.hiddenFromRecipeViewers = TagKey.create(Registries.FLUID, Tags.HIDDEN_FROM_RECIPE_VIEWERS);
   }

   public IIngredientTypeWithSubtypes<Fluid, T> getIngredientType() {
      return this.fluidType;
   }

   @Override
   public String getDisplayName(T ingredient) {
      Component displayName = this.platformFluidHelper.getDisplayName(ingredient);
      return displayName.getString();
   }

   @Override
   public Object getGroupingUid(T ingredient) {
      return this.fluidType.getBase(ingredient);
   }

   @Override
   public Object getUid(T ingredient, UidContext context) {
      Fluid fluid = this.fluidType.getBase(ingredient);
      Object subtypeData = this.subtypeManager.getSubtypeData(this.fluidType, ingredient, context);
      return subtypeData != null ? List.of(fluid, (Fluid)subtypeData) : fluid;
   }

   @Override
   public long getAmount(T ingredient) {
      return this.platformFluidHelper.getAmount(ingredient);
   }

   @Override
   public boolean isValidIngredient(T ingredient) {
      if (this.platformFluidHelper.isEmpty(ingredient)) {
         return false;
      }

      Fluid fluid = this.fluidType.getBase(ingredient);
      return fluid.isSource(fluid.defaultFluidState());
   }

   @Override
   public T copyWithAmount(T ingredient, long amount) {
      return this.platformFluidHelper.copyWithAmount(ingredient, amount);
   }

   @Override
   public Iterable<Integer> getColors(T ingredient) {
      return this.platformFluidHelper.getStillFluidSprite(ingredient).map(fluidStillSprite -> {
         int renderColor = this.platformFluidHelper.getColorTint(ingredient);
         return this.colorHelper.getColors(fluidStillSprite, renderColor, 1);
      }).orElseGet(List::of);
   }

   @Override
   public Identifier getIdentifier(T ingredient) {
      Fluid fluid = this.fluidType.getBase(ingredient);
      return this.getRegistryName(ingredient, fluid);
   }

   private Identifier getRegistryName(T ingredient, Fluid fluid) {
      Identifier key = this.registry.getKey(fluid);
      if (key == null) {
         String ingredientInfo = this.getErrorInfo(ingredient);
         throw new IllegalStateException("null registry name for: " + ingredientInfo);
      } else {
         return key;
      }
   }

   @Override
   public ItemStack getCheatItemStack(T ingredient) {
      Fluid fluid = this.fluidType.getBase(ingredient);
      Item filledBucket = fluid.getBucket();
      return filledBucket.getDefaultInstance();
   }

   @Override
   public T copyIngredient(T ingredient) {
      return this.platformFluidHelper.copy(ingredient);
   }

   @Override
   public T normalizeIngredient(T ingredient) {
      return this.platformFluidHelper.normalize(ingredient);
   }

   @Override
   public Stream<Identifier> getTagStream(T ingredient) {
      Fluid fluid = this.fluidType.getBase(ingredient);
      return this.registry.wrapAsHolder(fluid).tags().map(TagKey::location);
   }

   @Override
   public boolean isHiddenFromRecipeViewersByTags(T ingredient) {
      Fluid fluid = this.fluidType.getBase(ingredient);
      Holder<Fluid> fluidHolder = this.registry.wrapAsHolder(fluid);
      return fluidHolder.is(this.hiddenFromRecipeViewers);
   }

   @Override
   public String getErrorInfo(@Nullable T ingredient) {
      if (ingredient == null) {
         return "null";
      }

      ToStringHelper toStringHelper = MoreObjects.toStringHelper(ingredient.getClass());
      Fluid fluid = this.fluidType.getBase(ingredient);
      if (fluid != null) {
         Component displayName = this.platformFluidHelper.getDisplayName(ingredient);
         toStringHelper.add("Fluid", displayName.getString());
      } else {
         toStringHelper.add("Fluid", "null");
      }

      toStringHelper.add("Amount", this.platformFluidHelper.getAmount(ingredient));
      DataComponentPatch components = this.platformFluidHelper.getComponentsPatch(ingredient);
      if (!components.isEmpty()) {
         toStringHelper.add("Components", components.toString());
      }

      return toStringHelper.toString();
   }

   @Override
   public Optional<TagKey<?>> getTagKeyEquivalent(Collection<T> ingredients) {
      Registry<Fluid> fluidRegistry = RegistryUtil.getRegistry(Registries.FLUID);
      return TagUtil.getTagEquivalent(ingredients, this.fluidType::getBase, fluidRegistry::getTags);
   }

   @Override
   public boolean isIngredientOnServer(T ingredient) {
      Fluid fluid = this.fluidType.getBase(ingredient);
      Registry<Fluid> registry = RegistryUtil.getRegistry(Registries.FLUID);
      return registry.getKey(fluid) != null;
   }

   @Override
   public Optional<DisplayContentsFactory<T>> getDisplayContentsFactory() {
      return this.platformFluidHelper.getDisplayContentsFactoryForStacks();
   }
}
