package net.raphimc.immediatelyfast.injection.mixins.fix_slow_buffer_upload_on_apple_gpu;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.opengl.DirectStateAccess;
import java.nio.ByteBuffer;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public abstract class MixinGlCommandEncoder {
   @Redirect(
      method = "writeToBuffer",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/opengl/DirectStateAccess;bufferSubData(IJLjava/nio/ByteBuffer;I)V")
   )
   private void fixSlowBufferUploadOnAppleGpu(
      DirectStateAccess instance, int buffer, long offset, ByteBuffer data, int usage, @Local(name = "slice", argsOnly = true) GpuBufferSlice slice
   ) {
      if (ImmediatelyFast.runtimeConfig.fix_slow_buffer_upload_on_apple_gpu && offset == 0L && slice.length() == slice.buffer().size()) {
         instance.bufferData(buffer, data, usage);
      } else {
         instance.bufferSubData(buffer, offset, data, usage);
      }
   }
}
