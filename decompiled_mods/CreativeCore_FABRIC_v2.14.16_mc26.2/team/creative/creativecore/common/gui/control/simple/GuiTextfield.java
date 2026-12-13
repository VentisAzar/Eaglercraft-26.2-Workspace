package team.creative.creativecore.common.gui.control.simple;

import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.IGuiParent;

public class GuiTextfield extends GuiControl {
   public GuiTextfield(IGuiParent parent, String name) {
      super(parent, name);
      this.setTextSilent("");
   }

   public GuiTextfield(IGuiParent parent, String name, String text) {
      super(parent, name);
      this.setTextSilent(text);
   }

   public GuiTextfield(IGuiParent parent, String name, String text, int maxStringLength) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().setMaxStringLength(maxStringLength);
      }

      this.setTextSilent(text);
   }

   public GuiTextfield.GuiTextfieldDist dist() {
      return (GuiTextfield.GuiTextfieldDist)super.dist();
   }

   public GuiTextfield setDim(int width, int height) {
      return (GuiTextfield)super.setDim(width, height);
   }

   public GuiTextfield setDim(int width) {
      return (GuiTextfield)super.setDim(width, 10);
   }

   public GuiTextfield setFloatOnly() {
      if (this.dist() != null) {
         this.dist().setFloatOnly();
      }

      return this;
   }

   public GuiTextfield setNumbersIncludingNegativeOnly() {
      if (this.dist() != null) {
         this.dist().setNumbersIncludingNegativeOnly();
      }

      return this;
   }

   public GuiTextfield setNumbersOnly() {
      if (this.dist() != null) {
         this.dist().setNumbersOnly();
      }

      return this;
   }

   public GuiTextfield setHexOnly() {
      if (this.dist() != null) {
         this.dist().setHexOnly();
      }

      return this;
   }

   public float parseFloat() {
      try {
         return this.dist() != null ? Float.parseFloat(this.dist().getText()) : 0.0F;
      } catch (NumberFormatException e) {
         return 0.0F;
      }
   }

   public double parseDouble() {
      try {
         return this.dist() != null ? Double.parseDouble(this.dist().getText()) : 0.0;
      } catch (NumberFormatException e) {
         return 0.0;
      }
   }

   public int parseInteger() {
      try {
         return this.dist() != null ? Integer.parseInt(this.dist().getText()) : 0;
      } catch (NumberFormatException e) {
         return 0;
      }
   }

   public long parseLong() {
      try {
         return Long.parseLong(this.dist().getText());
      } catch (NumberFormatException e) {
         return 0L;
      }
   }

   @Override
   public void init() {
   }

   @Override
   public void closed() {
   }

   @Override
   public void tick() {
      if (this.dist() != null) {
         this.dist().tick();
      }
   }

   protected void setTextSilent(String textIn) {
      if (this.dist() != null) {
         this.dist().setText(textIn, false, false);
      }
   }

   public GuiTextfield setText(String textIn) {
      if (this.dist() != null) {
         this.dist().setText(textIn, true, false);
      }

      return this;
   }

   public GuiTextfield setText(String textIn, boolean keepCursor) {
      if (this.dist() != null) {
         this.dist().setText(textIn, true, keepCursor);
      }

      return this;
   }

   public String getText() {
      return this.dist() != null ? this.dist().getText() : "";
   }

   public void setValidator(Predicate<String> validatorIn) {
      if (this.dist() != null) {
         this.dist().setValidator(validatorIn);
      }
   }

   public GuiTextfield setMaxStringLength(int length) {
      if (this.dist() != null) {
         this.dist().setMaxStringLength(length);
      }

      return this;
   }

   public GuiTextfield setSuggestion(@Nullable String suggestion) {
      if (this.dist() != null) {
         this.dist().setSuggestion(suggestion);
      }

      return this;
   }

   public void setCursorPositionZero() {
      if (this.dist() != null) {
         this.dist().setCursorPositionZero();
      }
   }

   public interface GuiTextfieldDist extends GuiControl.GuiFocusControlDist {
      void setFloatOnly();

      void setNumbersIncludingNegativeOnly();

      void setNumbersOnly();

      void setHexOnly();

      void tick();

      void setText(String var1, boolean var2, boolean var3);

      String getText();

      void setValidator(Predicate<String> var1);

      void setSuggestion(@Nullable String var1);

      void setMaxStringLength(int var1);

      void setCursorPositionZero();
   }
}
