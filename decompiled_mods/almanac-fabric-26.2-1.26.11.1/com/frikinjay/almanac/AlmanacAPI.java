package com.frikinjay.almanac;

import com.frikinjay.almanac.platform.Services;
import com.mojang.brigadier.CommandDispatcher;
import java.nio.file.Path;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

public class AlmanacAPI {
   @Deprecated
   public static boolean pickedItems = false;

   public static void addCommandRegistration(Consumer<CommandDispatcher<CommandSourceStack>> registration) {
      Constants.COMMAND_REGISTRATIONS.add(registration);
   }

   public static Path getConfigDirectory() {
      return Services.PLATFORM.getConfigDirectory();
   }

   public static Path getWorldDataDirectory(MinecraftServer server) {
      return Services.PLATFORM.getWorldDataDirectory(server);
   }
}
