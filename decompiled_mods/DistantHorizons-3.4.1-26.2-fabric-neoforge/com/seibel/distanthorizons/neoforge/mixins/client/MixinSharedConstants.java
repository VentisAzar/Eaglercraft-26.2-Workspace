package com.seibel.distanthorizons.neoforge.mixins.client;

import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.coreapi.ModInfo;
import net.minecraft.SharedConstants;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SharedConstants.class)
public abstract class MixinSharedConstants {
   @Mutable
   @Shadow
   @Final
   public static boolean IS_RUNNING_IN_IDE;
   @Unique
   private static final DhLogger DH_LOGGER = new DhLoggerBuilder().name("SharedConstants").build();

   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void setIsRunningInIde(CallbackInfo ci) {
      boolean brokenIrisVersionPresent = false;

      try {
         ModInfo.class.getClassLoader().loadClass("net.irisshaders.iris.api.v0.IrisApi");
         brokenIrisVersionPresent = true;
      } catch (ClassNotFoundException var5) {
      }

      boolean wilderWildPresent = false;

      try {
         ModInfo.class.getClassLoader().loadClass("net.frozenblock.wilderwild.WilderWild");
         wilderWildPresent = true;
      } catch (ClassNotFoundException var4) {
      }

      IS_RUNNING_IN_IDE = ModInfo.IS_DEV_BUILD && !brokenIrisVersionPresent && !wilderWildPresent;
      DH_LOGGER.info("DH is setting Minecraft's SharedConstants.IS_RUNNING_IN_IDE to [" + IS_RUNNING_IN_IDE + "]");
   }
}
