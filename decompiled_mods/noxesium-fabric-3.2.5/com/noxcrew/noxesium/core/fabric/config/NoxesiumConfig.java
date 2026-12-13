package com.noxcrew.noxesium.core.fabric.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.api.util.BooleanOrDefault;
import com.noxcrew.noxesium.core.feature.GuiConstraints;
import com.noxcrew.noxesium.core.feature.GuiElement;
import com.noxcrew.noxesium.core.feature.MapLocation;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.permissions.Permissions;

public class NoxesiumConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public boolean resetToggleKeys = false;
   public BooleanOrDefault renderMapsInUi = BooleanOrDefault.DEFAULT;
   public boolean showGameTimeOverlay = false;
   public boolean enableQibSystemDebugging = false;
   public boolean dumpIncomingPackets = false;
   public boolean dumpOutgoingPackets = false;
   public boolean printPacketExceptions = false;
   public boolean debugScoreboardTeams = false;
   public boolean showCullingBoxes = false;
   public MapLocation mapUiLocation = MapLocation.TOP;
   public double bossBarPosition = 0.0;
   public double scoreboardPosition = 0.0;
   public double mapPosition = -1.0;
   private Map<GuiElement, Double> scales;

   public boolean showQibSystemDebugging() {
      return this.hasOperatorPermissions() && this.enableQibSystemDebugging;
   }

   public boolean showCullingBoxes() {
      return this.hasOperatorPermissions() && this.showCullingBoxes;
   }

   public boolean hasOperatorPermissions() {
      return Minecraft.getInstance().player != null && Minecraft.getInstance().player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
   }

   public Map<GuiElement, Double> getScales() {
      if (this.scales == null) {
         this.scales = new HashMap<>();
         if (this.mapUiLocation.isBottom()) {
            this.mapPosition = 1.0;
         }
      }

      return this.scales;
   }

   public double getScale(GuiElement element) {
      Double rawValue = this.getScales().getOrDefault(element, 1.0);
      Optional<Map<GuiElement, GuiConstraints>> map = GameComponents.getInstance().noxesium$getOptionalComponent(CommonGameComponentTypes.GUI_CONSTRAINTS);
      if (map.isPresent()) {
         GuiConstraints constraints = map.get().get(element);
         if (constraints != null) {
            double value = rawValue * constraints.scalar();
            return Math.clamp(value, constraints.minValue(), constraints.maxValue());
         }
      }

      return Math.clamp(rawValue, 0.001, 100.0);
   }

   public boolean shouldRenderMapsInUi() {
      Boolean showMapUi = (Boolean)GameComponents.getInstance().noxesium$getComponent(CommonGameComponentTypes.SHOW_MAP_IN_UI);
      if (Objects.equals(showMapUi, false)) {
         return false;
      } else {
         return this.renderMapsInUi != BooleanOrDefault.DEFAULT ? this.renderMapsInUi == BooleanOrDefault.TRUE : showMapUi != null && showMapUi;
      }
   }

   public static NoxesiumConfig load() {
      Path file = getConfigFile();
      if (Files.exists(file)) {
         try (FileReader reader = new FileReader(file.toFile())) {
            return (NoxesiumConfig)GSON.fromJson(reader, NoxesiumConfig.class);
         } catch (Exception x) {
            x.printStackTrace();
         }
      }

      return new NoxesiumConfig();
   }

   public void save() {
      try {
         Files.writeString(getConfigFile(), GSON.toJson(this));
      } catch (Exception x) {
         x.printStackTrace();
      }
   }

   public static Path getConfigFile() {
      return FabricLoader.getInstance().getConfigDir().resolve("noxesium-config.json");
   }
}
