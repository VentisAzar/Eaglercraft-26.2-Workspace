package mezz.jei.fabric.chat;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import mezz.jei.common.chat.JeiChatItemLinkRecipeLookup;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;

public final class JeiInternalShowCommand {
   private JeiInternalShowCommand() {
   }

   public static void register() {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> dispatcher.register(
               (LiteralArgumentBuilder)ClientCommands.literal("jei_internal_show")
                  .then(ClientCommands.argument("link", StringArgumentType.greedyString()).executes(context -> {
                     String link = StringArgumentType.getString(context, "link");
                     return JeiChatItemLinkRecipeLookup.executeShowRecipeCommand(link);
                  }))
            )
         );
   }
}
