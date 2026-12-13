package mezz.jei.api.fabric.constants;

import java.util.Optional;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.fabric.ingredients.fluids.JeiFluidIngredient;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class FabricTypes {
   public static final IIngredientTypeWithSubtypes<Fluid, IJeiFluidIngredient> FLUID_STACK = new IIngredientTypeWithSubtypes<Fluid, IJeiFluidIngredient>() {
      @Override
      public String getUid() {
         return "fluid_stack";
      }

      @Override
      public Class<? extends IJeiFluidIngredient> getIngredientClass() {
         return IJeiFluidIngredient.class;
      }

      @Override
      public Optional<IJeiFluidIngredient> getRepresentativeIngredient() {
         return Optional.of(new JeiFluidIngredient(FluidVariant.of(Fluids.WATER), 81000L));
      }

      @Override
      public Class<? extends Fluid> getIngredientBaseClass() {
         return Fluid.class;
      }

      public Fluid getBase(IJeiFluidIngredient ingredient) {
         return ingredient.getFluidVariant().getFluid();
      }

      public IJeiFluidIngredient getDefaultIngredient(Fluid base) {
         return new JeiFluidIngredient(FluidVariant.of(base), 81000L);
      }
   };

   private FabricTypes() {
   }
}
