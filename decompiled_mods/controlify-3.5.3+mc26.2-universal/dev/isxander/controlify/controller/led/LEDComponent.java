package dev.isxander.controlify.controller.led;

import dev.isxander.controlify.controller.impl.ECSComponentImpl;
import dev.isxander.controlify.utils.CUtil;
import java.util.Arrays;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;

public class LEDComponent extends ECSComponentImpl {
   public static final Identifier ID = CUtil.rl("led");
   private final int[] ledColors;
   private boolean dirty = false;

   public LEDComponent(int ledCount) {
      this.ledColors = new int[ledCount];
   }

   public void setAll(int color) {
      Arrays.fill(this.ledColors, color);
      this.dirty = true;
   }

   public int[] getAll() {
      return Arrays.copyOf(this.ledColors, this.ledColors.length);
   }

   public void set(int index, int color) {
      if (index >= 0 && index < this.ledColors.length) {
         if (this.ledColors[index] != color) {
            this.ledColors[index] = color;
            this.dirty = true;
         }
      } else {
         throw new IndexOutOfBoundsException("LED index out of bounds: " + index);
      }
   }

   public int get(int index) {
      if (index >= 0 && index < this.ledColors.length) {
         return this.ledColors[index];
      } else {
         throw new IndexOutOfBoundsException("LED index out of bounds: " + index);
      }
   }

   public int getCount() {
      return this.ledColors.length;
   }

   @Internal
   public boolean consumeDirty() {
      boolean old = this.dirty;
      this.dirty = false;
      return old;
   }

   @Override
   public Identifier id() {
      return ID;
   }
}
