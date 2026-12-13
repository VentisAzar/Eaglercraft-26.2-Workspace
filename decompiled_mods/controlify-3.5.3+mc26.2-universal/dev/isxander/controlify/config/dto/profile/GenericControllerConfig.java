package dev.isxander.controlify.config.dto.profile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.api.contextual.GuideVerbosity;

public record GenericControllerConfig(
   boolean autoJump,
   boolean toggleSprint,
   boolean toggleSneak,
   boolean disableFlyDrifting,
   GenericControllerConfig.GuideConfig guide,
   GenericControllerConfig.KeyboardConfig keyboard
) {
   public static final Codec<GenericControllerConfig> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.BOOL.fieldOf("auto_jump").forGetter(GenericControllerConfig::autoJump),
            Codec.BOOL.fieldOf("toggle_sprint").forGetter(GenericControllerConfig::toggleSprint),
            Codec.BOOL.fieldOf("toggle_sneak").forGetter(GenericControllerConfig::toggleSneak),
            Codec.BOOL.fieldOf("disable_fly_drifting").forGetter(GenericControllerConfig::disableFlyDrifting),
            GenericControllerConfig.GuideConfig.CODEC.fieldOf("guide").forGetter(GenericControllerConfig::guide),
            GenericControllerConfig.KeyboardConfig.CODEC.fieldOf("keyboard").forGetter(GenericControllerConfig::keyboard)
         )
         .apply(instance, GenericControllerConfig::new)
   );

   public record GuideConfig(
      GuideVerbosity verbosity, boolean showIngameGuide, boolean ingameGuideButtom, boolean showScreenGuides, int ingameGuiScale, int screenGuiScale
   ) {
      public static final Codec<GenericControllerConfig.GuideConfig> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               GuideVerbosity.CODEC.fieldOf("verbosity").forGetter(GenericControllerConfig.GuideConfig::verbosity),
               Codec.BOOL.fieldOf("show_ingame_guide").forGetter(GenericControllerConfig.GuideConfig::showIngameGuide),
               Codec.BOOL.fieldOf("ingame_guide_bottom").forGetter(GenericControllerConfig.GuideConfig::ingameGuideButtom),
               Codec.BOOL.fieldOf("show_screen_guides").forGetter(GenericControllerConfig.GuideConfig::showScreenGuides),
               Codec.intRange(-1, Integer.MAX_VALUE).fieldOf("ingame_gui_scale").forGetter(GenericControllerConfig.GuideConfig::ingameGuiScale),
               Codec.intRange(-1, Integer.MAX_VALUE).fieldOf("screen_gui_scale").forGetter(GenericControllerConfig.GuideConfig::screenGuiScale)
            )
            .apply(instance, GenericControllerConfig.GuideConfig::new)
      );
   }

   public record KeyboardConfig(boolean showOnScreenKeyboard, boolean hintCursor, boolean hintCommandSuggester, boolean hintSignLine) {
      public static final Codec<GenericControllerConfig.KeyboardConfig> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.BOOL.fieldOf("show_on_screen_keyboard").forGetter(GenericControllerConfig.KeyboardConfig::showOnScreenKeyboard),
               Codec.BOOL.fieldOf("hint_cursor").forGetter(GenericControllerConfig.KeyboardConfig::hintCursor),
               Codec.BOOL.fieldOf("hint_command_suggester").forGetter(GenericControllerConfig.KeyboardConfig::hintCommandSuggester),
               Codec.BOOL.fieldOf("hint_sign_line").forGetter(GenericControllerConfig.KeyboardConfig::hintSignLine)
            )
            .apply(instance, GenericControllerConfig.KeyboardConfig::new)
      );
   }
}
