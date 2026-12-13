package com.frikinjay.letmedespawn;

import com.frikinjay.almanac.AlmanacAPI;
import com.frikinjay.letmedespawn.command.LetMeDespawnCommands;
import com.frikinjay.letmedespawn.config.LetMeDespawnConfig;
import com.frikinjay.letmedespawn.platform.Services;

public class CommonClass {
   public static void init() {
      Constants.LOG.info("LetMeDespawn initializing on {} ({})", Services.PLATFORM.getPlatformName(), Services.PLATFORM.getEnvironmentName());
      Constants.config = LetMeDespawnConfig.load();
      AlmanacAPI.addCommandRegistration(LetMeDespawnCommands::register);
   }
}
