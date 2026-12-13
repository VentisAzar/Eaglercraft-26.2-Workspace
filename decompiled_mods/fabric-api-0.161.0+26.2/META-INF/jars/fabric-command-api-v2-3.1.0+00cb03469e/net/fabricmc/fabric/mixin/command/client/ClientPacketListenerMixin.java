package net.fabricmc.fabric.mixin.command.client;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.impl.command.client.ClientCommandInternals;
import net.fabricmc.fabric.impl.command.client.ClientSuggestionProviderExtensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.world.flag.FeatureFlagSet;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin implements ClientCommandInternals.LastReceivedCommandsPacketAccessor {
   @Shadow
   private CommandDispatcher<SharedSuggestionProvider> commands;
   @Shadow
   @Final
   private ClientSuggestionProvider suggestionsProvider;
   @Shadow
   @Final
   private ClientSuggestionProvider restrictedSuggestionsProvider;
   @Final
   @Shadow
   private FeatureFlagSet enabledFeatures;
   @Final
   @Shadow
   private Frozen registryAccess;
   @Unique
   private @Nullable ClientboundCommandsPacket lastReceivedCommandsPacket = null;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void init(Minecraft minecraft, Connection connection, CommonListenerCookie cookie, CallbackInfo ci) {
      ((ClientSuggestionProviderExtensions)this.suggestionsProvider).fabric_markAttended();
   }

   @Inject(method = "handleLogin", at = @At("RETURN"))
   private void onGameJoin(ClientboundLoginPacket packet, CallbackInfo info) {
      CommandDispatcher<FabricClientCommandSource> dispatcher = new CommandDispatcher();
      ClientCommandInternals.setActiveDispatcher(dispatcher);
      ((ClientCommandRegistrationCallback)ClientCommandRegistrationCallback.EVENT.invoker())
         .register(dispatcher, CommandBuildContext.simple(this.registryAccess, this.enabledFeatures));
      ClientCommandInternals.finalizeInit();
   }

   @Inject(method = "handleCommands", at = @At("RETURN"))
   private void onOnCommandTree(ClientboundCommandsPacket packet, CallbackInfo info) {
      ClientCommandInternals.addCommands(this.commands, (FabricClientCommandSource)this.suggestionsProvider);
   }

   @Inject(
      method = "handleCommands",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
         shift = Shift.AFTER
      )
   )
   private void setLastReceivedCommandsPacket(ClientboundCommandsPacket packet, CallbackInfo ci) {
      this.lastReceivedCommandsPacket = packet;
   }

   @Inject(method = "sendUnattendedCommand", at = @At("HEAD"), cancellable = true)
   private void onSendCommand(String command, Screen screen, CallbackInfo info) {
      if (ClientCommandInternals.executeCommand(
         command, (FabricClientCommandSource)this.suggestionsProvider, (FabricClientCommandSource)this.restrictedSuggestionsProvider
      )) {
         info.cancel();
      }
   }

   @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
   private void onSendCommand(String command, CallbackInfo info) {
      if (ClientCommandInternals.executeCommand(command, (FabricClientCommandSource)this.suggestionsProvider, null)) {
         info.cancel();
      }
   }

   @Override
   public @Nullable ClientboundCommandsPacket fabric_api$getLastReceivedCommandsPacket() {
      return this.lastReceivedCommandsPacket;
   }
}
