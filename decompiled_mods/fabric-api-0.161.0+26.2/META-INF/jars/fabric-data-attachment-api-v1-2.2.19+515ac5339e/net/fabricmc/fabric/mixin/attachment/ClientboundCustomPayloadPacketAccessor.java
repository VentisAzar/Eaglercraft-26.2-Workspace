package net.fabricmc.fabric.mixin.attachment;

import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientboundCustomPayloadPacket.class)
public interface ClientboundCustomPayloadPacketAccessor {
   @Accessor("MAX_PAYLOAD_SIZE")
   static int getMaxPayloadSize() {
      throw new UnsupportedOperationException("Implemented via mixin");
   }
}
