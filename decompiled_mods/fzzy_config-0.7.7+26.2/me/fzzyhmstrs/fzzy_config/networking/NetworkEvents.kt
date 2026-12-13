package me.fzzyhmstrs.fzzy_config.networking

import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.networking.api.ServerPlayNetworkContext
import me.fzzyhmstrs.fzzy_config.registry.SyncedConfigRegistry
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

internal object NetworkEvents {
   public fun canSend(playerEntity: ServerPlayer, id: Type<*>): Boolean {
      return ServerPlayNetworking.canSend(playerEntity, id)
   }

   public fun send(playerEntity: ServerPlayer, payload: CustomPacketPayload) {
      ServerPlayNetworking.send(playerEntity, payload)
   }

   private fun receiveUpdate(payload: ConfigUpdateC2SCustomPayload, context: ServerPlayNetworkContext) {
      val var10000: SyncedConfigRegistry = SyncedConfigRegistry.INSTANCE
      val var10001: java.util.Map = payload.updates
      val var10002: MinecraftServer = context.player().level().getServer()
      var10000.receiveConfigUpdate$fzzy_config(
         var10001, var10002, context.player(), payload.playerPerm, payload.changeHistory, { var1: ServerPlayer, id: Type ->
            val var10001: Identifier = id.id()
            `$context`.canReply(var10001)
         }, { var1: ServerPlayer, pl: CustomPacketPayload ->
            `$context`.reply(pl)
         }
      )
   }

   private fun receiveForward(payload: SettingForwardCustomPayload, context: ServerPlayNetworkContext) {
      SyncedConfigRegistry.INSTANCE
         .receiveSettingForward$fzzy_config(
            payload.player, context.player(), payload.scope, payload.update, payload.summary, { player: ServerPlayer, id: Type ->
               ServerPlayNetworking.canSend(player, id)
            }, { player: ServerPlayer, pl: CustomPacketPayload ->
               ServerPlayNetworking.send(player, pl)
            }
         )
      }

   public fun registerServer() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.vineflower.kotlin.expr.KFunctionExprent.toJava(KFunctionExprent.java:196)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
      //
      // Bytecode:
      // 000: invokestatic net/fabricmc/fabric/api/networking/v1/PayloadTypeRegistry.clientboundConfiguration ()Lnet/fabricmc/fabric/api/networking/v1/PayloadTypeRegistry;
      // 003: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload$Companion;
      // 006: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload$Companion.getType ()Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;
      // 009: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload$Companion;
      // 00c: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload$Companion.getCodec ()Lnet/minecraft/network/codec/StreamCodec;
      // 00f: invokeinterface net/fabricmc/fabric/api/networking/v1/PayloadTypeRegistry.register (Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/codec/StreamCodec;)Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$TypeAndCodec; 3
      // 014: pop
      // 015: getstatic me/fzzyhmstrs/fzzy_config/api/ConfigApi.INSTANCE Lme/fzzyhmstrs/fzzy_config/api/ConfigApi;
      // 018: invokevirtual me/fzzyhmstrs/fzzy_config/api/ConfigApi.network ()Lme/fzzyhmstrs/fzzy_config/networking/api/NetworkApi;
      // 01b: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigPermissionsS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigPermissionsS2CCustomPayload$Companion;
      // 01e: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigPermissionsS2CCustomPayload$Companion.getType ()Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;
      // 021: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigPermissionsS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigPermissionsS2CCustomPayload$Companion;
      // 024: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigPermissionsS2CCustomPayload$Companion.getCodec ()Lnet/minecraft/network/codec/StreamCodec;
      // 027: getstatic me/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient.INSTANCE Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;
      // 02a: astore 1
      // 02b: new me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$1
      // 02e: dup
      // 02f: aload 1
      // 030: invokespecial me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$1.<init> (Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;)V
      // 033: checkcast me/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler
      // 036: invokeinterface me/fzzyhmstrs/fzzy_config/networking/api/NetworkApi.registerLenientS2C (Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/codec/StreamCodec;Lme/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler;)V 4
      // 03b: getstatic me/fzzyhmstrs/fzzy_config/api/ConfigApi.INSTANCE Lme/fzzyhmstrs/fzzy_config/api/ConfigApi;
      // 03e: invokevirtual me/fzzyhmstrs/fzzy_config/api/ConfigApi.network ()Lme/fzzyhmstrs/fzzy_config/networking/api/NetworkApi;
      // 041: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload$Companion;
      // 044: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload$Companion.getType ()Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;
      // 047: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload$Companion;
      // 04a: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigSyncS2CCustomPayload$Companion.getCodec ()Lnet/minecraft/network/codec/StreamCodec;
      // 04d: getstatic me/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient.INSTANCE Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;
      // 050: astore 1
      // 051: new me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$2
      // 054: dup
      // 055: aload 1
      // 056: invokespecial me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$2.<init> (Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;)V
      // 059: checkcast me/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler
      // 05c: invokeinterface me/fzzyhmstrs/fzzy_config/networking/api/NetworkApi.registerLenientS2C (Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/codec/StreamCodec;Lme/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler;)V 4
      // 061: getstatic me/fzzyhmstrs/fzzy_config/api/ConfigApi.INSTANCE Lme/fzzyhmstrs/fzzy_config/api/ConfigApi;
      // 064: invokevirtual me/fzzyhmstrs/fzzy_config/api/ConfigApi.network ()Lme/fzzyhmstrs/fzzy_config/networking/api/NetworkApi;
      // 067: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigUpdateS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigUpdateS2CCustomPayload$Companion;
      // 06a: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigUpdateS2CCustomPayload$Companion.getType ()Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;
      // 06d: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigUpdateS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigUpdateS2CCustomPayload$Companion;
      // 070: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigUpdateS2CCustomPayload$Companion.getCodec ()Lnet/minecraft/network/codec/StreamCodec;
      // 073: getstatic me/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient.INSTANCE Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;
      // 076: astore 1
      // 077: new me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$3
      // 07a: dup
      // 07b: aload 1
      // 07c: invokespecial me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$3.<init> (Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;)V
      // 07f: checkcast me/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler
      // 082: invokeinterface me/fzzyhmstrs/fzzy_config/networking/api/NetworkApi.registerLenientS2C (Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/codec/StreamCodec;Lme/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler;)V 4
      // 087: getstatic me/fzzyhmstrs/fzzy_config/api/ConfigApi.INSTANCE Lme/fzzyhmstrs/fzzy_config/api/ConfigApi;
      // 08a: invokevirtual me/fzzyhmstrs/fzzy_config/api/ConfigApi.network ()Lme/fzzyhmstrs/fzzy_config/networking/api/NetworkApi;
      // 08d: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigUpdateC2SCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigUpdateC2SCustomPayload$Companion;
      // 090: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigUpdateC2SCustomPayload$Companion.getType ()Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;
      // 093: getstatic me/fzzyhmstrs/fzzy_config/networking/ConfigUpdateC2SCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/ConfigUpdateC2SCustomPayload$Companion;
      // 096: invokevirtual me/fzzyhmstrs/fzzy_config/networking/ConfigUpdateC2SCustomPayload$Companion.getCodec ()Lnet/minecraft/network/codec/StreamCodec;
      // 099: new me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$4
      // 09c: dup
      // 09d: aload 0
      // 09e: invokespecial me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$4.<init> (Lme/fzzyhmstrs/fzzy_config/networking/NetworkEvents;)V
      // 0a1: checkcast me/fzzyhmstrs/fzzy_config/networking/api/C2SPayloadHandler
      // 0a4: invokeinterface me/fzzyhmstrs/fzzy_config/networking/api/NetworkApi.registerLenientC2S (Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/codec/StreamCodec;Lme/fzzyhmstrs/fzzy_config/networking/api/C2SPayloadHandler;)V 4
      // 0a9: getstatic me/fzzyhmstrs/fzzy_config/api/ConfigApi.INSTANCE Lme/fzzyhmstrs/fzzy_config/api/ConfigApi;
      // 0ac: invokevirtual me/fzzyhmstrs/fzzy_config/api/ConfigApi.network ()Lme/fzzyhmstrs/fzzy_config/networking/api/NetworkApi;
      // 0af: getstatic me/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload$Companion;
      // 0b2: invokevirtual me/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload$Companion.getType ()Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;
      // 0b5: getstatic me/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload$Companion;
      // 0b8: invokevirtual me/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload$Companion.getCodec ()Lnet/minecraft/network/codec/StreamCodec;
      // 0bb: new me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$5
      // 0be: dup
      // 0bf: aload 0
      // 0c0: invokespecial me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$5.<init> (Lme/fzzyhmstrs/fzzy_config/networking/NetworkEvents;)V
      // 0c3: checkcast me/fzzyhmstrs/fzzy_config/networking/api/C2SPayloadHandler
      // 0c6: invokeinterface me/fzzyhmstrs/fzzy_config/networking/api/NetworkApi.registerLenientC2S (Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/codec/StreamCodec;Lme/fzzyhmstrs/fzzy_config/networking/api/C2SPayloadHandler;)V 4
      // 0cb: getstatic me/fzzyhmstrs/fzzy_config/api/ConfigApi.INSTANCE Lme/fzzyhmstrs/fzzy_config/api/ConfigApi;
      // 0ce: invokevirtual me/fzzyhmstrs/fzzy_config/api/ConfigApi.network ()Lme/fzzyhmstrs/fzzy_config/networking/api/NetworkApi;
      // 0d1: getstatic me/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload$Companion;
      // 0d4: invokevirtual me/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload$Companion.getType ()Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;
      // 0d7: getstatic me/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload$Companion;
      // 0da: invokevirtual me/fzzyhmstrs/fzzy_config/networking/SettingForwardCustomPayload$Companion.getCodec ()Lnet/minecraft/network/codec/StreamCodec;
      // 0dd: getstatic me/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient.INSTANCE Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;
      // 0e0: astore 1
      // 0e1: new me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$6
      // 0e4: dup
      // 0e5: aload 1
      // 0e6: invokespecial me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$6.<init> (Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;)V
      // 0e9: checkcast me/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler
      // 0ec: invokeinterface me/fzzyhmstrs/fzzy_config/networking/api/NetworkApi.registerLenientS2C (Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/codec/StreamCodec;Lme/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler;)V 4
      // 0f1: getstatic me/fzzyhmstrs/fzzy_config/api/ConfigApi.INSTANCE Lme/fzzyhmstrs/fzzy_config/api/ConfigApi;
      // 0f4: invokevirtual me/fzzyhmstrs/fzzy_config/api/ConfigApi.network ()Lme/fzzyhmstrs/fzzy_config/networking/api/NetworkApi;
      // 0f7: getstatic me/fzzyhmstrs/fzzy_config/networking/DynamicIdsS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/DynamicIdsS2CCustomPayload$Companion;
      // 0fa: invokevirtual me/fzzyhmstrs/fzzy_config/networking/DynamicIdsS2CCustomPayload$Companion.getType ()Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;
      // 0fd: getstatic me/fzzyhmstrs/fzzy_config/networking/DynamicIdsS2CCustomPayload.Companion Lme/fzzyhmstrs/fzzy_config/networking/DynamicIdsS2CCustomPayload$Companion;
      // 100: invokevirtual me/fzzyhmstrs/fzzy_config/networking/DynamicIdsS2CCustomPayload$Companion.getCodec ()Lnet/minecraft/network/codec/StreamCodec;
      // 103: getstatic me/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient.INSTANCE Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;
      // 106: astore 1
      // 107: new me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$7
      // 10a: dup
      // 10b: aload 1
      // 10c: invokespecial me/fzzyhmstrs/fzzy_config/networking/NetworkEvents$registerServer$7.<init> (Lme/fzzyhmstrs/fzzy_config/networking/NetworkEventsClient;)V
      // 10f: checkcast me/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler
      // 112: invokeinterface me/fzzyhmstrs/fzzy_config/networking/api/NetworkApi.registerLenientS2C (Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/codec/StreamCodec;Lme/fzzyhmstrs/fzzy_config/networking/api/S2CPayloadHandler;)V 4
      // 117: getstatic net/fabricmc/fabric/api/networking/v1/ServerConfigurationConnectionEvents.CONFIGURE Lnet/fabricmc/fabric/api/event/Event;
      // 11a: invokedynamic onSendConfiguration ()Lnet/fabricmc/fabric/api/networking/v1/ServerConfigurationConnectionEvents$Configure; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/server/network/ServerConfigurationPacketListenerImpl;Lnet/minecraft/server/MinecraftServer;)V, me/fzzyhmstrs/fzzy_config/networking/NetworkEvents.registerServer$lambda$0 (Lnet/minecraft/server/network/ServerConfigurationPacketListenerImpl;Lnet/minecraft/server/MinecraftServer;)V, (Lnet/minecraft/server/network/ServerConfigurationPacketListenerImpl;Lnet/minecraft/server/MinecraftServer;)V ]
      // 11f: invokevirtual net/fabricmc/fabric/api/event/Event.register (Ljava/lang/Object;)V
      // 122: getstatic net/fabricmc/fabric/api/networking/v1/ServerPlayConnectionEvents.JOIN Lnet/fabricmc/fabric/api/event/Event;
      // 125: invokedynamic onPlayReady ()Lnet/fabricmc/fabric/api/networking/v1/ServerPlayConnectionEvents$Join; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/server/network/ServerGamePacketListenerImpl;Lnet/fabricmc/fabric/api/networking/v1/PacketSender;Lnet/minecraft/server/MinecraftServer;)V, me/fzzyhmstrs/fzzy_config/networking/NetworkEvents.registerServer$lambda$1 (Lnet/minecraft/server/network/ServerGamePacketListenerImpl;Lnet/fabricmc/fabric/api/networking/v1/PacketSender;Lnet/minecraft/server/MinecraftServer;)V, (Lnet/minecraft/server/network/ServerGamePacketListenerImpl;Lnet/fabricmc/fabric/api/networking/v1/PacketSender;Lnet/minecraft/server/MinecraftServer;)V ]
      // 12a: invokevirtual net/fabricmc/fabric/api/event/Event.register (Ljava/lang/Object;)V
      // 12d: getstatic net/fabricmc/fabric/api/event/lifecycle/v1/ServerLifecycleEvents.END_DATA_PACK_RELOAD Lnet/fabricmc/fabric/api/event/Event;
      // 130: invokedynamic endDataPackReload ()Lnet/fabricmc/fabric/api/event/lifecycle/v1/ServerLifecycleEvents$EndDataPackReload; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/packs/resources/CloseableResourceManager;Z)V, me/fzzyhmstrs/fzzy_config/networking/NetworkEvents.registerServer$lambda$2 (Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/packs/resources/CloseableResourceManager;Z)V, (Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/packs/resources/CloseableResourceManager;Z)V ]
      // 135: invokevirtual net/fabricmc/fabric/api/event/Event.register (Ljava/lang/Object;)V
      // 138: getstatic net/fabricmc/fabric/api/event/lifecycle/v1/ServerLifecycleEvents.SERVER_STARTED Lnet/fabricmc/fabric/api/event/Event;
      // 13b: invokedynamic onServerStarted ()Lnet/fabricmc/fabric/api/event/lifecycle/v1/ServerLifecycleEvents$ServerStarted; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/server/MinecraftServer;)V, me/fzzyhmstrs/fzzy_config/networking/NetworkEvents.registerServer$lambda$3 (Lnet/minecraft/server/MinecraftServer;)V, (Lnet/minecraft/server/MinecraftServer;)V ]
      // 140: invokevirtual net/fabricmc/fabric/api/event/Event.register (Ljava/lang/Object;)V
      // 143: getstatic net/fabricmc/fabric/api/event/lifecycle/v1/ServerLifecycleEvents.SERVER_STOPPING Lnet/fabricmc/fabric/api/event/Event;
      // 146: invokedynamic onServerStopping ()Lnet/fabricmc/fabric/api/event/lifecycle/v1/ServerLifecycleEvents$ServerStopping; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Lnet/minecraft/server/MinecraftServer;)V, me/fzzyhmstrs/fzzy_config/networking/NetworkEvents.registerServer$lambda$4 (Lnet/minecraft/server/MinecraftServer;)V, (Lnet/minecraft/server/MinecraftServer;)V ]
      // 14b: invokevirtual net/fabricmc/fabric/api/event/Event.register (Ljava/lang/Object;)V
      // 14e: return
   }
}
