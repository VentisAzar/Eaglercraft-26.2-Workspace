package cc.cassian.mru.mixin;

import cc.cassian.mru.util.Identifiable;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Fluid.class)
public class FluidMixin implements Identifiable {
   @Shadow
   @Final
   private Reference<Fluid> builtInRegistryHolder;

   @Override
   public Identifier mru$identifier() {
      return this.builtInRegistryHolder.key().identifier();
   }
}
