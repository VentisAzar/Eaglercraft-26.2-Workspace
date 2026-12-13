package com.lion.nyctophobia.fabric;

import com.lion.nyctophobia.client.NFog;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class NyctophobiaFabricClient implements ClientModInitializer {
   public void onInitializeClient() {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> dispatcher.register(
               (LiteralArgumentBuilder)ClientCommands.literal("nyctophobia")
                  .then(
                     ((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal("fog")
                              .then(ClientCommands.literal("on").executes(context -> set((FabricClientCommandSource)context.getSource(), true))))
                           .then(ClientCommands.literal("off").executes(context -> set((FabricClientCommandSource)context.getSource(), false))))
                        .executes(context -> {
                           NFog.toggle();
                           return report((FabricClientCommandSource)context.getSource());
                        })
                  )
            )
         );
   }

   private static int set(FabricClientCommandSource source, boolean value) {
      NFog.setEnabled(value);
      return report(source);
   }

   private static int report(FabricClientCommandSource source) {
      source.sendFeedback(NFog.feedback());
      return 1;
   }
}
