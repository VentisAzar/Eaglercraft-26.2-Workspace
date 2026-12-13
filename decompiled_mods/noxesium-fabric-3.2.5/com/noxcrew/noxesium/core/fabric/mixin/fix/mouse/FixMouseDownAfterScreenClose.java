package com.noxcrew.noxesium.core.fabric.mixin.fix.mouse;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public abstract class FixMouseDownAfterScreenClose {
   @Shadow
   @Final
   private static Map<String, KeyMapping> ALL;

   @Inject(method = "restoreToggleStatesOnScreenClosed", at = @At("HEAD"))
   private static void onScreenClosed(CallbackInfo ci) {
      Window window = Minecraft.getInstance().getWindow();

      for (KeyMapping keymapping : ALL.values()) {
         Key key = ((KeyMappingExt)keymapping).getKey();
         if (key.getType() == Type.MOUSE) {
            keymapping.setDown(GLFW.glfwGetMouseButton(window.handle(), key.getValue()) == 1);
         }
      }
   }
}
