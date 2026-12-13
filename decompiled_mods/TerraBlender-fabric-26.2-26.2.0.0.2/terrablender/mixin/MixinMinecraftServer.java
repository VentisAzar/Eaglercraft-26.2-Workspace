package terrablender.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import terrablender.api.Regions;
import terrablender.util.LevelUtils;

@Mixin(value = MinecraftServer.class, priority = 995)
public class MixinMinecraftServer {
   @Inject(method = "<init>", at = @At("RETURN"), require = 1)
   private void onInit(CallbackInfo ci) {
      MinecraftServer server = (MinecraftServer)this;
      LevelUtils.initializeOnServerStart(server);
      Regions.loadDataDrivenRegions(server.registryAccess());
   }
}
