package dev.isxander.controlify.utils.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.isxander.controlify.platform.client.PlatformClientUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface CGuiElementRenderState extends GuiElementRenderState {
   BaseRenderState baseState();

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

   default void submit(GuiGraphicsExtractor graphics) {
      PlatformClientUtil.submitGuiElement(graphics, this);
   }
}
