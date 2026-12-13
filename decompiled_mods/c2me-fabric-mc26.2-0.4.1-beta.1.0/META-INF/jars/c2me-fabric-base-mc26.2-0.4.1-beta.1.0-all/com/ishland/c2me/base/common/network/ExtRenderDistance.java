package com.ishland.c2me.base.common.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;

public record ExtRenderDistance(int renderDistance) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, ExtRenderDistance> CODEC = StreamCodec.ofMember(ExtRenderDistance::write, ExtRenderDistance::new);
   public static final Type<ExtRenderDistance> ID = new Type(Identifier.fromNamespaceAndPath("c2me", "ext_render_distance_v1"));

   public ExtRenderDistance(FriendlyByteBuf buf) {
      this(buf.readVarInt());
   }

   public static void init() {
   }

   public void write(FriendlyByteBuf buf) {
      buf.writeVarInt(this.renderDistance);
   }

   public Type<? extends CustomPacketPayload> type() {
      return ID;
   }

   static {
      PayloadTypeRegistry.serverboundConfiguration().register(ID, CODEC);
      PayloadTypeRegistry.serverboundPlay().register(ID, CODEC);
   }
}
