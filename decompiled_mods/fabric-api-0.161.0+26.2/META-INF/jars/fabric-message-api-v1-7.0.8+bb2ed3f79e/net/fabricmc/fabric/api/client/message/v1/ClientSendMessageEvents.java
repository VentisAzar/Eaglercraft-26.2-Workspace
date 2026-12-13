package net.fabricmc.fabric.api.client.message.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class ClientSendMessageEvents {
   public static final Event<ClientSendMessageEvents.AllowChat> ALLOW_CHAT = EventFactory.createArrayBacked(
      ClientSendMessageEvents.AllowChat.class, listeners -> message -> {
         for (ClientSendMessageEvents.AllowChat listener : listeners) {
            if (!listener.allowSendChatMessage(message)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ClientSendMessageEvents.AllowCommand> ALLOW_COMMAND = EventFactory.createArrayBacked(
      ClientSendMessageEvents.AllowCommand.class, listeners -> command -> {
         for (ClientSendMessageEvents.AllowCommand listener : listeners) {
            if (!listener.allowSendCommandMessage(command)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ClientSendMessageEvents.ModifyChat> MODIFY_CHAT = EventFactory.createArrayBacked(
      ClientSendMessageEvents.ModifyChat.class, listeners -> message -> {
         for (ClientSendMessageEvents.ModifyChat listener : listeners) {
            message = listener.modifySendChatMessage(message);
         }

         return message;
      }
   );
   public static final Event<ClientSendMessageEvents.ModifyCommand> MODIFY_COMMAND = EventFactory.createArrayBacked(
      ClientSendMessageEvents.ModifyCommand.class, listeners -> command -> {
         for (ClientSendMessageEvents.ModifyCommand listener : listeners) {
            command = listener.modifySendCommandMessage(command);
         }

         return command;
      }
   );
   public static final Event<ClientSendMessageEvents.Chat> CHAT = EventFactory.createArrayBacked(ClientSendMessageEvents.Chat.class, listeners -> message -> {
      for (ClientSendMessageEvents.Chat listener : listeners) {
         listener.onSendChatMessage(message);
      }
   });
   public static final Event<ClientSendMessageEvents.Command> COMMAND = EventFactory.createArrayBacked(
      ClientSendMessageEvents.Command.class, listeners -> command -> {
         for (ClientSendMessageEvents.Command listener : listeners) {
            listener.onSendCommandMessage(command);
         }
      }
   );
   public static final Event<ClientSendMessageEvents.ChatCanceled> CHAT_CANCELED = EventFactory.createArrayBacked(
      ClientSendMessageEvents.ChatCanceled.class, listeners -> message -> {
         for (ClientSendMessageEvents.ChatCanceled listener : listeners) {
            listener.onSendChatMessageCanceled(message);
         }
      }
   );
   public static final Event<ClientSendMessageEvents.CommandCanceled> COMMAND_CANCELED = EventFactory.createArrayBacked(
      ClientSendMessageEvents.CommandCanceled.class, listeners -> command -> {
         for (ClientSendMessageEvents.CommandCanceled listener : listeners) {
            listener.onSendCommandMessageCanceled(command);
         }
      }
   );

   private ClientSendMessageEvents() {
   }

   @FunctionalInterface
   public interface AllowChat {
      boolean allowSendChatMessage(String var1);
   }

   @FunctionalInterface
   public interface AllowCommand {
      boolean allowSendCommandMessage(String var1);
   }

   @FunctionalInterface
   public interface Chat {
      void onSendChatMessage(String var1);
   }

   @FunctionalInterface
   public interface ChatCanceled {
      void onSendChatMessageCanceled(String var1);
   }

   @FunctionalInterface
   public interface Command {
      void onSendCommandMessage(String var1);
   }

   @FunctionalInterface
   public interface CommandCanceled {
      void onSendCommandMessageCanceled(String var1);
   }

   @FunctionalInterface
   public interface ModifyChat {
      String modifySendChatMessage(String var1);
   }

   @FunctionalInterface
   public interface ModifyCommand {
      String modifySendCommandMessage(String var1);
   }
}
