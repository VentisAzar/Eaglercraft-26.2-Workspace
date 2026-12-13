package terrablender.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PrimaryLevelData.class)
public class MixinPrimaryLevelData {
   @Inject(method = "worldGenSettingsLifecycle", at = @At("HEAD"), cancellable = true, remap = false)
   private void forceStable(CallbackInfoReturnable<Lifecycle> cir) {
      cir.setReturnValue(Lifecycle.stable());
   }
}
