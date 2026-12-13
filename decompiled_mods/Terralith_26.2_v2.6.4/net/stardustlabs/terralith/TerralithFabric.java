package net.stardustlabs.terralith;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.loader.api.FabricLoader;
import net.stardustlabs.terralith.config.ConfigHandler;

public class TerralithFabric implements ModInitializer {
   public void onInitialize() {
      ConfigHandler.load(FabricLoader.getInstance().getConfigDir());
      ResourceConditions.register(ConfigResourceCondition.TYPE);
   }
}
