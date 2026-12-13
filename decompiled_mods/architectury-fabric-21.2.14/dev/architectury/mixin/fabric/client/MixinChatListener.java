package dev.architectury.mixin.fabric.client;

import com.mojang.authlib.GameProfile;
import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.events.client.ClientChatEvent;
import dev.architectury.event.events.client.ClientSystemMessageEvent;
import java.util.Objects;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.ChatType.Bound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(ChatListener.class)
public class MixinChatListener {
   @Unique
   Bound boundChatType;
   @Unique
   private ThreadLocal<Component> cancelNextChat = new ThreadLocal<>();
   @Unique
   private ThreadLocal<Component> cancelNextSystem = new ThreadLocal<>();

   @Inject(method = "handlePlayerChatMessage", at = @At(value = "INVOKE", target = "Ljava/time/Instant;now()Ljava/time/Instant;"))
   private void handlePlayerChatMessage(PlayerChatMessage playerChatMessage, GameProfile gameProfile, Bound bound, CallbackInfo ci) {
      this.boundChatType = bound;
   }

   @ModifyVariable(
      method = "handlePlayerChatMessage",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/PlayerChatMessage;signature()Lnet/minecraft/network/chat/MessageSignature;")
   )
   private Component modifyMessage(Component value) {
      this.cancelNextChat.remove();
      CompoundEventResult<Component> process = ClientChatEvent.RECEIVED.invoker().process(this.boundChatType, value);
      this.boundChatType = null;
      if (process.isPresent()) {
         if (process.isFalse()) {
            this.cancelNextChat.set(value);
         } else if (process.object() != null) {
            return process.object();
         }
      }

      return value;
   }

   @Inject(
      method = "handlePlayerChatMessage",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/chat/ChatListener;handleMessage(Lnet/minecraft/network/chat/MessageSignature;Ljava/util/function/BooleanSupplier;)V"
      ),
      cancellable = true,
      locals = LocalCapture.CAPTURE_FAILHARD
   )
   private void handleChatPre(
      PlayerChatMessage playerChatMessage,
      GameProfile gameProfile,
      Bound bound,
      CallbackInfo ci,
      boolean onlyShowSecureChat,
      PlayerChatMessage filtered,
      Component component
   ) {
      if (Objects.equals(this.cancelNextChat.get(), component)) {
         ci.cancel();
      }

      this.cancelNextChat.remove();
   }

   @ModifyVariable(method = "handleSystemMessage", at = @At("HEAD"), argsOnly = true)
   private Component modifySystemMessage(Component message) {
      this.cancelNextSystem.remove();
      CompoundEventResult<Component> process = ClientSystemMessageEvent.RECEIVED.invoker().process(message);
      if (process.isPresent()) {
         if (process.isFalse()) {
            this.cancelNextSystem.set(message);
         } else if (process.object() != null) {
            return process.object();
         }
      }

      return message;
   }

   @Inject(
      method = "handleSystemMessage",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;hideMatchedNames()Lnet/minecraft/client/OptionInstance;"),
      cancellable = true
   )
   private void handleSystemMessage(Component component, boolean bl, CallbackInfo ci) {
      if (Objects.equals(this.cancelNextSystem.get(), component)) {
         ci.cancel();
      }

      this.cancelNextSystem.remove();
   }
}
