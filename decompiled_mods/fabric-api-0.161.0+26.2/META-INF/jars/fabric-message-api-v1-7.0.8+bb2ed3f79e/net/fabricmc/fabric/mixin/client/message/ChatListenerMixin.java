package net.fabricmc.fabric.mixin.client.message;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.authlib.GameProfile;
import java.time.Instant;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.ChatType.Bound;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatListener.class)
public abstract class ChatListenerMixin {
   @Inject(
      method = "showMessageToPlayer",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;getChat()Lnet/minecraft/client/gui/components/ChatComponent;", ordinal = 0),
      cancellable = true
   )
   private void fabric_onSignedChatMessage(
      Bound boundChatType,
      PlayerChatMessage message,
      Component decorated,
      GameProfile sender,
      boolean onlyShowSecureChat,
      Instant receptionTimestamp,
      CallbackInfoReturnable<Boolean> cir
   ) {
      this.fabric_onChatMessage(decorated, message, sender, boundChatType, receptionTimestamp, cir);
   }

   @Inject(
      method = "showMessageToPlayer",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;getChat()Lnet/minecraft/client/gui/components/ChatComponent;", ordinal = 1),
      cancellable = true
   )
   private void fabric_onFilteredSignedChatMessage(
      Bound boundChatType,
      PlayerChatMessage message,
      Component decorated,
      GameProfile sender,
      boolean onlyShowSecureChat,
      Instant receptionTimestamp,
      CallbackInfoReturnable<Boolean> cir
   ) {
      Component filtered = message.filterMask().applyWithFormatting(message.signedContent());
      if (filtered != null) {
         this.fabric_onChatMessage(boundChatType.decorate(filtered), message, sender, boundChatType, receptionTimestamp, cir);
      }
   }

   @Inject(method = "lambda$handleDisguisedChatMessage$0", at = @At("HEAD"), cancellable = true)
   private void fabric_onProfilelessChatMessage(Bound boundChatType, Component content, Instant receptionTimestamp, CallbackInfoReturnable<Boolean> cir) {
      this.fabric_onChatMessage(boundChatType.decorate(content), null, null, boundChatType, receptionTimestamp, cir);
   }

   @Unique
   private void fabric_onChatMessage(
      Component message,
      @Nullable PlayerChatMessage signedMessage,
      @Nullable GameProfile sender,
      Bound boundChatType,
      Instant receptionTimestamp,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (((ClientReceiveMessageEvents.AllowChat)ClientReceiveMessageEvents.ALLOW_CHAT.invoker())
         .allowReceiveChatMessage(message, signedMessage, sender, boundChatType, receptionTimestamp)) {
         ((ClientReceiveMessageEvents.Chat)ClientReceiveMessageEvents.CHAT.invoker())
            .onReceiveChatMessage(message, signedMessage, sender, boundChatType, receptionTimestamp);
      } else {
         ((ClientReceiveMessageEvents.ChatCanceled)ClientReceiveMessageEvents.CHAT_CANCELED.invoker())
            .onReceiveChatMessageCanceled(message, signedMessage, sender, boundChatType, receptionTimestamp);
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "handleSystemMessage", at = @At("HEAD"), cancellable = true)
   private void fabric_allowSystemMessage(Component _message, boolean remote, CallbackInfo ci, @Local(argsOnly = true) LocalRef<Component> message) {
      if (((ClientReceiveMessageEvents.AllowGame)ClientReceiveMessageEvents.ALLOW_GAME.invoker()).allowReceiveGameMessage((Component)message.get(), false)) {
         message.set(
            ((ClientReceiveMessageEvents.ModifyGame)ClientReceiveMessageEvents.MODIFY_GAME.invoker())
               .modifyReceivedGameMessage((Component)message.get(), false)
         );
         ((ClientReceiveMessageEvents.Game)ClientReceiveMessageEvents.GAME.invoker()).onReceiveGameMessage((Component)message.get(), false);
      } else {
         ((ClientReceiveMessageEvents.GameCanceled)ClientReceiveMessageEvents.GAME_CANCELED.invoker())
            .onReceiveGameMessageCanceled((Component)message.get(), false);
         ci.cancel();
      }
   }

   @Inject(method = "handleOverlay", at = @At("HEAD"), cancellable = true)
   private void fabric_allowOverlayMessage(Component _message, CallbackInfo ci, @Local(argsOnly = true) LocalRef<Component> message) {
      if (((ClientReceiveMessageEvents.AllowGame)ClientReceiveMessageEvents.ALLOW_GAME.invoker()).allowReceiveGameMessage((Component)message.get(), true)) {
         message.set(
            ((ClientReceiveMessageEvents.ModifyGame)ClientReceiveMessageEvents.MODIFY_GAME.invoker()).modifyReceivedGameMessage((Component)message.get(), true)
         );
         ((ClientReceiveMessageEvents.Game)ClientReceiveMessageEvents.GAME.invoker()).onReceiveGameMessage((Component)message.get(), true);
      } else {
         ((ClientReceiveMessageEvents.GameCanceled)ClientReceiveMessageEvents.GAME_CANCELED.invoker())
            .onReceiveGameMessageCanceled((Component)message.get(), true);
         ci.cancel();
      }
   }
}
