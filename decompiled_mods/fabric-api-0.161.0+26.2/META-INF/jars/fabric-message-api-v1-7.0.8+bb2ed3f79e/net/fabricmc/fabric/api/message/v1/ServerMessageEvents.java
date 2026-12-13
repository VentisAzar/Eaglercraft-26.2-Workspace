package net.fabricmc.fabric.api.message.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.ChatType.Bound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class ServerMessageEvents {
   public static final Event<ServerMessageEvents.AllowChatMessage> ALLOW_CHAT_MESSAGE = EventFactory.createArrayBacked(
      ServerMessageEvents.AllowChatMessage.class, handlers -> (message, sender, boundChatType) -> {
         for (ServerMessageEvents.AllowChatMessage handler : handlers) {
            if (!handler.allowChatMessage(message, sender, boundChatType)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ServerMessageEvents.AllowGameMessage> ALLOW_GAME_MESSAGE = EventFactory.createArrayBacked(
      ServerMessageEvents.AllowGameMessage.class, handlers -> (server, message, overlay) -> {
         for (ServerMessageEvents.AllowGameMessage handler : handlers) {
            if (!handler.allowGameMessage(server, message, overlay)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ServerMessageEvents.AllowCommandMessage> ALLOW_COMMAND_MESSAGE = EventFactory.createArrayBacked(
      ServerMessageEvents.AllowCommandMessage.class, handlers -> (message, source, boundChatType) -> {
         for (ServerMessageEvents.AllowCommandMessage handler : handlers) {
            if (!handler.allowCommandMessage(message, source, boundChatType)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ServerMessageEvents.ChatMessage> CHAT_MESSAGE = EventFactory.createArrayBacked(
      ServerMessageEvents.ChatMessage.class, handlers -> (message, sender, boundChatType) -> {
         for (ServerMessageEvents.ChatMessage handler : handlers) {
            handler.onChatMessage(message, sender, boundChatType);
         }
      }
   );
   public static final Event<ServerMessageEvents.GameMessage> GAME_MESSAGE = EventFactory.createArrayBacked(
      ServerMessageEvents.GameMessage.class, handlers -> (server, message, overlay) -> {
         for (ServerMessageEvents.GameMessage handler : handlers) {
            handler.onGameMessage(server, message, overlay);
         }
      }
   );
   public static final Event<ServerMessageEvents.CommandMessage> COMMAND_MESSAGE = EventFactory.createArrayBacked(
      ServerMessageEvents.CommandMessage.class, handlers -> (message, source, boundChatType) -> {
         for (ServerMessageEvents.CommandMessage handler : handlers) {
            handler.onCommandMessage(message, source, boundChatType);
         }
      }
   );

   private ServerMessageEvents() {
   }

   @FunctionalInterface
   public interface AllowChatMessage {
      boolean allowChatMessage(PlayerChatMessage var1, ServerPlayer var2, Bound var3);
   }

   @FunctionalInterface
   public interface AllowCommandMessage {
      boolean allowCommandMessage(PlayerChatMessage var1, CommandSourceStack var2, Bound var3);
   }

   @FunctionalInterface
   public interface AllowGameMessage {
      boolean allowGameMessage(MinecraftServer var1, Component var2, boolean var3);
   }

   @FunctionalInterface
   public interface ChatMessage {
      void onChatMessage(PlayerChatMessage var1, ServerPlayer var2, Bound var3);
   }

   @FunctionalInterface
   public interface CommandMessage {
      void onCommandMessage(PlayerChatMessage var1, CommandSourceStack var2, Bound var3);
   }

   @FunctionalInterface
   public interface GameMessage {
      void onGameMessage(MinecraftServer var1, Component var2, boolean var3);
   }
}
