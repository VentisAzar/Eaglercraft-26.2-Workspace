package net.fabricmc.fabric.impl.networking.payload;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;

public record FriendlyByteBufLoginQueryResponse(FriendlyByteBuf data) implements CustomQueryAnswerPayload {
   public void write(FriendlyByteBuf buf) {
      PayloadHelper.write(buf, this.data());
   }
}
