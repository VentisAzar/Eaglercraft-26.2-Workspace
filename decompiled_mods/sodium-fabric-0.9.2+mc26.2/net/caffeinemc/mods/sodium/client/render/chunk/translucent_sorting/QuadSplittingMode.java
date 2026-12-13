package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting;

import net.caffeinemc.mods.sodium.client.gui.options.TextProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public enum QuadSplittingMode implements TextProvider {
   OFF("/", 1.0F, true, "sodium.options.quad_splitting.off"),
   SAFE("S", 2.0F, true, "sodium.options.quad_splitting.safe"),
   UNLIMITED("U", Float.POSITIVE_INFINITY, false, "sodium.options.quad_splitting.unlimited");

   private final String shortName;
   private final float maxAmplificationFactor;
   private final boolean quantizeTriggerNormals;
   private final Component name;

   QuadSplittingMode(String shortName, float maxAmplificationFactor, boolean quantizeTriggerNormals, String name) {
      this.shortName = shortName;
      this.maxAmplificationFactor = maxAmplificationFactor;
      this.quantizeTriggerNormals = quantizeTriggerNormals;
      this.name = Component.translatable(name);
   }

   @Override
   public Component getLocalizedName() {
      return this.name;
   }

   public String getShortName() {
      return this.shortName;
   }

   public boolean allowsSplitting() {
      return this != OFF;
   }

   public boolean quantizeTriggerNormals() {
      return this.quantizeTriggerNormals;
   }

   public int getMaxTotalQuads(int baseQuadCount) {
      return Float.isInfinite(this.maxAmplificationFactor) ? Integer.MAX_VALUE : Mth.ceil(baseQuadCount * this.maxAmplificationFactor);
   }
}
