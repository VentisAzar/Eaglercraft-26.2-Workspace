package com.frikinjay.almanac.command;

import com.frikinjay.almanac.Constants;
import com.frikinjay.almanac.config.AlmanacConfig;
import com.frikinjay.almanac.config.ConfigManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

public class ReloadCommand {
   private static final String PLATFORM_CONFIG = "almanac-platform";

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("almanac")
               .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_ADMIN)))
            .then(
               ((LiteralArgumentBuilder)Commands.literal("reload")
                     .then(
                        Commands.argument("config", StringArgumentType.string()).suggests(ReloadCommand::suggestConfigs).executes(ReloadCommand::reloadConfig)
                     ))
                  .executes(ReloadCommand::listConfigs)
            )
      );
   }

   private static CompletableFuture<Suggestions> suggestConfigs(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
      String remaining = builder.getRemaining().toLowerCase();
      if ("almanac-platform".toLowerCase().startsWith(remaining)) {
         builder.suggest("almanac-platform");
      }

      ConfigManager.getConfigEntryNames().stream().filter(config -> config.toLowerCase().startsWith(remaining)).forEach(builder::suggest);
      return builder.buildFuture();
   }

   private static int listConfigs(CommandContext<CommandSourceStack> context) {
      ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal("Available configs:"), false);
      ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal("- almanac-platform (item blacklist & NBT toggle)"), false);
      ConfigManager.getConfigEntryNames()
         .forEach(configName -> ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal("- " + configName), false));
      return 1;
   }

   private static int reloadConfig(CommandContext<CommandSourceStack> context) {
      String configName = StringArgumentType.getString(context, "config");
      if ("almanac-platform".equals(configName)) {
         try {
            AlmanacConfig.reload();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal("Reloaded platform config (item blacklist cache cleared)"), true);
            return 1;
         } catch (Exception e) {
            Constants.LOG.error("Error reloading platform config", e);
            ((CommandSourceStack)context.getSource()).sendFailure(Component.literal("Error reloading platform config. Check the server logs for details."));
            return 0;
         }
      } else {
         try {
            ConfigManager.reloadConfig(configName);
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal("Reloaded and repopulated config: " + configName), true);
            return 1;
         } catch (Exception e) {
            Constants.LOG.error("Error reloading config: {}", configName, e);
            ((CommandSourceStack)context.getSource())
               .sendFailure(Component.literal("Error reloading config: " + configName + ". Check the server logs for details."));
            return 0;
         }
      }
   }
}
