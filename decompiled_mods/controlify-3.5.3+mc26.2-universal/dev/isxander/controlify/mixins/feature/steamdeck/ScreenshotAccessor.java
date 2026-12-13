package dev.isxander.controlify.mixins.feature.steamdeck;

import java.io.File;
import net.minecraft.client.Screenshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screenshot.class)
public interface ScreenshotAccessor {
   @Invoker("getFile")
   static File controlify$invokeGetFile(File file) {
      throw new AssertionError();
   }
}
