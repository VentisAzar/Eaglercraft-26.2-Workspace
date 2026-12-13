package com.mr_toad.lib.api.config.entry;

import com.mojang.serialization.Codec;
import com.mr_toad.lib.api.config.entry.type.ConfigEntryTypes;
import com.mr_toad.lib.api.config.error.ConfigException;
import com.mr_toad.lib.core.ToadLib;
import com.mr_toad.lib.mtjava.MtJava;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

public class ColorEntry extends ConfigEntry<Integer, ColorEntry> {
   private final ColorEntry.Mode mode;
   private IntList cells = IntLists.emptyList();
   private boolean allowAlpha = true;
   private int cellSize = 10;

   public ColorEntry(String name, int defaultColor, IntList list) {
      this(name, defaultColor, ColorEntry.Mode.CELLS);
      this.cells = list;
   }

   public ColorEntry(String name, int defaultColor) {
      this(name, defaultColor, ColorEntry.Mode.PALETTE);
   }

   private ColorEntry(String name, int defaultColor, ColorEntry.Mode mode) {
      super(name, defaultColor, Codec.INT, ConfigEntryTypes.COLOR);
      this.mode = mode;

      try {
         this.validate(defaultColor);
      } catch (ConfigException e) {
         ToadLib.LOGGER.error(ToadLib.CONFIG, "Default value: '{}' of '{}' is invalid!", new Object[]{defaultColor, this, e});
         this.setValue(-1);
      }
   }

   public Integer get() {
      return this.allowAlpha ? (Integer)super.get() : ARGB.color(255, this.invokeRed(), this.invokeGreen(), this.invokeGreen());
   }

   public void setValue(Integer value) {
      try {
         this.validate(value);
         super.setValue(value);
      } catch (ConfigException e) {
         ToadLib.LOGGER.error(ToadLib.CONFIG, "Error parse color for '{}' to '{}'", new Object[]{this, value, e});
      }
   }

   @Override
   public Component getDescription() {
      Component original = super.getDescription();
      Component hex = Component.literal(MtJava.rgb2Hex(this.get(), this.allowAlpha));
      return (Component)(original == null ? hex : original.copy().append(CommonComponents.NEW_LINE).append(hex));
   }

   public ColorEntry setAllowAlpha(boolean allowAlpha) {
      if (this.getMode() == ColorEntry.Mode.PALETTE) {
         ToadLib.LOGGER.error(ToadLib.CONFIG, "'{}' is cells, alpha in cells doesn't exists!", this);
         return this;
      } else {
         this.allowAlpha = allowAlpha;
         return this;
      }
   }

   public ColorEntry setCellSize(int cellSize) {
      if (this.getMode() == ColorEntry.Mode.CELLS) {
         ToadLib.LOGGER.error(ToadLib.CONFIG, "'{}' is palette, cells in palette doesn't exists!", this);
         return this;
      } else {
         this.cellSize = cellSize;
         return this;
      }
   }

   public void validate(int color) throws ConfigException {
      if (!this.allowAlpha || this.invokeAlpha() >= 0 && this.invokeAlpha() <= 255) {
         if (this.invokeRed() < 0 || this.invokeRed() > 255) {
            throw new ConfigException("Red in '" + color + "' is invalid!");
         } else if (this.invokeGreen() < 0 || this.invokeGreen() > 255) {
            throw new ConfigException("Green in '" + color + "' is invalid!");
         } else if (this.invokeBlue() < 0 || this.invokeBlue() > 255) {
            throw new ConfigException("Blue in '" + color + "' is invalid!");
         }
      } else {
         throw new ConfigException("Alpha in '" + color + "' is invalid!");
      }
   }

   public int invokeAlpha() {
      if (!this.allowAlpha) {
         throw new ConfigException("Alpha is not allowed in '" + this + "'");
      } else {
         return ARGB.alpha(this.get());
      }
   }

   public int invokeRed() {
      return ARGB.red(this.get());
   }

   public int invokeGreen() {
      return ARGB.green(this.get());
   }

   public int invokeBlue() {
      return ARGB.blue(this.get());
   }

   public IntList getCells() {
      return this.cells;
   }

   public int getCellSize() {
      return this.cellSize;
   }

   public boolean isAllowAlpha() {
      return this.allowAlpha;
   }

   public ColorEntry.Mode getMode() {
      return this.mode;
   }

   public enum Mode {
      PALETTE,
      CELLS;
   }
}
