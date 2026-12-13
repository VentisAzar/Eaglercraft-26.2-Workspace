package com.frikinjay.almanac;

import com.frikinjay.almanac.command.ReloadCommand;
import com.frikinjay.almanac.config.AlmanacConfig;
import com.mojang.brigadier.CommandDispatcher;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;

public class CommonClass {
   public static void init() {
      AlmanacConfig.init();
      AlmanacAPI.addCommandRegistration(ReloadCommand::register);
      Constants.LOG.info("Almanac initialized");
   }

   public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
      for (Consumer<CommandDispatcher<CommandSourceStack>> registration : Constants.COMMAND_REGISTRATIONS) {
         registration.accept(dispatcher);
      }
   }
}
