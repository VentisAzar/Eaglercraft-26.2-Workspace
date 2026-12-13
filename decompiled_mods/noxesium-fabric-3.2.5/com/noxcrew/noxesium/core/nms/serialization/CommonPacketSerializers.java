package com.noxcrew.noxesium.core.nms.serialization;

import com.noxcrew.noxesium.api.nms.NoxesiumPlatform;
import com.noxcrew.noxesium.api.nms.codec.NoxesiumCodecs;
import com.noxcrew.noxesium.api.nms.codec.NoxesiumStreamCodecs;
import com.noxcrew.noxesium.api.nms.serialization.PacketSerializerRegistry;
import com.noxcrew.noxesium.api.nms.serialization.SerializableRegistries;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistries;
import com.noxcrew.noxesium.core.feature.EasingType;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundApplyZoomPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundCustomSoundModifyPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundCustomSoundStartPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundCustomSoundStopPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundGlidePacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundOpenLinkPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundResetZoomPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundUpdateEntityComponentsPacket;
import com.noxcrew.noxesium.core.network.clientbound.ClientboundUpdateGameComponentsPacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundClientSettingsPacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundClientSettingsPacketV2;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundGlidePacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundLandPacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundMouseButtonClickPacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundQibTriggeredPacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundRiptidePacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundMouseButtonClickPacket.Action;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundMouseButtonClickPacket.Button;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundQibTriggeredPacket.Type;
import net.kyori.adventure.sound.Sound.Source;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class CommonPacketSerializers {
   public static void register() {
      SerializableRegistries.registerSerializers(NoxesiumRegistries.QIB_EFFECTS, NoxesiumCodecs.QIB_DEFINITION, NoxesiumStreamCodecs.QIB_DEFINITION);
      PacketSerializerRegistry.registerSerializer(
         ServerboundClientSettingsPacket.class,
         StreamCodec.composite(NoxesiumStreamCodecs.CLIENT_SETTINGS, ServerboundClientSettingsPacket::settings, ServerboundClientSettingsPacket::new)
      );
      PacketSerializerRegistry.registerSerializer(
         ServerboundClientSettingsPacketV2.class,
         StreamCodec.composite(NoxesiumStreamCodecs.CLIENT_SETTINGS_V2, ServerboundClientSettingsPacketV2::settings, ServerboundClientSettingsPacketV2::new)
      );
      PacketSerializerRegistry.registerSerializer(
         ServerboundQibTriggeredPacket.class,
         StreamCodec.composite(
            NoxesiumStreamCodecs.KEY,
            ServerboundQibTriggeredPacket::behavior,
            NoxesiumStreamCodecs.forEnum(Type.class),
            ServerboundQibTriggeredPacket::qibType,
            ByteBufCodecs.VAR_INT,
            ServerboundQibTriggeredPacket::entityId,
            ServerboundQibTriggeredPacket::new
         )
      );
      PacketSerializerRegistry.registerSerializer(
         ServerboundRiptidePacket.class, StreamCodec.composite(ByteBufCodecs.VAR_INT, ServerboundRiptidePacket::slot, ServerboundRiptidePacket::new)
      );
      PacketSerializerRegistry.registerSerializer(
         ServerboundMouseButtonClickPacket.class,
         StreamCodec.composite(
            NoxesiumStreamCodecs.forEnum(Action.class),
            ServerboundMouseButtonClickPacket::action,
            NoxesiumStreamCodecs.forEnum(Button.class),
            ServerboundMouseButtonClickPacket::button,
            ServerboundMouseButtonClickPacket::new
         )
      );
      PacketSerializerRegistry.registerSerializer(
         ServerboundGlidePacket.class, StreamCodec.composite(ByteBufCodecs.BOOL, ServerboundGlidePacket::gliding, ServerboundGlidePacket::new)
      );
      PacketSerializerRegistry.registerSerializer(ServerboundLandPacket.class, StreamCodec.unit(ServerboundLandPacket.INSTANCE));
      PacketSerializerRegistry.registerSerializer(
         ClientboundCustomSoundModifyPacket.class,
         StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ClientboundCustomSoundModifyPacket::id,
            ByteBufCodecs.FLOAT,
            ClientboundCustomSoundModifyPacket::volume,
            ByteBufCodecs.VAR_INT,
            ClientboundCustomSoundModifyPacket::interpolationTicks,
            ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
            ClientboundCustomSoundModifyPacket::startVolume,
            ClientboundCustomSoundModifyPacket::new
         )
      );
      PacketSerializerRegistry.registerSerializer(
         ClientboundCustomSoundStartPacket.class,
         StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ClientboundCustomSoundStartPacket::id,
            NoxesiumStreamCodecs.KEY,
            ClientboundCustomSoundStartPacket::sound,
            NoxesiumStreamCodecs.forEnum(Source.class),
            ClientboundCustomSoundStartPacket::source,
            ByteBufCodecs.FLOAT,
            ClientboundCustomSoundStartPacket::volume,
            ByteBufCodecs.FLOAT,
            ClientboundCustomSoundStartPacket::pitch,
            ByteBufCodecs.FLOAT,
            ClientboundCustomSoundStartPacket::offset,
            ByteBufCodecs.BOOL,
            ClientboundCustomSoundStartPacket::looping,
            ByteBufCodecs.BOOL,
            ClientboundCustomSoundStartPacket::attenuation,
            ByteBufCodecs.BOOL,
            ClientboundCustomSoundStartPacket::ignoreIfPlaying,
            ByteBufCodecs.optional(ByteBufCodecs.VECTOR3F),
            ClientboundCustomSoundStartPacket::position,
            ByteBufCodecs.optional(ByteBufCodecs.VAR_INT),
            ClientboundCustomSoundStartPacket::entityId,
            ClientboundCustomSoundStartPacket::new
         )
      );
      PacketSerializerRegistry.registerSerializer(
         ClientboundCustomSoundStopPacket.class,
         StreamCodec.composite(ByteBufCodecs.VAR_INT, ClientboundCustomSoundStopPacket::id, ClientboundCustomSoundStopPacket::new)
      );
      PacketSerializerRegistry.registerSerializer(
         ClientboundUpdateEntityComponentsPacket.class,
         StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ClientboundUpdateEntityComponentsPacket::entityId,
            ByteBufCodecs.BOOL,
            ClientboundUpdateEntityComponentsPacket::reset,
            NoxesiumStreamCodecs.noxesiumComponentPatch(NoxesiumRegistries.ENTITY_COMPONENTS),
            ClientboundUpdateEntityComponentsPacket::patch,
            ClientboundUpdateEntityComponentsPacket::new
         )
      );
      PacketSerializerRegistry.registerSerializer(
         ClientboundUpdateGameComponentsPacket.class,
         StreamCodec.composite(
            ByteBufCodecs.BOOL,
            ClientboundUpdateGameComponentsPacket::reset,
            NoxesiumStreamCodecs.noxesiumComponentPatch(NoxesiumRegistries.GAME_COMPONENTS),
            ClientboundUpdateGameComponentsPacket::patch,
            ClientboundUpdateGameComponentsPacket::new
         )
      );
      PacketSerializerRegistry.registerSerializer(
         ClientboundOpenLinkPacket.class,
         StreamCodec.composite(
            ByteBufCodecs.optional(NoxesiumPlatform.getInstance().getComponentStreamCodec()),
            ClientboundOpenLinkPacket::text,
            ByteBufCodecs.STRING_UTF8,
            ClientboundOpenLinkPacket::url,
            ClientboundOpenLinkPacket::new
         )
      );
      PacketSerializerRegistry.registerSerializer(
         ClientboundGlidePacket.class, StreamCodec.composite(ByteBufCodecs.BOOL, ClientboundGlidePacket::gliding, ClientboundGlidePacket::new)
      );
      PacketSerializerRegistry.registerSerializer(
         ClientboundApplyZoomPacket.class,
         StreamCodec.composite(
            ByteBufCodecs.FLOAT,
            ClientboundApplyZoomPacket::zoom,
            ByteBufCodecs.VAR_INT,
            ClientboundApplyZoomPacket::transitionTicks,
            NoxesiumStreamCodecs.forEnum(EasingType.class),
            ClientboundApplyZoomPacket::easingType,
            ByteBufCodecs.BOOL,
            ClientboundApplyZoomPacket::keepHandStationary,
            ByteBufCodecs.optional(ByteBufCodecs.VAR_INT),
            ClientboundApplyZoomPacket::fov,
            ClientboundApplyZoomPacket::new
         )
      );
      PacketSerializerRegistry.registerSerializer(
         ClientboundResetZoomPacket.class,
         StreamCodec.composite(
            ByteBufCodecs.optional(ByteBufCodecs.VAR_INT),
            ClientboundResetZoomPacket::ticks,
            NoxesiumStreamCodecs.forEnum(EasingType.class),
            ClientboundResetZoomPacket::easingType,
            ClientboundResetZoomPacket::new
         )
      );
   }
}
