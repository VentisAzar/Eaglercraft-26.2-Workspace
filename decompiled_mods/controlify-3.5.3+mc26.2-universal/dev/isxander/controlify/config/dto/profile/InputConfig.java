package dev.isxander.controlify.config.dto.profile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.ingame.InputCurves;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;

public record InputConfig(
   InputConfig.BindingsConfig bindings,
   InputConfig.SensitivityConfig sensitivity,
   InputConfig.RadialMenuConfig radialMenu,
   float buttonActivationThreshold,
   boolean keepDefaultBindings
) {
   public static final Codec<InputConfig> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            InputConfig.BindingsConfig.CODEC.optionalFieldOf("bindings", InputConfig.BindingsConfig.EMPTY).forGetter(InputConfig::bindings),
            InputConfig.SensitivityConfig.CODEC.fieldOf("sensitivity").forGetter(InputConfig::sensitivity),
            InputConfig.RadialMenuConfig.CODEC.fieldOf("radial_menu").forGetter(InputConfig::radialMenu),
            Codec.floatRange(0.01F, 1.0F).fieldOf("button_activation_threshold").forGetter(InputConfig::buttonActivationThreshold),
            Codec.BOOL.fieldOf("keep_default_bindings").forGetter(InputConfig::keepDefaultBindings)
         )
         .apply(instance, InputConfig::new)
   );

   public record BindingsConfig(Map<Identifier, Input> bindings) {
      public static final InputConfig.BindingsConfig EMPTY = new InputConfig.BindingsConfig(Map.of());
      public static final Codec<InputConfig.BindingsConfig> CODEC = Codec.unboundedMap(Identifier.CODEC, Input.CODEC)
         .xmap(InputConfig.BindingsConfig::new, InputConfig.BindingsConfig::bindings);

      public BindingsConfig {
         bindings = Map.copyOf(bindings);
      }
   }

   public record RadialMenuConfig(List<Identifier> radialActions, int radialButtonFocusTimeoutTicks) {
      public static final Codec<InputConfig.RadialMenuConfig> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Identifier.CODEC.listOf().fieldOf("actions").forGetter(InputConfig.RadialMenuConfig::radialActions),
               Codec.INT.fieldOf("button_focus_timeout_ticks").forGetter(InputConfig.RadialMenuConfig::radialButtonFocusTimeoutTicks)
            )
            .apply(instance, InputConfig.RadialMenuConfig::new)
      );
   }

   public record SensitivityConfig(
      float hLookSensitivity,
      float vLookSensitivity,
      boolean hLookInvert,
      boolean vLookInvert,
      float virtualMouseSensitivity,
      boolean reduceAimingSensitivity,
      InputCurves lookInputCurve,
      boolean isLCE,
      float defaultDeadzone,
      Map<Identifier, Float> deadzones
   ) {
      public static final Codec<InputConfig.SensitivityConfig> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.FLOAT.fieldOf("horizontal").forGetter(InputConfig.SensitivityConfig::hLookSensitivity),
               Codec.FLOAT.fieldOf("vertical").forGetter(InputConfig.SensitivityConfig::vLookSensitivity),
               Codec.BOOL.fieldOf("horizontal_invert").forGetter(InputConfig.SensitivityConfig::hLookInvert),
               Codec.BOOL.fieldOf("vertical_invert").forGetter(InputConfig.SensitivityConfig::vLookInvert),
               Codec.FLOAT.fieldOf("virtual_mouse").forGetter(InputConfig.SensitivityConfig::virtualMouseSensitivity),
               Codec.BOOL.fieldOf("reduce_aiming").forGetter(InputConfig.SensitivityConfig::reduceAimingSensitivity),
               InputCurves.CODEC.fieldOf("look_curve").forGetter(InputConfig.SensitivityConfig::lookInputCurve),
               Codec.BOOL.fieldOf("is_lce").forGetter(InputConfig.SensitivityConfig::isLCE),
               Codec.floatRange(0.0F, 1.0F).fieldOf("default_deadzone").forGetter(InputConfig.SensitivityConfig::defaultDeadzone),
               Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT).optionalFieldOf("deadzones", Map.of()).forGetter(InputConfig.SensitivityConfig::deadzones)
            )
            .apply(instance, InputConfig.SensitivityConfig::new)
      );
   }
}
