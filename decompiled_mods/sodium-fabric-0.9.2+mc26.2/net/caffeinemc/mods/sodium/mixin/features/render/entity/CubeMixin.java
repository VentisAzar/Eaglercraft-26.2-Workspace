package net.caffeinemc.mods.sodium.mixin.features.render.entity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.Set;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.client.render.immediate.model.EntityRenderer;
import net.caffeinemc.mods.sodium.client.render.immediate.model.ModelCuboid;
import net.caffeinemc.mods.sodium.client.render.vertex.VertexConsumerUtils;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Cube.class)
public class CubeMixin {
   @Mutable
   @Shadow
   @Final
   public float minX;
   @Unique
   private ModelCuboid sodium$cuboid;

   @Redirect(method = "<init>", at = @At(value = "FIELD", opcode = 181, target = "Lnet/minecraft/client/model/geom/ModelPart$Cube;minX:F", ordinal = 0))
   private void onInit(
      Cube instance,
      float value,
      int xTexOffs,
      int yTexOffs,
      float minX,
      float minY,
      float minZ,
      float width,
      float height,
      float depth,
      float growX,
      float growY,
      float growZ,
      boolean mirror,
      float xTexSize,
      float yTexSize,
      Set<Direction> visibleFaces
   ) {
      this.sodium$cuboid = new ModelCuboid(
         xTexOffs, yTexOffs, minX, minY, minZ, width, height, depth, growX, growY, growZ, mirror, xTexSize, yTexSize, visibleFaces
      );
      this.minX = value;
   }

   @Inject(method = "compile", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack$Pose;pose()Lorg/joml/Matrix4f;"), cancellable = true)
   private void onCompile(Pose pose, VertexConsumer builder, int lightCoords, int overlayCoords, int color, CallbackInfo ci) {
      VertexBufferWriter writer = VertexConsumerUtils.convertOrLog(builder);
      if (writer != null) {
         ci.cancel();
         color = ColorARGB.toABGR(color);
         EntityRenderer.renderCuboid(pose, writer, this.sodium$cuboid, lightCoords, overlayCoords, color);
      }
   }
}
