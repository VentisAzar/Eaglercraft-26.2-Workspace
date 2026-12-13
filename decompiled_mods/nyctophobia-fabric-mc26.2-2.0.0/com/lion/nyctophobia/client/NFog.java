package com.lion.nyctophobia.client;

import com.lion.nyctophobia.Nyctophobia;
import com.lion.nyctophobia.config.BiomeFogConfigEntry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;

public final class NFog {
   private static final String FOG_SUFFIX = "_fog";
   private static final float CLEAR = 32.0F;
   private static final float FADE_IN = 0.975F;
   private static final float FADE_OUT = 1.05F;
   private static final float REFERENCE_FRAME_TIME = 0.016666668F;
   private static final float MAX_STEP = 6.0F;
   private static final float NO_DENSITY = -1.0F;
   private static final Map<ResourceKey<Biome>, BiomeFogConfigEntry> FOG_BY_BIOME = resolveFogBiomes();
   private static float fogFactor = 32.0F;
   private static long lastStepNanos;
   private static boolean enabled = true;

   private NFog() {
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static boolean setEnabled(boolean value) {
      enabled = value;
      if (!enabled) {
         fogFactor = 32.0F;
         lastStepNanos = 0L;
      }

      return enabled;
   }

   public static boolean toggle() {
      return setEnabled(!enabled);
   }

   public static Component feedback() {
      return Component.translatable(enabled ? "commands.nyctophobia.fog.on" : "commands.nyctophobia.fog.off");
   }

   public static NFog.FogPlanes compute(Minecraft client, Camera camera, float viewDistance, float vanillaNear, float vanillaFar) {
      if (enabled && client.level != null) {
         float steps = elapsedSteps();
         BlockPos pos = camera.blockPosition();
         ResourceKey<Biome> biome = (ResourceKey<Biome>)client.level.getBiome(pos).unwrapKey().orElse(null);
         float density = densityFor(biome, pos.getY());
         if (density < 0.0F) {
            if (fogFactor >= 32.0F) {
               fogFactor = 32.0F;
               return null;
            }

            fogFactor = Math.min(fogFactor * fade(1.05F, steps), 32.0F);
         }

         if (camera.getFluidInCamera() != FogType.NONE) {
            return null;
         } else if (camera.entity() instanceof LivingEntity living && living.hasEffect(MobEffects.BLINDNESS)) {
            return null;
         } else {
            if (density >= 0.0F && fogFactor > density) {
               fogFactor = Math.max(fogFactor * fade(0.975F, steps), density);
            }

            float clamped = Math.max(viewDistance - 16.0F, 32.0F);
            float near = Math.min(clamped * 0.05F * fogFactor, vanillaNear);
            float far = Math.min(Math.min(clamped, 192.0F) * 0.5F * fogFactor, vanillaFar);
            return near >= vanillaNear && far >= vanillaFar ? null : new NFog.FogPlanes(near, far);
         }
      } else {
         return null;
      }
   }

   private static float elapsedSteps() {
      long now = System.nanoTime();
      long previous = lastStepNanos;
      lastStepNanos = now;
      return previous == 0L ? 1.0F : Math.min((float)(now - previous) / 1.0E9F / 0.016666668F, 6.0F);
   }

   private static float fade(float rate, float steps) {
      return (float)Math.pow(rate, steps);
   }

   private static float densityFor(ResourceKey<Biome> biome, int y) {
      if (biome == null) {
         return -1.0F;
      } else {
         BiomeFogConfigEntry entry = FOG_BY_BIOME.get(biome);
         if (entry == null || !entry.enabled) {
            return -1.0F;
         } else {
            return y >= entry.minY && y <= entry.maxY ? entry.density : -1.0F;
         }
      }
   }

   private static Map<ResourceKey<Biome>, BiomeFogConfigEntry> resolveFogBiomes() {
      Map<ResourceKey<Biome>, BiomeFogConfigEntry> byBiome = new HashMap<>();
      Nyctophobia.config.biomeFogConfigEntries.forEach((key, entry) -> {
         if (!key.endsWith("_fog")) {
            Nyctophobia.LOGGER.error("Fog config key \"" + key + "\" does not end in _fog, ignoring it.");
         } else {
            String biome = key.substring(0, key.length() - "_fog".length());
            byBiome.put(ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("nyctophobia", biome)), entry);
         }
      });
      return byBiome;
   }

   public record FogPlanes(float near, float far) {
   }
}
