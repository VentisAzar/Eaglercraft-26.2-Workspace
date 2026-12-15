package net.fabricmc.fabric.api.client.networking.v1;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ClientConfigurationNetworking {
	private ClientConfigurationNetworking() {}

	public static boolean canSend(CustomPacketPayload.Type<?> type) {
		return false;
	}

	public static void send(CustomPacketPayload payload) {
	}

	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, ConfigurationPayloadHandler<T> handler) {
		return true;
	}

	@FunctionalInterface
	public interface ConfigurationPayloadHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	public interface Context {
		Minecraft client();
		ClientConfigurationPacketListenerImpl packetListener();
		void responseSender(CustomPacketPayload payload);
	}
}
