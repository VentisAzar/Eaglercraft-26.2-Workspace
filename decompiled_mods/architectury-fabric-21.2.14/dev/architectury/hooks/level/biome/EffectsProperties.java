package dev.architectury.hooks.level.biome;

import java.util.OptionalInt;
import net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier;
import org.jetbrains.annotations.Nullable;

public interface EffectsProperties {
   int getWaterColor();

   OptionalInt getFoliageColorOverride();

   OptionalInt getDryFoliageColorOverride();

   OptionalInt getGrassColorOverride();

   GrassColorModifier getGrassColorModifier();

   interface Mutable extends EffectsProperties {
      EffectsProperties.Mutable setWaterColor(int var1);

      EffectsProperties.Mutable setFoliageColorOverride(@Nullable Integer var1);

      EffectsProperties.Mutable setDryFoliageColorOverride(@Nullable Integer var1);

      EffectsProperties.Mutable setGrassColorOverride(@Nullable Integer var1);

      EffectsProperties.Mutable setGrassColorModifier(GrassColorModifier var1);
   }
}
