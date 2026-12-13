package biomesoplenty.init;

import biomesoplenty.api.block.BOPFluids;
import biomesoplenty.block.BloodFluid;
import biomesoplenty.block.LiquidNullFluid;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;

public class ModFluids {
   public static void registerFluids(BiConsumer<Identifier, Fluid> func) {
      BOPFluids.FLOWING_BLOOD = (FlowingFluid)register(func, new BloodFluid.Flowing(), "flowing_blood");
      BOPFluids.BLOOD = register(func, new BloodFluid.Source(), "blood");
      BOPFluids.FLOWING_LIQUID_NULL = (FlowingFluid)register(func, new LiquidNullFluid.Flowing(), "flowing_liquid_null");
      BOPFluids.LIQUID_NULL = register(func, new LiquidNullFluid.Source(), "liquid_null");
   }

   private static Fluid register(BiConsumer<Identifier, Fluid> func, Fluid fluid, String name) {
      func.accept(Identifier.fromNamespaceAndPath("biomesoplenty", name), fluid);
      return fluid;
   }
}
