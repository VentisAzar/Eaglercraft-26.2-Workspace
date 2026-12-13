package dev.isxander.controlify.config.settings.profile;

import dev.isxander.controlify.api.contextual.GuideVerbosity;
import dev.isxander.controlify.config.dto.profile.GenericControllerConfig;

public class GenericControllerSettings {
   public boolean autoJump;
   public boolean toggleSprint;
   public boolean toggleSneak;
   public boolean disableFlyDrifting;
   public GenericControllerSettings.GuideSettings guide;
   public GenericControllerSettings.KeyboardSettings keyboard;

   public GenericControllerSettings(
      boolean autoJump,
      boolean toggleSprint,
      boolean toggleSneak,
      boolean disableFlyDrifting,
      GenericControllerSettings.GuideSettings guide,
      GenericControllerSettings.KeyboardSettings keyboard
   ) {
      this.autoJump = autoJump;
      this.toggleSprint = toggleSprint;
      this.toggleSneak = toggleSneak;
      this.disableFlyDrifting = disableFlyDrifting;
      this.guide = guide;
      this.keyboard = keyboard;
   }

   public static GenericControllerSettings fromDTO(GenericControllerConfig dto) {
      return new GenericControllerSettings(
         dto.autoJump(),
         dto.toggleSprint(),
         dto.toggleSneak(),
         dto.disableFlyDrifting(),
         GenericControllerSettings.GuideSettings.fromDTO(dto.guide()),
         GenericControllerSettings.KeyboardSettings.fromDTO(dto.keyboard())
      );
   }

   public GenericControllerConfig toDTO() {
      return new GenericControllerConfig(this.autoJump, this.toggleSprint, this.toggleSneak, this.disableFlyDrifting, this.guide.toDTO(), this.keyboard.toDTO());
   }

   public static class GuideSettings {
      public GuideVerbosity verbosity;
      public boolean showIngameGuide;
      public boolean ingameGuideBottom;
      public boolean showScreenGuides;
      public int ingameGuiScale;
      public int screenGuiScale;

      public GuideSettings(
         GuideVerbosity verbosity, boolean showIngameGuide, boolean ingameGuideBottom, boolean showScreenGuides, int ingameGuiScale, int screenGuiScale
      ) {
         this.verbosity = verbosity;
         this.showIngameGuide = showIngameGuide;
         this.ingameGuideBottom = ingameGuideBottom;
         this.showScreenGuides = showScreenGuides;
         this.ingameGuiScale = ingameGuiScale;
         this.screenGuiScale = screenGuiScale;
      }

      public static GenericControllerSettings.GuideSettings fromDTO(GenericControllerConfig.GuideConfig dto) {
         return new GenericControllerSettings.GuideSettings(
            dto.verbosity(), dto.showIngameGuide(), dto.ingameGuideButtom(), dto.showScreenGuides(), dto.ingameGuiScale(), dto.screenGuiScale()
         );
      }

      public GenericControllerConfig.GuideConfig toDTO() {
         return new GenericControllerConfig.GuideConfig(
            this.verbosity, this.showIngameGuide, this.ingameGuideBottom, this.showScreenGuides, this.ingameGuiScale, this.screenGuiScale
         );
      }
   }

   public static class KeyboardSettings {
      public boolean showOnScreenKeyboard;
      public boolean hintCursor;
      public boolean hintCommandSuggester;
      public boolean hintSignLine;

      public KeyboardSettings(boolean showOnScreenKeyboard, boolean hintCursor, boolean hintCommandSuggester, boolean hintSignLine) {
         this.showOnScreenKeyboard = showOnScreenKeyboard;
         this.hintCursor = hintCursor;
         this.hintCommandSuggester = hintCommandSuggester;
         this.hintSignLine = hintSignLine;
      }

      public static GenericControllerSettings.KeyboardSettings fromDTO(GenericControllerConfig.KeyboardConfig dto) {
         return new GenericControllerSettings.KeyboardSettings(dto.showOnScreenKeyboard(), dto.hintCursor(), dto.hintCommandSuggester(), dto.hintSignLine());
      }

      public GenericControllerConfig.KeyboardConfig toDTO() {
         return new GenericControllerConfig.KeyboardConfig(this.showOnScreenKeyboard, this.hintCursor, this.hintCommandSuggester, this.hintSignLine);
      }
   }
}
