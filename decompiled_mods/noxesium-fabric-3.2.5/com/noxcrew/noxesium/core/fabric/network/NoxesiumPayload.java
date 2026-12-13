package com.noxcrew.noxesium.core.fabric.network;

import com.noxcrew.noxesium.api.network.NoxesiumPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.NotNull;

public record NoxesiumPayload<T extends NoxesiumPacket>(FabricPayloadType<T> noxesiumType, T value) implements CustomPacketPayload {
   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return this.noxesiumType().type;
   }
}
