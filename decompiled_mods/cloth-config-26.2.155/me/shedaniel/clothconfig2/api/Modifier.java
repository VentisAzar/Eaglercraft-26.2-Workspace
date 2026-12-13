package me.shedaniel.clothconfig2.api;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputQuirks;

public class Modifier {
   private final short value;

   private Modifier(short value) {
      this.value = value;
   }

   public static Modifier none() {
      return of((short)0);
   }

   public static Modifier of(boolean alt, boolean control, boolean shift) {
      short value = setFlag((short)0, (short)1, alt);
      value = setFlag(value, (short)2, control);
      value = setFlag(value, (short)4, shift);
      return of(value);
   }

   public static Modifier of(short value) {
      return new Modifier(value);
   }

   public static Modifier current() {
      Window window = Minecraft.getInstance().getWindow();
      boolean altDown = InputConstants.isKeyDown(window, 342) || InputConstants.isKeyDown(window, 346);
      boolean controlDown = InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY
         ? InputConstants.isKeyDown(window, 343) || InputConstants.isKeyDown(window, 347)
         : InputConstants.isKeyDown(window, 341) || InputConstants.isKeyDown(window, 345);
      boolean shiftDown = InputConstants.isKeyDown(window, 340) || InputConstants.isKeyDown(window, 344);
      return of(altDown, controlDown, shiftDown);
   }

   private static short setFlag(short base, short flag, boolean val) {
      return val ? setFlag(base, flag) : removeFlag(base, flag);
   }

   private static short setFlag(short base, short flag) {
      return (short)(base | flag);
   }

   private static short removeFlag(short base, short flag) {
      return (short)(base & ~flag);
   }

   private static boolean getFlag(short base, short flag) {
      return (base & flag) != 0;
   }

   public boolean matchesCurrent() {
      return this.equals(current());
   }

   public short getValue() {
      return this.value;
   }

   public boolean hasAlt() {
      return getFlag(this.value, (short)1);
   }

   public boolean hasControl() {
      return getFlag(this.value, (short)2);
   }

   public boolean hasShift() {
      return getFlag(this.value, (short)4);
   }

   public boolean isEmpty() {
      return this.value == 0;
   }

   @Override
   public boolean equals(Object other) {
      if (other == null) {
         return false;
      } else {
         return !(other instanceof Modifier) ? false : this.value == ((Modifier)other).value;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.value);
   }
}
