package net.raphimc.immediatelyfast.injection.mixins.enhanced_batching;

import com.mojang.blaze3d.systems.ScissorState;
import java.util.Objects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ScissorState.class)
public abstract class MixinScissorState {
   @Shadow
   private boolean enabled;
   @Shadow
   private int x;
   @Shadow
   private int y;
   @Shadow
   private int width;
   @Shadow
   private int height;

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         MixinScissorState that = (MixinScissorState)o;
         return this.enabled == that.enabled && this.x == that.x && this.y == that.y && this.width == that.width && this.height == that.height;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.enabled, this.x, this.y, this.width, this.height);
   }
}
