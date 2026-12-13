package mezz.jei.library.plugins.vanilla.cooking;

import com.mojang.serialization.Codec;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.ICodecHelper;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.common.gui.JeiGuiColors;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.AnyFuel;
import net.minecraft.world.item.crafting.display.SlotDisplay.WithRemainder;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

public abstract class AbstractCookingCategory<T extends AbstractCookingRecipe> extends AbstractRecipeCategory<RecipeHolder<T>> {
   protected final int regularCookTime;

   public AbstractCookingCategory(IGuiHelper guiHelper, IRecipeHolderType<T> recipeType, Block icon, String translationKey, int regularCookTime) {
      this(guiHelper, recipeType, icon, translationKey, regularCookTime, 82, 54);
   }

   public AbstractCookingCategory(
      IGuiHelper guiHelper, IRecipeHolderType<T> recipeType, Block icon, String translationKey, int regularCookTime, int width, int height
   ) {
      super(recipeType, Component.translatable(translationKey), guiHelper.createDrawableItemLike(icon), width, height);
      this.regularCookTime = regularCookTime;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<T> recipeHolder, IFocusGroup focuses) {
      T recipe = (T)recipeHolder.value();
      RecipeDisplay display = (RecipeDisplay)recipe.display().getFirst();
      if (display instanceof FurnaceRecipeDisplay furnaceRecipeDisplay) {
         AbstractCookingCategory.FuelDisplay fuelDisplay = AbstractCookingCategory.FuelDisplay.create(furnaceRecipeDisplay.fuel());
         int outputX = this.getWidth() - 21;
         int outputY = 19;
         if (fuelDisplay.output() != null) {
            outputY = 5;
         }

         builder.addInputSlot(1, 1).setStandardSlotBackground().add(furnaceRecipeDisplay.ingredient());
         RecipeIngredientRole fuelRole = RecipeIngredientRole.RENDER_ONLY;
         if (fuelDisplay.isSpecific()) {
            fuelRole = RecipeIngredientRole.INPUT;
         }

         builder.addSlot(fuelRole, 1, 37).setStandardSlotBackground().add(fuelDisplay.input());
         builder.addOutputSlot(outputX, outputY).setOutputSlotBackground().add(furnaceRecipeDisplay.result());
         if (fuelDisplay.output() != null) {
            builder.addOutputSlot(outputX, 33).setOutputSlotBackground().add(fuelDisplay.output());
         }
      }
   }

   public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<T> recipeHolder, IFocusGroup focuses) {
      T recipe = (T)recipeHolder.value();
      RecipeDisplay display = (RecipeDisplay)recipe.display().getFirst();
      if (display instanceof FurnaceRecipeDisplay furnaceRecipeDisplay) {
         boolean hasFuelOutput = AbstractCookingCategory.FuelDisplay.create(furnaceRecipeDisplay.fuel()).output() != null;
         int cookTime = furnaceRecipeDisplay.duration();
         if (cookTime <= 0) {
            cookTime = this.regularCookTime;
         }

         builder.addAnimatedRecipeArrowWidget(cookTime).setPosition(this.getArrowX(), 17);
         builder.addAnimatedRecipeFlameWidget(300).setPosition(1, 20);
         this.addExperience(builder, furnaceRecipeDisplay, hasFuelOutput);
         this.addCookTime(builder, furnaceRecipeDisplay);
      }
   }

   private int getArrowX() {
      return this.getWidth() == 82 ? 26 : (this.getWidth() - 24) / 2;
   }

   protected void addExperience(IRecipeExtrasBuilder builder, FurnaceRecipeDisplay recipe) {
      this.addExperience(builder, recipe, false);
   }

   protected void addExperience(IRecipeExtrasBuilder builder, FurnaceRecipeDisplay recipe, boolean hasFuelOutput) {
      float experience = recipe.experience();
      if (experience > 0.0F) {
         Component experienceString = Component.translatable("gui.jei.category.smelting.experience", new Object[]{experience});
         if (hasFuelOutput) {
            builder.addText(experienceString, this.getWidth() - 42, 10)
               .setPosition(20, 0)
               .setTextAlignment(HorizontalAlignment.CENTER)
               .setColor(JeiGuiColors.getColor(JeiGuiColors.GuiColor.RECIPE_COOKING_EXPERIENCE_TEXT));
         } else {
            builder.addText(experienceString, this.getWidth() - 20, 10)
               .setPosition(0, 0, this.getWidth(), this.getHeight(), HorizontalAlignment.RIGHT, VerticalAlignment.TOP)
               .setTextAlignment(HorizontalAlignment.RIGHT)
               .setColor(JeiGuiColors.getColor(JeiGuiColors.GuiColor.RECIPE_COOKING_EXPERIENCE_TEXT));
         }
      }
   }

   protected void addCookTime(IRecipeExtrasBuilder builder, FurnaceRecipeDisplay recipe) {
      int cookTime = recipe.duration();
      if (cookTime <= 0) {
         cookTime = this.regularCookTime;
      }

      if (cookTime > 0) {
         int cookTimeSeconds = cookTime / 20;
         Component timeString = Component.translatable("gui.jei.category.smelting.time.seconds", new Object[]{cookTimeSeconds});
         builder.addText(timeString, this.getWidth() - 42, 10)
            .setPosition(0, 0, this.getWidth(), this.getHeight(), HorizontalAlignment.CENTER, VerticalAlignment.BOTTOM)
            .setTextAlignment(HorizontalAlignment.CENTER)
            .setTextAlignment(VerticalAlignment.BOTTOM)
            .setColor(JeiGuiColors.getColor(JeiGuiColors.GuiColor.RECIPE_COOKING_TIME_TEXT));
      }
   }

   @Override
   public final Codec<RecipeHolder<T>> getCodec(ICodecHelper codecHelper, IRecipeManager recipeManager) {
      return codecHelper.getRecipeHolderCodec();
   }

   private record FuelDisplay(SlotDisplay input, @Nullable SlotDisplay output) {
      public static AbstractCookingCategory.FuelDisplay create(SlotDisplay fuel) {
         return fuel instanceof WithRemainder withRemainder
            ? new AbstractCookingCategory.FuelDisplay(withRemainder.input(), withRemainder.remainder())
            : new AbstractCookingCategory.FuelDisplay(fuel, null);
      }

      public boolean isSpecific() {
         return !(this.input instanceof AnyFuel);
      }
   }
}
