package com.geckolib;

import com.geckolib.service.GeckoLibNetworking;
import net.fabricmc.api.ModInitializer;

public final class GeckoLib implements ModInitializer {
   public void onInitialize() {
      GeckoLibConstants.init();
      GeckoLibNetworking.init();
   }
}
