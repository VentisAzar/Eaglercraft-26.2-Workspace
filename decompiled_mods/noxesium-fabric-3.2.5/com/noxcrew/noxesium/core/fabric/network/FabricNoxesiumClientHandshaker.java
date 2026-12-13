package com.noxcrew.noxesium.core.fabric.network;

import com.noxcrew.noxesium.api.ClientNoxesiumEntrypoint;
import com.noxcrew.noxesium.api.network.ConnectionProtocolType;
import com.noxcrew.noxesium.api.network.EntrypointProtocol;
import com.noxcrew.noxesium.api.network.ModInfo;
import com.noxcrew.noxesium.api.network.NoxesiumErrorReason;
import com.noxcrew.noxesium.api.network.NoxesiumServerboundNetworking;
import com.noxcrew.noxesium.api.network.handshake.HandshakePackets;
import com.noxcrew.noxesium.api.network.handshake.NoxesiumClientHandshaker;
import com.noxcrew.noxesium.api.network.payload.NoxesiumPayloadType;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ServerboundPlayChannelEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents.Start;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.client.networking.v1.ServerboundPlayChannelEvents.Register;
import net.fabricmc.fabric.api.client.networking.v1.ServerboundPlayChannelEvents.Unregister;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class FabricNoxesiumClientHandshaker extends NoxesiumClientHandshaker {
   private static final Identifier HANDSHAKE_CHANNEL = Identifier.parse(
      ((NoxesiumPayloadType)HandshakePackets.SERVERBOUND_HANDSHAKE.getPayloadTypes().getFirst()).id().asString()
   );

   public void register() {
      super.register();
      ServerboundPlayChannelEvents.REGISTER.register((Register)(ignored1, ignored2, ignored3, channels) -> {
         if (channels.contains(HANDSHAKE_CHANNEL)) {
            this.initialize();
         }
      });
      ServerboundPlayChannelEvents.UNREGISTER.register((Unregister)(ignored1, ignored2, ignored3, channels) -> {
         if (channels.contains(HANDSHAKE_CHANNEL)) {
            this.uninitialize(NoxesiumErrorReason.CHANNEL_UNREGISTERED);
         }
      });
      ClientConfigurationConnectionEvents.START.register((Start)(ignored1, ignored2) -> {
         NoxesiumServerboundNetworking.getInstance().setConfiguredProtocol(ConnectionProtocolType.CONFIGURATION);
         this.uninitialize(NoxesiumErrorReason.CHANNEL_UNREGISTERED);
      });
      ClientPlayConnectionEvents.JOIN.register((Join)(ignored1, ignored2, ignored3) -> {
         NoxesiumServerboundNetworking.getInstance().setConfiguredProtocol(ConnectionProtocolType.PLAY);
         if (ClientPlayNetworking.canSend(HANDSHAKE_CHANNEL)) {
            this.initialize();
         } else {
            this.uninitialize(NoxesiumErrorReason.CHANNEL_UNREGISTERED);
         }
      });
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)ignored1 -> this.tick());
   }

   public void initialize() {
      if (Minecraft.getInstance().getConnection() != null) {
         if (ClientPlayNetworking.canSend(HANDSHAKE_CHANNEL)) {
            super.initialize();
         }
      }
   }

   protected Collection<ModInfo> collectMods(List<EntrypointProtocol> entrypoints) {
      List<String> entrypointIds = entrypoints.stream().<String>map(EntrypointProtocol::id).toList();
      HashSet<String> modsToShow = new HashSet<>();
      HashSet<String> modsToHide = new HashSet<>();
      FabricLoader.getInstance().getEntrypointContainers("noxesium", ClientNoxesiumEntrypoint.class).forEach(entrypointContainer -> {
         String modId = entrypointContainer.getProvider().getMetadata().getId();
         if (entrypointIds.contains(((ClientNoxesiumEntrypoint)entrypointContainer.getEntrypoint()).getId())) {
            modsToShow.add(modId);
         } else {
            modsToHide.add(modId);
         }
      });
      modsToHide.removeAll(modsToShow);
      HashSet<ModInfo> mods = new HashSet<>();
      FabricLoader.getInstance().getAllMods().forEach(modContainer -> {
         if (!modsToHide.contains(modContainer.getMetadata().getId())) {
            if (!Objects.equals(modContainer.getMetadata().getContact().get("homepage").orElse(null), "https://fabricmc.net")) {
               mods.add(new ModInfo(modContainer.getMetadata().getId(), modContainer.getMetadata().getVersion().getFriendlyString()));
            }
         }
      });
      return mods;
   }
}
