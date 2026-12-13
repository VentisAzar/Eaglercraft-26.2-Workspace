package de.cristelknight.cristellib;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class CristelLibFabric implements ModInitializer {
   public void onInitialize() {
      CristelLib.init();
      if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
         registerCommands();
      }
   }

   public static void registerCommands() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, registryAccess, environment) -> registerDumpPackCmd(dispatcher));
   }

   private static void registerDumpPackCmd(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)Commands.literal("dump_runtime_pack")
            .then(Commands.argument("outputPath", StringArgumentType.string()).executes(ctx -> dumpPack(ctx, StringArgumentType.getString(ctx, "outputPath"))))
      );
   }

   private static int dumpPack(CommandContext<CommandSourceStack> ctx, String outputPathStr) {
      CommandSourceStack source = (CommandSourceStack)ctx.getSource();

      try {
         Path path = Paths.get(outputPathStr);
         CristelLib.CONFIG_PACK.dumpToFolder(path);
         source.sendSuccess(() -> Component.literal("RuntimePack dumped to: " + path.toAbsolutePath()), false);
         return 1;
      } catch (Exception e) {
         source.sendFailure(Component.literal("Failed to dump RuntimePack: " + e.getMessage()));
         return 0;
      }
   }
}
