package team.creative.creativecore.client.gui.control.simple;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix3x2fStack;
import team.creative.creativecore.common.gui.control.simple.GuiCheckBox;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.gui.style.GuiStyle;
import team.creative.creativecore.common.gui.style.display.DisplayColor;
import team.creative.creativecore.common.gui.style.display.StyleDisplay;

public class GuiClientCheckBox<T extends GuiCheckBox> extends GuiClientLabel<T> implements GuiCheckBox.GuiCheckBoxDist {
   public static final int CHECKBOX_WIDTH = 7;
   public static final StyleDisplay PARTIAL_STYLE = new DisplayColor();
   public boolean value;
   public boolean partial = false;
   public Consumer<Boolean> changed;

   public GuiClientCheckBox(T control) {
      super(control);
   }

   @Override
   public void setPartial(boolean partial, boolean notify) {
      this.partial = partial;
      if (notify) {
         if (this.changed != null) {
            this.changed.accept(this.value);
         }

         this.raiseEvent(new GuiControlChangedEvent(this.control));
      }
   }

   @Override
   public boolean getPartial() {
      return this.partial;
   }

   @Override
   protected int preferredWidth(int availableWidth) {
      return super.preferredWidth(availableWidth) + 7 + 3;
   }

   @Override
   protected int preferredHeight(int width, int availableHeight) {
      return Math.max(10, super.preferredHeight(width, availableHeight));
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return ControlFormatting.TRANSPARENT_NO_DISABLE;
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      int yoffset = 0;
      Matrix3x2fStack pose = graphics.pose();
      GuiStyle style = this.getStyle();
      if (!this.enabled && this.getControlFormatting().hasDisabledEffect()) {
         style.disabled.render(graphics, 0.0, yoffset, 7.0, 7.0);
      }

      style.get(ControlFormatting.ControlStyleBorder.SMALL).render(graphics, 0.0, yoffset, 7.0, 7.0);
      style.get(ControlFormatting.ControlStyleFace.NESTED_BACKGROUND, this.rect.inside(mouseX, mouseY)).render(graphics, 1.0, yoffset + 1, 5.0, 5.0);
      if (this.value) {
         int var10004 = yoffset - 1;
         int var10005 = this.enabled ? -1 : style.fontColorHighlight.toInt();
         graphics.text(Minecraft.getInstance().font, "x", 1, var10004, var10005, false);
      } else if (this.partial) {
         PARTIAL_STYLE.render(graphics, 2.0, yoffset + 2, 3.0, 3.0);
      }

      pose.pushMatrix();
      pose.translate(10.0F, 0.0F);
      this.text.render(graphics);
      pose.popMatrix();
   }

   @Override
   public void consumeChanged(Consumer<Boolean> changed) {
      this.changed = changed;
   }

   @Override
   public void set(boolean value, boolean notify) {
      if (this.value != value) {
         this.value = value;
         if (notify) {
            this.raiseEvent(new GuiControlChangedEvent(this.control));
         }

         if (this.changed != null) {
            this.changed.accept(value);
         }
      }
   }

   @Override
   public boolean get() {
      return this.value;
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      this.playSound(SoundEvents.UI_BUTTON_CLICK);
      this.set(!this.value, true);
      return true;
   }
}
