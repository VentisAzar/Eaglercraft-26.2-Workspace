package de.cristelknight.cristellib.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import de.cristelknight.cristellib.config.client.ScreenBuilder;
import de.cristelknight.cristellib.platform.Services;
import de.cristelknight.cristellib.util.Util;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class CristelLibFabricClient implements ClientModInitializer {
   private static boolean shouldOpenScreen = false;
   private static Screen pending = null;

   public void onInitializeClient() {
      registerClientCommands();
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         if (shouldOpenScreen) {
            shouldOpenScreen = false;
            if (pending != null) {
               client.setScreenAndShow(pending);
            }

            pending = null;
         }
      });
   }

   private static void registerClientCommands() {
      ClientCommandRegistrationCallback.EVENT.register((ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> registerOpenScreenCmd(dispatcher));
   }

   private static void registerOpenScreenCmd(CommandDispatcher<FabricClientCommandSource> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)ClientCommands.literal("cristellib_screen")
            .then(
               ClientCommands.argument("mod_id", StringArgumentType.string())
                  .suggests(new CristelLibFabricClient.ScreenSuggestionProvider())
                  .executes(ctx -> showScreen(ctx, StringArgumentType.getString(ctx, "mod_id")))
            )
      );
   }

   private static int showScreen(CommandContext<FabricClientCommandSource> ctx, String modId) {
      FabricClientCommandSource source = (FabricClientCommandSource)ctx.getSource();
      if (!Util.isClothConfigLoaded()) {
         source.sendError(Component.literal("Cloth Config is not installed!"));
         return 0;
      }

      if (!Services.MOD_LOADING.isModLoaded(modId)) {
         source.sendError(Component.literal("Mod: " + modId + " is not installed!"));
         return 0;
      }

      pending = new ScreenBuilder(modId).create(null);
      if (pending != null) {
         shouldOpenScreen = true;
      }

      if (!shouldOpenScreen) {
         source.sendError(Component.literal("Mod: " + modId + " has no (enabled) screen!"));
         return 0;
      } else {
         source.sendFeedback(Component.literal("Opened screen for " + modId));
         return 1;
      }
   }

   private static class ScreenSuggestionProvider implements SuggestionProvider<FabricClientCommandSource> {
      public CompletableFuture<Suggestions> getSuggestions(CommandContext<FabricClientCommandSource> context, SuggestionsBuilder builder) {
         for (String screen : ScreenBuilder.allModsWithScreen()) {
            builder.suggest(screen);
         }

         return builder.buildFuture();
      }
   }
}
