package dev.isxander.controlify.gui.screen;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.config.settings.GlobalSettings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.driver.steamdeck.SteamDeckUtil;
import dev.isxander.controlify.reacharound.ReachAroundMode;
import dev.isxander.controlify.server.ServerPolicies;
import dev.isxander.controlify.server.ServerPolicy;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.DebugDump;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionFlag;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class GlobalSettingsScreenFactory {
   public static Screen createGlobalSettingsScreen(Screen parent) {
      GlobalSettings globalSettings = Controlify.instance().config().getSettings().globalSettings();
      AtomicReference<ListOption<String>> analogueMovementWhitelist = new AtomicReference<>();
      return YetAnotherConfigLib.createBuilder()
         .title(Component.translatable("controlify.gui.global_settings.title"))
         .save(() -> Controlify.instance().config().saveSafely())
         .category(
            ConfigCategory.createBuilder()
               .name(Component.translatable("controlify.gui.global_settings.title"))
               .option(
                  ButtonOption.createBuilder()
                     .name(Component.translatable("controlify.gui.open_issue_tracker"))
                     .action((screen, button) -> CUtil.openUri("https://github.com/isxander/controlify/issues"))
                     .build()
               )
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("controlify.gui.server_options"))
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.reach_around"))
                           .description(
                              state -> OptionDescription.createBuilder()
                                 .webpImage(screenshot("reach-around-placement.webp"))
                                 .text(new Component[]{Component.translatable("controlify.gui.reach_around.tooltip")})
                                 .text(new Component[]{Component.translatable("controlify.gui.reach_around.tooltip.parity").withStyle(ChatFormatting.GRAY)})
                                 .text(
                                    new Component[]{
                                       state == ReachAroundMode.EVERYWHERE
                                          ? Component.translatable("controlify.gui.reach_around.tooltip.warning").withStyle(ChatFormatting.RED)
                                          : Component.empty()
                                    }
                                 )
                                 .text(
                                    new Component[]{
                                       ServerPolicies.REACH_AROUND.getPolicy() == ServerPolicy.DISALLOWED
                                          ? Component.translatable("controlify.gui.server_controlled").withStyle(ChatFormatting.GOLD)
                                          : Component.empty()
                                    }
                                 )
                                 .build()
                           )
                           .binding(GlobalSettings.defaults().reachAround, () -> globalSettings.reachAround, v -> globalSettings.reachAround = v)
                           .controller(opt -> EnumControllerBuilder.create(opt).enumClass(ReachAroundMode.class).formatValue(mode -> {
                              return switch (ServerPolicies.REACH_AROUND.getPolicy()) {
                                 case UNSET, ALLOWED -> mode.getDisplayName();
                                 case DISALLOWED -> CommonComponents.OPTION_OFF;
                              };
                           }))
                           .available(ServerPolicies.REACH_AROUND.get())
                           .build()
                     )
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.allow_server_rumble"))
                           .description(
                              OptionDescription.createBuilder()
                                 .text(new Component[]{Component.translatable("controlify.gui.allow_server_rumble.tooltip")})
                                 .build()
                           )
                           .binding(
                              GlobalSettings.defaults().allowServerRumble, () -> globalSettings.allowServerRumble, v -> globalSettings.allowServerRumble = v
                           )
                           .controller(TickBoxControllerBuilder::create)
                           .addListener(
                              (opt, val) -> ControlifyApi.get()
                                 .getCurrentController()
                                 .flatMap(ControllerEntity::rumble)
                                 .ifPresent(rumble -> rumble.rumbleManager().clearEffects())
                           )
                           .build()
                     )
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.keyboard_movement"))
                           .description(
                              OptionDescription.createBuilder()
                                 .text(new Component[]{Component.translatable("controlify.gui.keyboard_movement.tooltip")})
                                 .build()
                           )
                           .binding(
                              GlobalSettings.defaults().alwaysKeyboardMovement,
                              () -> globalSettings.alwaysKeyboardMovement,
                              v -> globalSettings.alwaysKeyboardMovement = v
                           )
                           .controller(TickBoxControllerBuilder::create)
                           .build()
                     )
                     .option(
                        ButtonOption.createBuilder()
                           .name(Component.translatable("controlify.gui.add_server_to_analogue_move_whitelist"))
                           .description(
                              OptionDescription.createBuilder()
                                 .text(new Component[]{Component.translatable("controlify.gui.add_server_to_analogue_move_whitelist.tooltip")})
                                 .build()
                           )
                           .action((screen, button) -> {
                              ServerData server = Minecraft.getInstance().getCurrentServer();
                              if (server != null) {
                                 analogueMovementWhitelist.get().insertNewEntry().requestSet(server.ip);
                              }
                           })
                           .available(Minecraft.getInstance().getCurrentServer() != null)
                           .build()
                     )
                     .build()
               )
               .group(
                  (OptionGroup)Util.make(
                     () -> {
                        ListOption<String> list = ListOption.createBuilder()
                           .name(Component.translatable("controlify.gui.analogue_movement_whitelist"))
                           .description(
                              OptionDescription.createBuilder()
                                 .text(new Component[]{Component.translatable("controlify.gui.analogue_movement_whitelist.tooltip")})
                                 .build()
                           )
                           .binding(
                              GlobalSettings.defaults().analogueMovementWhitelist,
                              () -> globalSettings.analogueMovementWhitelist,
                              v -> globalSettings.analogueMovementWhitelist = v
                           )
                           .controller(StringControllerBuilder::create)
                           .initial("Server IP here")
                           .build();
                        analogueMovementWhitelist.set(list);
                        return list;
                     }
                  )
               )
               .group(
                  OptionGroup.createBuilder()
                     .name(Component.translatable("controlify.gui.miscellaneous"))
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.preferred_profile"))
                           .description(OptionDescription.of(new Component[]{Component.translatable("controlify.gui.preferred_profile.tooltip")}))
                           .binding(
                              GlobalSettings.defaults().preferredProfile,
                              () -> globalSettings.preferredProfile,
                              value -> globalSettings.preferredProfile = Math.max(0, value)
                           )
                           .controller(option -> IntegerFieldControllerBuilder.create(option).min(0))
                           .build()
                     )
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.ingame_button_guide_scale"))
                           .description(
                              val -> OptionDescription.createBuilder()
                                 .text(new Component[]{Component.literal("This setting is currently broken on 1.21.6+").withStyle(ChatFormatting.RED)})
                                 .text(new Component[]{Component.translatable("controlify.gui.ingame_button_guide_scale.tooltip")})
                                 .text(
                                    new Component[]{
                                       val != 1.0F
                                          ? Component.translatable("controlify.gui.ingame_button_guide_scale.tooltip.warning").withStyle(ChatFormatting.RED)
                                          : Component.empty()
                                    }
                                 )
                                 .build()
                           )
                           .binding(GlobalSettings.defaults().ingameButtonGuideScale, () -> 1.0F, v -> globalSettings.ingameButtonGuideScale = v)
                           .controller(
                              opt -> ((FloatSliderControllerBuilder)((FloatSliderControllerBuilder)FloatSliderControllerBuilder.create(opt).range(0.5F, 1.5F))
                                    .step(0.05F))
                                 .formatValue(v -> Component.literal(String.format("%.0f%%", v * 100.0F)))
                           )
                           .available(false)
                           .build()
                     )
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.ui_sounds"))
                           .description(
                              OptionDescription.createBuilder().text(new Component[]{Component.translatable("controlify.gui.ui_sounds.tooltip")}).build()
                           )
                           .binding(GlobalSettings.defaults().extraUiSounds, () -> globalSettings.extraUiSounds, v -> globalSettings.extraUiSounds = v)
                           .controller(TickBoxControllerBuilder::create)
                           .build()
                     )
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.out_of_focus_input"))
                           .description(
                              OptionDescription.createBuilder()
                                 .text(new Component[]{Component.translatable("controlify.gui.out_of_focus_input.tooltip")})
                                 .build()
                           )
                           .binding(GlobalSettings.defaults().outOfFocusInput, () -> globalSettings.outOfFocusInput, v -> globalSettings.outOfFocusInput = v)
                           .controller(TickBoxControllerBuilder::create)
                           .build()
                     )
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.notify_low_battery"))
                           .description(
                              OptionDescription.createBuilder()
                                 .text(new Component[]{Component.translatable("controlify.gui.notify_low_battery.tooltip")})
                                 .build()
                           )
                           .binding(GlobalSettings.defaults().notifyLowBattery, () -> globalSettings.notifyLowBattery, v -> globalSettings.notifyLowBattery = v)
                           .controller(TickBoxControllerBuilder::create)
                           .build()
                     )
                     .option(
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.mixed_input"))
                           .description(OptionDescription.of(new Component[]{Component.translatable("controlify.gui.mixed_input.tooltip")}))
                           .binding(GlobalSettings.defaults().mixedInput, () -> globalSettings.mixedInput, v -> globalSettings.mixedInput = v)
                           .controller(TickBoxControllerBuilder::create)
                           .build()
                     )
                     .optionIf(
                        SteamDeckUtil.IS_STEAM_DECK,
                        Option.createBuilder()
                           .name(Component.translatable("controlify.gui.use_enhanced_steam_deck_driver"))
                           .description(
                              OptionDescription.createBuilder()
                                 .text(new Component[]{Component.translatable("controlify.gui.use_enhanced_steam_deck_driver.tooltip")})
                                 .build()
                           )
                           .binding(
                              GlobalSettings.defaults().useEnhancedSteamDeckDriver,
                              () -> globalSettings.useEnhancedSteamDeckDriver,
                              v -> globalSettings.useEnhancedSteamDeckDriver = v
                           )
                           .controller(TickBoxControllerBuilder::create)
                           .flag(new OptionFlag[]{OptionFlag.GAME_RESTART})
                           .build()
                     )
                     .option(
                        ButtonOption.createBuilder()
                           .name(Component.translatable("controlify.gui.copy_debug_dump"))
                           .description(
                              OptionDescription.createBuilder().text(new Component[]{Component.translatable("controlify.gui.copy_debug_dump.tooltip")}).build()
                           )
                           .action((screen, btn) -> {
                              String dump = DebugDump.dumpDebug();
                              String formatted = "Here's my Controlify debug dump\n```\n%s\n```\n".formatted(dump).stripIndent();
                              Minecraft.getInstance().keyboardHandler.setClipboard(formatted);
                           })
                           .build()
                     )
                     .build()
               )
               .build()
         )
         .build()
         .generateScreen(parent);
   }

   private static Identifier screenshot(String filename) {
      return CUtil.rl("textures/screenshots/" + filename);
   }
}
