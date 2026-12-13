package net.caffeinemc.mods.sodium.client.render.model;

import net.minecraft.util.TriState;

public enum AmbientOcclusionMode {
   ENABLED,
   DEFAULT,
   DISABLED;

   private static final TriState[] TRISTATES = new TriState[]{TriState.TRUE, TriState.DEFAULT, TriState.FALSE};

   public TriState toTriState() {
      return TRISTATES[this.ordinal()];
   }
}
