package net.caffeinemc.mods.sodium.client.gui.options.control;

import com.mojang.blaze3d.platform.Monitor;
import java.util.function.IntFunction;
import net.caffeinemc.mods.sodium.api.config.option.ControlValueFormatter;
import net.caffeinemc.mods.sodium.client.compatibility.environment.OsUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ControlValueFormatterImpls {
   private ControlValueFormatterImpls() {
   }

   public static ControlValueFormatter guiScale() {
      return v -> v == 0 ? Component.translatable("options.guiScale.auto") : Component.literal(v + "x");
   }

   public static ControlValueFormatter resolution() {
      return v -> {
         Monitor monitor = Minecraft.getInstance().getWindow().findBestMonitor();
         OsUtils.OperatingSystem os = OsUtils.getOs();
         if (monitor != null && (os == OsUtils.OperatingSystem.WIN || os == OsUtils.OperatingSystem.MAC)) {
            return 0 == v
               ? Component.translatable("options.fullscreen.current")
               : Component.literal(monitor.mode(Math.min(v - 1, monitor.modeCount() - 1)).toString().replace(" (24bit)", ""));
         } else {
            return Component.empty();
         }
      };
   }

   public static ControlValueFormatter fpsLimit() {
      return v -> v == 260 ? Component.translatable("options.framerateLimit.max") : Component.translatable("options.framerate", new Object[]{v});
   }

   public static ControlValueFormatter brightness() {
      return v -> {
         if (v == 0) {
            return Component.translatable("options.gamma.min");
         } else if (v == 50) {
            return Component.translatable("options.gamma.default");
         } else {
            return v == 100 ? Component.translatable("options.gamma.max") : Component.literal(v + "%");
         }
      };
   }

   public static ControlValueFormatter biomeBlend() {
      return v -> {
         if (v < 0 || v > 7) {
            return Component.translatable("parsing.int.invalid", new Object[]{v});
         }

         if (v == 0) {
            return Component.translatable("gui.none");
         }

         int sv = 2 * v + 1;
         return Component.translatable("sodium.options.biome_blend.value", new Object[]{sv, sv});
      };
   }

   public static ControlValueFormatter translateVariable(String key) {
      return v -> Component.translatable(key, new Object[]{v});
   }

   public static ControlValueFormatter percentage() {
      return v -> Component.literal(v + "%");
   }

   public static ControlValueFormatter multiplier() {
      return v -> Component.literal(v + "x");
   }

   public static ControlValueFormatter quantityOrDisabled(IntFunction<Component> valueText, Component disableText) {
      return v -> v == 0 ? disableText : valueText.apply(v);
   }

   public static ControlValueFormatter number() {
      return v -> Component.literal(String.valueOf(v));
   }

   public static ControlValueFormatter anisotropyBit() {
      return v -> v == 0 ? Component.translatable("options.off") : Component.literal((1 << v) + "x");
   }

   public static ControlValueFormatter chunkFade() {
      return v -> v == 0 ? Component.translatable("gui.none") : Component.translatable("sodium.options.chunk_fade_time.value", new Object[]{v / 1000.0});
   }
}
