package net.fabricmc.fabric.api.client.networking.v1;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ClientPlayNetworking {
	private ClientPlayNetworking() {}

	public static boolean canSend(CustomPacketPayload.Type<?> type) {
		return false;
	}

	public static void send(CustomPacketPayload payload) {
	}

	public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, PlayPayloadHandler<T> handler) {
		return true;
	}

	@FunctionalInterface
	public interface PlayPayloadHandler<T extends CustomPacketPayload> {
		void receive(T payload, Context context);
	}

	public interface Context {
		Minecraft client();
		ClientPacketListener responseSender();
		default net.minecraft.client.player.LocalPlayer player() {
			return client().player;
		}
	}
}
