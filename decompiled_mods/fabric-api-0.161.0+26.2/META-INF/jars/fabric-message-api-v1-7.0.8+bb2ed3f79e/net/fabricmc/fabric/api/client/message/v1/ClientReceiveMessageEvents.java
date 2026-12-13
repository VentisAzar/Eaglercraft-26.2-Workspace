package net.fabricmc.fabric.api.client.message.v1;

import com.mojang.authlib.GameProfile;
import java.time.Instant;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.ChatType.Bound;
import org.jspecify.annotations.Nullable;

public final class ClientReceiveMessageEvents {
   public static final Event<ClientReceiveMessageEvents.AllowChat> ALLOW_CHAT = EventFactory.createArrayBacked(
      ClientReceiveMessageEvents.AllowChat.class, listeners -> (message, playerChatMessage, sender, boundChatType, timeStamp) -> {
         boolean allow = true;

         for (ClientReceiveMessageEvents.AllowChat listener : listeners) {
            allow &= listener.allowReceiveChatMessage(message, playerChatMessage, sender, boundChatType, timeStamp);
         }

         return allow;
      }
   );
   public static final Event<ClientReceiveMessageEvents.AllowGame> ALLOW_GAME = EventFactory.createArrayBacked(
      ClientReceiveMessageEvents.AllowGame.class, listeners -> (message, overlay) -> {
         boolean allow = true;

         for (ClientReceiveMessageEvents.AllowGame listener : listeners) {
            allow &= listener.allowReceiveGameMessage(message, overlay);
         }

         return allow;
      }
   );
   public static final Event<ClientReceiveMessageEvents.ModifyGame> MODIFY_GAME = EventFactory.createArrayBacked(
      ClientReceiveMessageEvents.ModifyGame.class, listeners -> (message, overlay) -> {
         for (ClientReceiveMessageEvents.ModifyGame listener : listeners) {
            message = listener.modifyReceivedGameMessage(message, overlay);
         }

         return message;
      }
   );
   public static final Event<ClientReceiveMessageEvents.Chat> CHAT = EventFactory.createArrayBacked(
      ClientReceiveMessageEvents.Chat.class, listeners -> (message, playerChatMessage, sender, boundChatType, timeStamp) -> {
         for (ClientReceiveMessageEvents.Chat listener : listeners) {
            listener.onReceiveChatMessage(message, playerChatMessage, sender, boundChatType, timeStamp);
         }
      }
   );
   public static final Event<ClientReceiveMessageEvents.Game> GAME = EventFactory.createArrayBacked(
      ClientReceiveMessageEvents.Game.class, listeners -> (message, overlay) -> {
         for (ClientReceiveMessageEvents.Game listener : listeners) {
            listener.onReceiveGameMessage(message, overlay);
         }
      }
   );
   public static final Event<ClientReceiveMessageEvents.ChatCanceled> CHAT_CANCELED = EventFactory.createArrayBacked(
      ClientReceiveMessageEvents.ChatCanceled.class, listeners -> (message, playerChatMessage, sender, boundChatType, timeStamp) -> {
         for (ClientReceiveMessageEvents.ChatCanceled listener : listeners) {
            listener.onReceiveChatMessageCanceled(message, playerChatMessage, sender, boundChatType, timeStamp);
         }
      }
   );
   public static final Event<ClientReceiveMessageEvents.GameCanceled> GAME_CANCELED = EventFactory.createArrayBacked(
      ClientReceiveMessageEvents.GameCanceled.class, listeners -> (message, overlay) -> {
         for (ClientReceiveMessageEvents.GameCanceled listener : listeners) {
            listener.onReceiveGameMessageCanceled(message, overlay);
         }
      }
   );

   private ClientReceiveMessageEvents() {
   }

   @FunctionalInterface
   public interface AllowChat {
      boolean allowReceiveChatMessage(Component var1, @Nullable PlayerChatMessage var2, @Nullable GameProfile var3, Bound var4, Instant var5);
   }

   @FunctionalInterface
   public interface AllowGame {
      boolean allowReceiveGameMessage(Component var1, boolean var2);
   }

   @FunctionalInterface
   public interface Chat {
      void onReceiveChatMessage(Component var1, @Nullable PlayerChatMessage var2, @Nullable GameProfile var3, Bound var4, Instant var5);
   }

   @FunctionalInterface
   public interface ChatCanceled {
      void onReceiveChatMessageCanceled(Component var1, @Nullable PlayerChatMessage var2, @Nullable GameProfile var3, Bound var4, Instant var5);
   }

   @FunctionalInterface
   public interface Game {
      void onReceiveGameMessage(Component var1, boolean var2);
   }

   @FunctionalInterface
   public interface GameCanceled {
      void onReceiveGameMessageCanceled(Component var1, boolean var2);
   }

   @FunctionalInterface
   public interface ModifyGame {
      Component modifyReceivedGameMessage(Component var1, boolean var2);
   }
}
