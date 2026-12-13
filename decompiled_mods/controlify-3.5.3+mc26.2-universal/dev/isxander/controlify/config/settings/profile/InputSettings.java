package dev.isxander.controlify.config.settings.profile;

import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.config.dto.profile.InputConfig;
import dev.isxander.controlify.ingame.InputCurves;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;

public class InputSettings {
   public final InputSettings.BindingsSettings bindings;
   public final InputSettings.SensitivitySettings sensitivity;
   public final InputSettings.RadialMenuSettings radialMenu;
   public float buttonActivationThreshold;
   public boolean keepDefaultBindings;

   public InputSettings(
      InputSettings.BindingsSettings bindings,
      InputSettings.SensitivitySettings sensitivity,
      InputSettings.RadialMenuSettings radialMenu,
      float buttonActivationThreshold,
      boolean keepDefaultBindings
   ) {
      this.bindings = bindings;
      this.sensitivity = sensitivity;
      this.radialMenu = radialMenu;
      this.buttonActivationThreshold = buttonActivationThreshold;
      this.keepDefaultBindings = keepDefaultBindings;
   }

   public static InputSettings fromDTO(InputConfig dto) {
      return new InputSettings(
         InputSettings.BindingsSettings.fromDTO(dto.bindings()),
         InputSettings.SensitivitySettings.fromDTO(dto.sensitivity()),
         InputSettings.RadialMenuSettings.fromDTO(dto.radialMenu()),
         dto.buttonActivationThreshold(),
         dto.keepDefaultBindings()
      );
   }

   public InputConfig toDTO() {
      return new InputConfig(this.bindings.toDTO(), this.sensitivity.toDTO(), this.radialMenu.toDTO(), this.buttonActivationThreshold, this.keepDefaultBindings);
   }

   public static class BindingsSettings {
      public Map<Identifier, Input> bindings;

      public BindingsSettings(Map<Identifier, Input> bindings) {
         this.bindings = new HashMap<>(bindings);
      }

      public static InputSettings.BindingsSettings fromDTO(InputConfig.BindingsConfig dto) {
         return new InputSettings.BindingsSettings(dto.bindings());
      }

      public InputConfig.BindingsConfig toDTO() {
         return new InputConfig.BindingsConfig(Map.copyOf(this.bindings));
      }
   }

   public static class RadialMenuSettings {
      public List<Identifier> radialActions;
      public int radialButtonFocusTimeoutTicks;

      public RadialMenuSettings(List<Identifier> radialActions, int radialButtonFocusTimeoutTicks) {
         this.radialActions = new ArrayList<>(radialActions);
         this.radialButtonFocusTimeoutTicks = radialButtonFocusTimeoutTicks;
      }

      public static InputSettings.RadialMenuSettings fromDTO(InputConfig.RadialMenuConfig dto) {
         return new InputSettings.RadialMenuSettings(dto.radialActions(), dto.radialButtonFocusTimeoutTicks());
      }

      public InputConfig.RadialMenuConfig toDTO() {
         return new InputConfig.RadialMenuConfig(this.radialActions, this.radialButtonFocusTimeoutTicks);
      }
   }

   public static class SensitivitySettings {
      public float hLookSensitivity;
      public float vLookSensitivity;
      public boolean hLookInvert;
      public boolean vLookInvert;
      public float virtualMouseSensitivity;
      public boolean reduceAimingSensitivity;
      public InputCurves lookInputCurve;
      public boolean isLCE;
      public float defaultDeadzone;
      private final Map<Identifier, Float> deadzones;

      public SensitivitySettings(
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
         this.hLookSensitivity = hLookSensitivity;
         this.vLookSensitivity = vLookSensitivity;
         this.hLookInvert = hLookInvert;
         this.vLookInvert = vLookInvert;
         this.virtualMouseSensitivity = virtualMouseSensitivity;
         this.reduceAimingSensitivity = reduceAimingSensitivity;
         this.lookInputCurve = lookInputCurve;
         this.isLCE = isLCE;
         this.defaultDeadzone = defaultDeadzone;
         this.deadzones = new HashMap<>(deadzones);
      }

      public float getDeadzone(Identifier deadzoneGroupId) {
         return this.deadzones.getOrDefault(deadzoneGroupId, this.defaultDeadzone);
      }

      public void putDeadzone(Identifier deadzoneGroupId, float deadzone) {
         this.deadzones.put(deadzoneGroupId, deadzone);
      }

      public static InputSettings.SensitivitySettings fromDTO(InputConfig.SensitivityConfig dto) {
         return new InputSettings.SensitivitySettings(
            dto.hLookSensitivity(),
            dto.vLookSensitivity(),
            dto.hLookInvert(),
            dto.vLookInvert(),
            dto.virtualMouseSensitivity(),
            dto.reduceAimingSensitivity(),
            dto.lookInputCurve(),
            dto.isLCE(),
            dto.defaultDeadzone(),
            dto.deadzones()
         );
      }

      public InputConfig.SensitivityConfig toDTO() {
         return new InputConfig.SensitivityConfig(
            this.hLookSensitivity,
            this.vLookSensitivity,
            this.hLookInvert,
            this.vLookInvert,
            this.virtualMouseSensitivity,
            this.reduceAimingSensitivity,
            this.lookInputCurve,
            this.isLCE,
            this.defaultDeadzone,
            Map.copyOf(this.deadzones)
         );
      }
   }
}
