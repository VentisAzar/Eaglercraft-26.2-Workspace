package team.creative.creativecore.client.render.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;

@Environment(EnvType.CLIENT)
public interface CreativeGuiGraphics {
   static CreativeGuiGraphics as(GuiGraphicsExtractor graphics) {
      return (CreativeGuiGraphics)graphics;
   }

   default void drawStringCentered(String text, float width, float height, int color, boolean shadow) {
      Minecraft minecraft = this.minecraft();
      int textWidth = minecraft.font.width(text);
      if (textWidth > width) {
         int dotWith = minecraft.font.width("...");
         if (textWidth > dotWith) {
            StringBuilder builder = new StringBuilder();
            textWidth = 0;

            for (int i = 0; i < text.length(); i++) {
               int charWidth = minecraft.font.width(text.charAt(i) + "");
               if (!(charWidth + textWidth + dotWith < width)) {
                  break;
               }

               builder.append(text.charAt(i));
               textWidth += charWidth;
            }

            text = builder + "...";
         }
      }

      this.as().text(minecraft.font, text, (int)(width / 2.0F - minecraft.font.width(text) / 2), (int)(height / 2.0F - 9 / 2), -1, shadow);
   }

   default void drawString(FormattedCharSequence text, int x, int y, int color, int shadowColor, boolean shadow) {
      if (ARGB.alpha(color) != 0) {
         this.guiRenderState()
            .addText(new GuiTextRenderState(this.font(), text, new Matrix3x2f(this.pose()), x, y, color, shadowColor, shadow, true, this.peekScissor()));
      }
   }

   default void horizontalGradientRect(int x, int y, int x2, int y2, int colorFrom, int colorTo) {
      this.guiRenderState()
         .addGuiElement(
            new HorizontalGradientRect(RenderPipelines.GUI, TextureSetup.noTexture(), this.pose(), x, y, x2, y2, colorFrom, colorTo, this.peekScissor())
         );
   }

   default void horizontalGradientRect(float x, float y, float x2, float y2, int colorFrom, int colorTo) {
      this.guiRenderState()
         .addGuiElement(
            new HorizontalGradientRectF(RenderPipelines.GUI, TextureSetup.noTexture(), this.pose(), x, y, x2, y2, colorFrom, colorTo, this.peekScissor())
         );
   }

   default void verticalGradientRect(int x, int y, int x2, int y2, int colorFrom, int colorTo) {
      this.guiRenderState()
         .addGuiElement(
            new VerticalGradientRect(RenderPipelines.GUI, TextureSetup.noTexture(), this.pose(), x, y, x2, y2, colorFrom, colorTo, this.peekScissor())
         );
   }

   default void verticalGradientRect(float x, float y, float x2, float y2, int colorFrom, int colorTo) {
      this.guiRenderState()
         .addGuiElement(
            new VerticalGradientRectF(RenderPipelines.GUI, TextureSetup.noTexture(), this.pose(), x, y, x2, y2, colorFrom, colorTo, this.peekScissor())
         );
   }

   default void horizontalGradientMaskRect(int x, int y, int x2, int y2, int color, int mask) {
      this.horizontalGradientRect(x, y, x2, y2, color & ~mask | 0xFF000000, color | 0xFF000000 | mask);
   }

   default void horizontalGradientMaskRect(float x, float y, float x2, float y2, int color, int mask) {
      this.horizontalGradientRect(x, y, x2, y2, color & ~mask | 0xFF000000, color | 0xFF000000 | mask);
   }

   default void colorRect(int x, int y, int width, int height, int color) {
      this.guiRenderState()
         .addGuiElement(new ColorRect(RenderPipelines.GUI, TextureSetup.noTexture(), this.pose(), x, y, x + width, y + height, color, this.peekScissor()));
   }

   default void colorRect(float x, float y, float width, float height, int color) {
      this.guiRenderState()
         .addGuiElement(new ColorRectF(RenderPipelines.GUI, TextureSetup.noTexture(), this.pose(), x, y, x + width, y + height, color, this.peekScissor()));
   }

   default void textureRect(Identifier location, int x, int y, int width, int height, float u, float v) {
      int textureWidth = 256;
      int textureHeight = 256;
      this.blit(
         RenderPipelines.GUI_TEXTURED,
         location,
         x,
         x + width,
         y,
         y + height,
         u / textureWidth,
         (u + width) / textureWidth,
         v / textureHeight,
         (v + height) / textureHeight,
         -1
      );
   }

   default void textureRect(Identifier location, float x, float y, float width, float height, float u, float v) {
      int textureWidth = 256;
      int textureHeight = 256;
      this.blit(
         RenderPipelines.GUI_TEXTURED,
         location,
         (int)x,
         (int)(x + width),
         (int)y,
         (int)(y + height),
         u / textureWidth,
         (u + width) / textureWidth,
         v / textureHeight,
         (v + height) / textureHeight,
         -1
      );
   }

   default void textureRect(Identifier location, int x, int y, int width, int height, float u, float v, float u2, float v2) {
      int textureWidth = 256;
      int textureHeight = 256;
      this.blit(
         RenderPipelines.GUI_TEXTURED, location, x, x + width, y, y + height, u / textureWidth, u2 / textureWidth, v / textureHeight, v2 / textureHeight, -1
      );
   }

   default void textureRect(Identifier location, float x, float y, float width, float height, float u, float v, float u2, float v2) {
      int textureWidth = 256;
      int textureHeight = 256;
      this.blit(
         RenderPipelines.GUI_TEXTURED,
         location,
         (int)x,
         (int)(x + width),
         (int)y,
         (int)(y + height),
         u / textureWidth,
         u2 / textureWidth,
         v / textureHeight,
         v2 / textureHeight,
         -1
      );
   }

   default void textureRectColor(Identifier location, int x, int y, int width, int height, float u, float v, float u2, float v2, int color) {
      int textureWidth = 256;
      int textureHeight = 256;
      this.blit(
         RenderPipelines.GUI_TEXTURED, location, x, x + width, y, y + height, u / textureWidth, u2 / textureWidth, v / textureHeight, v2 / textureHeight, color
      );
   }

   default void textureRectStrechted(Identifier location, int x, int y, int width, int height) {
      this.blit(RenderPipelines.GUI_TEXTURED, location, x, x + width, y, y + height, 0.0F, 1.0F, 0.0F, 1.0F, -1);
   }

   default void textureRectColorStretched(Identifier location, int x, int y, int width, int height, int color) {
      this.blit(RenderPipelines.GUI_TEXTURED, location, x, x + width, y, y + height, 0.0F, 1.0F, 0.0F, 1.0F, color);
   }

   default void renderItemDecorations(ItemStack stack, int x, int y) {
      this.as().itemDecorations(this.font(), stack, x, y);
   }

   default void renderItemDecorations(ItemStack stack, int x, int y, @Nullable String text) {
      this.as().itemDecorations(this.font(), stack, x, y, text);
   }

   void blit(RenderPipeline var1, Identifier var2, int var3, int var4, int var5, int var6, float var7, float var8, float var9, float var10, int var11);

   GuiGraphicsExtractor as();

   Minecraft minecraft();

   Matrix3x2fStack pose();

   Font font();

   GuiRenderState guiRenderState();

   ScreenRectangle peekScissor();

   void setOverrideScissor(@Nullable ScreenRectangle var1);

   void clearOverrideScissor();
}
