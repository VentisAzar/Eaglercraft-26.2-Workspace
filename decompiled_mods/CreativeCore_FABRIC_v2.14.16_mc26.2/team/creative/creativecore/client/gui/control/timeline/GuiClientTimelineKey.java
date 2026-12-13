package team.creative.creativecore.client.gui.control.timeline;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix3x2fStack;
import team.creative.creativecore.client.gui.GuiClientControl;
import team.creative.creativecore.common.gui.control.timeline.GuiTimelineKey;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.gui.style.GuiStyle;
import team.creative.creativecore.common.gui.style.display.StyleDisplay;
import team.creative.creativecore.common.util.math.geo.Rect;

public class GuiClientTimelineKey<T extends GuiTimelineKey<K>, K> extends GuiClientControl<T> implements GuiTimelineKey.GuiTimelineKeyDist {
   public static final double DRAG_TIME = 2.0;
   private boolean selected;
   private boolean clicked;

   public GuiClientTimelineKey(T control) {
      super(control);
   }

   @Override
   public Rect createChildRect(Rect contentRect, double scale, double xOffset, double yOffset) {
      Rect temp = this.rect.rectCopy();
      temp.grow(Math.max(temp.getWidth() / 4.0, temp.getHeight() / 4.0));
      return contentRect.child(temp, scale, xOffset, yOffset);
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      if (!this.control.modifiable) {
         return false;
      }

      if (info.button() == 0) {
         this.control.channel.select(this.control);
         this.playSound(SoundEvents.UI_BUTTON_CLICK);
         this.clicked = true;
      } else if (info.button() == 1) {
         if (this.selected) {
            this.control.channel.timeline.deselect();
         }

         this.control.channel.removeKey(this.control);
         this.playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 0.1F, 0.6F);
      }

      return true;
   }

   @Override
   public void mouseDragged(double x, double y, MouseButtonInfo info, double dragX, double dragY, double time) {
      if (this.control.modifiable) {
         if (this.clicked && time > 2.0) {
            this.control.channel.dragKey(this.control);
            this.clicked = false;
         }

         super.mouseDragged(x, y, info, dragX, dragY, time);
      }
   }

   @Override
   public void mouseReleased(double x, double y, MouseButtonInfo info) {
      this.clicked = false;
   }

   @Override
   public void flowX(int width, int preferred) {
   }

   @Override
   public void flowY(int width, int height, int preferred) {
   }

   @Override
   protected int preferredWidth(int availableWidth) {
      return 6;
   }

   @Override
   protected int preferredHeight(int width, int availableHeight) {
      return 6;
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return ControlFormatting.TRANSPARENT_NO_DISABLE;
   }

   @Override
   public void render(GuiGraphicsExtractor graphics, Rect controlRect, Rect realRect, double scale, int mouseX, int mouseY) {
      RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTexture(), 1.0);
      Matrix3x2fStack pose = graphics.pose();
      GuiStyle style = this.getStyle();
      pose.pushMatrix();
      int width = this.rect.getWidth();
      int height = this.rect.getHeight();
      pose.translate(width * 0.5F, height * 0.5F);
      pose.rotate(45.0F);
      pose.translate(width * -0.5F, height * -0.5F);
      int borderWidth = style.getBorder(ControlFormatting.ControlStyleBorder.SMALL);
      style.border.render(graphics, width, height);
      StyleDisplay foreground = style.clickable;
      if (!this.enabled || !this.control.modifiable) {
         foreground = style.disabledBackground;
      } else if (this.selected) {
         foreground = style.headerBackground;
      } else if (controlRect.inside(mouseX, mouseY)) {
         foreground = style.clickableHighlight;
      }

      foreground.render(graphics, borderWidth, borderWidth, width - borderWidth * 2, height - borderWidth * 2);
      pose.popMatrix();
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
   }

   @Override
   public void setSelected(boolean selected) {
      this.selected = selected;
   }
}
