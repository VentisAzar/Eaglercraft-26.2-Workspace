package mezz.jei.api.helpers;

import java.util.Optional;
import java.util.stream.Stream;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IIngredientVisibility;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IJeiHelpers {
   IGuiHelper getGuiHelper();

   IStackHelper getStackHelper();

   IModIdHelper getModIdHelper();

   IFocusFactory getFocusFactory();

   IColorHelper getColorHelper();

   IPlatformFluidHelper<?> getPlatformFluidHelper();

   <T> Optional<IRecipeType<T>> getRecipeType(Identifier var1, Class<? extends T> var2);

   Optional<IRecipeType<?>> getRecipeType(Identifier var1);

   Stream<IRecipeType<?>> getAllRecipeTypes();

   IIngredientManager getIngredientManager();

   ICodecHelper getCodecHelper();

   IVanillaRecipeFactory getVanillaRecipeFactory();

   IIngredientVisibility getIngredientVisibility();
}
