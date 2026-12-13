package dev.worldgen.tectonic.client;

import dev.worldgen.apollib.client.gui.ApollibConfigScreen;
import dev.worldgen.apollib.client.gui.element.ApollibRowHelper;
import dev.worldgen.apollib.client.gui.element.ApollibSlider;
import dev.worldgen.apollib.client.gui.element.ApollibRowHelper.Builder;
import dev.worldgen.apollib.client.gui.element.ApollibSlider.SliderConfig;
import dev.worldgen.tectonic.Tectonic;
import dev.worldgen.tectonic.client.gui.PresetSelectorScreen;
import dev.worldgen.tectonic.config.ConfigState;
import dev.worldgen.tectonic.config.object.NoiseState;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreenBuilder {
   public static Screen build(Screen parent) {
      Minecraft minecraft = Minecraft.getInstance();
      return new ApollibConfigScreen(
         "tectonic",
         parent,
         Tectonic.CONFIG,
         helper -> {
            helper.addBig(
               Button.builder(helper.text("view_presets"), button -> minecraft.gui.setScreen(new PresetSelectorScreen(helper.screen()))).width(310).build()
            );
            helper.spacer();
            addButtons(helper);
         }
      );
   }

   private static void addButtons(ApollibRowHelper helper) {
      ConfigState state = (ConfigState)helper.screen().modifiedState;
      ConfigState.General general = state.general;
      ConfigState.GlobalTerrain globalTerrain = state.globalTerrain;
      ConfigState.Continents continents = state.continents;
      ConfigState.Islands islands = state.islands;
      ConfigState.Oceans oceans = state.oceans;
      ConfigState.Biomes biomes = state.biomes;
      ConfigState.Caves caves = state.caves;
      ConfigState.Experimental experimental = state.experimental;
      alignLeft(helper.singleLineText("general")).format(ChatFormatting.BOLD).addBig();
      helper.booleanButton("mod_enabled", bool -> general.modEnabled = bool, general.modEnabled).withTooltip(true).addBig();
      helper.intSlider("snow_start_offset", 0, 256, 1, value -> general.snowStartOffset = value.intValue(), general.snowStartOffset).withTooltip(128).addBig();
      helper.spacer();
      alignLeft(helper.singleLineText("global_terrain")).format(ChatFormatting.BOLD).addBig();
      helper.intSlider("min_y", -2032, -64, 16, value -> globalTerrain.heightLimits.minY = value.intValue(), globalTerrain.heightLimits.minY)
         .withTooltip(ConfigState.GlobalTerrain.HEIGHT_LIMITS.minY)
         .addSmall();
      helper.intSlider("max_y", 256, 2032, 16, value -> globalTerrain.heightLimits.maxY = value.intValue(), globalTerrain.heightLimits.maxY)
         .withTooltip(ConfigState.GlobalTerrain.HEIGHT_LIMITS.maxY)
         .addSmall();
      helper.doubleSlider("vertical_scale", 0.1F, 15.0F, 0.125F, value -> globalTerrain.verticalScale = value.floatValue(), (float)globalTerrain.verticalScale)
         .withTooltip(1.125)
         .addBig();
      helper.doubleSlider("elevation_boost", 0.0F, 1.0F, 0.01F, value -> globalTerrain.elevationBoost = value.floatValue(), (float)globalTerrain.elevationBoost)
         .withTooltip(0.0)
         .addBig();
      helper.booleanButton("ultrasmooth", bool -> globalTerrain.ultrasmooth = bool, globalTerrain.ultrasmooth).withTooltip(false).addBig();
      helper.spacer();
      alignLeft(helper.singleLineText("continents")).format(ChatFormatting.BOLD).addBig();
      helper.doubleSlider("ocean_offset", -2.0F, 0.0F, 0.05F, value -> continents.oceanOffset = value.floatValue(), (float)continents.oceanOffset)
         .withTooltip(-0.8)
         .addBig();
      helper.doubleSlider("continents_scale", 0.01F, 1.0F, 0.01F, value -> continents.continentsScale = value.floatValue(), (float)continents.continentsScale)
         .withTooltip(0.13)
         .addBig();
      helper.doubleSlider("erosion_scale", 0.01F, 1.0F, 0.01F, value -> continents.erosionScale = value.floatValue(), (float)continents.erosionScale)
         .withTooltip(0.25)
         .addBig();
      helper.doubleSlider("ridge_scale", 0.01F, 2.0F, 0.01F, value -> continents.ridgeScale = value.floatValue(), (float)continents.ridgeScale)
         .withTooltip(0.25)
         .addBig();
      helper.doubleSlider("flat_terrain_skew", -1.0F, 1.0F, 0.05F, value -> continents.flatTerrainSkew = value.floatValue(), (float)continents.flatTerrainSkew)
         .withTooltip(0.1)
         .addBig();
      helper.booleanButton("underground_rivers", bool -> continents.undergroundRivers = bool, continents.undergroundRivers).withTooltip(true).addBig();
      helper.booleanButton("river_lanterns", bool -> continents.riverLanterns = bool, continents.riverLanterns).withTooltip(true).addBig();
      helper.booleanButton("river_ice", bool -> continents.riverIce = bool, continents.riverIce).withTooltip(false).addBig();
      helper.booleanButton("rolling_hills", bool -> continents.rollingHills = bool, continents.rollingHills).withTooltip(true).addBig();
      helper.booleanButton("jungle_pillars", bool -> continents.junglePillars = bool, continents.junglePillars).withTooltip(true).addBig();
      helper.spacer();
      alignLeft(helper.singleLineText("islands")).format(ChatFormatting.BOLD).addBig();
      helper.booleanButton("islands_enabled", bool -> islands.enabled = bool, islands.enabled).withTooltip(true).addBig();
      addNoise(helper, "noise", state.islands.noise, ConfigState.Islands.NOISE);
      helper.spacer();
      alignLeft(helper.singleLineText("oceans")).format(ChatFormatting.BOLD).addBig();
      helper.doubleSlider("ocean_depth", -10.0F, -0.05F, 0.01F, value -> oceans.oceanDepth = value.floatValue(), (float)oceans.oceanDepth)
         .withTooltip(-0.22)
         .addBig();
      helper.doubleSlider("deep_ocean_depth", -10.0F, -0.05F, 0.01F, value -> oceans.deepOceanDepth = value.floatValue(), (float)oceans.deepOceanDepth)
         .withTooltip(-0.45)
         .addBig();
      helper.intSlider("monument_offset", -60, 0, 1, value -> oceans.monumentOffset = value.intValue(), oceans.monumentOffset).withTooltip(-30).addBig();
      helper.booleanButton("remove_frozen_ocean_ice", bool -> oceans.removeFrozenOceanIce = bool, oceans.removeFrozenOceanIce).withTooltip(false).addBig();
      helper.spacer();
      alignLeft(helper.singleLineText("biome_noises")).format(ChatFormatting.BOLD).addBig();
      alignLeft(helper.singleLineText("temperature")).format(ChatFormatting.GRAY).addBig();
      addNoise(helper, "temperature", biomes.temperature, NoiseState.create());
      alignLeft(helper.singleLineText("vegetation")).format(ChatFormatting.GRAY).addBig();
      addNoise(helper, "vegetation", biomes.vegetation, NoiseState.create());
      helper.spacer();
      alignLeft(helper.singleLineText("caves")).format(ChatFormatting.BOLD).addBig();
      helper.doubleSlider("depth_cutoff_start", -0.1F, 1.0F, 0.1F, value -> caves.depthCutoffStart = value.floatValue(), (float)caves.depthCutoffStart)
         .withTooltip(0.1)
         .addBig();
      helper.doubleSlider("depth_cutoff_size", 0.0F, 1.0F, 0.1F, value -> caves.depthCutoffSize = value.floatValue(), (float)caves.depthCutoffSize)
         .withTooltip(0.1)
         .addBig();
      helper.booleanButton("cheese_enabled", bool -> caves.cheeseEnabled = bool, caves.cheeseEnabled).withTooltip(true).addSmall();
      helper.doubleSlider("cheese_additive", -0.5F, 0.5F, 0.01F, value -> caves.cheeseAdditive = value.floatValue(), (float)caves.cheeseAdditive)
         .withTooltip(0.27)
         .addSmall();
      helper.booleanButton("noodle_enabled", bool -> caves.noodleEnabled = bool, caves.noodleEnabled).withTooltip(true).addSmall();
      helper.doubleSlider("noodle_additive", -0.25F, 0.25F, 0.025F, value -> caves.noodleAdditive = value.floatValue(), (float)caves.noodleAdditive)
         .withTooltip(-0.075)
         .addSmall();
      helper.booleanButton("spaghetti_enabled", bool -> caves.spaghettiEnabled = bool, caves.spaghettiEnabled).withTooltip(true).addBig();
      helper.booleanButton("carvers_enabled", bool -> caves.carversEnabled = bool, caves.carversEnabled).withTooltip(true).addBig();
      helper.booleanButton("lava_tunnels", bool -> globalTerrain.lavaTunnels = bool, globalTerrain.lavaTunnels).withTooltip(true).addBig();
      helper.booleanButton("ore_fix", bool -> caves.oreFix = bool, caves.oreFix).withTooltip(false).addBig();
      helper.spacer();
      alignLeft(helper.singleLineText("experimental")).format(ChatFormatting.BOLD).addBig();
      alignLeft(helper.singleLineText("alternate_noise_scaling")).format(ChatFormatting.GRAY).withTooltip(false).addBig();
      helper.booleanButton("alternate_erosion_scaling", bool -> experimental.alternateErosionScaling = bool, experimental.alternateErosionScaling).addSmall();
      helper.booleanButton("alternate_continents_scaling", bool -> experimental.alternateContinentsScaling = bool, experimental.alternateContinentsScaling)
         .addSmall();
      alignLeft(helper.singleLineText("terrain_changes")).format(ChatFormatting.GRAY).addBig();
      helper.booleanButton("improved_jungle_pillars", bool -> experimental.improvedJunglePillars = bool, experimental.improvedJunglePillars)
         .withTooltip(false)
         .addSmall();
   }

   public static void addNoise(ApollibRowHelper helper, String name, NoiseState state, NoiseState defaultState) {
      LinearLayout layout = LinearLayout.horizontal().spacing(5);
      layout.addChild(slider(helper, name, "scale", 0.0F, 1.0F, 0.01F, value -> state.scale = value.floatValue(), state.scale, defaultState.scale));
      layout.addChild(
         slider(helper, name, "multiplier", 0.0F, 5.0F, 0.1F, value -> state.multiplier = value.floatValue(), state.multiplier, defaultState.multiplier)
      );
      layout.addChild(slider(helper, name, "offset", -1.0F, 1.0F, 0.05F, value -> state.offset = value.floatValue(), state.offset, defaultState.offset));
      helper.wrapped().addChild(layout, 2);
   }

   private static ApollibSlider slider(
      ApollibRowHelper helper, String name, String suffix, float min, float max, float step, Consumer<Float> setter, double getter, double base
   ) {
      ApollibSlider slider = new ApollibSlider(helper.option(suffix), new SliderConfig(min, max, step, (float)getter), setter);
      slider.setWidth(100);
      slider.setTooltip(
         Tooltip.create(
            helper.option(name + "_" + suffix + ".tooltip")
               .append(CommonComponents.NEW_LINE)
               .append(Component.translatable("config.apollib.default"))
               .append(Component.literal(String.valueOf(base)).withStyle(ChatFormatting.YELLOW))
         )
      );
      return slider;
   }

   private static Builder<StringWidget> alignLeft(Builder<StringWidget> builder) {
      return builder;
   }
}
