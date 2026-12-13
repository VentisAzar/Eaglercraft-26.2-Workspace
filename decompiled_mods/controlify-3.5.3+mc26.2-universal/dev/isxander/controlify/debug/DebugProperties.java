package dev.isxander.controlify.debug;

import dev.isxander.controlify.platform.main.PlatformMainUtil;
import dev.isxander.controlify.utils.CUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

public class DebugProperties {
   private static final List<DebugProperties.DebugProperty<?>> properties = new ArrayList<>();
   public static final boolean DEBUG_LOGGING = boolProp("controlify.debug.logging", false, true);
   public static final boolean DEBUG_CONTEXTUAL_RULES = boolProp("controlify.debug.contextual_rules", false, false);
   public static final boolean DEBUG_SNAPPING = boolProp("controlify.debug.snapping", false, false);
   public static final boolean FORCE_JOYSTICK = boolProp("controlify.debug.force_joystick", false, false);
   public static final boolean INIT_DUMP = boolProp("controlify.debug.init_dump", false, true);
   @Nullable
   public static final String STEAM_DECK_CUSTOM_CEF_URL = strProp("controlify.debug.steam_deck_custom_cef_url", null, null);
   public static final boolean MIXIN_AUDIT = boolProp("controlify.debug.mixin_audit", false, false);
   @Nullable
   public static final Integer PROFILE = intProp("controlify.debug.profile", null, null);

   public static void printProperties() {
      if (!properties.stream().noneMatch(propx -> propx.state() != propx.def())) {
         String header = "*------------------------ Controlify Debug Properties ------------------------*";
         CUtil.LOGGER.error(header);
         int maxWidth = properties.stream().mapToInt(propx -> propx.name().length()).max().orElse(0);

         for (DebugProperties.DebugProperty<?> prop : properties) {
            String line = "| %s%s = %s".formatted(prop.name(), " ".repeat(maxWidth - prop.name().length()), prop.state());
            line = line + " ".repeat(Math.max(0, header.length() - line.length() - 1)) + "|";
            CUtil.LOGGER.error(line);
         }

         CUtil.LOGGER.error("*-----------------------------------------------------------------------------*");
      }
   }

   private static boolean boolProp(String name, boolean defProd, boolean defDev) {
      boolean def = PlatformMainUtil.isDevEnv() ? defDev : defProd;
      boolean enabled = Boolean.parseBoolean(System.getProperty(name, Boolean.toString(def)));
      properties.add(new DebugProperties.DebugProperty<>(name, enabled, def, b -> Boolean.toString(b)));
      return enabled;
   }

   private static String strProp(String name, String defProd, String defDev) {
      String def = PlatformMainUtil.isDevEnv() ? defDev : defProd;
      String enabled = System.getProperty(name, def);
      properties.add(new DebugProperties.DebugProperty<>(name, enabled, def, Function.identity()));
      return enabled;
   }

   private static Integer intProp(String name, Integer defProd, Integer defDev) {
      Integer def = PlatformMainUtil.isDevEnv() ? defDev : defProd;
      String raw = System.getProperty(name);
      Integer value = raw == null ? def : Integer.valueOf(raw);
      if (value != null && value < 0) {
         throw new IllegalArgumentException(name + " must be a non-negative integer");
      }

      properties.add(new DebugProperties.DebugProperty<>(name, value, def, String::valueOf));
      return value;
   }

   private record DebugProperty<T>(String name, T state, T def, Function<T, String> typeToString) {
   }
}
