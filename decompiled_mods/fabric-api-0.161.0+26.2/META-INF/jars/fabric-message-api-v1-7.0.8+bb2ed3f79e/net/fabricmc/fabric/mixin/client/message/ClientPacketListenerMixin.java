package net.fabricmc.fabric.mixin.client.message;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientPacketListener.class, priority = 800)
public abstract class ClientPacketListenerMixin {
   @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
   private void fabric_allowSendChatMessage(String _content, CallbackInfo ci, @Local(argsOnly = true) LocalRef<String> content) {
      if (((ClientSendMessageEvents.AllowChat)ClientSendMessageEvents.ALLOW_CHAT.invoker()).allowSendChatMessage((String)content.get())) {
         content.set(((ClientSendMessageEvents.ModifyChat)ClientSendMessageEvents.MODIFY_CHAT.invoker()).modifySendChatMessage((String)content.get()));
         ((ClientSendMessageEvents.Chat)ClientSendMessageEvents.CHAT.invoker()).onSendChatMessage((String)content.get());
      } else {
         ((ClientSendMessageEvents.ChatCanceled)ClientSendMessageEvents.CHAT_CANCELED.invoker()).onSendChatMessageCanceled((String)content.get());
         ci.cancel();
      }
   }

   @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
   private void fabric_allowSendCommandMessage(String _command, CallbackInfo ci, @Local(argsOnly = true) LocalRef<String> command) {
      if (((ClientSendMessageEvents.AllowCommand)ClientSendMessageEvents.ALLOW_COMMAND.invoker()).allowSendCommandMessage((String)command.get())) {
         command.set(((ClientSendMessageEvents.ModifyCommand)ClientSendMessageEvents.MODIFY_COMMAND.invoker()).modifySendCommandMessage((String)command.get()));
         ((ClientSendMessageEvents.Command)ClientSendMessageEvents.COMMAND.invoker()).onSendCommandMessage((String)command.get());
      } else {
         ((ClientSendMessageEvents.CommandCanceled)ClientSendMessageEvents.COMMAND_CANCELED.invoker()).onSendCommandMessageCanceled((String)command.get());
         ci.cancel();
      }
   }
}
