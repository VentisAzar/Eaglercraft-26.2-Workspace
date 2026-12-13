package dev.isxander.yacl3.gui.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface YACLGuiElementRenderState extends GuiElementRenderState {
   BaseRenderState baseState();

   default void buildVertices(VertexConsumer vertexConsumer) {
      this.buildVertices(vertexConsumer, 0.0F);
   }

   void buildVertices(VertexConsumer var1, float var2);

   @NotNull
   default RenderPipeline pipeline() {
      return this.baseState().pipeline();
   }

   @NotNull
   default TextureSetup textureSetup() {
      return this.baseState().textureSetup();
   }

   @Nullable
   default ScreenRectangle scissorArea() {
      return this.baseState().scissorArea();
   }

   @Nullable
   default ScreenRectangle bounds() {
      return this.baseState().bounds();
   }

   default VertexConsumer add2DVertex(VertexConsumer vertexConsumer, float x, float y, float z) {
      return vertexConsumer.addVertexWith2DPose(this.baseState().pose(), x, y);
   }

   default void submit(GuiGraphicsExtractor graphics) {
      GuiRenderStateSink.submit(graphics, this);
   }
}
