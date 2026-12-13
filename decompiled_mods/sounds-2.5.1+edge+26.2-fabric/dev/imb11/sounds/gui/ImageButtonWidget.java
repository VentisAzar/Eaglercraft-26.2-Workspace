package dev.imb11.sounds.gui;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public class ImageButtonWidget extends AbstractWidget {
   float durationHovered = 0.0F;
   private final Identifier imageLocation;
   private final Consumer<ImageButtonWidget> onPress;
   private static final int ICON_SIZE = 32;
   private static final int ICON_TEXT_SPACING = 5;

   public ImageButtonWidget(int x, int y, int width, int height, Component message, Identifier imageLocation, Consumer<ImageButtonWidget> clickEvent) {
      super(x, y, width, height, message);
      this.imageLocation = imageLocation;
      this.onPress = clickEvent;
   }

   public void onClick(MouseButtonEvent event, boolean bl) {
      if (this.onPress != null) {
         this.onPress.accept(this);
      }
   }

   protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      this.isHovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
      if (!this.isHovered && !this.isFocused()) {
         this.durationHovered = Math.max(this.durationHovered - delta / 4.0F, 0.0F);
      } else {
         this.durationHovered = Math.min(this.durationHovered + delta / 2.0F, 1.0F);
      }

      float alphaScale = Mth.clampedLerp(0.3F, 0.75F, this.durationHovered);
      int a = (int)(255.0F * alphaScale);
      int greyColor = a << 24;
      context.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, greyColor);
      Minecraft client = Minecraft.getInstance();
      int fontHeight = 9;
      int textWidth = client.font.width(this.getMessage());
      int totalHorizontalWidth = 37 + textWidth;
      boolean preferHorizontal = totalHorizontalWidth <= this.width && this.width >= 2.0F * this.height;
      boolean verticalLayout = !preferHorizontal;
      if (verticalLayout) {
         int totalHeight = 37 + fontHeight;
         int iconY = this.getY() + (this.height - totalHeight) / 2;
         List<FormattedCharSequence> wrappedText = client.font.split(this.getMessage(), this.width - 20);
         int wrappedTextHeight = wrappedText.size() * fontHeight;
         int textY = iconY + 32 + 5;
         if (wrappedText.size() > 1) {
            int textStartY = textY + (fontHeight - wrappedTextHeight) / 2;
            int combinedTotalHeight = 37 + wrappedTextHeight;
            int overallStartY = this.getY() + (this.height - combinedTotalHeight) / 2;
            iconY = overallStartY;
            int iconX = this.getX() + (this.width - 32) / 2;
            textY = overallStartY + 32 + 5;
            int wrappedTextHeightx = textY;
            this.extractIcon(context, iconX, iconY);

            for (FormattedCharSequence line : wrappedText) {
               context.centeredText(client.font, line, this.getX() + this.width / 2, wrappedTextHeightx, -1);
               wrappedTextHeightx += fontHeight;
            }
         } else {
            int combinedTotalHeight = 37 + fontHeight;
            int overallStartY = this.getY() + (this.height - combinedTotalHeight) / 2;
            iconY = overallStartY;
            int iconX = this.getX() + (this.width - 32) / 2;
            textY = overallStartY + 32 + 5;
            this.extractIcon(context, iconX, iconY);
            context.centeredText(client.font, this.getMessage(), this.getX() + this.width / 2, textY, -1);
         }
      } else {
         int totalWidth = 37 + textWidth;
         int startX = this.getX() + (this.width - totalWidth) / 2;
         int iconX = startX;
         int iconY = this.getY() + (this.height - 32) / 2;
         this.extractIcon(context, iconX, iconY);
         int textX = iconX + 32 + 5;
         int textY = this.getY() + (this.height - fontHeight) / 2;
         List<FormattedCharSequence> wrappedText = client.font.split(this.getMessage(), this.width - 32 - 5 - 10);
         if (wrappedText.size() > 1) {
            int wrappedTextHeight = wrappedText.size() * fontHeight;
            int textStartY = this.getY() + (this.height - wrappedTextHeight) / 2;
            int currentTextY = textStartY;

            for (FormattedCharSequence line : wrappedText) {
               context.text(client.font, line, textX, currentTextY, -1);
               currentTextY += fontHeight;
            }
         } else {
            context.text(client.font, this.getMessage(), textX, textY, -1);
         }
      }

      context.outline(this.getX(), this.getY(), this.width, this.height, 536870911);
   }

   private static void extractTexture(GuiGraphicsExtractor drawContext, Identifier texture, int x, int y, int textureWidth, int textureHeight) {
      drawContext.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, textureWidth, textureHeight, textureWidth, textureHeight);
   }

   private void extractIcon(GuiGraphicsExtractor context, int x, int y) {
      context.pose().pushMatrix();
      context.pose().scale(0.0625F, 0.0625F);
      context.blit(RenderPipelines.GUI_TEXTURED, this.imageLocation, (int)(x / 0.0625F), (int)(y / 0.0625F), 0.0F, 0.0F, 512, 512, 512, 512);
      context.pose().popMatrix();
   }

   protected void updateWidgetNarration(NarrationElementOutput builder) {
      builder.add(NarratedElementType.HINT, this.getMessage());
   }
}
