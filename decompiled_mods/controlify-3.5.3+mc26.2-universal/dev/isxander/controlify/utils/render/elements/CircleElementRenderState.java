package dev.isxander.controlify.utils.render.elements;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.isxander.controlify.utils.render.BaseRenderState;
import dev.isxander.controlify.utils.render.CGuiElementRenderState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public record CircleElementRenderState(BaseRenderState baseState, float originX, float originY, float radius, float thickness, int color, int segments)
   implements CGuiElementRenderState {
   public void buildVertices(@NonNull VertexConsumer vertexConsumer) {
      float innerRadius = this.radius - this.thickness;

      for (int i = 0; i < this.segments; i++) {
         int j = (i + 1) % this.segments;
         float angle = (float)i / this.segments * (float) (Math.PI * 2);
         float nextAngle = (float)j / this.segments * (float) (Math.PI * 2);
         float xi1 = this.originX + Mth.sin(angle) * innerRadius;
         float yi1 = this.originY + Mth.cos(angle) * innerRadius;
         float xi2 = this.originX + Mth.sin(nextAngle) * innerRadius;
         float yi2 = this.originY + Mth.cos(nextAngle) * innerRadius;
         float xo1 = this.originX + Mth.sin(angle) * this.radius;
         float yo1 = this.originY + Mth.cos(angle) * this.radius;
         float xo2 = this.originX + Mth.sin(nextAngle) * this.radius;
         float yo2 = this.originY + Mth.cos(nextAngle) * this.radius;
         vertexConsumer.addVertexWith2DPose(this.baseState().pose(), xi1, yi1).setColor(this.color);
         vertexConsumer.addVertexWith2DPose(this.baseState().pose(), xo1, yo1).setColor(this.color);
         vertexConsumer.addVertexWith2DPose(this.baseState().pose(), xo2, yo2).setColor(this.color);
         vertexConsumer.addVertexWith2DPose(this.baseState().pose(), xi2, yi2).setColor(this.color);
      }
   }

   public static CircleElementRenderState outline(GuiGraphicsExtractor graphics, float originX, float originY, float radius, float thickness, int color) {
      int minX = Mth.floor(originX - radius);
      int minY = Mth.floor(originY - radius);
      int maxX = Mth.ceil(originX + radius);
      int maxY = Mth.ceil(originY + radius);
      return new CircleElementRenderState(
         BaseRenderState.create(graphics, null, minX, minY, maxX, maxY), originX, originY, radius, thickness, color, segmentsForRadius(radius)
      );
   }

   public static CircleElementRenderState filled(GuiGraphicsExtractor graphics, float originX, float originY, float radius, int color) {
      return outline(graphics, originX, originY, radius, radius, color);
   }

   private static int segmentsForRadius(float radius) {
      return Math.max(10, Mth.ceil((Math.PI * 2) * radius / 4.0));
   }
}
