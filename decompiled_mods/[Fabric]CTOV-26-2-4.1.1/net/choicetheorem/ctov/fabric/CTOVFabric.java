package net.choicetheorem.ctov.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.choicetheorem.ctov.CTOV;
import net.choicetheorem.ctov.registry.fabric.CTOVConfigFabric;
import net.choicetheorem.ctov.registry.fabric.worldgen.WorldgenRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class CTOVFabric implements ModInitializer {
   public void onInitialize() {
      AutoConfig.register(CTOVConfigFabric.class, GsonConfigSerializer::new);
      CTOV.init();
      ServerLifecycleEvents.SERVER_STARTING.register(CTOV::registerstructure);
      WorldgenRegistry.register();
   }
}
