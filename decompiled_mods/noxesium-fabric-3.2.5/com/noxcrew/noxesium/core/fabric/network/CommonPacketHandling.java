package com.noxcrew.noxesium.core.fabric.network;

import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.api.component.NoxesiumComponentPatch;
import com.noxcrew.noxesium.api.component.NoxesiumComponentType;
import com.noxcrew.noxesium.api.component.RemoteNoxesiumComponentHolder;
import com.noxcrew.noxesium.api.feature.NoxesiumFeature;
import com.noxcrew.noxesium.api.nms.serialization.ComponentSerializerRegistry;
import com.noxcrew.noxesium.api.nms.serialization.ComponentSerializers;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistries;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistry;
import com.noxcrew.noxesium.core.fabric.feature.ZoomModule;
import com.noxcrew.noxesium.core.fabric.feature.sound.EntityNoxesiumSoundInstance;
import com.noxcrew.noxesium.core.fabric.feature.sound.NoxesiumSoundInstance;
import com.noxcrew.noxesium.core.fabric.feature.sound.NoxesiumSoundModule;
import com.noxcrew.noxesium.core.network.CommonPackets;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundApplyZoomPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundCustomSoundModifyPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundCustomSoundStartPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundCustomSoundStopPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundGlidePacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundOpenLinkPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundResetZoomPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundUpdateEntityComponentsPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundUpdateGameComponentsPacket;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.Map.Entry;
import net.kyori.adventure.platform.modcommon.impl.NonWrappingComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3fc;

public class CommonPacketHandling extends NoxesiumFeature {
   public CommonPacketHandling() {
      CommonPackets.CLIENT_UPDATE_GAME_COMPONENTS.addListener(this, ClientboundUpdateGameComponentsPacket.class, (reference, packet, ignored3) -> {
         if (reference.isRegistered()) {
            reference.applyPatch(packet.patch(), packet.reset(), NoxesiumRegistries.GAME_COMPONENTS, GameComponents.getInstance());
         }
      });
      CommonPackets.CLIENT_UPDATE_ENTITY_COMPONENTS.addListener(this, ClientboundUpdateEntityComponentsPacket.class, (reference, packet, ignored3) -> {
         if (reference.isRegistered()) {
            if (Minecraft.getInstance().level == null) {
               NoxesiumApi.getLogger().warn("Received components for entity {} when level is not set", packet.entityId());
            } else {
               Entity entity = Minecraft.getInstance().level.getEntity(packet.entityId());
               if (entity == null) {
                  NoxesiumApi.getLogger().warn("Received components for unknown entity {}", packet.entityId());
               } else {
                  reference.applyPatch(packet.patch(), packet.reset(), NoxesiumRegistries.ENTITY_COMPONENTS, entity);
               }
            }
         }
      });
      CommonPackets.CLIENT_CUSTOM_SOUND_START
         .addListener(
            this,
            ClientboundCustomSoundStartPacket.class,
            (reference, packet, ignored3) -> {
               if (reference.isRegistered()) {
                  NoxesiumSoundModule manager = (NoxesiumSoundModule)NoxesiumApi.getInstance().getFeatureOrNull(NoxesiumSoundModule.class);
                  if (manager != null) {
                     NoxesiumSoundInstance sound = null;
                     if (packet.position().isPresent()) {
                        sound = new NoxesiumSoundInstance(
                           packet.sound(),
                           packet.source(),
                           (Vector3fc)packet.position().get(),
                           packet.volume(),
                           packet.pitch(),
                           packet.offset(),
                           packet.looping(),
                           packet.attenuation()
                        );
                     } else if (packet.entityId().isPresent()) {
                        Entity entity = Minecraft.getInstance().player.connection.getLevel().getEntity((Integer)packet.entityId().get());
                        if (entity != null) {
                           sound = new EntityNoxesiumSoundInstance(
                              packet.sound(),
                              packet.source(),
                              entity,
                              packet.volume(),
                              packet.pitch(),
                              packet.offset(),
                              packet.looping(),
                              packet.attenuation(),
                              false
                           );
                        }
                     }

                     if (sound == null) {
                        sound = new EntityNoxesiumSoundInstance(
                           packet.sound(),
                           packet.source(),
                           Minecraft.getInstance().player,
                           packet.volume(),
                           packet.pitch(),
                           packet.offset(),
                           packet.looping(),
                           packet.attenuation(),
                           true
                        );
                     }

                     manager.play(packet.id(), sound, packet.ignoreIfPlaying());
                  }
               }
            }
         );
      CommonPackets.CLIENT_CUSTOM_SOUND_MODIFY.addListener(this, ClientboundCustomSoundModifyPacket.class, (reference, packet, ignored3) -> {
         if (reference.isRegistered()) {
            NoxesiumSoundModule manager = (NoxesiumSoundModule)NoxesiumApi.getInstance().getFeatureOrNull(NoxesiumSoundModule.class);
            if (manager != null) {
               NoxesiumSoundInstance sound = manager.getSound(packet.id());
               if (sound != null) {
                  sound.setVolume(packet.volume(), packet.startVolume(), packet.interpolationTicks());
               }
            }
         }
      });
      CommonPackets.CLIENT_CUSTOM_SOUND_STOP.addListener(this, ClientboundCustomSoundStopPacket.class, (reference, packet, ignored3) -> {
         if (reference.isRegistered()) {
            NoxesiumSoundModule manager = (NoxesiumSoundModule)NoxesiumApi.getInstance().getFeatureOrNull(NoxesiumSoundModule.class);
            if (manager != null) {
               manager.stopSound(packet.id());
            }
         }
      });
      CommonPackets.CLIENT_OPEN_LINK
         .addListener(
            this,
            ClientboundOpenLinkPacket.class,
            (reference, packet, ignored3) -> {
               if (reference.isRegistered()) {
                  try {
                     URI uri = Util.parseAndValidateUntrustedUri(packet.url());
                     Minecraft minecraft = Minecraft.getInstance();
                     Component text = Component.join(
                        JoinConfiguration.noSeparators(),
                        List.of(
                           (Component)packet.text().orElse(Component.empty()),
                           Component.newline(),
                           Component.newline(),
                           Component.translatable("chat.link.confirmTrusted"),
                           Component.newline(),
                           Component.newline(),
                           Component.text(uri.toString())
                        )
                     );
                     ConfirmLinkScreen screen = new ConfirmLinkScreen(
                        result -> {
                           if (result) {
                              Util.getPlatform().openUri(uri);
                           }

                           minecraft.gui.setScreen(null);
                        },
                        net.minecraft.network.chat.Component.empty(),
                        NonWrappingComponentSerializer.INSTANCE.serialize(text),
                        uri,
                        CommonComponents.GUI_CANCEL,
                        true
                     );
                     minecraft.gui.setScreen(screen);
                  } catch (Exception e) {
                     NoxesiumApi.getLogger().warn("Failed to open link {}", packet.url(), e);
                  }
               }
            }
         );
      CommonPackets.CLIENT_GLIDE.addListener(this, ClientboundGlidePacket.class, (reference, packet, ignored3) -> {
         if (reference.isRegistered()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
               if (packet.gliding()) {
                  if (!player.isFallFlying()) {
                     player.startFallFlying();
                  }
               } else if (player.isFallFlying()) {
                  player.stopFallFlying();
               }
            }
         }
      });
      CommonPackets.CLIENT_APPLY_ZOOM
         .addListener(
            this,
            ClientboundApplyZoomPacket.class,
            (reference, packet, ignored3) -> {
               if (reference.isRegistered()) {
                  ZoomModule zoom = (ZoomModule)NoxesiumApi.getInstance().getFeatureOrNull(ZoomModule.class);
                  if (zoom != null) {
                     zoom.applyZoom(
                        packet.zoom(),
                        packet.transitionTicks(),
                        packet.easingType(),
                        packet.keepHandStationary(),
                        packet.fov().map(Integer::floatValue).orElse(null)
                     );
                  }
               }
            }
         );
      CommonPackets.CLIENT_RESET_ZOOM.addListener(this, ClientboundResetZoomPacket.class, (reference, packet, ignored3) -> {
         if (reference.isRegistered()) {
            ZoomModule zoom = (ZoomModule)NoxesiumApi.getInstance().getFeatureOrNull(ZoomModule.class);
            if (zoom != null) {
               zoom.reset(packet.ticks(), packet.easingType());
            }
         }
      });
   }

   private void applyPatch(
      NoxesiumComponentPatch patch, boolean reset, NoxesiumRegistry<NoxesiumComponentType<?>> registry, RemoteNoxesiumComponentHolder holder
   ) {
      if (reset) {
         holder.noxesium$reloadComponents();
      }

      for (Entry<NoxesiumComponentType<?>, Optional<?>> entry : patch.getMap().entrySet()) {
         NoxesiumComponentType<?> key = entry.getKey();
         Optional<?> value = entry.getValue();
         ComponentSerializers<?> serializer = ComponentSerializerRegistry.getSerializers(registry, key);
         if (value.isEmpty()) {
            if (serializer != null && serializer.listener() != null && serializer.listener().hasListeners()) {
               Object oldValue = holder.noxesium$getComponent(key);
               holder.noxesium$unsetComponent(key);
               serializer.listener().trigger(holder, oldValue, null);
            } else {
               holder.noxesium$unsetComponent(key);
            }
         } else if (serializer != null && serializer.listener() != null && serializer.listener().hasListeners()) {
            Object oldValue = holder.noxesium$getComponent(key);
            Object newValue = value.orElse(null);
            holder.noxesium$loadComponent(key, newValue);
            serializer.listener().trigger(holder, oldValue, newValue);
         } else {
            holder.noxesium$loadComponent(key, value.get());
         }
      }
   }
}
