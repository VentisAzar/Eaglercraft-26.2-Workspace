package malte0811.ferritecore.mixin.threaddetec;

import malte0811.ferritecore.ducks.SmallThreadDetectable;
import malte0811.ferritecore.util.SmallThreadingDetector;
import net.minecraft.util.ThreadingDetector;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PalettedContainer.class)
public class PalettedContainerMixin implements SmallThreadDetectable {
   @Shadow
   @Final
   @Mutable
   private ThreadingDetector threadingDetector;
   @Unique
   private byte ferritecore$threadingState = 0;

   @Inject(
      method = {
            "<init>(Ljava/lang/Object;Lnet/minecraft/world/level/chunk/Strategy;)V",
            "<init>(Lnet/minecraft/world/level/chunk/PalettedContainer;)V",
            "<init>(Lnet/minecraft/world/level/chunk/Strategy;Lnet/minecraft/world/level/chunk/Configuration;Lnet/minecraft/util/BitStorage;Lnet/minecraft/world/level/chunk/Palette;)V"
      },
      at = @At("TAIL")
   )
   public void redirectBuildThreadingDetector(CallbackInfo ci) {
      this.threadingDetector = null;
   }

   @Overwrite
   public void acquire() {
      SmallThreadingDetector.acquire(this, "PalettedContainer");
   }

   @Overwrite
   public void release() {
      SmallThreadingDetector.release(this);
   }

   @Override
   public byte ferritecore$getState() {
      return this.ferritecore$threadingState;
   }

   @Override
   public void ferritecore$setState(byte newState) {
      this.ferritecore$threadingState = newState;
   }
}
