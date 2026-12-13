package net.fabricmc.fabric.impl.recipe.ingredient;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record ClientboundCustomIngredientPayload(int protocolVersion) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, ClientboundCustomIngredientPayload> CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, ClientboundCustomIngredientPayload::protocolVersion, ClientboundCustomIngredientPayload::new
   );
   public static final Type<ClientboundCustomIngredientPayload> TYPE = new Type(CustomIngredientSync.PACKET_ID);

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
