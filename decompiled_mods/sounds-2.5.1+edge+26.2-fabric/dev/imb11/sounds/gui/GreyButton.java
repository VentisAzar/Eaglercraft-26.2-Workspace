package dev.imb11.sounds.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.CreateNarration;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class GreyButton extends Button {
   private final Minecraft minecraft;
   private float durationHovered = 0.0F;

   public GreyButton(int x, int y, int width, int height, Component message, OnPress onPress, CreateNarration createNarration) {
      super(x, y, width, height, message, onPress, createNarration);
      this.minecraft = Minecraft.getInstance();
   }

   protected void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
      this.isHovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
      if (!this.isHovered && !this.isFocused()) {
         this.durationHovered = Math.max(this.durationHovered - delta / 4.0F, 0.0F);
      } else {
         this.durationHovered = Math.min(this.durationHovered + delta / 2.0F, 1.0F);
      }

      float alphaScale = Mth.clampedLerp(0.3F, 0.75F, this.durationHovered);
      int a = (int)(255.0F * alphaScale);
      int greyColor = a << 24;
      guiGraphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, greyColor);
      int i = this.active ? 16777215 : 10526880;
      this.extractScrollingStringOverContents(guiGraphics.textRenderer(), this.getMessage(), i | Mth.ceil(this.alpha * 255.0F) << 24);
      guiGraphics.outline(this.getX(), this.getY(), this.width, this.height, 536870911);
   }
}
