package cc.cassian.mru.mixin;

import cc.cassian.mru.util.Identifiable;
import java.util.Optional;
import net.minecraft.core.Holder.Direct;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Direct.class)
public abstract class HolderDirectMixin implements Identifiable {
   @Shadow
   public abstract Optional<ResourceKey<?>> unwrapKey();

   @Override
   public Identifier mru$identifier() {
      return this.unwrapKey().orElseThrow().identifier();
   }
}
