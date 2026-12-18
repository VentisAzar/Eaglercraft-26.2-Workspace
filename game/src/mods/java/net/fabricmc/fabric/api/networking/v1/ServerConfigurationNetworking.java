package net.fabricmc.fabric.api.networking.v1;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

public final class ServerConfigurationNetworking {
	private ServerConfigurationNetworking() {}

	public static boolean canSend(ServerConfigurationPacketListenerImpl handler, CustomPacketPayload.Type<?> type) {
		return false;
	}

	public static Packet<?> createClientboundPacket(CustomPacketPayload payload) {
		return new ClientboundCustomPayloadPacket(payload);
	}

	public static void send(ServerConfigurationPacketListenerImpl handler, CustomPacketPayload payload) {
	}

	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, ConfigurationPayloadHandler<T> handler) {
		return true;
	}

	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, ConfigurationPacketHandler<T> handler) {
		return true;
	}

	@FunctionalInterface
	public interface ConfigurationPayloadHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	@FunctionalInterface
	public interface ConfigurationPacketHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	public interface Context {
		MinecraftServer server();
		ServerConfigurationPacketListenerImpl networkHandler();
	}
}
