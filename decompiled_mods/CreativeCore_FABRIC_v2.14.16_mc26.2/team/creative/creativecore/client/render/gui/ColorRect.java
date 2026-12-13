package team.creative.creativecore.client.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;

public record ColorRect(
   RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2f pose, int x0, int y0, int x1, int y1, int color, @Nullable ScreenRectangle scissorArea
) implements GuiElementRenderState {
   public void buildVertices(VertexConsumer consumer) {
      consumer.addVertexWith2DPose(this.pose, this.x1, this.y0).setColor(this.color);
      consumer.addVertexWith2DPose(this.pose, this.x0, this.y0).setColor(this.color);
      consumer.addVertexWith2DPose(this.pose, this.x0, this.y1).setColor(this.color);
      consumer.addVertexWith2DPose(this.pose, this.x1, this.y1).setColor(this.color);
   }

   public ScreenRectangle bounds() {
      return null;
   }
}
