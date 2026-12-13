package dev.isxander.controlify.config.dto.dfu;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;
import dev.isxander.controlify.config.dto.dfu.fixes.AnalogueMovementWhitelistFix;
import dev.isxander.controlify.config.dto.dfu.fixes.DualsenseConfigFix;
import dev.isxander.controlify.config.dto.dfu.fixes.GeneratedBindingIdsFix;
import dev.isxander.controlify.config.dto.dfu.fixes.GuideGuiScaleFix;
import dev.isxander.controlify.config.dto.dfu.fixes.HorizontalLookInvertFix;
import dev.isxander.controlify.config.dto.dfu.fixes.RadialMenuActionsFix;
import dev.isxander.controlify.config.dto.dfu.fixes.TheHolyMigrationFix;
import dev.isxander.controlify.config.settings.GlobalSettings;
import dev.isxander.controlify.config.settings.profile.ProfileSettings;

public final class ControlifyDataFixer {
   public static final int CURRENT_VERSION = 8;

   public static DataFixer getFixer() {
      return ControlifyDataFixer.ProductionFixerHolder.FIXER;
   }

   public static DataFixer createFixer(ProfileSettings profileDefaults) {
      return createFixer(GlobalSettings.defaults(), profileDefaults);
   }

   private static DataFixer createFixer() {
      return createFixer(GlobalSettings.defaults(), ProfileSettings.createDefault());
   }

   private static DataFixer createFixer(GlobalSettings globalDefaults, ProfileSettings profileDefaults) {
      DataFixerBuilder builder = new DataFixerBuilder(8);
      Schema v0 = builder.addSchema(0, ControlifySchemas.V0::new);
      Schema v1 = builder.addSchema(1, ControlifySchemas.V1::new);
      Schema v2 = builder.addSchema(2, ControlifySchemas.V2::new);
      Schema v3 = builder.addSchema(3, ControlifySchemas.V3::new);
      Schema v6 = builder.addSchema(6, ControlifySchemas.V6::new);
      Schema v7 = builder.addSchema(7, ControlifySchemas.V7::new);
      Schema v8 = builder.addSchema(8, ControlifySchemas.V8::new);
      builder.addFixer(new TheHolyMigrationFix(v1, globalDefaults, profileDefaults));
      builder.addFixer(new AnalogueMovementWhitelistFix(v2));
      builder.addFixer(new HorizontalLookInvertFix(v2));
      builder.addFixer(new DualsenseConfigFix(v6, profileDefaults));
      builder.addFixer(new GuideGuiScaleFix(v7, profileDefaults));
      builder.addFixer(new GeneratedBindingIdsFix(v8));
      builder.addFixer(new RadialMenuActionsFix(v8));
      return builder.build().fixer();
   }

   private ControlifyDataFixer() {
   }

   private static final class ProductionFixerHolder {
      private static final DataFixer FIXER = ControlifyDataFixer.createFixer();
   }
}
