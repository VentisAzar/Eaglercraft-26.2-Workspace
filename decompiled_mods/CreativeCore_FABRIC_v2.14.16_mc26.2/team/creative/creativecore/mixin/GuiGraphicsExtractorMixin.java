package team.creative.creativecore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import team.creative.creativecore.client.render.ScissorStackExtender;
import team.creative.creativecore.client.render.gui.CreativeGuiGraphics;

@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsExtractorMixin implements CreativeGuiGraphics {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   @Final
   private Matrix3x2fStack pose;
   @Shadow
   @Final
   private GuiRenderState guiRenderState;

   @Unique
   @Override
   public GuiGraphicsExtractor as() {
      return (GuiGraphicsExtractor)this;
   }

   @Override
   public Font font() {
      return this.minecraft.font;
   }

   @Override
   public Minecraft minecraft() {
      return this.minecraft;
   }

   @WrapOperation(
      method = "<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/renderer/state/gui/GuiRenderState;II)V",
      require = 1,
      at = @At(value = "NEW", target = "(I)Lorg/joml/Matrix3x2fStack;")
   )
   private static Matrix3x2fStack modifyStackSize(int stacksize, Operation<Matrix3x2fStack> op) {
      return new Matrix3x2fStack(64);
   }

   @Override
   public void setOverrideScissor(@Nullable ScreenRectangle rect) {
      ((ScissorStackExtender)this.as().scissorStack).setOverrideScissor(rect);
   }

   @Override
   public void clearOverrideScissor() {
      ((ScissorStackExtender)this.as().scissorStack).clearOverrideScissor();
   }

   @Override
   public ScreenRectangle peekScissor() {
      return this.as().scissorStack.peek();
   }

   @Override
   public Matrix3x2fStack pose() {
      return this.pose;
   }

   @Override
   public GuiRenderState guiRenderState() {
      return this.guiRenderState;
   }

   @Override
   public void blit(RenderPipeline renderPipeline, Identifier identifier, int x0, int x1, int y0, int y1, float u, float u2, float v, float v2, int color) {
      this.innerBlit(renderPipeline, identifier, x0, x1, y0, y1, u, u2, v, v2, color);
   }

   @Shadow
   public void innerBlit(RenderPipeline renderPipeline, Identifier identifier, int x0, int x1, int y0, int y1, float u, float u2, float v, float v2, int color) {
      throw new UnsupportedOperationException();
   }
}
