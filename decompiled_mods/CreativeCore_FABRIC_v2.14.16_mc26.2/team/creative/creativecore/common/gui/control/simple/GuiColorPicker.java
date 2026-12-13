package team.creative.creativecore.common.gui.control.simple;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.VAlign;
import team.creative.creativecore.common.gui.control.parent.GuiColumn;
import team.creative.creativecore.common.gui.control.parent.GuiRow;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.util.mc.ColorUtils;
import team.creative.creativecore.common.util.type.Color;

public class GuiColorPicker extends GuiParent {
   protected GuiColoredSteppedSlider r;
   protected GuiColoredSteppedSlider g;
   protected GuiColoredSteppedSlider b;
   protected GuiColoredSteppedSlider a;
   protected GuiColorPicker.GuiHexButton hex;
   public Color color;

   public GuiColorPicker(IGuiParent parent, String name, Color color, boolean hasAlpha, int alphaMin) {
      super(parent, name);
      this.color = new Color(color);
      GuiRow row = new GuiRow(this);
      this.add(row);
      GuiColumn sliders = new GuiColumn(this, GuiFlow.STACK_Y);
      sliders.setSpacing(-1);
      row.addColumn(sliders);
      GuiParent red = new GuiParent(this, GuiFlow.STACK_X).setVAlign(VAlign.CENTER);
      sliders.add(red);
      red.add(new GuiButtonHold(red, "r-", x -> this.r.stepDown()).setTitle(Component.literal("<")).setFormatting(ControlFormatting.TRANSPARENT));
      red.add(this.r = (GuiColoredSteppedSlider)new GuiColoredSteppedSlider(red, "r", this, ColorUtils.ColorPart.RED).setExpandableX());
      red.add(new GuiButtonHold(red, "r+", x -> this.r.stepUp()).setTitle(Component.literal(">")).setFormatting(ControlFormatting.TRANSPARENT));
      GuiParent green = new GuiParent(this, GuiFlow.STACK_X).setVAlign(VAlign.CENTER);
      sliders.add(green);
      green.add(new GuiButtonHold(green, "g-", x -> this.g.stepDown()).setTitle(Component.literal("<")).setFormatting(ControlFormatting.TRANSPARENT));
      green.add(this.g = (GuiColoredSteppedSlider)new GuiColoredSteppedSlider(green, "g", this, ColorUtils.ColorPart.GREEN).setExpandableX());
      green.add(new GuiButtonHold(green, "g+", x -> this.g.stepUp()).setTitle(Component.literal(">")).setFormatting(ControlFormatting.TRANSPARENT));
      GuiParent blue = new GuiParent(this, GuiFlow.STACK_X).setVAlign(VAlign.CENTER);
      sliders.add(blue);
      blue.add(new GuiButtonHold(blue, "b-", x -> this.b.stepDown()).setTitle(Component.literal("<")).setFormatting(ControlFormatting.TRANSPARENT));
      blue.add(this.b = (GuiColoredSteppedSlider)new GuiColoredSteppedSlider(blue, "b", this, ColorUtils.ColorPart.BLUE).setExpandableX());
      blue.add(new GuiButtonHold(blue, "b+", x -> this.b.stepUp()).setTitle(Component.literal(">")).setFormatting(ControlFormatting.TRANSPARENT));
      if (hasAlpha) {
         GuiParent alpha = new GuiParent(this, GuiFlow.STACK_X).setVAlign(VAlign.CENTER);
         sliders.add(alpha);
         alpha.add(new GuiButtonHold(alpha, "a-", x -> this.a.stepDown()).setTitle(Component.literal("<")).setFormatting(ControlFormatting.TRANSPARENT));
         alpha.add(this.a = (GuiColoredSteppedSlider)new GuiColoredSteppedSlider(alpha, "a", this, ColorUtils.ColorPart.ALPHA).setExpandableX());
         alpha.add(new GuiButtonHold(alpha, "a+", x -> this.a.stepUp()).setTitle(Component.literal(">")).setFormatting(ControlFormatting.TRANSPARENT));
      } else {
         this.color.setAlpha(255);
      }

      GuiColumn plate = new GuiColumn(this, 30, GuiFlow.STACK_Y);
      plate.setAlign(Align.CENTER).setVAlign(VAlign.CENTER);
      row.addColumn(plate);
      plate.add(new GuiColorPlate(plate, "plate", this.color).setDim(20, 20));
      plate.add(this.hex = new GuiColorPicker.GuiHexButton(plate, this, name, hex -> {
         if (hex != this.color.toInt()) {
            this.r.setValueSilent(ColorUtils.red(hex));
            this.g.setValueSilent(ColorUtils.green(hex));
            this.b.setValueSilent(ColorUtils.blue(hex));
            this.onColorChanged(false);
         }
      }));
   }

   public void setColor(Color color) {
      this.r.setValueSilent(color.getRed());
      this.g.setValueSilent(color.getGreen());
      this.b.setValueSilent(color.getBlue());
      if (this.a != null) {
         this.a.setValueSilent(color.getAlpha());
      }

      this.onColorChanged(true);
   }

   public void onColorChanged(boolean notifyHex) {
      if (notifyHex) {
         this.hex.colorChanged();
      }

      this.raiseEvent(new GuiControlChangedEvent<>(this));
   }

   public static class GuiHexButton extends GuiButton {
      public GuiHexButton(IGuiParent parent, GuiColorPicker picker, String name, Consumer<Integer> consumer) {
         super(parent, name, null);
         if (this.dist() != null) {
            this.dist().setConsumer(picker, consumer);
         }

         this.setTitle(Component.literal("#"));
      }

      public GuiColorPicker.GuiHexButtonDist dist() {
         return (GuiColorPicker.GuiHexButtonDist)super.dist();
      }

      public void colorChanged() {
         if (this.dist() != null) {
            this.dist().colorChanged();
         }
      }
   }

   public interface GuiHexButtonDist extends GuiButton.GuiButtonDist {
      void setConsumer(GuiColorPicker var1, Consumer<Integer> var2);

      void colorChanged();
   }
}
