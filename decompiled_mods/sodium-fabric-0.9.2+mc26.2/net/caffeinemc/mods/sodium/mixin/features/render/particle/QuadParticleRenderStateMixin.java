package net.caffeinemc.mods.sodium.mixin.features.render.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.format.common.ParticleVertex;
import net.caffeinemc.mods.sodium.client.render.vertex.VertexConsumerUtils;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuadParticleRenderState.class)
public abstract class QuadParticleRenderStateMixin {
   @Unique
   private static final Quaternionf TEMP_QUAT = new Quaternionf();
   @Unique
   private static final Vector3f TEMP_VECTOR = new Vector3f();

   @Inject(method = "renderRotatedQuad", at = @At("HEAD"), cancellable = true)
   protected void render(
      VertexConsumer builder,
      float x,
      float y,
      float z,
      float xRot,
      float yRot,
      float zRot,
      float wRot,
      float scale,
      float u0,
      float u1,
      float v0,
      float v1,
      int color,
      int lightCoords,
      CallbackInfo ci
   ) {
      VertexBufferWriter writer = VertexConsumerUtils.convertOrLog(builder);
      if (writer != null) {
         ci.cancel();
         TEMP_QUAT.set(xRot, yRot, zRot, wRot);
         color = ColorARGB.toABGR(color);
         this.sodium$emitVertices(writer, x, y, z, scale, u0, u1, v0, v1, color, lightCoords, TEMP_QUAT);
      }
   }

   @Unique
   private void sodium$emitVertices(
      VertexBufferWriter writer, float x, float y, float z, float size, float u0, float u1, float v0, float v1, int color, int light, Quaternionf quaternion
   ) {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         long buffer = stack.nmalloc(112);
         long ptr = buffer;
         TEMP_VECTOR.set(1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
         ParticleVertex.put(ptr, TEMP_VECTOR.x, TEMP_VECTOR.y, TEMP_VECTOR.z, u1, v1, color, light);
         ptr += 28L;
         TEMP_VECTOR.set(1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
         ParticleVertex.put(ptr, TEMP_VECTOR.x, TEMP_VECTOR.y, TEMP_VECTOR.z, u1, v0, color, light);
         ptr += 28L;
         TEMP_VECTOR.set(-1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
         ParticleVertex.put(ptr, TEMP_VECTOR.x, TEMP_VECTOR.y, TEMP_VECTOR.z, u0, v0, color, light);
         ptr += 28L;
         TEMP_VECTOR.set(-1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size).add(x, y, z);
         ParticleVertex.put(ptr, TEMP_VECTOR.x, TEMP_VECTOR.y, TEMP_VECTOR.z, u0, v1, color, light);
         ptr += 28L;
         writer.push(stack, buffer, 4, ParticleVertex.FORMAT);
      } catch (Throwable var19) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var18) {
               var19.addSuppressed(var18);
            }
         }

         throw var19;
      }

      if (stack != null) {
         stack.close();
      }
   }
}
