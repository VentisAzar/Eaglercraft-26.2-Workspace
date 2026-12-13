package dev.architectury.mixin.fabric.client;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientChatEvent;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientRecipeUpdateEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookRemovePacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.world.item.crafting.RecipeAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListener extends ClientCommonPacketListenerImpl {
   @Shadow
   private ClientLevel level;
   @Unique
   private LocalPlayer tmpPlayer;

   @Shadow
   public abstract RecipeAccess recipes();

   protected MixinClientPacketListener(Minecraft minecraft, Connection connection, CommonListenerCookie commonListenerCookie) {
      super(minecraft, connection, commonListenerCookie);
   }

   @Inject(method = "handleLogin", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;setServerRenderDistance(I)V", shift = Shift.AFTER))
   private void handleLogin(ClientboundLoginPacket packet, CallbackInfo ci) {
      ClientPlayerEvent.CLIENT_PLAYER_JOIN.invoker().join(this.minecraft.player);
   }

   @Inject(method = "handleRespawn", at = @At("HEAD"))
   private void handleRespawnPre(ClientboundRespawnPacket packet, CallbackInfo ci) {
      this.tmpPlayer = this.minecraft.player;
   }

   @Inject(
      method = "handleRespawn",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addEntity(Lnet/minecraft/world/entity/Entity;)V")
   )
   private void handleRespawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
      ClientPlayerEvent.CLIENT_PLAYER_RESPAWN.invoker().respawn(this.tmpPlayer, this.minecraft.player);
      this.tmpPlayer = null;
   }

   @Inject(method = "handleUpdateRecipes", at = @At("RETURN"))
   private void handleUpdateRecipes(ClientboundUpdateRecipesPacket clientboundUpdateRecipesPacket, CallbackInfo ci) {
      ClientRecipeUpdateEvent.EVENT.invoker().update(this.recipes());
   }

   @Inject(method = "handleRecipeBookAdd", at = @At("RETURN"))
   private void handleRecipeBookAdd(ClientboundRecipeBookAddPacket packet, CallbackInfo ci) {
      ClientRecipeUpdateEvent.ADD.invoker().add(this.recipes(), packet.entries());
   }

   @Inject(method = "handleRecipeBookRemove", at = @At("RETURN"))
   private void handleRecipeBookRemove(ClientboundRecipeBookRemovePacket packet, CallbackInfo ci) {
      ClientRecipeUpdateEvent.REMOVE.invoker().remove(this.recipes(), packet.recipes());
   }

   @Inject(method = "sendChat(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
   private void chat(String string, CallbackInfo ci) {
      EventResult process = ClientChatEvent.SEND.invoker().send(string, null);
      if (process.isFalse()) {
         ci.cancel();
      }
   }
}
