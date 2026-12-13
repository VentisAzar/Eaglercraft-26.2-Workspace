package com.lion.nyctophobia.world.noise;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.synth.NormalNoise.NoiseParameters;

public class NNoiseParameters {
   public static final ResourceKey<NoiseParameters> HAUNTED_FOREST_NOISE = registerNoiseParameter("haunted_forest_noise");

   private static ResourceKey<NoiseParameters> registerNoiseParameter(String id) {
      return ResourceKey.create(Registries.NOISE, Identifier.fromNamespaceAndPath("nyctophobia", id));
   }
}
