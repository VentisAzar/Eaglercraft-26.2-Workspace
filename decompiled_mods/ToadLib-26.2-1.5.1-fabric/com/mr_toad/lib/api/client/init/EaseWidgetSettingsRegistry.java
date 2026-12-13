package com.mr_toad.lib.api.client.init;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.mr_toad.lib.api.client.screen.ex.widget.ExSlider;
import com.mr_toad.lib.api.helper.registry.common.ValueHolder;
import com.mr_toad.lib.core.ToadLib;
import com.mr_toad.lib.mtjava.math.interpolation.Interpolation;
import com.mr_toad.lib.mtjava.math.interpolation.Interpolations;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.ApiStatus.Internal;

@Environment(EnvType.CLIENT)
public class EaseWidgetSettingsRegistry {
   public static final Map<Interpolation, Set<EaseWidgetSettingsRegistry.Arg>> EASE_REGISTRY = Maps.newHashMap();

   @Internal
   public static void init() {
      registerEase(
         ImmutableSet.of(
            Interpolations.BACK_IN,
            Interpolations.BACK_OUT,
            Interpolations.BACK_INOUT,
            Interpolations.ELASTIC_IN,
            Interpolations.ELASTIC_OUT,
            Interpolations.ELASTIC_INOUT,
            new ValueHolder[0]
         ),
         EnumSet.of(EaseWidgetSettingsRegistry.Arg.A)
      );
      registerEase(
         ImmutableSet.of(Interpolations.BOUNCE_IN, Interpolations.BOUNCE_OUT, Interpolations.BOUNCE_INOUT),
         EnumSet.of(EaseWidgetSettingsRegistry.Arg.A, EaseWidgetSettingsRegistry.Arg.B)
      );
      registerEase(Interpolations.CUBIC, EnumSet.of(EaseWidgetSettingsRegistry.Arg.A, EaseWidgetSettingsRegistry.Arg.B));
   }

   public static void registerEase(Set<ValueHolder<Interpolation>> interpolations, Set<EaseWidgetSettingsRegistry.Arg> args) {
      interpolations.forEach(interpolation -> registerEase((ValueHolder<Interpolation>)interpolation, args));
   }

   public static void registerEase(ValueHolder<Interpolation> interpolation, Set<EaseWidgetSettingsRegistry.Arg> args) {
      Interpolation i = interpolation.get();
      if (EASE_REGISTRY.containsKey(i)) {
         ToadLib.LOGGER.error("Widget ease settings is already registered for '{}'", i.name());
      } else {
         EASE_REGISTRY.put(i, args);
      }
   }

   @Internal
   public static void resolve(ExSlider a, ExSlider b, ExSlider c, ExSlider d, Interpolation interpolation) {
      Set<EaseWidgetSettingsRegistry.Arg> args = EASE_REGISTRY.get(interpolation);
      if (args != null && !args.isEmpty()) {
         a.active = args.contains(EaseWidgetSettingsRegistry.Arg.A);
         b.active = args.contains(EaseWidgetSettingsRegistry.Arg.B);
         c.active = args.contains(EaseWidgetSettingsRegistry.Arg.C);
         d.active = args.contains(EaseWidgetSettingsRegistry.Arg.D);
      }
   }

   public enum Arg {
      A,
      B,
      C,
      D;
   }
}
