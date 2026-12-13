package net.caffeinemc.mods.sodium.client.gui;

import net.caffeinemc.mods.sodium.api.config.option.SteppedValidator;

public record GUIScaleRange(int max) implements SteppedValidator {
   @Override
   public int min() {
      return 0;
   }

   @Override
   public int step() {
      return 1;
   }

   @Override
   public boolean isValueValid(int value) {
      return value >= this.min();
   }
}
