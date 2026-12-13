package com.lion.nyctophobia.fabric;

import com.lion.nyctophobia.Nyctophobia;
import net.fabricmc.api.ModInitializer;
import terrablender.api.TerraBlenderApi;

public class NyctophobiaFabric implements ModInitializer, TerraBlenderApi {
   public void onInitialize() {
      Nyctophobia.init();
   }

   public void onTerraBlenderInitialized() {
      Nyctophobia.onTerraBlenderInit();
   }
}
