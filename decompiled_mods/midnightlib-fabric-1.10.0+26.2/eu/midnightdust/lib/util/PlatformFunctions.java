package eu.midnightdust.lib.util;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;

public class PlatformFunctions {
   public static String getPlatformName() {
      return "fabric";
   }

   public static Path getConfigDirectory() {
      return FabricLoader.getInstance().getConfigDir();
   }

   public static boolean isClientEnv() {
      return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
   }

   public static boolean isModLoaded(String modid) {
      return FabricLoader.getInstance().isModLoaded(modid);
   }

   public static void registerCommand(LiteralArgumentBuilder<CommandSourceStack> command) {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, dedicated, registrationEnvironment) -> dispatcher.register(command));
   }
}
