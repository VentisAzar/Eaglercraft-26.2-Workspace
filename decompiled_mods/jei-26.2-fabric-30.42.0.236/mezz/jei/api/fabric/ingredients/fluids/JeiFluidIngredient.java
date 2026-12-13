package mezz.jei.api.fabric.ingredients.fluids;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

public record JeiFluidIngredient(FluidVariant fluid, long amount) implements IJeiFluidIngredient {
   @Override
   public FluidVariant getFluidVariant() {
      return this.fluid;
   }

   @Override
   public long getAmount() {
      return this.amount;
   }
}
