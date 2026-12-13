package net.lostluma.dynamic_fps.impl.fabric.service;

import dynamic_fps.impl.service.ModCompat;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.CustomValue.CvObject;
import net.fabricmc.loader.api.metadata.CustomValue.CvType;
import net.lostluma.dynamic_fps.impl.fabric.compat.FREX;
import org.jetbrains.annotations.Nullable;

public class FabricModCompat implements ModCompat {
   private static boolean disableOverlayOptimization = false;

   public boolean isDisabled() {
      return FREX.isFlawlessFramesActive();
   }

   public boolean disableOverlayOptimization() {
      return disableOverlayOptimization;
   }

   private static void parseModMetadata(ModContainer mod) {
      ModMetadata data = mod.getMetadata();

      CvObject root;
      try {
         root = data.getCustomValue("dynamic_fps").getAsObject();
      } catch (ClassCastException | NullPointerException e) {
         return;
      }

      parseOverlayOverride(root.get("optimized_overlay"));
   }

   private static void parseOverlayOverride(@Nullable CustomValue value) {
      if (value != null && value.getType() == CvType.BOOLEAN && !value.getAsBoolean()) {
         disableOverlayOptimization = true;
      }
   }

   static {
      FabricLoader.getInstance().getAllMods().forEach(FabricModCompat::parseModMetadata);
   }
}
