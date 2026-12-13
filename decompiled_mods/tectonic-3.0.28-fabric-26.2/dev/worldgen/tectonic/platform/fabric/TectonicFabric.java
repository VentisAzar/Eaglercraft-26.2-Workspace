package dev.worldgen.tectonic.platform.fabric;

import dev.worldgen.tectonic.Tectonic;
import dev.worldgen.tectonic.command.TectonicCommand;
import dev.worldgen.tectonic.config.ConfigState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;

public class TectonicFabric implements ModInitializer {
   public void onInitialize() {
      Tectonic.init();
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, context, selection) -> TectonicCommand.register(dispatcher));
      ResourceConditions.register(ConfigResourceCondition.TYPE);
      if (((ConfigState)Tectonic.CONFIG.getState()).enabled()) {
         ResourceLoader.registerBuiltinPack(
            Tectonic.id("tectonic"),
            (ModContainer)FabricLoader.getInstance().getModContainer("tectonic").get(),
            Component.literal("Tectonic"),
            PackActivationType.ALWAYS_ENABLED
         );
      }
   }
}
