package net.fabricmc.fabric.api.networking.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public final class ServerPlayNetworking {
	private ServerPlayNetworking() {}

	public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
		return false;
	}

	public static boolean canSend(ServerGamePacketListenerImpl handler, CustomPacketPayload.Type<?> type) {
		return false;
	}

	public static Packet<?> createClientboundPacket(CustomPacketPayload payload) {
		return new ClientboundCustomPayloadPacket(payload);
	}

	public static void send(ServerPlayer player, CustomPacketPayload payload) {
	}

	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, PlayPayloadHandler<T> handler) {
		return true;
	}

	@FunctionalInterface
	public interface PlayPayloadHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	public interface Context {
		MinecraftServer server();
		ServerPlayer player();
		ServerGamePacketListenerImpl responseSender();
	}
}
