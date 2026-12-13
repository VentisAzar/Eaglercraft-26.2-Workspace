package dev.architectury.hooks.fabric;

import net.minecraft.world.item.DyeColor;

public class DyeColorHooksImpl {
   public static int getColorValue(DyeColor color) {
      return color.getTextureDiffuseColor();
   }
}
